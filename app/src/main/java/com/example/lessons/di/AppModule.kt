package com.example.lessons.di

import android.content.Context
import androidx.room.Room
import com.example.lessons.BuildConfig
import com.example.lessons.data.local.dao.LessonDao
import com.example.lessons.data.local.dao.TimetableMetaDao
import com.example.lessons.data.local.database.AppDatabase
import com.example.lessons.data.remote.api.TimetableApi
import com.example.lessons.data.repository.TimetableRepository
import com.example.lessons.data.repository.TimetableRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {

    @Binds
    @Singleton
    fun bindTimetableRepository(
        impl: TimetableRepositoryImpl
    ): TimetableRepository
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // REMOTE SERVER URL: https://lessons-server-byv3.onrender.com/
    // LOCAL SERVER URL: http://10.0.2.2:3000
    private const val BASE_URL = "https://lessons-server-byv3.onrender.com/"

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        return OkHttpClient.Builder().addInterceptor(loggingInterceptor).build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder().baseUrl(BASE_URL).client(client)
            .addConverterFactory(GsonConverterFactory.create()).build()

    @Provides
    @Singleton
    fun provideTimetableApi(retrofit: Retrofit): TimetableApi =
        retrofit.create(TimetableApi::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase = Room.databaseBuilder(
        context, AppDatabase::class.java, "timetable.db"
    ).fallbackToDestructiveMigration(false).build()

    @Provides
    fun provideLessonDao(db: AppDatabase): LessonDao = db.lessonDao()

    @Provides
    fun provideTimetableMetaDao(db: AppDatabase): TimetableMetaDao = db.timetableMetaDao()
}
