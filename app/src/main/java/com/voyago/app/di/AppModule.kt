package com.voyago.app.di

import android.content.Context
import androidx.room.Room
import com.voyago.app.data.local.VoyagoDao
import com.voyago.app.data.local.VoyagoDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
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
}
