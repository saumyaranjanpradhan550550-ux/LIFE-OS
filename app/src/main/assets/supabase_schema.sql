-- ==============================================================================
-- LIFE OS • SUPABASE PRODUCTION DATABASE SCHEMA & ROW LEVEL SECURITY (RLS)
-- ==============================================================================
-- This script provisions the complete relational schema for LIFE OS with:
-- 1. UUID primary keys and user ownership foreign keys to auth.users.
-- 2. Complete column definitions matching all 16 LIFE OS local entities.
-- 3. Automatic created_at and updated_at triggers.
-- 4. High-performance B-tree indexes for user queries and filters.
-- 5. Zero-Trust Row Level Security (RLS) ensuring strict personal isolation.
-- 6. Fully idempotent and safe to run multiple times without data loss.
-- ==============================================================================

-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ------------------------------------------------------------------------------
-- 1. PROFILES TABLE (Mirrors auth.users and user personalization settings)
-- ------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.profiles (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    email TEXT,
    full_name TEXT,
    display_name TEXT,
    avatar_id TEXT DEFAULT 'executive',
    avatar_url TEXT,
    bio TEXT DEFAULT '',
    productivity_style TEXT DEFAULT 'Deep Work',
    daily_planning_style TEXT DEFAULT 'Time Blocked',
    focus_preference TEXT DEFAULT 'Goal Execution & Growth',
    personal_priorities TEXT DEFAULT 'Health, Mastery, Financial Independence',
    theme_mode TEXT DEFAULT 'dark',
    language_code TEXT DEFAULT 'en',
    account_tier TEXT DEFAULT 'Autonomous System 1.0 (Cloud Sync)',
    subscription_tier TEXT DEFAULT 'EXECUTIVE',
    created_at TIMESTAMPTZ DEFAULT now() NOT NULL,
    updated_at TIMESTAMPTZ DEFAULT now() NOT NULL
);

-- Ensure newly added columns exist if the table was previously created
ALTER TABLE public.profiles ADD COLUMN IF NOT EXISTS display_name TEXT;
ALTER TABLE public.profiles ADD COLUMN IF NOT EXISTS avatar_id TEXT DEFAULT 'executive';
ALTER TABLE public.profiles ADD COLUMN IF NOT EXISTS bio TEXT DEFAULT '';
ALTER TABLE public.profiles ADD COLUMN IF NOT EXISTS productivity_style TEXT DEFAULT 'Deep Work';
ALTER TABLE public.profiles ADD COLUMN IF NOT EXISTS daily_planning_style TEXT DEFAULT 'Time Blocked';
ALTER TABLE public.profiles ADD COLUMN IF NOT EXISTS focus_preference TEXT DEFAULT 'Goal Execution & Growth';
ALTER TABLE public.profiles ADD COLUMN IF NOT EXISTS personal_priorities TEXT DEFAULT 'Health, Mastery, Financial Independence';
ALTER TABLE public.profiles ADD COLUMN IF NOT EXISTS theme_mode TEXT DEFAULT 'dark';
ALTER TABLE public.profiles ADD COLUMN IF NOT EXISTS language_code TEXT DEFAULT 'en';
ALTER TABLE public.profiles ADD COLUMN IF NOT EXISTS account_tier TEXT DEFAULT 'Autonomous System 1.0 (Cloud Sync)';

ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users can view own profile" ON public.profiles;
CREATE POLICY "Users can view own profile"
    ON public.profiles FOR SELECT
    USING (auth.uid() = id);

DROP POLICY IF EXISTS "Users can insert own profile" ON public.profiles;
CREATE POLICY "Users can insert own profile"
    ON public.profiles FOR INSERT
    WITH CHECK (auth.uid() = id);

DROP POLICY IF EXISTS "Users can update own profile" ON public.profiles;
CREATE POLICY "Users can update own profile"
    ON public.profiles FOR UPDATE
    USING (auth.uid() = id)
    WITH CHECK (auth.uid() = id);

DROP POLICY IF EXISTS "Users can delete own profile" ON public.profiles;
CREATE POLICY "Users can delete own profile"
    ON public.profiles FOR DELETE
    USING (auth.uid() = id);

-- Trigger to automatically create a public.profiles entry on new user signup
CREATE OR REPLACE FUNCTION public.handle_new_user()
RETURNS TRIGGER AS $$
BEGIN
    INSERT INTO public.profiles (
        id, 
        email, 
        full_name, 
        display_name,
        created_at,
        updated_at
    )
    VALUES (
        NEW.id,
        NEW.email,
        COALESCE(NEW.raw_user_meta_data->>'full_name', NEW.raw_user_meta_data->>'display_name', split_part(NEW.email, '@', 1)),
        COALESCE(NEW.raw_user_meta_data->>'display_name', NEW.raw_user_meta_data->>'full_name', split_part(NEW.email, '@', 1)),
        now(),
        now()
    )
    ON CONFLICT (id) DO UPDATE SET
        email = EXCLUDED.email,
        full_name = COALESCE(EXCLUDED.full_name, public.profiles.full_name),
        display_name = COALESCE(EXCLUDED.display_name, public.profiles.display_name),
        updated_at = now();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

DROP TRIGGER IF EXISTS on_auth_user_created ON auth.users;
CREATE TRIGGER on_auth_user_created
    AFTER INSERT ON auth.users
    FOR EACH ROW EXECUTE FUNCTION public.handle_new_user();

-- ------------------------------------------------------------------------------
-- 2. LIFE DIRECTION & GOALS
-- ------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.goals (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE NOT NULL DEFAULT auth.uid(),
    title TEXT NOT NULL,
    description TEXT,
    category TEXT NOT NULL DEFAULT 'Personal Growth',
    deadline TEXT,
    days_remaining INT DEFAULT 30,
    priority TEXT NOT NULL DEFAULT 'High',
    progress INT DEFAULT 0,
    milestones_json JSONB DEFAULT '[]',
    why_it_matters TEXT,
    notes TEXT,
    is_completed BOOLEAN DEFAULT FALSE,
    is_archived BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMPTZ DEFAULT now() NOT NULL,
    updated_at TIMESTAMPTZ DEFAULT now() NOT NULL
);

ALTER TABLE public.goals ADD COLUMN IF NOT EXISTS milestones_json JSONB DEFAULT '[]';
ALTER TABLE public.goals ADD COLUMN IF NOT EXISTS is_archived BOOLEAN DEFAULT FALSE;

ALTER TABLE public.goals ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users manage own goals" ON public.goals;
CREATE POLICY "Users manage own goals"
    ON public.goals FOR ALL
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

CREATE INDEX IF NOT EXISTS idx_goals_user_id ON public.goals(user_id);
CREATE INDEX IF NOT EXISTS idx_goals_category ON public.goals(user_id, category);

-- ------------------------------------------------------------------------------
-- 3. GOAL MILESTONES
-- ------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.goal_milestones (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    goal_id UUID REFERENCES public.goals(id) ON DELETE CASCADE NOT NULL,
    user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE NOT NULL DEFAULT auth.uid(),
    title TEXT NOT NULL,
    completed BOOLEAN DEFAULT FALSE,
    order_index INT DEFAULT 0,
    created_at TIMESTAMPTZ DEFAULT now() NOT NULL
);

ALTER TABLE public.goal_milestones ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users manage own milestones" ON public.goal_milestones;
CREATE POLICY "Users manage own milestones"
    ON public.goal_milestones FOR ALL
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

CREATE INDEX IF NOT EXISTS idx_milestones_goal_id ON public.goal_milestones(goal_id);
CREATE INDEX IF NOT EXISTS idx_milestones_user ON public.goal_milestones(user_id);

-- ------------------------------------------------------------------------------
-- 4. TIME & ROUTINE: TASKS
-- ------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.tasks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE NOT NULL DEFAULT auth.uid(),
    goal_id UUID REFERENCES public.goals(id) ON DELETE SET NULL,
    title TEXT NOT NULL,
    category TEXT NOT NULL DEFAULT 'Deep Work',
    day_of_week TEXT DEFAULT 'Today',
    scheduled_time TEXT,
    time_estimate TEXT DEFAULT '60m',
    priority TEXT DEFAULT 'High',
    is_priority BOOLEAN DEFAULT FALSE,
    is_completed BOOLEAN DEFAULT FALSE,
    notes TEXT,
    description TEXT DEFAULT '',
    date_string TEXT DEFAULT '2026-11-26',
    created_at TIMESTAMPTZ DEFAULT now() NOT NULL,
    updated_at TIMESTAMPTZ DEFAULT now() NOT NULL
);

ALTER TABLE public.tasks ADD COLUMN IF NOT EXISTS description TEXT DEFAULT '';
ALTER TABLE public.tasks ADD COLUMN IF NOT EXISTS date_string TEXT DEFAULT '2026-11-26';

ALTER TABLE public.tasks ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users manage own tasks" ON public.tasks;
CREATE POLICY "Users manage own tasks"
    ON public.tasks FOR ALL
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

CREATE INDEX IF NOT EXISTS idx_tasks_user_day ON public.tasks(user_id, day_of_week);
CREATE INDEX IF NOT EXISTS idx_tasks_is_priority ON public.tasks(user_id, is_priority);

-- ------------------------------------------------------------------------------
-- 5. TIME & ROUTINE: ROUTINES
-- ------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.routines (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE NOT NULL DEFAULT auth.uid(),
    title TEXT NOT NULL,
    period TEXT NOT NULL, -- 'Morning', 'Afternoon', 'Evening'
    time TEXT,
    order_index INT DEFAULT 0,
    frequency TEXT DEFAULT 'Daily',
    is_completed BOOLEAN DEFAULT FALSE,
    notes TEXT,
    created_at TIMESTAMPTZ DEFAULT now() NOT NULL
);

ALTER TABLE public.routines ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users manage own routines" ON public.routines;
CREATE POLICY "Users manage own routines"
    ON public.routines FOR ALL
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

CREATE INDEX IF NOT EXISTS idx_routines_user_period ON public.routines(user_id, period);

-- ------------------------------------------------------------------------------
-- 6. SKILL BUILDER
-- ------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.skills (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id REFERENCES auth.users(id) ON DELETE CASCADE NOT NULL DEFAULT auth.uid(),
    name TEXT NOT NULL,
    category TEXT NOT NULL DEFAULT 'Tech',
    level TEXT DEFAULT 'Intermediate',
    target_level TEXT DEFAULT 'Advanced',
    objective TEXT,
    available_time_per_day TEXT DEFAULT '45m',
    preferred_days TEXT DEFAULT 'Mon, Wed, Fri',
    duration_or_target_date TEXT DEFAULT '8 Weeks',
    learning_preferences TEXT DEFAULT 'Project-based',
    current_xp INT DEFAULT 0,
    target_xp INT DEFAULT 5000,
    streak_days INT DEFAULT 0,
    weekly_goal_minutes INT DEFAULT 180,
    completed_minutes INT DEFAULT 0,
    learning_schedule TEXT DEFAULT 'Mon, Wed, Fri • 45m',
    roadmap_json JSONB DEFAULT '[]',
    practice_tasks_json JSONB DEFAULT '[]',
    projects_json JSONB DEFAULT '[]',
    weekly_activities_json JSONB DEFAULT '[]',
    notes TEXT,
    created_at TIMESTAMPTZ DEFAULT now() NOT NULL,
    updated_at TIMESTAMPTZ DEFAULT now() NOT NULL
);

ALTER TABLE public.skills ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users manage own skills" ON public.skills;
CREATE POLICY "Users manage own skills"
    ON public.skills FOR ALL
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

CREATE INDEX IF NOT EXISTS idx_skills_user ON public.skills(user_id);

-- ------------------------------------------------------------------------------
-- 7. MONEY MANAGER: ACCOUNTS
-- ------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.money_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE NOT NULL DEFAULT auth.uid(),
    name TEXT NOT NULL,
    type TEXT NOT NULL DEFAULT 'Liquid', -- 'Liquid', 'Investment', 'Crypto', 'Reserve'
    balance NUMERIC(14, 2) DEFAULT 0.00,
    change_percent TEXT DEFAULT '0%',
    created_at TIMESTAMPTZ DEFAULT now() NOT NULL,
    updated_at TIMESTAMPTZ DEFAULT now() NOT NULL
);

ALTER TABLE public.money_accounts ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users manage own money accounts" ON public.money_accounts;
CREATE POLICY "Users manage own money accounts"
    ON public.money_accounts FOR ALL
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

CREATE INDEX IF NOT EXISTS idx_money_accounts_user ON public.money_accounts(user_id);

-- ------------------------------------------------------------------------------
-- 8. MONEY MANAGER: TRANSACTIONS
-- ------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE NOT NULL DEFAULT auth.uid(),
    account_id UUID REFERENCES public.money_accounts(id) ON DELETE SET NULL,
    title TEXT NOT NULL,
    category TEXT NOT NULL,
    amount NUMERIC(14, 2) NOT NULL,
    type TEXT NOT NULL, -- 'income' or 'expense'
    date TEXT NOT NULL,
    notes TEXT,
    created_at TIMESTAMPTZ DEFAULT now() NOT NULL
);

ALTER TABLE public.transactions ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users manage own transactions" ON public.transactions;
CREATE POLICY "Users manage own transactions"
    ON public.transactions FOR ALL
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

CREATE INDEX IF NOT EXISTS idx_transactions_user_date ON public.transactions(user_id, date);
CREATE INDEX IF NOT EXISTS idx_transactions_type ON public.transactions(user_id, type);

-- ------------------------------------------------------------------------------
-- 9. MONEY MANAGER: BUDGETS & SAVINGS GOALS
-- ------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.budgets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE NOT NULL DEFAULT auth.uid(),
    category TEXT NOT NULL,
    monthly_limit NUMERIC(14, 2) NOT NULL,
    spent NUMERIC(14, 2) DEFAULT 0.00,
    month_year TEXT NOT NULL,
    notes TEXT DEFAULT '',
    created_at TIMESTAMPTZ DEFAULT now() NOT NULL
);

ALTER TABLE public.budgets ADD COLUMN IF NOT EXISTS notes TEXT DEFAULT '';

ALTER TABLE public.budgets ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users manage own budgets" ON public.budgets;
CREATE POLICY "Users manage own budgets"
    ON public.budgets FOR ALL
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

CREATE INDEX IF NOT EXISTS idx_budgets_user ON public.budgets(user_id, month_year);

CREATE TABLE IF NOT EXISTS public.savings_goals (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE NOT NULL DEFAULT auth.uid(),
    title TEXT NOT NULL,
    target_amount NUMERIC(14, 2) NOT NULL,
    current_saved NUMERIC(14, 2) DEFAULT 0.00,
    target_date TEXT,
    category TEXT DEFAULT 'Savings',
    notes TEXT,
    is_completed BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMPTZ DEFAULT now() NOT NULL
);

ALTER TABLE public.savings_goals ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users manage own savings goals" ON public.savings_goals;
CREATE POLICY "Users manage own savings goals"
    ON public.savings_goals FOR ALL
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

CREATE INDEX IF NOT EXISTS idx_savings_goals_user ON public.savings_goals(user_id);

-- ------------------------------------------------------------------------------
-- 10. DIGITAL ORGANIZER: FOLDERS & NOTES
-- ------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.organizer_folders (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE NOT NULL DEFAULT auth.uid(),
    name TEXT NOT NULL,
    icon_name TEXT DEFAULT 'Folder',
    color_hex TEXT DEFAULT '#F59E0B',
    created_at TIMESTAMPTZ DEFAULT now() NOT NULL
);

ALTER TABLE public.organizer_folders ADD COLUMN IF NOT EXISTS icon_name TEXT DEFAULT 'Folder';

ALTER TABLE public.organizer_folders ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users manage own folders" ON public.organizer_folders;
CREATE POLICY "Users manage own folders"
    ON public.organizer_folders FOR ALL
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

CREATE INDEX IF NOT EXISTS idx_folders_user ON public.organizer_folders(user_id);

CREATE TABLE IF NOT EXISTS public.notes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE NOT NULL DEFAULT auth.uid(),
    folder_id UUID REFERENCES public.organizer_folders(id) ON DELETE SET NULL,
    folder_name TEXT DEFAULT 'General',
    title TEXT NOT NULL,
    content TEXT DEFAULT '',
    tags TEXT DEFAULT '',
    is_pinned BOOLEAN DEFAULT FALSE,
    is_favorite BOOLEAN DEFAULT FALSE,
    is_archived BOOLEAN DEFAULT FALSE,
    color_hex TEXT DEFAULT '#1E2230',
    created_at TIMESTAMPTZ DEFAULT now() NOT NULL,
    updated_at TIMESTAMPTZ DEFAULT now() NOT NULL
);

ALTER TABLE public.notes ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users manage own notes" ON public.notes;
CREATE POLICY "Users manage own notes"
    ON public.notes FOR ALL
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

CREATE INDEX IF NOT EXISTS idx_notes_user_folder ON public.notes(user_id, folder_name);
CREATE INDEX IF NOT EXISTS idx_notes_is_pinned ON public.notes(user_id, is_pinned);

-- ------------------------------------------------------------------------------
-- 11. DECISION ASSISTANT
-- ------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.decisions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE NOT NULL DEFAULT auth.uid(),
    title TEXT NOT NULL,
    framework TEXT NOT NULL,
    decision_data_json JSONB DEFAULT '{}',
    conclusion TEXT,
    status TEXT DEFAULT 'Active',
    created_at TIMESTAMPTZ DEFAULT now() NOT NULL,
    updated_at TIMESTAMPTZ DEFAULT now() NOT NULL
);

ALTER TABLE public.decisions ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users manage own decisions" ON public.decisions;
CREATE POLICY "Users manage own decisions"
    ON public.decisions FOR ALL
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

CREATE INDEX IF NOT EXISTS idx_decisions_user ON public.decisions(user_id);

-- ------------------------------------------------------------------------------
-- 12. PERSONAL SUPPORT & REFLECTION
-- ------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.reflections (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE NOT NULL DEFAULT auth.uid(),
    date TEXT NOT NULL,
    energy_score INT DEFAULT 3,
    mood_emoji TEXT DEFAULT '😊',
    mood_label TEXT DEFAULT 'Good',
    mood_note TEXT,
    needle_mover TEXT,
    energy_drain_gain TEXT,
    key_lesson TEXT,
    freeform_journal TEXT,
    what_went_well TEXT,
    what_learned TEXT,
    gratitude TEXT,
    improve_tomorrow TEXT,
    wins TEXT,
    tags TEXT,
    ai_insight TEXT,
    created_at TIMESTAMPTZ DEFAULT now() NOT NULL
);

ALTER TABLE public.reflections ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users manage own reflections" ON public.reflections;
CREATE POLICY "Users manage own reflections"
    ON public.reflections FOR ALL
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

CREATE INDEX IF NOT EXISTS idx_reflections_user ON public.reflections(user_id, created_at DESC);

-- ------------------------------------------------------------------------------
-- 13. ORGANIZER DOCUMENTS (Metadata & storage links)
-- ------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.organizer_documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE NOT NULL DEFAULT auth.uid(),
    name TEXT NOT NULL,
    file_path TEXT DEFAULT '',
    file_size_formatted TEXT DEFAULT '0 KB',
    file_type TEXT DEFAULT 'Document',
    mime_type TEXT DEFAULT 'application/octet-stream',
    folder_name TEXT DEFAULT 'General',
    storage_bucket TEXT DEFAULT 'documents',
    storage_path TEXT DEFAULT '',
    tags TEXT DEFAULT '',
    notes TEXT DEFAULT '',
    created_at TIMESTAMPTZ DEFAULT now() NOT NULL
);

ALTER TABLE public.organizer_documents ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users manage own documents" ON public.organizer_documents;
CREATE POLICY "Users manage own documents"
    ON public.organizer_documents FOR ALL
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

CREATE INDEX IF NOT EXISTS idx_organizer_docs_user ON public.organizer_documents(user_id);

-- ------------------------------------------------------------------------------
-- 14. CENTRAL AI CHAT HISTORY
-- ------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.ai_chat_messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE NOT NULL DEFAULT auth.uid(),
    sender TEXT NOT NULL, -- 'user' or 'assistant'
    message TEXT NOT NULL,
    action_type TEXT,
    action_payload TEXT,
    action_title TEXT,
    action_module TEXT,
    action_status TEXT,
    context_tags TEXT,
    created_at TIMESTAMPTZ DEFAULT now() NOT NULL
);

ALTER TABLE public.ai_chat_messages ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users manage own chat messages" ON public.ai_chat_messages;
CREATE POLICY "Users manage own chat messages"
    ON public.ai_chat_messages FOR ALL
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

CREATE INDEX IF NOT EXISTS idx_chat_user ON public.ai_chat_messages(user_id, created_at ASC);

-- ------------------------------------------------------------------------------
-- 15. AUTOMATIC UPDATED_AT TRIGGER FUNCTION
-- ------------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = now();
    RETURN NEW;
END;
$$ language 'plpgsql';

DROP TRIGGER IF EXISTS trg_profiles_updated_at ON public.profiles;
CREATE TRIGGER trg_profiles_updated_at BEFORE UPDATE ON public.profiles FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS trg_goals_updated_at ON public.goals;
CREATE TRIGGER trg_goals_updated_at BEFORE UPDATE ON public.goals FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS trg_tasks_updated_at ON public.tasks;
CREATE TRIGGER trg_tasks_updated_at BEFORE UPDATE ON public.tasks FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS trg_skills_updated_at ON public.skills;
CREATE TRIGGER trg_skills_updated_at BEFORE UPDATE ON public.skills FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS trg_notes_updated_at ON public.notes;
CREATE TRIGGER trg_notes_updated_at BEFORE UPDATE ON public.notes FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS trg_decisions_updated_at ON public.decisions;
CREATE TRIGGER trg_decisions_updated_at BEFORE UPDATE ON public.decisions FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ------------------------------------------------------------------------------
-- 16. SUPABASE STORAGE: PRIVATE DOCUMENTS BUCKET & ZERO-TRUST RLS
-- ------------------------------------------------------------------------------
INSERT INTO storage.buckets (id, name, public)
VALUES ('documents', 'documents', false)
ON CONFLICT (id) DO NOTHING;

DROP POLICY IF EXISTS "Users can upload their own documents" ON storage.objects;
CREATE POLICY "Users can upload their own documents"
    ON storage.objects FOR INSERT
    TO authenticated
    WITH CHECK (bucket_id = 'documents' AND auth.uid() = owner);

DROP POLICY IF EXISTS "Users can view their own documents" ON storage.objects;
CREATE POLICY "Users can view their own documents"
    ON storage.objects FOR SELECT
    TO authenticated
    USING (bucket_id = 'documents' AND auth.uid() = owner);

DROP POLICY IF EXISTS "Users can delete their own documents" ON storage.objects;
CREATE POLICY "Users can delete their own documents"
    ON storage.objects FOR DELETE
    TO authenticated
    USING (bucket_id = 'documents' AND auth.uid() = owner);
