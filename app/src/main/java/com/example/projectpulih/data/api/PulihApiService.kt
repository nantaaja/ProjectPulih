package com.example.projectpulih.data.api

import com.example.projectpulih.data.model.Jurnal
import com.example.projectpulih.data.model.Panduan
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface PulihApiService {

    // ===== TABEL 1: JURNAL =====
    @Headers("Accept-Profile: mobile")
    @GET("jurnal")
    suspend fun getJurnal(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<Jurnal>

    @Headers("Content-Profile: mobile")
    @POST("jurnal")
    suspend fun addJurnal(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("jurnal")
    suspend fun editJurnal(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @DELETE("jurnal")
    suspend fun deleteJurnal(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<Unit>

    // ===== TABEL 2: PANDUAN =====
    @Headers("Accept-Profile: mobile")
    @GET("panduan")
    suspend fun getPanduan(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<Panduan>

    @Headers("Content-Profile: mobile")
    @POST("panduan")
    suspend fun addPanduan(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("panduan")
    suspend fun editPanduan(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @DELETE("panduan")
    suspend fun deletePanduan(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<Unit>
}
