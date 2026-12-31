package com.semyqofu.exprule.data.remote

import android.util.Xml
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.semyqofu.exprule.data.model.ApiCredentials
import com.semyqofu.exprule.data.model.ContentSource
import com.semyqofu.exprule.data.model.FeedSort
import com.semyqofu.exprule.data.model.MediaFilter
import com.semyqofu.exprule.data.model.RatingFilter
import com.semyqofu.exprule.data.model.Rule34Comment
import com.semyqofu.exprule.data.model.Rule34Post
import com.semyqofu.exprule.data.model.TagSuggestion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.io.IOException
import java.io.StringReader
import java.net.URLEncoder

data class SourceQuery(
    val activeTags: List<String>,
    val sort: FeedSort,
    val rating: RatingFilter,
    val media: MediaFilter,
    val blacklistTags: List<String>
)

class MultiSourceApiClient(
    private val okHttpClient: OkHttpClient,
    private val rule34Api: Rule34ApiClient
) {

    suspend fun fetchFromSource(
        source: ContentSource,
        query: SourceQuery,
        page: Int,
        limit: Int,
        rule34Credentials: ApiCredentials,
        gelbooruCredentials: ApiCredentials
    ): List<Rule34Post> = when (source) {
        ContentSource.RULE34 -> fetchRule34(query, page, limit, rule34Credentials)
        ContentSource.YANDERE -> fetchMoebooru(
            source = ContentSource.YANDERE,
            endpoint = "https://yande.re/post.json",
            query = query,
            page = page,
            limit = limit
        )
        ContentSource.KONACHAN -> fetchMoebooru(
            source = ContentSource.KONACHAN,
            endpoint = "https://konachan.com/post.json",
            query = query,
            page = page,
            limit = limit
        )
        ContentSource.ZEROCHAN -> fetchZerochan(query, page, limit)
        ContentSource.DANBOORU -> fetchDanbooru(query, page, limit)
        ContentSource.GELBOORU -> fetchGelbooru(query, page, limit, gelbooruCredentials)
        ContentSource.WAIFU_IM -> fetchWaifuIm(query, limit)
        ContentSource.ALCY -> fetchAlcy(query, limit)
    }

    private suspend fun fetchRule34(
        query: SourceQuery,
        page: Int,
        limit: Int,
        credentials: ApiCredentials
    ): List<Rule34Post> {
        val tags = buildBooruTags(query, danbooruStyle = false)
        return rule34Api.fetchPosts(tags = tags, page = page, limit = limit, credentials = credentials)
    }

    private suspend fun fetchMoebooru(
        source: ContentSource,
        endpoint: String,
        query: SourceQuery,
        page: Int,
        limit: Int
    ): List<Rule34Post> = withContext(Dispatchers.IO) {
        if (query.media == MediaFilter.VIDEO) return@withContext emptyList()
        val tags = buildBooruTags(query, danbooruStyle = false)
        val urlBuilder = endpoint.toHttpUrl().newBuilder()
            .addQueryParameter("limit", limit.coerceIn(1, 40).toString())
            .addQueryParameter("page", (page + 1).coerceAtLeast(1).toString())
        if (tags.isNotBlank()) {
            urlBuilder.addQueryParameter("tags", tags)
        }
        val req = Request.Builder().url(urlBuilder.build()).get().build()
        okHttpClient.newCall(req).execute().use { resp ->
            val body = resp.body.string().trim()
            if (!resp.isSuccessful) throw IOException("${source.displayName}: HTTP ${resp.code}")
            if (!body.startsWith("[")) return@withContext emptyList()
            val arr = JsonParser.parseString(body).asJsonArray
            arr.mapNotNull { el ->
                if (!el.isJsonObject) return@mapNotNull null
                val obj = el.asJsonObject
                val rawId = obj.longOrZero("id")
                val fileUrl = normalizeUrl(obj.strOrEmpty("file_url"), source.baseWebUrl)
                val sampleUrl = normalizeUrl(obj.strOrEmpty("sample_url"), source.baseWebUrl)
                val previewUrl = normalizeUrl(obj.strOrEmpty("preview_url"), source.baseWebUrl)
                if (fileUrl.isBlank() && sampleUrl.isBlank() && previewUrl.isBlank()) return@mapNotNull null
                Rule34Post(
                    id = ContentSource.makeScopedId(source, rawId),
                    displayId = rawId,
                    sourceId = source.id,
                    fileUrl = fileUrl,
                    sampleUrl = sampleUrl,
                    previewUrl = previewUrl,
                    width = obj.intOrZero("width"),
                    height = obj.intOrZero("height"),
                    sampleWidth = obj.intOrZero("sample_width"),
                    sampleHeight = obj.intOrZero("sample_height"),
                    score = obj.intOrZero("score"),
                    rating = obj.strOrEmpty("rating").ifBlank { "q" },
                    tags = obj.strOrEmpty("tags"),
                    owner = obj.strOrEmpty("author"),
                    source = obj.strOrEmpty("source"),
                    md5 = obj.strOrEmpty("md5"),
                    change = obj.longOrZero("updated_at")
                )
            }
        }
    }

    private suspend fun fetchDanbooru(
        query: SourceQuery,
        page: Int,
        limit: Int
    ): List<Rule34Post> = withContext(Dispatchers.IO) {
        val rawTokens = buildDanbooruTags(query)
        val urlBuilder = "https://danbooru.donmai.us/posts.json".toHttpUrl().newBuilder()
            .addQueryParameter("limit", limit.coerceIn(1, 40).toString())
            .addQueryParameter("page", (page + 1).coerceAtLeast(1).toString())
        if (rawTokens.isNotBlank()) {
            urlBuilder.addQueryParameter("tags", rawTokens)
        }
        val req = Request.Builder().url(urlBuilder.build()).get().build()
        okHttpClient.newCall(req).execute().use { resp ->
            val body = resp.body.string().trim()
            if (!resp.isSuccessful) throw IOException("Danbooru: HTTP ${resp.code}")
            if (!body.startsWith("[")) return@withContext emptyList()
            val arr = JsonParser.parseString(body).asJsonArray
            arr.mapNotNull { el ->
                if (!el.isJsonObject) return@mapNotNull null
                val obj = el.asJsonObject
                val rawId = obj.longOrZero("id")
                if (rawId == 0L) return@mapNotNull null
                val fileUrl = normalizeUrl(obj.strOrEmpty("file_url"), "https://danbooru.donmai.us")
                val sampleUrl = normalizeUrl(obj.strOrEmpty("large_file_url"), "https://danbooru.donmai.us")
                val previewUrl = normalizeUrl(obj.strOrEmpty("preview_file_url"), "https://danbooru.donmai.us")
                if (fileUrl.isBlank() && sampleUrl.isBlank() && previewUrl.isBlank()) return@mapNotNull null
                Rule34Post(
                    id = ContentSource.makeScopedId(ContentSource.DANBOORU, rawId),
                    displayId = rawId,
                    sourceId = ContentSource.DANBOORU.id,
                    fileUrl = fileUrl.ifBlank { sampleUrl.ifBlank { previewUrl } },
                    sampleUrl = sampleUrl.ifBlank { fileUrl },
                    previewUrl = previewUrl,
                    width = obj.intOrZero("image_width"),
                    height = obj.intOrZero("image_height"),
                    score = obj.intOrZero("score"),
                    rating = obj.strOrEmpty("rating").ifBlank { "q" },
                    tags = obj.strOrEmpty("tag_string"),
                    source = obj.strOrEmpty("source"),
                    md5 = obj.strOrEmpty("md5")
                )
            }
        }
    }

    private suspend fun fetchGelbooru(
        query: SourceQuery,
        page: Int,
        limit: Int,
        credentials: ApiCredentials
    ): List<Rule34Post> = withContext(Dispatchers.IO) {
        val tags = buildBooruTags(query, danbooruStyle = false)
        val urlBuilder = "https://gelbooru.com/index.php".toHttpUrl().newBuilder()
            .addQueryParameter("page", "dapi")
            .addQueryParameter("s", "post")
            .addQueryParameter("q", "index")
            .addQueryParameter("json", "1")
            .addQueryParameter("limit", limit.coerceIn(1, 50).toString())
            .addQueryParameter("pid", page.coerceAtLeast(0).toString())
        if (tags.isNotBlank()) urlBuilder.addQueryParameter("tags", tags)
        if (credentials.isConfigured) {
            urlBuilder.addQueryParameter("user_id", credentials.userId.trim())
            urlBuilder.addQueryParameter("api_key", credentials.apiKey.trim())
        }
        val req = Request.Builder().url(urlBuilder.build()).get().build()
        okHttpClient.newCall(req).execute().use { resp ->
            val body = resp.body.string().trim()
            if (resp.code == 401 || resp.code == 403) {
                throw Rule34AuthException("Gelbooru: API Key & User ID required (HTTP ${resp.code})")
            }
            if (!resp.isSuccessful) throw IOException("Gelbooru: HTTP ${resp.code}")
            if (body.isEmpty() || body == "[]") return@withContext emptyList()

            val postArray = when {
                body.startsWith("[") -> JsonParser.parseString(body).asJsonArray
                body.startsWith("{") -> {
                    val root = JsonParser.parseString(body).asJsonObject
                    val postElem = root.get("post")
                    if (postElem != null && postElem.isJsonArray) postElem.asJsonArray else return@withContext emptyList()
                }
                else -> return@withContext emptyList()
            }

            postArray.mapNotNull { el ->
                if (!el.isJsonObject) return@mapNotNull null
                val obj = el.asJsonObject
                val rawId = obj.longOrZero("id")
                val fileUrl = normalizeUrl(obj.strOrEmpty("file_url"), "https://gelbooru.com")
                val sampleUrl = normalizeUrl(obj.strOrEmpty("sample_url"), "https://gelbooru.com")
                val previewUrl = normalizeUrl(obj.strOrEmpty("preview_url"), "https://gelbooru.com")
                if (fileUrl.isBlank() && sampleUrl.isBlank() && previewUrl.isBlank()) return@mapNotNull null
                Rule34Post(
                    id = ContentSource.makeScopedId(ContentSource.GELBOORU, rawId),
                    displayId = rawId,
                    sourceId = ContentSource.GELBOORU.id,
                    fileUrl = fileUrl,
                    sampleUrl = sampleUrl,
                    previewUrl = previewUrl,
                    width = obj.intOrZero("width"),
                    height = obj.intOrZero("height"),
                    sampleWidth = obj.intOrZero("sample_width"),
                    sampleHeight = obj.intOrZero("sample_height"),
                    score = obj.intOrZero("score"),
                    rating = obj.strOrEmpty("rating").ifBlank { "q" },
                    tags = obj.strOrEmpty("tags"),
                    owner = obj.strOrEmpty("owner"),
                    source = obj.strOrEmpty("source"),
                    md5 = obj.strOrEmpty("md5"),
                    change = obj.longOrZero("change")
                )
            }
        }
    }

    private suspend fun fetchZerochan(
        query: SourceQuery,
        page: Int,
        limit: Int
    ): List<Rule34Post> = withContext(Dispatchers.IO) {
        // Zerochan is SFW-only and image-only
        if (query.rating == RatingFilter.EXPLICIT || query.rating == RatingFilter.QUESTIONABLE) {
            return@withContext emptyList()
        }
        if (query.media == MediaFilter.VIDEO || query.media == MediaFilter.ANIMATED || query.media == MediaFilter.STORIES) {
            return@withContext emptyList()
        }

        val positiveTag = query.activeTags
            .filter { !it.startsWith("-") && !it.contains(":") }
            .joinToString(",")
        val baseUrl = if (positiveTag.isNotBlank()) {
            val encoded = URLEncoder.encode(positiveTag, "UTF-8").replace("+", "%20")
            "https://www.zerochan.net/$encoded"
        } else {
            "https://www.zerochan.net/"
        }

        val sortParam = when (query.sort) {
            FeedSort.TOP_SCORE -> "fav"
            else -> "id"
        }
        val url = baseUrl.toHttpUrl().newBuilder()
            .addQueryParameter("json", "")
            .addQueryParameter("l", limit.coerceIn(1, 30).toString())
            .addQueryParameter("p", (page + 1).coerceAtLeast(1).toString())
            .addQueryParameter("s", sortParam)
            .build()

        val req = Request.Builder()
            .url(url)
            .header("User-Agent", Rule34ApiClient.ZEROCHAN_USER_AGENT)
            .get()
            .build()

        okHttpClient.newCall(req).execute().use { resp ->
            val body = resp.body.string()
            // Note: Zerochan occasionally wraps valid JSON inside an HTTP 500 response with extra '{' and trailing HTML
            val cleanJson = extractZerochanJson(body) ?: run {
                if (!resp.isSuccessful) throw IOException("Zerochan: HTTP ${resp.code}")
                return@withContext emptyList()
            }
            val root = runCatching { JsonParser.parseString(cleanJson).asJsonObject }.getOrNull()
                ?: return@withContext emptyList()
            val items = root.getAsJsonArray("items") ?: return@withContext emptyList()

            items.mapNotNull { el ->
                if (!el.isJsonObject) return@mapNotNull null
                val obj = el.asJsonObject
                val rawId = obj.longOrZero("id")
                if (rawId == 0L) return@mapNotNull null
                val thumb = normalizeUrl(obj.strOrEmpty("thumbnail"), "https://www.zerochan.net")
                val sample = if (thumb.contains("/240/")) {
                    thumb.replace("/240/", "/600/").replace(".avif", ".jpg")
                } else thumb
                val primaryTag = obj.strOrEmpty("tag")
                val full = normalizeUrl(obj.strOrEmpty("full"), "https://www.zerochan.net").ifBlank {
                    sample.ifBlank { thumb }
                }
                val tagsJoined = buildList {
                    obj.getAsJsonArray("tags")?.forEach { t ->
                        if (t.isJsonPrimitive) {
                            add(t.asString.trim().lowercase().replace(" ", "_"))
                        }
                    }
                    if (isEmpty() && primaryTag.isNotBlank()) {
                        add(primaryTag.lowercase().replace(" ", "_"))
                    }
                }.joinToString(" ")

                if (full.isBlank() && thumb.isBlank()) return@mapNotNull null
                Rule34Post(
                    id = ContentSource.makeScopedId(ContentSource.ZEROCHAN, rawId),
                    displayId = rawId,
                    sourceId = ContentSource.ZEROCHAN.id,
                    fileUrl = full,
                    sampleUrl = sample.ifBlank { thumb },
                    previewUrl = thumb.ifBlank { sample },
                    width = obj.intOrZero("width"),
                    height = obj.intOrZero("height"),
                    score = 0,
                    rating = "s",
                    tags = tagsJoined,
                    source = obj.strOrEmpty("source"),
                    md5 = obj.strOrEmpty("md5"),
                    customWebUrl = "https://www.zerochan.net/$rawId"
                )
            }
        }
    }

    private suspend fun fetchWaifuIm(
        query: SourceQuery,
        limit: Int
    ): List<Rule34Post> = withContext(Dispatchers.IO) {
        if (query.media == MediaFilter.VIDEO || query.media == MediaFilter.STORIES) {
            return@withContext emptyList()
        }
        val urlBuilder = "https://api.waifu.im/search".toHttpUrl().newBuilder()
            .addQueryParameter("limit", limit.coerceIn(1, 30).toString())

        when (query.rating) {
            RatingFilter.SAFE -> urlBuilder.addQueryParameter("is_nsfw", "false")
            RatingFilter.EXPLICIT -> urlBuilder.addQueryParameter("is_nsfw", "true")
            else -> Unit
        }
        if (query.media == MediaFilter.ANIMATED) {
            urlBuilder.addQueryParameter("gif", "true")
        } else if (query.media == MediaFilter.IMAGES) {
            urlBuilder.addQueryParameter("gif", "false")
        }
        query.activeTags.filter { !it.contains(":") }.forEach { token ->
            if (token.startsWith("-")) {
                urlBuilder.addQueryParameter("excluded_tags", token.removePrefix("-"))
            } else {
                urlBuilder.addQueryParameter("included_tags", token)
            }
        }

        val req = Request.Builder()
            .url(urlBuilder.build())
            .header("Accept-Version", "v5")
            .get()
            .build()

        okHttpClient.newCall(req).execute().use { resp ->
            val body = resp.body.string().trim()
            if (!resp.isSuccessful) throw IOException("waifu.im: HTTP ${resp.code}")
            if (!body.startsWith("{")) return@withContext emptyList()
            val root = JsonParser.parseString(body).asJsonObject
            val images = root.getAsJsonArray("images") ?: return@withContext emptyList()

            images.mapNotNull { el ->
                if (!el.isJsonObject) return@mapNotNull null
                val obj = el.asJsonObject
                val rawId = obj.longOrZero("image_id")
                val url = normalizeUrl(obj.strOrEmpty("url"), "https://waifu.im")
                val preview = normalizeUrl(obj.strOrEmpty("preview_url"), "https://waifu.im").ifBlank { url }
                if (url.isBlank()) return@mapNotNull null
                val isNsfw = obj.get("is_nsfw")?.takeIf { it.isJsonPrimitive }?.asBoolean ?: false
                val tagsJoined = buildList {
                    obj.getAsJsonArray("tags")?.forEach { t ->
                        if (t.isJsonObject) {
                            t.asJsonObject.strOrEmpty("name").takeIf { it.isNotBlank() }?.let { add(it) }
                        }
                    }
                }.joinToString(" ")

                val effectiveId = if (rawId != 0L) rawId else (url.hashCode().toLong() and 0x7FFF_FFFFL)
                Rule34Post(
                    id = ContentSource.makeScopedId(ContentSource.WAIFU_IM, effectiveId),
                    displayId = effectiveId,
                    sourceId = ContentSource.WAIFU_IM.id,
                    fileUrl = url,
                    sampleUrl = preview,
                    previewUrl = preview,
                    width = obj.intOrZero("width"),
                    height = obj.intOrZero("height"),
                    score = obj.intOrZero("favorites"),
                    rating = if (isNsfw) "e" else "s",
                    tags = tagsJoined,
                    source = obj.strOrEmpty("source"),
                    customWebUrl = obj.strOrEmpty("source").ifBlank { "https://waifu.im" }
                )
            }
        }
    }

    private suspend fun fetchAlcy(
        query: SourceQuery,
        limit: Int
    ): List<Rule34Post> = coroutineScope {
        if (query.rating == RatingFilter.EXPLICIT || query.rating == RatingFilter.QUESTIONABLE) {
            return@coroutineScope emptyList()
        }
        if (query.media == MediaFilter.VIDEO || query.media == MediaFilter.ANIMATED || query.media == MediaFilter.STORIES) {
            return@coroutineScope emptyList()
        }
        val count = limit.coerceIn(1, 8)
        val results = (0 until count).map {
            async(Dispatchers.IO) {
                runCatching {
                    val req = Request.Builder()
                        .url("https://t.alcy.cc/ycy?json")
                        .get()
                        .build()
                    okHttpClient.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) return@use null
                        val body = resp.body.string().trim()
                        val imageUrl: String
                        var width = 0
                        var height = 0
                        if (body.startsWith("{")) {
                            val obj = JsonParser.parseString(body).asJsonObject
                            imageUrl = normalizeUrl(obj.strOrEmpty("url"), "https://t.alcy.cc")
                            width = obj.intOrZero("width")
                            height = obj.intOrZero("height")
                        } else if (body.startsWith("http", ignoreCase = true)) {
                            imageUrl = body.lineSequence().first().trim()
                        } else {
                            return@use null
                        }
                        if (imageUrl.isBlank()) return@use null
                        val rawId = (imageUrl.hashCode().toLong() and 0x7FFF_FFFFL)
                        Rule34Post(
                            id = ContentSource.makeScopedId(ContentSource.ALCY, rawId),
                            displayId = rawId,
                            sourceId = ContentSource.ALCY.id,
                            fileUrl = imageUrl,
                            sampleUrl = imageUrl,
                            previewUrl = imageUrl,
                            width = width,
                            height = height,
                            rating = "s",
                            tags = "alcy anime",
                            customWebUrl = imageUrl
                        )
                    }
                }.getOrNull()
            }
        }.awaitAll().filterNotNull()

        results.distinctBy { it.fileUrl }
    }

    suspend fun autocompleteTags(
        query: String,
        enabledSources: Set<ContentSource>,
        rule34Credentials: ApiCredentials
    ): List<TagSuggestion> {
        val clean = query.trim().removePrefix("-")
        if (clean.length < 2) return emptyList()
        if (ContentSource.RULE34 in enabledSources && rule34Credentials.isConfigured) {
            val r34 = rule34Api.autocompleteTags(query)
            if (r34.isNotEmpty()) return r34
        }
        return withContext(Dispatchers.IO) {
            runCatching {
                val url = "https://danbooru.donmai.us/tags.json".toHttpUrl().newBuilder()
                    .addQueryParameter("search[name_matches]", "*$clean*")
                    .addQueryParameter("search[order]", "count")
                    .addQueryParameter("limit", "15")
                    .build()
                val req = Request.Builder().url(url).get().build()
                okHttpClient.newCall(req).execute().use { resp ->
                    val body = resp.body.string().trim()
                    if (!resp.isSuccessful || !body.startsWith("[")) return@use emptyList()
                    val arr = JsonParser.parseString(body).asJsonArray
                    arr.mapNotNull { el ->
                        if (!el.isJsonObject) return@mapNotNull null
                        val obj = el.asJsonObject
                        val name = obj.strOrEmpty("name")
                        if (name.isBlank()) return@mapNotNull null
                        val count = obj.intOrZero("post_count").takeIf { it > 0 }
                        TagSuggestion(
                            value = name,
                            label = if (count != null) "$name ($count)" else name,
                            count = count
                        )
                    }
                }
            }.getOrDefault(emptyList())
        }
    }

    suspend fun fetchComments(
        post: Rule34Post,
        rule34Credentials: ApiCredentials,
        gelbooruCredentials: ApiCredentials
    ): List<Rule34Comment> = when (post.contentSource) {
        ContentSource.RULE34 -> rule34Api.fetchComments(post.shownId, rule34Credentials)
        ContentSource.GELBOORU -> withContext(Dispatchers.IO) {
            val urlBuilder = "https://gelbooru.com/index.php".toHttpUrl().newBuilder()
                .addQueryParameter("page", "dapi")
                .addQueryParameter("s", "comment")
                .addQueryParameter("q", "index")
                .addQueryParameter("post_id", post.shownId.toString())
            if (gelbooruCredentials.isConfigured) {
                urlBuilder.addQueryParameter("user_id", gelbooruCredentials.userId.trim())
                urlBuilder.addQueryParameter("api_key", gelbooruCredentials.apiKey.trim())
            }
            val req = Request.Builder().url(urlBuilder.build()).get().build()
            runCatching {
                okHttpClient.newCall(req).execute().use { resp ->
                    val body = resp.body.string().trim()
                    if (!resp.isSuccessful || !body.contains("<comment")) return@use emptyList()
                    parseCommentsXml(body)
                }
            }.getOrDefault(emptyList())
        }
        else -> emptyList()
    }

    private fun buildBooruTags(query: SourceQuery, danbooruStyle: Boolean): String {
        val tokens = mutableListOf<String>()
        tokens.addAll(query.activeTags.filter { it.isNotBlank() })

        if (query.rating.tagToken.isNotBlank() &&
            tokens.none { it.startsWith("rating:", ignoreCase = true) }
        ) {
            val ratingToken = if (danbooruStyle && query.rating == RatingFilter.SAFE) {
                "rating:general"
            } else {
                query.rating.tagToken
            }
            tokens.add(ratingToken)
        }

        if (query.media.tagToken.isNotBlank()) {
            tokens.addAll(query.media.tagToken.split(" ").filter { it.isNotBlank() })
        }

        if (query.sort.tagToken.isNotBlank() &&
            tokens.none { it.startsWith("sort:", ignoreCase = true) || it.startsWith("order:", ignoreCase = true) }
        ) {
            tokens.add(
                if (danbooruStyle) {
                    when (query.sort) {
                        FeedSort.TOP_SCORE -> "order:score"
                        FeedSort.MOST_UPDATED -> "order:change"
                        FeedSort.RANDOM -> "order:random"
                        FeedSort.NEWEST -> ""
                    }
                } else query.sort.tagToken
            )
        }

        val explicitPositive = tokens.filter { !it.startsWith("-") }.map { it.lowercase() }.toSet()
        query.blacklistTags.forEach { blocked ->
            val clean = blocked.trim().lowercase().removePrefix("-")
            if (clean.isNotBlank() && clean !in explicitPositive && "-$clean" !in tokens) {
                tokens.add("-$clean")
            }
        }
        return tokens.filter { it.isNotBlank() }.distinct().joinToString(" ")
    }

    private fun buildDanbooruTags(query: SourceQuery): String {
        // Anonymous Danbooru requests support up to 2 tags per query
        val tokens = mutableListOf<String>()
        tokens.addAll(query.activeTags.filter { it.isNotBlank() })

        if (tokens.size < 2 && query.rating.tagToken.isNotBlank() &&
            tokens.none { it.startsWith("rating:", ignoreCase = true) }
        ) {
            tokens.add(if (query.rating == RatingFilter.SAFE) "rating:general" else query.rating.tagToken)
        }
        if (tokens.size < 2) {
            when (query.media) {
                MediaFilter.VIDEO -> tokens.add("video")
                MediaFilter.ANIMATED -> tokens.add("animated")
                MediaFilter.STORIES -> tokens.add("comic")
                else -> Unit
            }
        }
        if (tokens.size < 2) {
            when (query.sort) {
                FeedSort.TOP_SCORE -> tokens.add("order:score")
                FeedSort.RANDOM -> tokens.add("order:random")
                else -> Unit
            }
        }
        return tokens.distinct().take(2).joinToString(" ")
    }

    private fun extractZerochanJson(raw: String): String? {
        val marker = raw.indexOf("\"items\"")
        if (marker < 0) return null
        val start = raw.lastIndexOf('{', marker)
        if (start < 0) return null
        var depth = 0
        var inString = false
        var escape = false
        for (i in start until raw.length) {
            val ch = raw[i]
            if (escape) {
                escape = false
                continue
            }
            if (ch == '\\' && inString) {
                escape = true
                continue
            }
            if (ch == '"') {
                inString = !inString
                continue
            }
            if (!inString) {
                if (ch == '{') depth++
                else if (ch == '}') {
                    depth--
                    if (depth == 0) return raw.substring(start, i + 1)
                }
            }
        }
        return null
    }

    private fun normalizeUrl(raw: String, baseUrl: String): String {
        val trimmed = raw.trim()
        return when {
            trimmed.isEmpty() -> ""
            trimmed.startsWith("http://", ignoreCase = true) ||
                trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            trimmed.startsWith("//") -> "https:$trimmed"
            trimmed.startsWith("/") -> "$baseUrl$trimmed"
            else -> trimmed
        }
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

    private fun JsonObject.strOrEmpty(key: String): String =
        get(key)?.takeIf { !it.isJsonNull && it.isJsonPrimitive }?.asString?.trim().orEmpty()

    private fun JsonObject.intOrZero(key: String): Int =
        get(key)?.numOrNull()?.toInt() ?: 0

    private fun JsonObject.longOrZero(key: String): Long =
        get(key)?.numOrNull()?.toLong() ?: 0L

    private fun JsonElement.numOrNull(): Double? = when {
        isJsonNull || !isJsonPrimitive -> null
        asJsonPrimitive.isNumber -> asDouble
        asJsonPrimitive.isString -> asString.trim().toDoubleOrNull()
        else -> null
    }
}
