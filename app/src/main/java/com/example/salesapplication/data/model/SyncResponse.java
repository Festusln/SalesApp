package com.example.salesapplication.data.model;
import com.squareup.moshi.Json;

public class SyncResponse {
    @Json(name = "responseCode")
    private String responseCode;

    @Json(name = "responseMessage")
    private String responseMessage;

    public String getResponseCode() {
        return responseCode;
    }

    public void setResponseCode(String responseCode) {
        this.responseCode = responseCode;
    }

    public String getResponseMessage() {
        return responseMessage;
    }

    public void setResponseMessage(String responseMessage) {
        this.responseMessage = responseMessage;
    }
}
