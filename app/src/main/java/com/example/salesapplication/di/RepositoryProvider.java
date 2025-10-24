package com.example.salesapplication.di;

import android.content.Context;

import com.example.salesapplication.data.database.AppDatabase;
import com.example.salesapplication.data.network.ApiService;
import com.example.salesapplication.data.repository.TransactionRepositoryImpl;
import com.example.salesapplication.domain.repository.TransactionRepository;

import retrofit2.Retrofit;
import retrofit2.converter.moshi.MoshiConverterFactory;

public class RepositoryProvider {

    private static TransactionRepository transactionRepository;

    public static TransactionRepository provideTransactionRepository(Context context) {
        if (transactionRepository == null) {

            // Use shared singleton AppDatabase instance
            AppDatabase db = AppDatabaseProvider.getInstance(context);

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl("https://sales-app.free.beeceptor.com/")
                    .addConverterFactory(MoshiConverterFactory.create())
                    .build();

            ApiService apiService = retrofit.create(ApiService.class);

            transactionRepository = new TransactionRepositoryImpl(
                    db.transactionDao(),
                    apiService
            );
        }
        return transactionRepository;
    }
}
