package com.sumeshnandha.pdfstudio.domain.model

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import java.awt.image.BufferedImage

actual class PlatformBitmap(val bufferedImage: BufferedImage) {
    actual val width: Int get() = bufferedImage.width
    actual val height: Int get() = bufferedImage.height

    actual fun toComposeImageBitmap(): ImageBitmap = bufferedImage.toComposeImageBitmap()

    actual fun recycle() {
        bufferedImage.flush()
    }
}
