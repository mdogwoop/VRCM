package io.github.vrcmteam.vrcm.presentation.compoments

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.compose.asPainter
import coil3.request.ErrorResult
import coil3.request.ImageRequest
import coil3.request.ImageResult
import coil3.request.SuccessResult
import io.github.vrcmteam.vrcm.network.api.files.data.EmojiSpriteSpec
import io.github.vrcmteam.vrcm.network.api.notification.data.DefaultBoopEmoji
import io.github.vrcmteam.vrcm.presentation.designsystem.AppText
import io.github.vrcmteam.vrcm.presentation.designsystem.AppTheme
import io.github.vrcmteam.vrcm.presentation.settings.locale.strings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject

/** Notifications and the picker share Coil's memory/disk cache, including across accounts. */
internal class BoopEmojiImageLoader(
    private val context: PlatformContext,
    private val imageLoader: ImageLoader,
) {
    private val downloads = Semaphore(4)
    private val locks = DefaultBoopEmoji.entries.flatMap { it.frameUrls }.associateWith { Mutex() }

    suspend fun load(url: String): ImageResult = locks.getValue(url).withLock {
        downloads.withPermit {
            // Use a single decode size for grid cells, the selection preview and the notification badge.
            val request = ImageRequest.Builder(context)
                .data(url)
                .size(160)
                .diskCacheKey(url)
                .build()
            val result = imageLoader.execute(request)
            if (result is ErrorResult) {
                // Coil's default cache strategy can store an HTTP error or an undecodable response.
                withContext(Dispatchers.IO) { imageLoader.diskCache?.remove(url) }
            }
            result
        }
    }
}

/** Fetch the full picker on first use. A notification requests only its own frames. */
@Composable
internal fun rememberBoopImages(emojis: List<DefaultBoopEmoji>, attempt: Int = 0): Map<String, ImageResult> {
    val loader = koinInject<BoopEmojiImageLoader>()
    val images = remember(loader, emojis) { mutableStateMapOf<String, ImageResult>() }
    LaunchedEffect(images, attempt) {
        for (emoji in emojis) {
            for (url in emoji.frameUrls) {
                if (images[url] is SuccessResult) continue
                images.remove(url)
                launch { images[url] = loader.load(url) }
            }
        }
    }
    return images
}

private val keyboardAnimation = EmojiSpriteSpec(frames = 2, fps = 4)

@Composable
internal fun BoopEmojiImage(
    emoji: DefaultBoopEmoji,
    modifier: Modifier = Modifier,
    images: Map<String, ImageResult> = rememberBoopImages(listOf(emoji)),
) {
    val label = emoji.info.label(strings)
    val first = images[emoji.frameUrls.first()] as? SuccessResult
    val tap = emoji.frameUrls.getOrNull(1)?.let { images[it] as? SuccessResult }
    val frame = if (first != null && tap != null) {
        val index by rememberSpriteFrameIndex(keyboardAnimation)
        if (index == 0) first else tap
    } else {
        first ?: tap
    }
    if (frame != null) {
        Image(
            painter = remember(frame) { frame.image.asPainter(frame.request.context) },
            contentDescription = label,
            modifier = modifier,
        )
    } else {
        // Even when offline before the first download, each choice stays identifiable and sendable.
        Box(modifier, contentAlignment = Alignment.Center) {
            AppText(
                text = label,
                style = AppTheme.type.caption2Emphasized,
                color = AppTheme.colors.secondaryLabel,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
