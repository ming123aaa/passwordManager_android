package com.ohuang.composeapp

import android.app.Application
import com.example.util.base_util.SPUtil
import com.ohuang.composeapp.Util.Sys

class App: Application() {

    override fun onCreate() {
        super.onCreate()
        Sys.fingerprintType= SPUtil.get(this, "fingerprintType",1) as Int
    }
}