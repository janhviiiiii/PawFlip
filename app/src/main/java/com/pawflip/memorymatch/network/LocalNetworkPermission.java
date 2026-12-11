package com.pawflip.memorymatch.network;

import android.content.Context;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;

import androidx.core.content.ContextCompat;

import com.pawflip.memorymatch.BuildConfig;

import java.util.Locale;

/**
 * Android 17 (API 37) blocks apps from connecting to devices on the local
 * network (e.g. 10.0.2.2 or 192.168.x.x) unless the runtime permission
 * ACCESS_LOCAL_NETWORK is granted. Blocked connections simply time out.
 *
 * The permission is only needed when the API server is on a local address,
 * which is the case while the backend runs on a development PC.
 */
public final class LocalNetworkPermission {

    public static final String PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK";

    /** Android 17; written as a number because older SDKs have no constant for it. */
    private static final int ANDROID_17 = 37;

    private LocalNetworkPermission() {
    }

    /** True if the app must still ask for the permission before calling the API. */
    public static boolean isMissing(Context context) {

        return Build.VERSION.SDK_INT >= ANDROID_17
                && isLocalHost(Uri.parse(BuildConfig.API_BASE_URL).getHost())
                && ContextCompat.checkSelfPermission(context, PERMISSION)
                        != PackageManager.PERMISSION_GRANTED;
    }

    static boolean isLocalHost(String host) {

        if (host == null) {
            return false;
        }

        String h = host.toLowerCase(Locale.ROOT);

        if (h.equals("localhost") || h.endsWith(".local") || h.startsWith("127.")
                || h.startsWith("10.") || h.startsWith("192.168.") || h.startsWith("169.254.")) {
            return true;
        }

        if (h.startsWith("172.")) {
            String[] parts = h.split("\\.");
            try {
                int second = Integer.parseInt(parts[1]);
                return second >= 16 && second <= 31;
            } catch (RuntimeException e) {
                return false;
            }
        }

        return false;
    }
}
