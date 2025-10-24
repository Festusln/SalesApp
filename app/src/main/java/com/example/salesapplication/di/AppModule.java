package com.example.salesapplication.di;

import android.content.Context;

import com.example.salesapplication.data.database.AppDatabase;
import com.example.salesapplication.data.database.TransactionDao;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public class AppModule {

    @Provides
    @Singleton
    public static AppDatabase provideDatabase(@ApplicationContext Context context) {
        // Using manually created singleton instance as hilt inject is failing,
        // will resolve that later
        return AppDatabaseProvider.getInstance(context);
    }

    @Provides
    @Singleton
    public static TransactionDao provideTransactionDao(AppDatabase db) {
        return db.transactionDao();
    }
}
