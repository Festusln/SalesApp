package com.example.salesapplication.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.squareup.moshi.Json;

@Entity(tableName = "transactions")
public class Transaction {
    @PrimaryKey(autoGenerate = true)
    @Json(name = "id")
    private long id;

    @Json(name = "amount")
    private String amount;

    @Json(name = "paymentMethod")
    private String paymentMethod; // cash or card

    @Json(name = "timestamp")
    private long timestamp;

    @Json(name = "status")
    private String status; // pending or synced

    @Json(name = "latitude")
    private Double latitude;

    @Json(name = "longitude")
    private Double longitude;

    // Default constructor for Moshi/Room
    public Transaction() {}

    public Transaction(String amount,
                       String paymentMethod,
                       long timestamp,
                       String status,
                       Double latitude,
                       Double longitude) {
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.timestamp = timestamp;
        this.status = status;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
}