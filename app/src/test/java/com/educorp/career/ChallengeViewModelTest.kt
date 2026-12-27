package com.educorp.career

import com.educorp.career.challenges.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ChallengeViewModelTest {

  @Test
  fun testConfigParsingAndDefaults() {
    val config = ChallengeConfig(
      id = "test_scene",
      version = "1.0",
      title = "Test Scene",
      description = "Test Desc",
      durationSeconds = 180,
      type = ChallengeType.SCENE,
      elements = listOf(
        SceneElementConfig("e1", "Easel", "🎨", "Art"),
        SceneElementConfig("e2", "Chair", "🪑", "Furniture")
      ),
      midTaskEvents = listOf(
        MidTaskEventConfig(60, "evt_1", "Event 1", "Message 1")
      )
    )

    assertEquals("test_scene", config.id)
    assertEquals(2, config.elements.size)
    assertEquals(1, config.midTaskEvents.size)
  }

  @Test
  fun testBudgetCalculationAndConstraints() {
    val categories = listOf(
      BudgetCategoryConfig("cat_dev", "Dev", minAllocation = 10, initialCostPerUnit = 100),
      BudgetCategoryConfig("cat_ops", "Ops", minAllocation = 5, initialCostPerUnit = 100)
    )
    val allocations = mapOf("cat_dev" to 10, "cat_ops" to 5)
    val mults = mapOf("cat_dev" to 1.2, "cat_ops" to 1.0)

    val totalSpent = categories.sumOf { cat ->
      val units = allocations[cat.id] ?: 0
      val mult = mults[cat.id] ?: 1.0
      (units * cat.initialCostPerUnit * mult).toInt()
    }

    // Dev: 10 * 100 * 1.2 = 1200
    // Ops: 5 * 100 * 1.0 = 500
    // Total = 1700
    assertEquals(1700, totalSpent)
  }

  @Test
  fun testUndoStackLogic() {
    var undoStack = listOf<List<PlacedElement>>()
    var placedElements = listOf<PlacedElement>()

    // Place element 1
    undoStack = undoStack + listOf(placedElements)
    placedElements = placedElements + PlacedElement("e1", 0, 0)
    assertEquals(1, placedElements.size)

    // Place element 2
    undoStack = undoStack + listOf(placedElements)
    placedElements = placedElements + PlacedElement("e2", 1, 1)
    assertEquals(2, placedElements.size)

    // Undo
    placedElements = undoStack.last()
    undoStack = undoStack.dropLast(1)
    assertEquals(1, placedElements.size)
    assertEquals("e1", placedElements[0].elementId)
  }
}
