package com.voyago.app.di

import android.content.Context
import androidx.room.Room
import com.voyago.app.BuildConfig
import com.voyago.app.data.local.SessionStore
import com.voyago.app.data.local.VoyagoDao
import com.voyago.app.data.local.VoyagoDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): VoyagoDatabase {
        return Room.databaseBuilder(context, VoyagoDatabase::class.java, "voyago.db")
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    @Provides
    @Singleton
    fun provideVoyagoDao(db: VoyagoDatabase): VoyagoDao = db.voyagoDao()

    @Provides
    @Singleton
    fun provideOkHttpClient(sessionStore: SessionStore): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
            redactHeader("Authorization")
        }
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val token = sessionStore.cachedToken
                val req = if (token.isNotBlank()) {
                    chain.request().newBuilder()
                        .addHeader("Authorization", "Bearer $token")
                        .build()
                } else chain.request()
                chain.proceed(req)
            }
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofitFactory(client: OkHttpClient): RetrofitFactory = RetrofitFactory(client)
}

/**
 * Dynamically builds Retrofit against whatever HTTPS backend URL the user configures in-app.
 */
class RetrofitFactory(private val client: OkHttpClient) {
    fun createApi(baseUrl: String): com.voyago.app.data.remote.VoyagoApiService {
        val normalized = baseUrl.trim().let { if (it.endsWith("/")) it else "$it/" }
        return Retrofit.Builder()
            .baseUrl(normalized)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(com.voyago.app.data.remote.VoyagoApiService::class.java)
    }
}
