package com.hamric.wecing.feature.auth


import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun idleState_displaysSignInButton_andTriggersCallback() {
        var signInClicked = 0

        composeTestRule.setContent {
            LoginContent(
                uiState = AuthUiState.Idle,
                logoResId = android.R.drawable.ic_menu_gallery,
                onSignIn = { signInClicked++ },
                onSignOut = {}
            )
        }

        composeTestRule.onNodeWithText("Sign in to Enter").assertIsDisplayed()
        composeTestRule.onNodeWithText("Login with Google").assertIsDisplayed().performClick()
        assertEquals(1, signInClicked)
    }

    @Test
    fun loadingState_displaysVerifyingMessage() {
        composeTestRule.setContent {
            LoginContent(
                uiState = AuthUiState.Loading,
                logoResId = android.R.drawable.ic_menu_gallery,
                onSignIn = {},
                onSignOut = {}
            )
        }

        composeTestRule.onNodeWithText("Verifying account…").assertIsDisplayed()
    }

    @Test
    fun authenticatedState_displaysUserDetails_andTriggersSignOut() {
        var signOutClicked = 0

        composeTestRule.setContent {
            LoginContent(
                uiState = AuthUiState.Authenticated(
                    user = AuthUserUi(
                        displayName = "Muhammad Hamzah Robbani",
                        email = "mhamzahr@gmail.com",
                        avatarUrl = null
                    )
                ),
                logoResId = android.R.drawable.ic_menu_gallery,
                onSignIn = {},
                onSignOut = { signOutClicked++ }
            )
        }

        composeTestRule.onNodeWithText("Home Screen").assertIsDisplayed()
        composeTestRule.onNodeWithText("Muhammad Hamzah Robbani").assertIsDisplayed()
        composeTestRule.onNodeWithText("mhamzahr@gmail.com").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sign Out").assertIsDisplayed().performClick()
        assertEquals(1, signOutClicked)
    }

    @Test
    fun authenticatedState_usesWecingerFallback_whenDisplayNameIsNull() {
        composeTestRule.setContent {
            LoginContent(
                uiState = AuthUiState.Authenticated(
                    user = AuthUserUi(
                        displayName = null,
                        email = "mhamzahr@gmail.com",
                        avatarUrl = null
                    )
                ),
                logoResId = android.R.drawable.ic_menu_gallery,
                onSignIn = {},
                onSignOut = {}
            )
        }

        composeTestRule.onNodeWithText("Wecinger").assertIsDisplayed()
        composeTestRule.onNodeWithText("mhamzahr@gmail.com").assertIsDisplayed()
    }

    @Test
    fun failedState_displaysErrorMessage_andTryAgainTriggersCallback() {
        var retryClicked = 0

        composeTestRule.setContent {
            LoginContent(
                uiState = AuthUiState.Failed("Sign-in cancelled"),
                logoResId = android.R.drawable.ic_menu_gallery,
                onSignIn = { retryClicked++ },
                onSignOut = {}
            )
        }

        composeTestRule.onNodeWithText("Sign-in interrupted").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sign-in cancelled").assertIsDisplayed()
        composeTestRule.onNodeWithText("Try Again").assertIsDisplayed().performClick()
        assertEquals(1, retryClicked)
    }
}
