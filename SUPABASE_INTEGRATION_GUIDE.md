# LIFE OS • Supabase Backend Integration Guide

This guide walks you through connecting your **LIFE OS** Android application to a private, scalable **Supabase PostgreSQL** cloud database.

---

## Architecture Overview

LIFE OS employs an **Offline-First, Zero-Trust Cloud Architecture**:
1. **Local Layer (Room Database):** All personal data (goals, tasks, skills, transactions, notes, decisions, reflections, and AI conversations) is always stored locally on your device in high-performance SQLite via Room.
2. **Cloud Layer (Supabase PostgreSQL):** Provides durable cloud backup, multi-device synchronization, and relational querying via PostgREST.
3. **Security Layer (Row Level Security - RLS):** Every table is locked down so that each authenticated user can only view, insert, update, or delete their own private records (`auth.uid() = user_id`).
4. **Credential Isolation:** The client uses exclusively the public **anon key** with RLS enforcement. The secret `service_role` key is **never** used in client code.

---

## Database Schema (13 Relational Tables)

| # | Table Name | Purpose | Foreign Key / User Ownership |
|---|------------|---------|------------------------------|
| 1 | `profiles` | User account metadata & executive tier | `id UUID REFERENCES auth.users(id)` |
| 2 | `goals` | Life Direction goals, deadlines & progress | `user_id UUID REFERENCES auth.users(id)` |
| 3 | `goal_milestones` | Milestone sub-tasks per goal | `goal_id REFERENCES goals(id)` |
| 4 | `tasks` | Daily planner tasks & scheduled time blocks | `user_id UUID REFERENCES auth.users(id)` |
| 5 | `routines` | Morning, afternoon, and evening habits | `user_id UUID REFERENCES auth.users(id)` |
| 6 | `skills` | Skill learning plans, XP & roadmap stages | `user_id UUID REFERENCES auth.users(id)` |
| 7 | `money_accounts` | Liquid, investment, reserve & crypto balances | `user_id UUID REFERENCES auth.users(id)` |
| 8 | `transactions` | Income and expense transaction ledger | `user_id UUID REFERENCES auth.users(id)` |
| 9 | `budgets` | Monthly category spending limits & tracking | `user_id UUID REFERENCES auth.users(id)` |
| 10 | `savings_goals` | Targeted reserve & emergency fund goals | `user_id UUID REFERENCES auth.users(id)` |
| 11 | `organizer_folders`| Note categories & folder organization | `user_id UUID REFERENCES auth.users(id)` |
| 12 | `notes` | Knowledge vault, directives & pinned notes | `user_id UUID REFERENCES auth.users(id)` |
| 13 | `decisions` | 10/10/10 and weighted decision matrices | `user_id UUID REFERENCES auth.users(id)` |
| 14 | `reflections` | Daily journal, mood check-ins & vitality | `user_id UUID REFERENCES auth.users(id)` |
| 15 | `ai_chat_messages`| Central AI Assistant conversation history | `user_id UUID REFERENCES auth.users(id)` |

---

## Step-by-Step Beginner Setup Guide

### Step 1: Create a Free Supabase Project
1. Open your browser and navigate to: **[https://supabase.com](https://supabase.com)**
2. Click **Start your project** and sign in with GitHub or your email.
3. Click **New project** from your organization dashboard.
4. Choose an organization, enter a project name (e.g., `life-os-cloud`), and enter a strong database password.
5. Select your closest geographical region and click **Create new project**. Wait ~1–2 minutes for the database to provision.

---

### Step 2: Deploy the Relational Schema & Security Policies
1. In the Supabase left navigation sidebar, click on **SQL Editor** (icon with `>_`).
2. Click **New query** (or the green `+` button).
3. Open `app/src/main/assets/supabase_schema.sql` (or click **Copy Full SQL** from the LIFE OS Settings screen inside the app).
4. Paste the entire SQL script into the query editor.
5. Click the green **Run** button (or press `Ctrl+Enter` / `Cmd+Enter`).
6. You will see a success message: `Success. No rows returned`. All 13 tables, B-tree indexes, automatic `updated_at` triggers, and Row Level Security policies are now deployed!

---

### Step 3: Retrieve Your API Credentials
1. In the Supabase left navigation sidebar, click on the **Project Settings** (gear icon at the bottom).
2. Under Project Settings, click on **API**.
3. Under **Project URL**, copy your REST URL:
   - Example: `https://xyzabcdefghijklmnop.supabase.co`
4. Under **Project API keys**, find the **`anon` / `public`** key (indicated as "public"):
   - *Security Note: Do NOT copy the `service_role` key.*

---

### Step 4: Configure Credentials in Google AI Studio
1. In the AI Studio interface, locate the **Secrets Panel** in your workspace settings.
2. Add the two environment variables:
   - `SUPABASE_URL` = `https://xyzabcdefghijklmnop.supabase.co`
   - `SUPABASE_ANON_KEY` = `eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...`
3. Save the secrets.

---

### Step 5: Test Connection in LIFE OS
1. Open the LIFE OS app and navigate to **Settings**.
2. Under **Cloud Backend & Supabase Integration**, you will now see:
   - Project URL: `https://xyzabc...supabase.co`
   - Status: `STANDBY`
3. Click **Test Handshake**:
   - The app pings your live Supabase endpoint.
   - The badge will switch to green: **`CONNECTED`** with latency (e.g., `85ms`).
4. Click **Sync Cloud** to push your initial executive dataset to your live cloud tables!

---

## Security Verification (Row Level Security)

All tables have RLS enabled with zero-trust policies:
```sql
ALTER TABLE public.goals ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users manage own goals"
    ON public.goals FOR ALL
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);
```
- A user can **only** read and write rows where `user_id` matches their authenticated session.
- No user can access another user's goals, tasks, financial accounts, or reflections.
