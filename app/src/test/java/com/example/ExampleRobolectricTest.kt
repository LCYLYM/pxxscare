package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.network.CloudAssistEvent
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
    fun `stateless v2 clipboard share token embeds helper chain and decodes from text and url`() {
        val original = ShareTokenPayload(
            roomCode = "7F9A2C",
            inviterTail = "4404",
            sceneType = "ITEM",
            itemTitle = "双喜搪瓷脸盆老物件",
            productId = "enamel_basin",
            cutCount = 3,
            anomalyStage = 2,
            isAckReceipt = true,
            helperAlias = "尾号7712拼友",
            helperChain = listOf(
                CloudAssistEvent(
                    helperAlias = "尾号7712拼友",
                    cutText = "-0.009元",
                    folkloreNote = "网页跨端应下一刀",
                    timestampText = "刚刚"
                )
            )
        )
        val shareText = PxxCloudSyncClient.buildClipboardShareText(original)
        assertTrue(shareText.contains("https://pxx.syal.site/?pxx="))
        assertTrue(shareText.contains("￥PXX-7F9A2C-"))

        val decodedFromToken = PxxCloudSyncClient.parseFromClipboardOrUri(shareText)
        assertNotNull(decodedFromToken)
        assertEquals("7F9A2C", decodedFromToken?.roomCode)
        assertEquals("4404", decodedFromToken?.inviterTail)
        assertEquals("enamel_basin", decodedFromToken?.productId)
        assertEquals(3, decodedFromToken?.cutCount)
        assertEquals(2, decodedFromToken?.anomalyStage)
        assertEquals(true, decodedFromToken?.isAckReceipt)
        assertEquals(1, decodedFromToken?.helperChain?.size)
        assertEquals("尾号7712拼友", decodedFromToken?.helperChain?.first()?.helperAlias)

        val encodedOnly = PxxCloudSyncClient.encodePayloadBase64(original)
        val decodedFromUrl = PxxCloudSyncClient.parseFromClipboardOrUri("https://pxx.syal.site/?pxx=$encodedOnly")
        assertNotNull(decodedFromUrl)
        assertEquals("7F9A2C", decodedFromUrl?.roomCode)
        assertEquals("双喜搪瓷脸盆老物件", decodedFromUrl?.itemTitle)
    }
}
