package com.example.decomanager.models;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "ornaments",
    foreignKeys = @ForeignKey(
        entity = Design.class,
        parentColumns = "id",
        childColumns = "designId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("designId")}
)
public class Ornament {
    public enum Type {
        BAR, SCROLL, SPEAR, FLOWER, LEAF, CIRCLE, BUSHING, BASKET
    }

    @PrimaryKey(autoGenerate = true)
    private int id;
    private int designId;
    private Type type;
    private float x;
    private float y;
    private float rotation; // Rotación en grados

    public Ornament(Type type, float x, float y) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.rotation = 0;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getDesignId() { return designId; }
    public void setDesignId(int designId) { this.designId = designId; }

    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }

    public float getX() { return x; }
    public void setX(float x) { this.x = x; }

    public float getY() { return y; }
    public void setY(float y) { this.y = y; }

    public float getRotation() { return rotation; }
    public void setRotation(float rotation) { this.rotation = rotation; }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }
}