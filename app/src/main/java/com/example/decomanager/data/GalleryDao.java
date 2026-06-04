package com.example.decomanager.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.decomanager.models.GalleryItem;
import java.util.List;

@Dao
public interface GalleryDao {
    @Query("SELECT * FROM gallery_items")
    List<GalleryItem> getAll();

    @Insert
    long insert(GalleryItem item);

    @Delete
    void delete(GalleryItem item);
}