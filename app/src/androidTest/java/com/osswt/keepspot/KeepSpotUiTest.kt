package com.osswt.keepspot

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.espresso.Espresso
import org.junit.Rule
import org.junit.Test

class KeepSpotUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun starterInventoryAndPrimaryNavigationAreVisible() {
        composeRule.onNodeWithText("KeepSpot").assertIsDisplayed()
        composeRule.onNodeWithText("House keys").assertIsDisplayed()
        composeRule.onNodeWithTag("navInsights").performClick()
        composeRule.onNodeWithTag("insightsScreen").assertIsDisplayed()
        composeRule.onNodeWithText("Your home, mapped.").assertIsDisplayed()
    }

    @Test
    fun addButtonOpensValidatedEditor() {
        composeRule.onNodeWithTag("addItemButton").performClick()
        composeRule.onNodeWithTag("itemEditor").assertIsDisplayed()
        composeRule.onNodeWithTag("saveItemButton").performClick()
        composeRule.onNodeWithText("Enter an item name").assertIsDisplayed()
    }

    @Test
    fun itemCrudFavoriteSearchAndPersistenceWorkTogether() {
        composeRule.onNodeWithTag("addItemButton").performClick()
        composeRule.onNodeWithTag("itemNameField").performTextInput("Spare key")
        composeRule.onNodeWithTag("itemSpotField").performTextInput("Kitchen drawer")
        composeRule.onNodeWithTag("saveItemButton").performScrollTo().performClick()

        composeRule.onNodeWithTag("searchField").performTextInput("Kitchen drawer")
        composeRule.onNodeWithText("Spare key").assertIsDisplayed()
        composeRule.onNodeWithTag("searchField").performTextClearance()
        Espresso.closeSoftKeyboard()
        composeRule.waitForIdle()

        composeRule.onNodeWithContentDescription("Add Spare key to favorites")
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.onNodeWithContentDescription("Remove Spare key from favorites").assertExists()
        composeRule.onNodeWithTag("navFavorites").performClick()
        composeRule.onNodeWithTag("favoritesScreen").assertIsDisplayed()
        composeRule.onNodeWithText("Spare key").performClick()
        composeRule.onNodeWithContentDescription("Edit item").performClick()
        composeRule.onNodeWithTag("itemNameField").performTextReplacement("Spare scissors")
        composeRule.onNodeWithTag("itemSpotField").performTextReplacement("Utility drawer")
        composeRule.onNodeWithTag("saveItemButton").performScrollTo().performClick()

        composeRule.onNodeWithText("Spare scissors").performClick()
        composeRule.onNodeWithTag("foundButton").performClick()
        composeRule.onAllNodesWithText("Found just now").assertCountEquals(2)

        composeRule.activityRule.scenario.recreate()
        composeRule.onNodeWithTag("favoritesScreen").assertIsDisplayed()
        composeRule.onNodeWithText("Spare scissors").assertIsDisplayed()

        composeRule.onNodeWithText("Spare scissors").performClick()
        composeRule.onNodeWithText("Delete item").performClick()
        composeRule.onNodeWithText("Spare scissors").assertDoesNotExist()

        composeRule.activityRule.scenario.recreate()
        composeRule.onNodeWithText("Spare scissors").assertDoesNotExist()
    }
}
