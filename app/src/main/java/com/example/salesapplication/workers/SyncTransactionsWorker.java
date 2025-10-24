package com.example.salesapplication.workers;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.salesapplication.di.RepositoryProvider;
import com.example.salesapplication.domain.repository.TransactionRepository;

import timber.log.Timber;

//transactionRepository injected manually as hilt with worker
// injection is currently failing (to be resolved later)
public class SyncTransactionsWorker extends Worker {

    private final TransactionRepository transactionRepository;

    public SyncTransactionsWorker(
            @NonNull Context context,
            @NonNull WorkerParameters workerParams
    ) {
        super(context, workerParams);
        // Manual injection here
        transactionRepository = RepositoryProvider.provideTransactionRepository(context);
    }

    @NonNull
    @Override
    public Result doWork() {
        try {
            boolean success = transactionRepository.syncTransactions();
            return success ? Result.success() : Result.retry();
        } catch (Exception e) {
            Timber.e(e, "Sync failed");
            return Result.failure();
        }
    }
}
