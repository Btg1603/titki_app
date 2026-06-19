package com.ptithcm.tiki_app.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.Build;

/**
 * Utility class for checking network connectivity.
 */
public class NetworkUtil {
    
    /**
     * Check if device is connected to the internet
     */
    public static boolean isConnected(Context context) {
        try {
            ConnectivityManager connectivityManager =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            
            if (connectivityManager == null) {
                Logger.w("NetworkUtil", "ConnectivityManager is null");
                return false;
            }
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                android.net.Network network = connectivityManager.getActiveNetwork();
                if (network == null) {
                    return false;
                }
                
                NetworkCapabilities capabilities =
                    connectivityManager.getNetworkCapabilities(network);
                return capabilities != null &&
                    (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
            } else {
                android.net.NetworkInfo activeNetworkInfo =
                    connectivityManager.getActiveNetworkInfo();
                return activeNetworkInfo != null && activeNetworkInfo.isConnectedOrConnecting();
            }
        } catch (Exception e) {
            Logger.e("NetworkUtil", "Error checking network connectivity", e);
            return false;
        }
    }

    /**
     * Check if device has WiFi connection
     */
    public static boolean hasWiFi(Context context) {
        try {
            ConnectivityManager connectivityManager =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            
            if (connectivityManager == null) {
                return false;
            }
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                android.net.Network network = connectivityManager.getActiveNetwork();
                if (network == null) {
                    return false;
                }
                
                NetworkCapabilities capabilities =
                    connectivityManager.getNetworkCapabilities(network);
                return capabilities != null &&
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
            } else {
                android.net.NetworkInfo wifiNetworkInfo =
                    connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
                return wifiNetworkInfo != null && wifiNetworkInfo.isConnectedOrConnecting();
            }
        } catch (Exception e) {
            Logger.e("NetworkUtil", "Error checking WiFi", e);
            return false;
        }
    }

    /**
     * Check if device has mobile data connection
     */
    public static boolean hasMobileData(Context context) {
        try {
            ConnectivityManager connectivityManager =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            
            if (connectivityManager == null) {
                return false;
            }
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                android.net.Network network = connectivityManager.getActiveNetwork();
                if (network == null) {
                    return false;
                }
                
                NetworkCapabilities capabilities =
                    connectivityManager.getNetworkCapabilities(network);
                return capabilities != null &&
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR);
            } else {
                android.net.NetworkInfo mobileNetworkInfo =
                    connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE);
                return mobileNetworkInfo != null && mobileNetworkInfo.isConnectedOrConnecting();
            }
        } catch (Exception e) {
            Logger.e("NetworkUtil", "Error checking mobile data", e);
            return false;
        }
    }
}

