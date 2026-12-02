package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AuthStorage
import com.example.data.LinkKeyParser
import com.example.data.TelegramUser
import com.example.ui.components.ParticlesView
import com.example.viewmodel.AuthViewModel
import com.example.viewmodel.LinkingStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Base64

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private class InMemoryAuthStorage(
        private var savedUser: TelegramUser? = null
    ) : AuthStorage {
        override fun saveUser(user: TelegramUser) {
            savedUser = user
        }

        override fun getSavedUser(): TelegramUser? = savedUser

        override fun clearUser() {
            savedUser = null
        }
    }

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("HyperWorld-AnimeCards", appName)
    }

    @Test
    fun `particles view initializes and measures cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val particlesView = ParticlesView(context)
        particlesView.layout(0, 0, 1080, 1920)
        assertNotNull(particlesView)
        assertEquals(1080, particlesView.width)
        assertEquals(1920, particlesView.height)
    }

    @Test
    fun `link key parser accepts valid HW1 base64url key and preserves username`() {
        val now = 1_700_000_000_000L
        val json = """{"v":1,"tgId":"123456789","name":"Имя Фамилия","username":"user_hw","ts":1699999900000}"""
        val payload = Base64.getUrlEncoder().withoutPadding().encodeToString(json.toByteArray(Charsets.UTF_8))
        val parsed = LinkKeyParser.parse("  HW1.$payload  ", nowMillis = now)

        assertNotNull(parsed)
        assertEquals("123456789", parsed?.tgId)
        assertEquals("Имя Фамилия", parsed?.name)
        assertEquals("user_hw", parsed?.username)
    }

    @Test
    fun `link key parser rejects expired, wrong version, and invalid tgId keys`() {
        val now = 1_700_000_000_000L
        val oldTs = now - (16L * 60L * 1000L)
        val expiredJson = """{"v":1,"tgId":"123456789","name":"Akira","username":"akira","ts":$oldTs}"""
        val expiredPayload = Base64.getUrlEncoder().withoutPadding().encodeToString(expiredJson.toByteArray())
        assertNull(LinkKeyParser.parse("HW1.$expiredPayload", nowMillis = now))

        val badVersionJson = """{"v":2,"tgId":"123456789","name":"Akira","username":"akira","ts":$now}"""
        val badVersionPayload = Base64.getUrlEncoder().withoutPadding().encodeToString(badVersionJson.toByteArray())
        assertNull(LinkKeyParser.parse("HW1.$badVersionPayload", nowMillis = now))

        val badTgIdJson = """{"v":1,"tgId":"abc123","name":"Akira","username":"akira","ts":$now}"""
        val badTgIdPayload = Base64.getUrlEncoder().withoutPadding().encodeToString(badTgIdJson.toByteArray())
        assertNull(LinkKeyParser.parse("HW1.$badTgIdPayload", nowMillis = now))

        assertNull(LinkKeyParser.parse("HW2.$expiredPayload", nowMillis = now))
        assertNull(LinkKeyParser.parse("not-a-key", nowMillis = now))
    }

    @Test
    fun `startLinking and submitKey update state and storage correctly`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val storage = InMemoryAuthStorage()
        val viewModel = AuthViewModel(app, storage)

        val url = viewModel.startLinking()
        val state = viewModel.uiState.value
        assertEquals(LinkingStatus.WAITING, state.linkingStatus)
        assertNotNull(state.linkingCode)
        assertTrue(state.linkingCode!!.matches(Regex("^link_[0-9a-f]{12}$")))
        assertEquals("https://t.me/HyperWorldGame_Bot?start=${state.linkingCode}", url)

        val now = System.currentTimeMillis()
        val json = """{"v":1,"tgId":"987654321","name":"Sakura","username":"sakura_tg","ts":$now}"""
        val payload = Base64.getUrlEncoder().withoutPadding().encodeToString(json.toByteArray(Charsets.UTF_8))
        viewModel.submitKey("HW1.$payload")

        val linkedState = viewModel.uiState.value
        assertEquals(LinkingStatus.LINKED, linkedState.linkingStatus)
        assertEquals("Sakura", linkedState.user?.name)
        assertEquals("sakura_tg", linkedState.user?.username)
        assertTrue(linkedState.showWelcomeAnimation)
        assertEquals("987654321", storage.getSavedUser()?.tgId)

        viewModel.logout()
        assertNull(storage.getSavedUser())
        assertEquals(LinkingStatus.IDLE, viewModel.uiState.value.linkingStatus)
    }
}
