package com.example.decomanager.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.example.decomanager.models.Design;
import com.example.decomanager.models.Ornament;
import com.example.decomanager.models.GalleryItem;

@Database(entities = {Design.class, Ornament.class, GalleryItem.class}, version = 4) // Versión 4 con Galería
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance;

    public abstract DesignDao designDao();
    public abstract OrnamentDao ornamentDao();
    public abstract GalleryDao galleryDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "deco_manager_db")
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries()
                    .build();
        }
        return instance;
    }
}