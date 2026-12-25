package com.hamric.wecing.feature.auth

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeBackendAuthGateway : BackendAuthGateway {
        var restoreResult: Result<AuthUserUi?> = Result.success(null)
        var exchangeGoogleIdTokenResult: Result<AuthUserUi> = Result.success(
            AuthUserUi(
                displayName = "Muhammad Hamzah Robbani",
                email = "mhamzahr@gmail.com",
                avatarUrl = "https://lh3.googleusercontent.com/a/avatar.png"
            )
        )
        var signOutResult: Result<Unit> = Result.success(Unit)

        var restoreCalls = 0
        var exchangeGoogleIdTokenCalls = 0
        var lastIdToken: String? = null
        var signOutCalls = 0

        override suspend fun restoreSession(): Result<AuthUserUi?> {
            restoreCalls++
            return restoreResult
        }

        override suspend fun exchangeGoogleIdToken(idToken: String): Result<AuthUserUi> {
            exchangeGoogleIdTokenCalls++
            lastIdToken = idToken
            return exchangeGoogleIdTokenResult
        }

        override suspend fun signOut(): Result<Unit> {
            signOutCalls++
            return signOutResult
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun restoreSessionOnce_runsOnlyOnce_andEmitsAuthenticatedWhenUserExists() = runTest(testDispatcher) {
        val user = AuthUserUi(
            displayName = "Muhammad Hamzah Robbani",
            email = "mhamzahr@gmail.com",
            avatarUrl = "https://lh3.googleusercontent.com/a/avatar.png"
        )
        val gateway = FakeBackendAuthGateway().apply {
            restoreResult = Result.success(user)
        }
        val viewModel = AuthViewModel(gateway)

        viewModel.restoreSessionOnce()
        viewModel.restoreSessionOnce()
        advanceUntilIdle()

        assertEquals(1, gateway.restoreCalls)
        assertEquals(AuthUiState.Authenticated(user), viewModel.state.value)
    }

    @Test
    fun restoreSessionOnce_emitsIdle_whenNoSessionStored() = runTest(testDispatcher) {
        val gateway = FakeBackendAuthGateway().apply {
            restoreResult = Result.success(null)
        }
        val viewModel = AuthViewModel(gateway)

        viewModel.restoreSessionOnce()
        advanceUntilIdle()

        assertEquals(1, gateway.restoreCalls)
        assertEquals(AuthUiState.Idle, viewModel.state.value)
    }

    @Test
    fun restoreSessionOnce_emitsIdle_whenRestoreFails() = runTest(testDispatcher) {
        val gateway = FakeBackendAuthGateway().apply {
            restoreResult = Result.failure(RuntimeException("401 Unauthorized"))
        }
        val viewModel = AuthViewModel(gateway)

        viewModel.restoreSessionOnce()
        advanceUntilIdle()

        assertEquals(1, gateway.restoreCalls)
        assertEquals(AuthUiState.Idle, viewModel.state.value)
    }

    @Test
    fun onGoogleSignInStarted_emitsLoading() = runTest(testDispatcher) {
        val viewModel = AuthViewModel(FakeBackendAuthGateway())

        viewModel.onGoogleSignInStarted()

        assertEquals(AuthUiState.Loading, viewModel.state.value)
    }

    @Test
    fun onGoogleIdTokenReceived_emitsAuthenticated_onSuccess() = runTest(testDispatcher) {
        val user = AuthUserUi(
            displayName = "Muhammad Hamzah Robbani",
            email = "mhamzahr@gmail.com",
            avatarUrl = "https://lh3.googleusercontent.com/a/avatar.png"
        )
        val gateway = FakeBackendAuthGateway().apply {
            exchangeGoogleIdTokenResult = Result.success(user)
        }
        val viewModel = AuthViewModel(gateway)

        viewModel.onGoogleIdTokenReceived("google-id-token")
        advanceUntilIdle()

        assertEquals(1, gateway.exchangeGoogleIdTokenCalls)
        assertEquals("google-id-token", gateway.lastIdToken)
        assertEquals(AuthUiState.Authenticated(user), viewModel.state.value)
    }

    @Test
    fun onGoogleIdTokenReceived_emitsFailed_onBackendError() = runTest(testDispatcher) {
        val gateway = FakeBackendAuthGateway().apply {
            exchangeGoogleIdTokenResult = Result.failure(RuntimeException("Invalid token"))
        }
        val viewModel = AuthViewModel(gateway)

        viewModel.onGoogleIdTokenReceived("bad-token")
        advanceUntilIdle()

        val state = viewModel.state.value
        assertTrue(state is AuthUiState.Failed)
        assertEquals("Invalid token", (state as AuthUiState.Failed).message)
    }

    @Test
    fun onGoogleSignInFailed_emitsFailedWithMessage() = runTest(testDispatcher) {
        val viewModel = AuthViewModel(FakeBackendAuthGateway())

        viewModel.onGoogleSignInFailed("Sign-in cancelled")

        assertEquals(AuthUiState.Failed("Sign-in cancelled"), viewModel.state.value)
    }

    @Test
    fun signOut_emitsIdle_onSuccess() = runTest(testDispatcher) {
        val gateway = FakeBackendAuthGateway().apply {
            signOutResult = Result.success(Unit)
        }
        val viewModel = AuthViewModel(gateway)

        viewModel.signOut()
        advanceUntilIdle()

        assertEquals(1, gateway.signOutCalls)
        assertEquals(AuthUiState.Idle, viewModel.state.value)
    }

    @Test
    fun signOut_emitsFailed_onError() = runTest(testDispatcher) {
        val gateway = FakeBackendAuthGateway().apply {
            signOutResult = Result.failure(RuntimeException("Clear failed"))
        }
        val viewModel = AuthViewModel(gateway)

        viewModel.signOut()
        advanceUntilIdle()

        val state = viewModel.state.value
        assertTrue(state is AuthUiState.Failed)
        assertEquals("Clear failed", (state as AuthUiState.Failed).message)
    }
}
