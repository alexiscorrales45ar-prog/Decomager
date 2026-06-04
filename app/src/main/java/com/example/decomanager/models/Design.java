package com.example.decomanager.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "designs")
public class Design {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String name;
    private String type;
    private float width;
    private float height;
    
    // Mejoras anteriores
    private float arcHeight = 0;
    private int color = 0xFF212121;
    private String gauge = "1\"";
    
    // Mejora 3: Gestión de Clientes
    private String clientName = "";
    private String clientPhone = "";
    private String clientAddress = "";

    public Design(String name, String type, float width, float height) {
        this.name = name;
        this.type = type;
        this.width = width;
        this.height = height;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public float getWidth() { return width; }
    public void setWidth(float width) { this.width = width; }
    
    public float getHeight() { return height; }
    public void setHeight(float height) { this.height = height; }

    public float getArcHeight() { return arcHeight; }
    public void setArcHeight(float arcHeight) { this.arcHeight = arcHeight; }

    public int getColor() { return color; }
    public void setColor(int color) { this.color = color; }

    public String getGauge() { return gauge; }
    public void setGauge(String gauge) { this.gauge = gauge; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    public String getClientPhone() { return clientPhone; }
    public void setClientPhone(String clientPhone) { this.clientPhone = clientPhone; }

    public String getClientAddress() { return clientAddress; }
    public void setClientAddress(String clientAddress) { this.clientAddress = clientAddress; }
}