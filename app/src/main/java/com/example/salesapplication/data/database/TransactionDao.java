package com.example.salesapplication.data.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.salesapplication.data.model.Transaction;

import java.util.List;
@Dao
public interface TransactionDao {
    @Query("SELECT * FROM transactions WHERE status = 'pending'")
    List<Transaction> getPendingTransactionsList(); // for sync

    @Query("SELECT * FROM transactions WHERE status = 'pending'")
    LiveData<List<Transaction>> observePendingTransactions(); // For UI

    @Query("SELECT * FROM transactions WHERE status = 'synced'")
    LiveData<List<Transaction>> getSyncedTransactions(); // Return LiveData

    @Query("SELECT * FROM transactions")
    LiveData<List<Transaction>> getAllTransactions();

    @Insert
    void insert(Transaction transaction);

    @Update
    void update(Transaction transaction);
}
