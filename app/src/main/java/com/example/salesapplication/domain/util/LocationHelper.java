package com.example.salesapplication.domain.util;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;

import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import timber.log.Timber;

public class LocationHelper {

    public interface LocationCallbackInterface {
        void onLocationReceived(double latitude, double longitude);
        void onLocationError(String message);
    }

    private static final int LOCATION_REQUEST_CODE = 2001;

    @SuppressLint("MissingPermission")
    public static void getCurrentLocation(Activity activity, LocationCallbackInterface callback) {
        FusedLocationProviderClient fusedClient =
                LocationServices.getFusedLocationProviderClient(activity);

        if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_COARSE_LOCATION)
                        != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(activity,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_REQUEST_CODE);
            callback.onLocationError("Location permission not granted");
            return;
        }

        Timber.tag("LocationHelper").d("Trying to get last known location...");

        fusedClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        Timber.tag("LocationHelper").d("Using cached location");
                        callback.onLocationReceived(location.getLatitude(), location.getLongitude());
                    } else {
                        Timber.tag("LocationHelper").d("Cached location null, requesting fresh update...");
                        requestFreshLocation(fusedClient, activity, callback);
                    }
                })
                .addOnFailureListener(e -> {
                    Timber.tag("LocationHelper").e(e, "Error getting last location");
                    requestFreshLocation(fusedClient, activity, callback);
                });
    }

    @SuppressLint("MissingPermission")
    private static void requestFreshLocation(FusedLocationProviderClient fusedClient,
                                             Activity activity,
                                             LocationCallbackInterface callback) {
        Timber.tag("LocationHelper").d("Requesting fresh location (high accuracy)");

        fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        Timber.tag("LocationHelper").d("Fresh location received");
                        callback.onLocationReceived(location.getLatitude(), location.getLongitude());
                    } else {
                        Timber.tag("LocationHelper").d("Fresh location still null, falling back to GPS");
                        fallbackToGps(activity, callback);
                    }
                })
                .addOnFailureListener(e -> {
                    Timber.tag("LocationHelper").e(e, "Error requesting fresh location");
                    fallbackToGps(activity, callback);
                });
    }

    @SuppressLint("MissingPermission")
    private static void fallbackToGps(Activity activity, LocationCallbackInterface callback) {
        Timber.tag("LocationHelper").d("Inside fallback to GPS");
        try {
            LocationManager locationManager =
                    (LocationManager) activity.getSystemService(Context.LOCATION_SERVICE);

            if (locationManager == null) {
                callback.onLocationError("LocationManager not available");
                return;
            }

            Location gpsLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (gpsLocation != null) {
                callback.onLocationReceived(gpsLocation.getLatitude(), gpsLocation.getLongitude());
            } else {
                callback.onLocationError("Unable to get location from GPS provider");
            }
        } catch (Exception e) {
            callback.onLocationError("Error getting location: " + e.getMessage());
        }
    }
}
