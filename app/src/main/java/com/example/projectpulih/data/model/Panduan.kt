package com.example.projectpulih.data.model

import com.google.gson.annotations.SerializedName

data class Panduan(
    val id: Long,
    val judul: String,
    val deskripsi: String,
    val kategori: String,
    @SerializedName("durasi_baca")
    val durasiBaca: String,
    @SerializedName("created_at")
    val createdAt: String? = null
)
