package com.example.techreport_mobile.di

import com.example.techreport_mobile.data.api.AuthApi
import com.example.techreport_mobile.data.api.CityApi
import com.example.techreport_mobile.data.api.PlaceApi
import com.example.techreport_mobile.data.api.ConditionApi
import com.example.techreport_mobile.data.api.VisitationApi
import com.example.techreport_mobile.data.utils.TokenManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private const val BASE_URL = "http://127.0.0.1:8000/api/v1/"

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(tokenManager: TokenManager): OkHttpClient{
        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("Accept", "application/json")
                    .build()
                chain.proceed(request)
            }
            .addInterceptor { chain ->
                val token = tokenManager.getToken()
                val request = if(token != null) {
                    chain.request().newBuilder()
                        .header("Authorization", "Bearer ${token}")
                        .build()
                } else {
                    chain.request()
                }
                chain.proceed(request)
            }
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit{
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    fun providesAuthApi(retrofit: Retrofit): AuthApi{
        return retrofit.create(AuthApi::class.java)
    }

    @Provides
    @Singleton
    fun providesVisitationApi(retrofit: Retrofit): VisitationApi{
        return retrofit.create(VisitationApi::class.java)
    }

    @Provides
    @Singleton
    fun providesConditionApi(retrofit: Retrofit): ConditionApi{
        return retrofit.create(ConditionApi::class.java)
    }

    @Provides
    @Singleton
    fun providesPlaceApi(retrofit: Retrofit): PlaceApi {
        return retrofit.create(PlaceApi::class.java)
    }

    @Provides
    @Singleton
    fun providesCityApi(retrofit: Retrofit): CityApi {
        return retrofit.create(CityApi::class.java)
    }
}
