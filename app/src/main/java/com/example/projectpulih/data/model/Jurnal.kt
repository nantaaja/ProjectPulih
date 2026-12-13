package com.example.projectpulih.data.model

import com.google.gson.annotations.SerializedName

data class Jurnal(
    val id: Long,
    val judul: String,
    val isi: String,
    val mood: String,
    val kategori: String,
    @SerializedName("created_at")
    val createdAt: String? = null
)
