package com.hamric.wecing.core.security

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EncryptedTokenStoreTest {

    private lateinit var store: EncryptedTokenStore

    @Before
    fun setUp() = runTest {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        store = EncryptedTokenStore(context)
        store.clear()
    }

    @After
    fun tearDown() = runTest {
        store.clear()
    }

    @Test
    fun getAccessToken_returnsNull_whenEmpty() = runTest {
        assertNull(store.getAccessToken())
    }

    @Test
    fun saveAndGetAccessToken_roundTripsToken() = runTest {
        val token = "wecing-access-token-123"

        store.saveAccessToken(token)

        assertEquals(token, store.getAccessToken())
    }

    @Test
    fun saveAccessToken_overwritesExistingToken() = runTest {
        store.saveAccessToken("old-token")
        store.saveAccessToken("new-token")

        assertEquals("new-token", store.getAccessToken())
    }

    @Test
    fun clear_removesStoredToken() = runTest {
        store.saveAccessToken("token-to-clear")

        store.clear()

        assertNull(store.getAccessToken())
    }

    @Test
    fun clear_isIdempotent_whenAlreadyEmpty() = runTest {
        store.clear()

        assertNull(store.getAccessToken())
    }
}
