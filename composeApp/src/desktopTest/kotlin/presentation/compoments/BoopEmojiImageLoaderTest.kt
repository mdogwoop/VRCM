package io.github.vrcmteam.vrcm.presentation.compoments

import coil3.ImageLoader
import coil3.PlatformContext
import coil3.decode.DataSource
import coil3.disk.DiskCache
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.ErrorResult
import coil3.request.SuccessResult
import io.github.vrcmteam.vrcm.network.api.notification.data.DefaultBoopEmoji
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import okio.Path.Companion.toOkioPath
import java.nio.file.Files
import java.util.Base64
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class BoopEmojiImageLoaderTest {
    @Test
    fun keyboardFramesShareDownloadsRecoverFromBadResponsesAndSurviveRestart() = runBlocking {
        val directory = Files.createTempDirectory("boop-cache")
        val context = PlatformContext.INSTANCE
        val requests = CopyOnWriteArrayList<String>()
        val (normal, pressed) = DefaultBoopEmoji.Keyboard.frameUrls
        val webp = Base64.getDecoder().decode("UklGRhoAAABXRUJQVlA4TA0AAAAvAAAAEAcQERGIiP4HAA==")
        val client = HttpClient(MockEngine { request ->
            val url = request.url.toString()
            requests += url
            when {
                url == pressed && requests.count { it == pressed } == 1 ->
                    respond("Not found", HttpStatusCode.NotFound)
                url == pressed && requests.count { it == pressed } == 2 ->
                    respond("invalid image", HttpStatusCode.OK)
                else -> respond(webp, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "image/webp"))
            }
        })
        suspend fun withNewLoader(block: suspend (BoopEmojiImageLoader) -> Unit) {
            val cache = DiskCache.Builder().directory(directory.toOkioPath()).build()
            val coil = ImageLoader.Builder(context)
                .components { add(KtorNetworkFetcherFactory(client)) }
                .diskCache(cache)
                .build()
            try {
                block(BoopEmojiImageLoader(context, coil))
            } finally {
                coil.shutdown()
                cache.shutdown()
            }
        }

        try {
            withNewLoader { loader ->
                // A visible notification and an open picker may request the same frame together.
                List(2) { async { loader.load(normal) } }.awaitAll().forEach { assertIs<SuccessResult>(it) }
                assertIs<ErrorResult>(loader.load(pressed))
                assertIs<ErrorResult>(loader.load(pressed))
                assertIs<SuccessResult>(loader.load(pressed))
            }
            withNewLoader { loader ->
                for (url in listOf(normal, pressed)) {
                    assertEquals(DataSource.DISK, assertIs<SuccessResult>(loader.load(url)).dataSource)
                }
            }
            assertEquals(listOf(normal, pressed, pressed, pressed), requests.toList())
        } finally {
            client.close()
            directory.toFile().deleteRecursively()
        }
    }
}
