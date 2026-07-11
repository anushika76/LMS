package com.ati.lms;

import android.app.Application;

/**
 * Application class for ATI LMS.
 * Firebase initialises automatically via the google-services plugin,
 * so no manual init is required here. Kept for future app-wide setup.
 */
public class AtiLmsApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
    }
}
