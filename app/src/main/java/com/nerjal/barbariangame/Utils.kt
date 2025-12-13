package com.nerjal.barbariangame

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import java.io.File
import java.io.FileWriter
import java.io.InputStreamReader
import java.net.URL

object Utils {
    lateinit var retrofitService : ApiService
    lateinit var apiUriSuffix : String
    lateinit var apiUserAgent : String
    var apiToken: String? = null

    fun registerRetrofit(apiUriBase: String) {
        val client = OkHttpClient.Builder()
            .addInterceptor(UriSuffixInterceptor())
            .addInterceptor(UserAgentInterceptor())
            .addInterceptor(TokenInterceptor())
            .build()
        val retrofit = Retrofit.Builder()
            .baseUrl(apiUriBase)
            .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
            .client(client)
            .build()
        retrofitService = retrofit.create(ApiService::class.java)
    }

    class UserAgentInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val initialRequest = chain.request()
            if (!Utils::apiUserAgent.isInitialized) {
                return chain.proceed(initialRequest)
            }
            val request = initialRequest.newBuilder()
                .addHeader("User-Agent", apiUserAgent)
                .build()
            return chain.proceed(request)
        }
    }

    class TokenInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val initialRequest = chain.request()
            if (apiToken == null) {
                return chain.proceed(initialRequest)
            }
            val request = initialRequest.newBuilder()
                .addHeader("Authorization", "Bearer $apiToken")
                .build()
            return chain.proceed(request)
        }
    }

    class UriSuffixInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val initialRequest = chain.request()
            if (!Utils::apiUriSuffix.isInitialized) {
                return chain.proceed(initialRequest)
            }
            val oldUrl = initialRequest.url.toString()
            val request = initialRequest.newBuilder()
                .url("$oldUrl$apiUriSuffix")
                .build()
            return chain.proceed(request)
        }
    }
}

fun downloadToCache(uri: String, cacheDir: File, id: Int, token: String?) {
    val connection = URL(uri).openConnection()
    if (token != null) connection.addRequestProperty("Authorization", "Bearer $token")
    connection.connect()
    val cacheFile = File(cacheDir, "avatar_${id}.png")
    FileWriter(cacheFile, false).use { stream ->
        InputStreamReader(connection.getInputStream()).use { input->
            val buf = CharArray(4096)
            do {
                val s = input.read(buf)
                if (s <= 0) break
                stream.write(buf, 0, s)
            } while (true)
        }
    }
}