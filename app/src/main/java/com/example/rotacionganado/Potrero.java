package com.example.rotacionganado;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "potreros")
public class Potrero {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String nombre;
    public double metrosCuadrados;
    public long fechaCreacion;
    public String fotoUri;
    public String videoUri;

    public Potrero(String nombre, double metrosCuadrados, long fechaCreacion, String fotoUri, String videoUri) {
        this.nombre = nombre;
        this.metrosCuadrados = metrosCuadrados;
        this.fechaCreacion = fechaCreacion;
        this.fotoUri = fotoUri;
        this.videoUri = videoUri;
    }
}