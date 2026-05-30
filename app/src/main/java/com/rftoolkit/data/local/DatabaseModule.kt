package com.rftoolkit.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): RfDatabase {
        return Room.databaseBuilder(
            context,
            RfDatabase::class.java,
            "rf_toolkit_db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideRecordingDao(db: RfDatabase): RecordingDao {
        return db.recordingDao()
    }

    @Provides
    @Singleton
    fun provideSharedPreferences(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences("rf_toolkit_prefs", Context.MODE_PRIVATE)
    }
}
