package com.example.patrimonioarquidiocesis.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // IP del PC donde corre el backend (celular físico en la misma red WiFi).
    // En el emulador sería http://10.0.2.2:8080/. Si cambia, actualizarla también en
    // res/xml/network_security_config.xml
    private const val BASE_URL = "http://192.168.1.15:8080/"

    // Si el backend está apagado, se rinde en 3 s (por defecto espera 10 s) y la app sigue con Room
    private val cliente = OkHttpClient.Builder()
        .connectTimeout(3, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()

    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val usuarioApi: UsuarioApi by lazy { retrofit.create(UsuarioApi::class.java) }
    val patrimonioApi: PatrimonioApi by lazy { retrofit.create(PatrimonioApi::class.java) }
}
