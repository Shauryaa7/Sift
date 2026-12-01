package com.shaur.aiscreenshotcompanion.util

import android.app.RecoverableSecurityException
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.content.IntentSender
import java.io.FileNotFoundException

sealed interface DeleteAttempt {
    data class NeedsConsent(val sender: IntentSender, val platformWillDelete: Boolean) : DeleteAttempt
    data object Deleted : DeleteAttempt
    data class Failed(val message: String) : DeleteAttempt
}

object MediaStoreActions {
    fun shareImage(context: Context, uri: Uri, mimeType: String): Result<Unit> = runCatching {
        context.contentResolver.openFileDescriptor(uri, "r")?.use { } ?: error("This screenshot is no longer available.")
        val send = Intent(Intent.ACTION_SEND).apply {
            type = mimeType.takeIf { it.startsWith("image/") } ?: "image/*"
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = android.content.ClipData.newRawUri("Screenshot", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, "Share screenshot"))
    }

    fun shareImages(context: Context, uris: List<Uri>): Result<Unit> = runCatching {
        require(uris.isNotEmpty()) { "Select at least one screenshot to share." }
        uris.forEach { uri ->
            context.contentResolver.openFileDescriptor(uri, "r")?.use { }
                ?: error("One or more screenshots are no longer available.")
        }
        val send = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = "image/*"
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
            clipData = android.content.ClipData.newRawUri("Screenshots", uris.first())
            uris.drop(1).forEach { clipData?.addItem(android.content.ClipData.Item(it)) }
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, "Share screenshots"))
    }

    fun requestDelete(context: Context, uri: Uri): DeleteAttempt {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching {
                val request = MediaStore.createDeleteRequest(context.contentResolver, listOf(uri))
                DeleteAttempt.NeedsConsent(request.intentSender, platformWillDelete = true)
            }.getOrElse { DeleteAttempt.Failed(it.localizedMessage ?: "Could not request screenshot deletion.") }
        } else {
            deleteLegacy(context.contentResolver, uri)
        }
    }

    fun requestDelete(context: Context, uris: List<Uri>): DeleteAttempt {
        if (uris.size == 1) return requestDelete(context, uris.first())
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return DeleteAttempt.Failed("Batch deletion requires Android 11 or later.")
        }
        return runCatching {
            val request = MediaStore.createDeleteRequest(context.contentResolver, uris)
            DeleteAttempt.NeedsConsent(request.intentSender, platformWillDelete = true)
        }.getOrElse { DeleteAttempt.Failed(it.localizedMessage ?: "Could not request screenshot deletion.") }
    }

    fun deleteLegacy(resolver: ContentResolver, uri: Uri): DeleteAttempt {
        return try {
            val removed = resolver.delete(uri, null, null)
            when {
                removed > 0 -> DeleteAttempt.Deleted
                exists(resolver, uri) == false -> DeleteAttempt.Deleted
                else -> DeleteAttempt.Failed("The screenshot could not be deleted.")
            }
        } catch (exception: RecoverableSecurityException) {
            DeleteAttempt.NeedsConsent(
                exception.userAction.actionIntent.intentSender,
                platformWillDelete = false
            )
        } catch (exception: SecurityException) {
            DeleteAttempt.Failed("Android denied access to delete this screenshot.")
        } catch (exception: Exception) {
            DeleteAttempt.Failed(exception.localizedMessage ?: "The screenshot could not be deleted.")
        }
    }

    fun exists(resolver: ContentResolver, uri: Uri): Boolean? = try {
        resolver.openFileDescriptor(uri, "r")?.use { true } ?: false
    } catch (_: FileNotFoundException) {
        false
    } catch (_: SecurityException) {
        null
    } catch (_: Exception) {
        null
    }
}
