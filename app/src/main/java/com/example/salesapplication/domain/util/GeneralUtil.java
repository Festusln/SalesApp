package com.example.salesapplication.domain.util;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

public class GeneralUtil {
    public static String formatAmount(String amount) {
        long amountKobo;
        try {
            amountKobo = Long.parseLong(amount);
        } catch (NumberFormatException e) {
            amountKobo = 0;
        }

        double amountNaira = amountKobo / 100.0;

        java.text.NumberFormat formatter = java.text.NumberFormat.getInstance();
        formatter.setMinimumFractionDigits(2);
        formatter.setMaximumFractionDigits(2);

        return "₦" + formatter.format(amountNaira);
    }


    public static boolean isNetworkAvailable(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        return activeNetwork != null && activeNetwork.isConnected();
    }


}
