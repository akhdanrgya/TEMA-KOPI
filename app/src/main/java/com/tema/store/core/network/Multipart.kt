package com.tema.store.core.network

import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

/** Membaca gambar dari galeri (Uri) menjadi bagian multipart bernama "image". */
fun Context.imagePart(uri: Uri, field: String = "image"): MultipartBody.Part {
    val type = contentResolver.getType(uri) ?: "image/jpeg"
    val bytes = contentResolver.openInputStream(uri)!!.use { it.readBytes() }
    val ext = type.substringAfter('/').replace("jpeg", "jpg")
    return MultipartBody.Part.createFormData(field, "upload.$ext", bytes.toRequestBody(type.toMediaType()))
}

/** Field teks biasa untuk @PartMap. */
fun String.toTextPart(): RequestBody = toRequestBody("text/plain".toMediaType())
