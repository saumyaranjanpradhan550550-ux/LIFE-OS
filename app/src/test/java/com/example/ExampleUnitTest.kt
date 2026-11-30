package com.example

import com.example.ui.screens.goals.GoalCategoryHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun goalProgressCalculation_basedOnMilestones_isAccurate() {
    val totalMilestones = 4
    val completedCount = 2
    val progress = (completedCount * 100) / totalMilestones
    assertEquals(50, progress)
  }

  @Test
  fun goalCategoryHelper_returnsExpectedCategories() {
    val categories = GoalCategoryHelper.categories
    assertTrue(categories.contains("Career"))
    assertTrue(categories.contains("Education"))
    assertTrue(categories.contains("Business"))
    assertTrue(categories.contains("Personal Growth"))
    assertTrue(categories.contains("Creativity"))
    assertTrue(categories.contains("Financial"))
    assertTrue(categories.contains("Lifestyle"))
    assertTrue(categories.contains("Other"))
  }
}
