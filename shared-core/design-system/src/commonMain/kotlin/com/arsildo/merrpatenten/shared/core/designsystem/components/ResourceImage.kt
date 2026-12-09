package com.arsildo.merrpatenten.shared.core.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import com.arsildo.merrpatenten.shared.core.designsystem.getImageResource
import com.arsildo.merrpatenten.shared.core.designsystem.getImageUri
import com.arsildo.merrpatenten.shared.core.designsystem.icons.ImgInfo
import org.jetbrains.compose.resources.painterResource

internal expect val preferPainterResource: Boolean

/**
 * Decodes raster question/sign resources asynchronously off the main thread via Coil [AsyncImage]
 * (downsampled and memory-cached), avoiding main-thread `painterResource` jank during scrolling
 * and paging. Renders compiled [ImgInfo] directly for questions without an image, and falls back
 * to [painterResource] for Compose previews and web targets where Compose Resources fetches over
 * HTTP natively.
 */
@Composable
fun ResourceImage(
    imageId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    memoryCacheKey: String? = null,
    placeholderMemoryCacheKey: String? = null,
) {
    val usePainter = preferPainterResource || LocalInspectionMode.current
    if (usePainter) {
        val resource = remember(imageId) { getImageResource(imageId) }
        if (resource == null) {
            Image(
                imageVector = ImgInfo,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier,
            )
        } else {
            Image(
                painter = painterResource(resource),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier,
            )
        }
        return
    }

    val imageUri = remember(imageId) { getImageUri(imageId) }
    if (imageUri == null) {
        Image(
            imageVector = ImgInfo,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier,
        )
    } else {
        val platformContext = LocalPlatformContext.current
        val model = remember(platformContext, imageUri, memoryCacheKey, placeholderMemoryCacheKey) {
            if (memoryCacheKey == null && placeholderMemoryCacheKey == null) {
                imageUri
            } else {
                ImageRequest.Builder(platformContext)
                    .data(imageUri)
                    .apply {
                        if (memoryCacheKey != null) memoryCacheKey(memoryCacheKey)
                        if (placeholderMemoryCacheKey != null) placeholderMemoryCacheKey(placeholderMemoryCacheKey)
                    }
                    .build()
            }
        }
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier,
        )
    }
}
