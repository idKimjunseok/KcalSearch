package com.black.kcalsearch.domain.model

sealed class FoodImageSource {
    data class FromBitmap(
        val bytes: ByteArray,
        val mimeType: String = "image/jpeg",
        val filename: String = "food.jpg"
    ) : FoodImageSource() {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is FromBitmap) return false
            return bytes.contentEquals(other.bytes) && mimeType == other.mimeType && filename == other.filename
        }
        override fun hashCode(): Int = bytes.contentHashCode()
    }

    data class FromUri(val uriString: String) : FoodImageSource()
}
