package com.example.smartcooking.di

import com.example.smartcooking.data.api.CalorieApiService
import com.example.smartcooking.data.api.UserApiService
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

// 后端留桩:当前 Repository 走 Room 本地库,以下 Retrofit 实例暂未被使用
// 后续接后端时:将 BASE_URL 换成真实地址,并在 RepositoryImpl 中注入 ApiService 切换数据源
// 明文 HTTP 策略统一由 res/xml/network_security_config.xml 控制(默认仅 HTTPS,本机地址例外)
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val BASE_URL = "http://10.0.2.2:8000/"

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    // 大模型请求走用户自配置的 Base URL，读超时放宽到 90s，避免长回答/推理模型超时
    @Provides
    @Singleton
    @Named("llm")
    fun provideLlmOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .callTimeout(120, TimeUnit.SECONDS)
        .build()

    @Provides
    @Singleton
    fun provideUserApiService(retrofit: Retrofit): UserApiService =
        retrofit.create(UserApiService::class.java)

    @Provides
    @Singleton
    fun provideCalorieApiService(retrofit: Retrofit): CalorieApiService =
        retrofit.create(CalorieApiService::class.java)
}
