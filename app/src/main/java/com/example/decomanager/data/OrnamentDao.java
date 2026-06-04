package com.example.decomanager.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.decomanager.models.Ornament;
import java.util.List;

@Dao
public interface OrnamentDao {
    @Query("SELECT * FROM ornaments WHERE designId = :designId")
    List<Ornament> getOrnamentsForDesign(int designId);

    @Insert
    void insertAll(List<Ornament> ornaments);

    @Insert
    long insert(Ornament ornament);

    @Update
    void update(Ornament ornament);

    @Delete
    void delete(Ornament ornament);

    @Query("DELETE FROM ornaments WHERE designId = :designId")
    void deleteForDesign(int designId);
}