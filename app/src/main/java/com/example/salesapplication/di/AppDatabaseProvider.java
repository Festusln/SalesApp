
package com.example.salesapplication.di;

import android.content.Context;
import androidx.room.Room;

import com.example.salesapplication.data.database.AppDatabase;

public class AppDatabaseProvider {
    private static AppDatabase INSTANCE;

    public static synchronized AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "sales_db"
                    ).build();
        }
        return INSTANCE;
    }
}
