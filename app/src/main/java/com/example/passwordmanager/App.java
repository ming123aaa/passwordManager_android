package com.example.passwordmanager;

import android.app.Application;

import com.example.passwordmanager.Util.Sys;
import com.example.util.base_util.SPUtil;

public class App extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        Sys.fingerprintType= (int) SPUtil.get(getApplicationContext(),"fingerprintType",0);
    }
}
