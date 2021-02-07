package com.example.passwordmanager.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {UserBean.class} ,version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase appDatabase;
    public abstract UserDao getUserDao();

    public static AppDatabase getInstance(Context context){
        if (appDatabase==null){
          appDatabase= Room.databaseBuilder(context, AppDatabase.class,"user_info.db")
                    .build();
        }
        return appDatabase;
    }
}
