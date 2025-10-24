package com.example.salesapplication.data.repository;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.example.salesapplication.data.database.AppDatabase;
import com.example.salesapplication.data.database.TransactionDao;
import com.example.salesapplication.data.model.SyncResponse;
import com.example.salesapplication.data.model.Transaction;
import com.example.salesapplication.data.network.ApiService;
import com.example.salesapplication.domain.repository.TransactionRepository;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import javax.inject.Inject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

public class TransactionRepositoryImpl implements TransactionRepository {

    private final TransactionDao transactionDao;
    private final ApiService apiService;


    @Inject
    public TransactionRepositoryImpl(TransactionDao transactionDao,
                                     ApiService apiService) {
        this.transactionDao = transactionDao;
        this.apiService = apiService;
    }

    @Override
    public void insertTransaction(Transaction transaction) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            transactionDao.insert(transaction);
        });
    }

    @Override
    public LiveData<List<Transaction>> getPendingTransactions() {
        return transactionDao.observePendingTransactions();
    }

    @Override
    public List<Transaction> getPendingTransactionsList() {
        return transactionDao.getPendingTransactionsList();
    }

    @Override
    public LiveData<List<Transaction>> getAllTransactions() {
        return transactionDao.getAllTransactions();
    }

    @Override
    public LiveData<List<Transaction>> getSyncedTransactions() {
        return transactionDao.getSyncedTransactions();
    }

    @Override
    public boolean syncTransactions() {
        List<Transaction> pendingTransactions = transactionDao.getPendingTransactionsList();

        if (pendingTransactions == null || pendingTransactions.isEmpty()) {
            return true;
        }

        final boolean[] success = {false};
        final CountDownLatch latch = new CountDownLatch(1);

        apiService.syncTransactions(pendingTransactions).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<SyncResponse> call, @NonNull Response<SyncResponse> response) {
                if (response.isSuccessful()) {
                    for (Transaction transaction : pendingTransactions) {
                        transaction.setStatus("synced");
                        AppDatabase.databaseWriteExecutor.execute(() -> {
                            transactionDao.update(transaction);
                        });
                    }
                    success[0] = true;
                } else {
                    success[0] = false;
                }
                latch.countDown();
            }

            @Override
            public void onFailure(@NonNull Call<SyncResponse> call, @NonNull Throwable t) {
                success[0] = false;
                latch.countDown();
            }
        });

        try {
            latch.await(); // Wait for the network call to complete
        } catch (InterruptedException e) {
            Timber.e(e);
            return false;
        }

        return success[0];
    }
}