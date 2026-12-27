package com.educorp.career

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.educorp.career.app.MainActivity
import org.junit.Rule
import org.junit.Test

class LaunchTest {
  @get:Rule val rule = createAndroidComposeRule<MainActivity>()
  @Test fun showsTitle() {
    rule.waitForIdle()
    rule.onNodeWithText("Career Roadmap").assertExists()
  }
}
