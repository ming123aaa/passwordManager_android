package com.example.passwordmanager.Util;

public class Sys {
    static long lastClickTime;
    public static int fingerprintType=0;
    public static boolean canClick(){
        if (System.currentTimeMillis()>lastClickTime+2000){
            lastClickTime=System.currentTimeMillis();
            return true;
        }
        return false;
    }

}
