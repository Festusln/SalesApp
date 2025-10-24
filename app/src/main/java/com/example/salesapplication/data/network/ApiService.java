package com.example.salesapplication.data.network;

import com.example.salesapplication.data.model.SyncResponse;
import com.example.salesapplication.data.model.Transaction;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ApiService {

    @POST("transactions/sync")
    Call<SyncResponse> syncTransactions(@Body List<Transaction> transactions);
}
