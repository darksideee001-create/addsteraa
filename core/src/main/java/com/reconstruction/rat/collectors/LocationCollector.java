package com.reconstruction.rat.collectors;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;

import org.json.JSONObject;

public final class LocationCollector {

    private LocationCollector() {
    }

    public static JSONObject lastKnown(Context context) {
        JSONObject json = new JSONObject();
        if (context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            try {
                json.put("error", "no_permission");
            } catch (Exception ignored) {
            }
            return json;
        }
        try {
            LocationManager manager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            if (manager == null) {
                json.put("error", "no_service");
                return json;
            }
            Location best = null;
            for (String provider : manager.getProviders(true)) {
                Location candidate = manager.getLastKnownLocation(provider);
                if (candidate != null && (best == null || candidate.getTime() > best.getTime())) {
                    best = candidate;
                }
            }
            if (best == null) {
                json.put("error", "no_fix");
                return json;
            }
            json.put("lat", best.getLatitude());
            json.put("lon", best.getLongitude());
            json.put("accuracy", best.getAccuracy());
            json.put("provider", best.getProvider());
            json.put("ts", best.getTime());
        } catch (Exception e) {
            try {
                json.put("error", e.getMessage());
            } catch (Exception ignored) {
            }
        }
        return json;
    }
}
