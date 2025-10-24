package com.example.salesapplication.ui.viewmodel;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;
import androidx.work.Constraints;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.example.salesapplication.data.model.Transaction;
import com.example.salesapplication.di.RepositoryProvider;
import com.example.salesapplication.domain.repository.TransactionRepository;
import com.example.salesapplication.workers.SyncTransactionsWorker;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import dagger.hilt.android.qualifiers.ApplicationContext;

@HiltViewModel
public class TransactionViewModel extends ViewModel {
    private final TransactionRepository transactionRepository;
    private final Context context;

    private double latitude = 0.0;
    private double longitude = 0.0;

    @Inject
    public TransactionViewModel(@ApplicationContext Context context) {
        this.context = context;
        transactionRepository = RepositoryProvider.provideTransactionRepository(context);
    }

    public void setLocation(double lat, double lon) {
        latitude = lat;
        longitude = lon;
    }

    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }

    public void enqueueImmediateSyncWork() {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        OneTimeWorkRequest workRequest = new OneTimeWorkRequest.Builder(SyncTransactionsWorker.class)
                .setConstraints(constraints)
                .build();

        WorkManager.getInstance(context).enqueueUniqueWork(
                "ImmediateSyncWork",
                ExistingWorkPolicy.REPLACE,
                workRequest);
    }

    public void saveTransaction(Transaction transaction) {
        transactionRepository.insertTransaction(transaction);
        enqueueImmediateSyncWork();     //trigger sync if network is available
    }

    public LiveData<List<Transaction>> getSyncedTransactions() {
        return transactionRepository.getSyncedTransactions();
    }

    public LiveData<List<Transaction>> getUnsyncedTransactions() {
        return transactionRepository.getPendingTransactions();
    }

    public LiveData<List<Transaction>> getAllTransactions() {
        return transactionRepository.getAllTransactions();
    }

    public List<Transaction> getPendingTransactionsList() {
        return transactionRepository.getPendingTransactionsList();
    }


}
