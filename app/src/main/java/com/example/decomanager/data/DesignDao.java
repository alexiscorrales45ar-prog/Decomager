package com.example.decomanager.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.decomanager.models.Design;
import java.util.List;

@Dao
public interface DesignDao {
    @Query("SELECT * FROM designs")
    List<Design> getAll();

    @Query("SELECT * FROM designs WHERE id = :id")
    Design getDesignById(int id);

    @Insert
    long insert(Design design);

    @Update
    void update(Design design);

    @Delete
    void delete(Design design);
}