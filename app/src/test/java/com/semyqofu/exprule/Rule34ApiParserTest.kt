package com.semyqofu.exprule

import com.semyqofu.exprule.data.model.MediaType
import com.semyqofu.exprule.data.model.Rule34Post
import com.semyqofu.exprule.data.remote.Rule34ApiClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class Rule34ApiParserTest {

    @Test
    fun parsesRawQueryStringFromRule34AccountOptions() {
        val raw = "&api_key=a1b2c3d4e5f60708090a&user_id=987654"
        val parsed = Rule34ApiClient.parseRawCredentialString(raw)
        assertNotNull(parsed)
        assertEquals("987654", parsed!!.userId)
        assertEquals("a1b2c3d4e5f60708090a", parsed.apiKey)
    }

    @Test
    fun parsesFullUrlWithCredentials() {
        val raw = "https://api.rule34.xxx/index.php?page=dapi&s=post&q=index&user_id=42069&api_key=xyz_KEY-123"
        val parsed = Rule34ApiClient.parseRawCredentialString(raw)
        assertNotNull(parsed)
        assertEquals("42069", parsed!!.userId)
        assertEquals("xyz_KEY-123", parsed.apiKey)
    }

    @Test
    fun returnsNullForSingleTokenInput() {
        assertNull(Rule34ApiClient.parseRawCredentialString("123456"))
    }

    @Test
    fun detectsMediaTypesAndAspectRatioCorrectly() {
        val videoPost = Rule34Post(
            id = 1,
            fileUrl = "https://cdn.rule34.xxx/images/1/clip.mp4",
            previewUrl = "https://cdn.rule34.xxx/thumbnails/1/thumb.jpg",
            width = 1920,
            height = 1080
        )
        assertEquals(MediaType.VIDEO, videoPost.mediaType)
        assertEquals("mp4", videoPost.fileExtension)
        assertEquals(videoPost.previewUrl, videoPost.gridThumbnailUrl)

        val gifPost = Rule34Post(
            id = 2,
            fileUrl = "https://cdn.rule34.xxx/images/2/anim.gif",
            sampleUrl = "https://cdn.rule34.xxx/samples/2/sample.jpg"
        )
        assertEquals(MediaType.GIF, gifPost.mediaType)
        assertEquals(gifPost.fileUrl, gifPost.viewerImageUrl(preferOriginal = false))
    }
}
