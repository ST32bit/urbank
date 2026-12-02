package com.urbank.app.ui.profile

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages the user's local profile avatar persisted in app-private storage.
 */
object AvatarManager {
    private const val AVATAR_FILE_NAME = "profile_avatar.jpg"
    private const val MAX_AVATAR_PX = 512

    private val _avatarBitmap = MutableStateFlow<Bitmap?>(null)
    val avatarBitmap: StateFlow<Bitmap?> = _avatarBitmap.asStateFlow()

    private val _ekycPhotos = MutableStateFlow<Map<Long, Bitmap>>(emptyMap())
    val ekycPhotos: StateFlow<Map<Long, Bitmap>> = _ekycPhotos.asStateFlow()

    private var loaded = false

    fun loadAvatar(context: Context) {
        if (loaded && _avatarBitmap.value != null) return
        val file = File(context.filesDir, AVATAR_FILE_NAME)
        if (file.exists()) {
            _avatarBitmap.value = BitmapFactory.decodeFile(file.absolutePath)
        }
        loaded = true
    }

    fun loadEkycPhoto(context: Context, userId: Long) {
        if (_ekycPhotos.value.containsKey(userId)) return
        val file = File(context.filesDir, "ekyc_face_$userId.jpg")
        if (file.exists()) {
            BitmapFactory.decodeFile(file.absolutePath)?.let { bmp ->
                _ekycPhotos.value = _ekycPhotos.value + (userId to bmp)
            }
        }
    }

    fun saveEkycPhotoBitmap(context: Context, userId: Long, bitmap: Bitmap): Boolean {
        return try {
            val scaled = scaleDownIfNeeded(bitmap, MAX_AVATAR_PX)
            val file = File(context.filesDir, "ekyc_face_$userId.jpg")
            FileOutputStream(file).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            _ekycPhotos.value = _ekycPhotos.value + (userId to scaled)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun saveEkycPhotoBytes(context: Context, userId: Long, jpegBytes: ByteArray): Boolean {
        return try {
            val decoded = BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.size) ?: return false
            saveEkycPhotoBitmap(context, userId, decoded)
        } catch (_: Exception) {
            false
        }
    }

    fun saveEkycPhotoUri(context: Context, userId: Long, uri: Uri): Boolean {
        return try {
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return false
            saveEkycPhotoBitmap(context, userId, decoded)
        } catch (_: Exception) {
            false
        }
    }

    fun getEkycPhotoBytes(context: Context, userId: Long): ByteArray? {
        return try {
            val file = File(context.filesDir, "ekyc_face_$userId.jpg")
            if (file.exists()) {
                file.readBytes()
            } else {
                _ekycPhotos.value[userId]?.let { bmp ->
                    java.io.ByteArrayOutputStream().use { bos ->
                        bmp.compress(Bitmap.CompressFormat.JPEG, 90, bos)
                        bos.toByteArray()
                    }
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    fun saveAvatar(context: Context, uri: Uri): Boolean {
        return try {
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return false

            val scaled = scaleDownIfNeeded(decoded, MAX_AVATAR_PX)
            val file = File(context.filesDir, AVATAR_FILE_NAME)
            FileOutputStream(file).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            _avatarBitmap.value = scaled
            loaded = true
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun scaleDownIfNeeded(source: Bitmap, maxSize: Int): Bitmap {
        val width = source.width
        val height = source.height
        if (width <= maxSize && height <= maxSize) return source
        val ratio = minOf(maxSize.toFloat() / width, maxSize.toFloat() / height)
        val newW = (width * ratio).toInt().coerceAtLeast(1)
        val newH = (height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, newW, newH, true)
    }
}
