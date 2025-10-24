package com.example.salesapplication.domain.repository;

import androidx.lifecycle.LiveData;

import com.example.salesapplication.data.model.Transaction;

import java.util.List;

public interface TransactionRepository {
    void insertTransaction(Transaction transaction);
    LiveData<List<Transaction>> getPendingTransactions(); // for UI, using live data
    List<Transaction> getPendingTransactionsList();        // for Sync (list needed immediately)
    LiveData<List<Transaction>> getAllTransactions();
    LiveData<List<Transaction>> getSyncedTransactions();

    boolean syncTransactions();
}