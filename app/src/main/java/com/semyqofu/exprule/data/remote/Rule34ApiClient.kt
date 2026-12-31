package com.semyqofu.exprule.data.remote

import android.util.Xml
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import com.semyqofu.exprule.R
import com.semyqofu.exprule.data.model.ApiCredentials
import com.semyqofu.exprule.data.model.Rule34Comment
import com.semyqofu.exprule.data.model.Rule34Post
import com.semyqofu.exprule.data.model.TagSuggestion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.io.IOException
import java.io.StringReader
import java.util.concurrent.TimeUnit

class Rule34AuthException(message: String) : IOException(message)

class Rule34ApiClient(
    val okHttpClient: OkHttpClient = createDefaultClient(),
    private val errorMessage: ((resId: Int, args: Array<out Any>) -> String)? = null
) {
    private val gson = Gson()
    private val postListType = object : TypeToken<List<Rule34Post>>() {}.type

    companion object {
        const val API_BASE = "https://api.rule34.xxx/index.php"
        const val AUTOCOMPLETE_BASE = "https://api.rule34.xxx/autocomplete.php"
        const val ACCOUNT_OPTIONS_URL = "https://rule34.xxx/index.php?page=account&s=options"
        const val USER_AGENT = "Exprule/1.1 (Android; Material3Expressive)"
        const val ZEROCHAN_USER_AGENT = "Exprule - semyqofu"

        fun refererForHost(host: String): String? {
            val h = host.lowercase()
            return when {
                h.contains("rule34.xxx") -> "https://rule34.xxx/"
                h.contains("yande.re") -> "https://yande.re/"
                h.contains("konachan.com") -> "https://konachan.com/"
                h.contains("konachan.net") -> "https://konachan.net/"
                h.contains("zerochan.net") -> "https://www.zerochan.net/"
                h.contains("donmai.us") -> "https://danbooru.donmai.us/"
                h.contains("gelbooru.com") -> "https://gelbooru.com/"
                h.contains("waifu.im") -> "https://waifu.im/"
                h.contains("alcy.cc") -> "https://t.alcy.cc/"
                else -> null
            }
        }

        fun createDefaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .followRedirects(true)
            .addInterceptor { chain ->
                val original = chain.request()
                val host = original.url.host.lowercase()
                val builder = original.newBuilder()
                if (original.header("User-Agent") == null) {
                    val ua = if (host.contains("zerochan.net")) ZEROCHAN_USER_AGENT else USER_AGENT
                    builder.header("User-Agent", ua)
                }
                if (original.header("Referer") == null) {
                    refererForHost(host)?.let { ref ->
                        builder.header("Referer", ref)
                    }
                }
                chain.proceed(builder.build())
            }
            .build()

        /**
         * Parses rule34.xxx's copyable credential string such as:
         * "&api_key=abc123...&user_id=123456" or a full query URL.
         */
        fun parseRawCredentialString(raw: String): ApiCredentials? {
            val trimmed = raw.trim()
            if (trimmed.isBlank()) return null

            val apiKeyRegex = Regex("(?:^|[?&\\s])api_key=([A-Za-z0-9_\\-]+)", RegexOption.IGNORE_CASE)
            val userIdRegex = Regex("(?:^|[?&\\s])user_id=([0-9]+)", RegexOption.IGNORE_CASE)

            val apiKey = apiKeyRegex.find(trimmed)?.groupValues?.getOrNull(1)?.trim()
            val userId = userIdRegex.find(trimmed)?.groupValues?.getOrNull(1)?.trim()

            return if (!apiKey.isNullOrBlank() && !userId.isNullOrBlank()) {
                ApiCredentials(userId = userId, apiKey = apiKey)
            } else {
                null
            }
        }
    }

    suspend fun fetchPosts(
        tags: String,
        page: Int,
        limit: Int = 40,
        credentials: ApiCredentials
    ): List<Rule34Post> = withContext(Dispatchers.IO) {
        val urlBuilder = API_BASE.toHttpUrl().newBuilder()
            .addQueryParameter("page", "dapi")
            .addQueryParameter("s", "post")
            .addQueryParameter("q", "index")
            .addQueryParameter("json", "1")
            .addQueryParameter("limit", limit.coerceIn(1, 100).toString())
            .addQueryParameter("pid", page.coerceAtLeast(0).toString())

        if (tags.isNotBlank()) {
            urlBuilder.addQueryParameter("tags", tags.trim())
        }
        if (credentials.isConfigured) {
            urlBuilder.addQueryParameter("user_id", credentials.userId.trim())
            urlBuilder.addQueryParameter("api_key", credentials.apiKey.trim())
        }

        val request = Request.Builder()
            .url(urlBuilder.build())
            .get()
            .build()

        okHttpClient.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty().trim()

            if (response.code == 401 || response.code == 403) {
                throw Rule34AuthException(
                    errorMessage?.invoke(R.string.err_api_rejected, arrayOf(response.code))
                        ?: "API rejected credentials (HTTP ${response.code}). Check your User ID and API Key."
                )
            }
            if (!response.isSuccessful) {
                throw IOException(
                    errorMessage?.invoke(R.string.err_api_server, arrayOf(response.code))
                        ?: "Rule34 server error (HTTP ${response.code})"
                )
            }
            if (body.isEmpty() || body == "[]") {
                return@withContext emptyList()
            }

            // Detect auth rejection returned as plain text or JSON error object
            if (body.contains("Missing authentication", ignoreCase = true) ||
                body.contains("invalid api key", ignoreCase = true) ||
                body.contains("access denied", ignoreCase = true)
            ) {
                throw Rule34AuthException(
                    errorMessage?.invoke(R.string.err_api_auth_required, emptyArray())
                        ?: "Rule34 API requires a valid User ID and API Key. Get them in Account → Options on rule34.xxx."
                )
            }

            if (body.startsWith("{")) {
                val obj = JsonParser.parseString(body).asJsonObject
                val msg = obj.get("message")?.asString ?: obj.get("error")?.asString ?: body
                if (msg.contains("auth", ignoreCase = true) || msg.contains("key", ignoreCase = true)) {
                    throw Rule34AuthException(msg)
                }
                throw IOException(msg)
            }

            if (!body.startsWith("[")) {
                throw IOException(
                    errorMessage?.invoke(R.string.err_api_unexpected, emptyArray())
                        ?: "Unexpected API response. API Key login may be required."
                )
            }

            val parsed: List<Rule34Post> = gson.fromJson(body, postListType) ?: emptyList()
            parsed.filter { it.fileUrl.isNotBlank() || it.sampleUrl.isNotBlank() || it.previewUrl.isNotBlank() }
        }
    }

    suspend fun verifyCredentials(credentials: ApiCredentials): Result<Unit> = runCatching {
        if (!credentials.isConfigured) {
            throw Rule34AuthException(
                errorMessage?.invoke(R.string.err_api_empty_fields, emptyArray())
                    ?: "Fill in both fields: User ID and API Key."
            )
        }
        fetchPosts(tags = "", page = 0, limit = 1, credentials = credentials)
        Unit
    }

    suspend fun autocompleteTags(query: String): List<TagSuggestion> = withContext(Dispatchers.IO) {
        val clean = query.trim().removePrefix("-")
        if (clean.length < 2) return@withContext emptyList()

        val url = AUTOCOMPLETE_BASE.toHttpUrl().newBuilder()
            .addQueryParameter("q", clean)
            .build()

        val request = Request.Builder()
            .url(url)
            .get()
            .build()

        runCatching {
            okHttpClient.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty().trim()
                if (!response.isSuccessful || !body.startsWith("[")) return@use emptyList()
                val arr = JsonParser.parseString(body).asJsonArray
                val countRegex = Regex("\\((\\d+)\\)\\s*$")
                arr.mapNotNull { elem ->
                    if (!elem.isJsonObject) return@mapNotNull null
                    val obj = elem.asJsonObject
                    val value = obj.get("value")?.asString?.trim().orEmpty()
                    val label = obj.get("label")?.asString?.trim().orEmpty()
                    if (value.isBlank()) return@mapNotNull null
                    val count = countRegex.find(label)?.groupValues?.getOrNull(1)?.toIntOrNull()
                    TagSuggestion(value = value, label = label.ifBlank { value }, count = count)
                }.take(20)
            }
        }.getOrDefault(emptyList())
    }

    suspend fun fetchComments(postId: Long, credentials: ApiCredentials): List<Rule34Comment> =
        withContext(Dispatchers.IO) {
            val urlBuilder = API_BASE.toHttpUrl().newBuilder()
                .addQueryParameter("page", "dapi")
                .addQueryParameter("s", "comment")
                .addQueryParameter("q", "index")
                .addQueryParameter("post_id", postId.toString())

            if (credentials.isConfigured) {
                urlBuilder.addQueryParameter("user_id", credentials.userId.trim())
                urlBuilder.addQueryParameter("api_key", credentials.apiKey.trim())
            }

            val request = Request.Builder().url(urlBuilder.build()).get().build()
            runCatching {
                okHttpClient.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty().trim()
                    if (!response.isSuccessful || !body.contains("<comment")) return@use emptyList()
                    parseCommentsXml(body)
                }
            }.getOrDefault(emptyList())
        }

    private fun parseCommentsXml(xml: String): List<Rule34Comment> {
        val result = mutableListOf<Rule34Comment>()
        val parser = Xml.newPullParser()
        parser.setInput(StringReader(xml))
        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            if (eventType == XmlPullParser.START_TAG && parser.name == "comment") {
                val id = parser.getAttributeValue(null, "id")?.toLongOrNull() ?: 0L
                val creator = parser.getAttributeValue(null, "creator").orEmpty().ifBlank { "Anonymous" }
                val createdAt = parser.getAttributeValue(null, "created_at").orEmpty()
                val body = parser.getAttributeValue(null, "body").orEmpty().trim()
                if (body.isNotBlank()) {
                    result.add(Rule34Comment(id = id, creator = creator, body = body, createdAt = createdAt))
                }
            }
            eventType = parser.next()
        }
        return result
    }
}
