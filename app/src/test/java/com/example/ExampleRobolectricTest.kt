package com.example

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.example.ui.components.ParticlesView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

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
    fun `deep link callback uri format parses parameters`() {
        val uri = Uri.parse("hyperworld://auth?tg_id=123456&name=Akira&username=akira_hw")
        assertEquals("hyperworld", uri.scheme)
        assertEquals("auth", uri.host)
        assertEquals("123456", uri.getQueryParameter("tg_id"))
        assertTrue(uri.getQueryParameter("name") == "Akira")
    }
}
