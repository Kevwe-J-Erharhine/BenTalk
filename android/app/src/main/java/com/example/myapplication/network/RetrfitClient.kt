package com.example.myapplication.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import android.os.Build
import java.net.InetAddress
object RetrofitClient {

    private const val LOCAL_BASE_URL =  "http://127.0.0.1:8000/"
    private const val EMULATOR_BASE_URL = "http://10.0.2.2:8000/"
    private  const val  WIFI_BASE_URL = ""
    private fun getBaseUrl(): String {
        return if (isEmulator())EMULATOR_BASE_URL else LOCAL_BASE_URL
    }
    private fun isEmulator(): Boolean{
        val fingerprint = Build.FINGERPRINT.lowercase()
        val model = Build.MODEL.lowercase()
        val brand = Build.BRAND.lowercase()
        val device = Build.DEVICE.lowercase()
        val manufacturer = Build.MANUFACTURER.lowercase()

        return (fingerprint.contains("generic")||
                fingerprint.contains("emulator")||
                model.contains("google_sdk")||
                model.contains("emulator")||
                model.contains("android sdk built for x86")||
                brand.startsWith("generic") && device.startsWith("generic")||
                manufacturer.startsWith("genymotion"))
    }
    private fun isRealDevice(): Boolean{
        return !isEmulator()
    }
    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(getBaseUrl())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    val api: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}