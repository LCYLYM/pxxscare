package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.network.PxxCloudSyncClient
import com.example.network.ShareTokenPayload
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
    fun `app name is configured as Pxx and contains no emoji`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("拼夕夕", appName)
    }

    @Test
    fun `clipboard share token encodes pxx syal site and decodes offline`() {
        val original = ShareTokenPayload(
            roomCode = "7F9A2C",
            inviterTail = "4404",
            sceneType = "SLASH",
            itemTitle = "500元现金免单",
            anomalyStage = 2
        )
        val shareText = PxxCloudSyncClient.buildClipboardShareText(original)
        assertTrue(shareText.contains("https://pxx.syal.site/k/7F9A2C"))
        val decoded = PxxCloudSyncClient.parseFromClipboardOrUri(shareText)
        assertNotNull(decoded)
        assertEquals("7F9A2C", decoded?.roomCode)
        assertEquals("4404", decoded?.inviterTail)
        assertEquals(2, decoded?.anomalyStage)
    }
}
