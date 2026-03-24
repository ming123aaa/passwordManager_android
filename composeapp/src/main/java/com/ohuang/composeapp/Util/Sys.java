package com.ohuang.composeapp.Util;

public class Sys {
    static long lastClickTime;
    public static int fingerprintType=0;  //0 开启指纹 1关闭指纹
    public static boolean canClick(){
        if (System.currentTimeMillis()>lastClickTime+2000){
            lastClickTime=System.currentTimeMillis();
            return true;
        }
        return false;
    }

}
