package com.example.tura;

import android.app.Application;

import com.example.tura.data.PreferencesManager;

public class TuraApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        new PreferencesManager(this).applySavedTheme();
    }
}
