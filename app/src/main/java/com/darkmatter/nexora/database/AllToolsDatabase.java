package com.darkmatter.nexora.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {
        FavouriteEntity.class,
        RecentToolEntity.class,
        SearchHistoryEntity.class,
        NoteEntity.class,
        TaskEntity.class,
        CalculatorHistoryEntity.class
}, version = 1, exportSchema = false)
public abstract class AllToolsDatabase extends RoomDatabase {
    private static volatile AllToolsDatabase instance;

    public abstract AppDao appDao();

    public static AllToolsDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AllToolsDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                                    AllToolsDatabase.class, "all_tools.db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}
