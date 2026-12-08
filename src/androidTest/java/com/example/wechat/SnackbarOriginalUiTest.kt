package com.example.wechat

import android.util.Log
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SnackbarOriginalUiTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun originalActivityShowsLatestAfterRapidClicks() {
        compose.mainClock.autoAdvance = false
        compose.mainClock.advanceTimeBy(100)
        for (n in 2..21) {
            compose.onNodeWithText("Press me").performClick()
            compose.mainClock.advanceTimeBy(64)
            compose.onNodeWithText("Something happened! $n").assertExists()
        }
        compose.mainClock.advanceTimeBy(1000)
        compose.onNodeWithText("Something happened! 21").assertExists()
        for (n in 2..20) {
            compose.onNodeWithText("Something happened! $n").assertDoesNotExist()
        }
        Log.i("SnackbarInvestigation", "Original MainActivity UI: 20 clicks, 64ms clock advance per click, latest=21, no old text after 1s")
    }
}
