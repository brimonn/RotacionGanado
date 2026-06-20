package com.example.rotacionganado;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface PotreroDao {

    @Query("SELECT * FROM potreros ORDER BY nombre ASC")
    List<Potrero> obtenerPotreros();

    @Query("SELECT * FROM potreros WHERE id = :id")
    Potrero obtenerPotreroPorId(int id);

    @Insert
    void insertarPotrero(Potrero potrero);

    @Update
    void actualizarPotrero(Potrero potrero);

    @Delete
    void eliminarPotrero(Potrero potrero);
}