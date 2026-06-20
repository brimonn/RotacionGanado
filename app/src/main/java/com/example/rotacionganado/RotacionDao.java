package com.example.rotacionganado;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface RotacionDao {

    @Insert
    void insertarRotacion(Rotacion rotacion);

    @Query("SELECT * FROM rotaciones ORDER BY fechaInicioGanado DESC")
    List<Rotacion> obtenerRotaciones();

    @Query("SELECT * FROM rotaciones WHERE potreroId = :potreroId ORDER BY fechaInicioGanado DESC")
    List<Rotacion> obtenerRotacionesPorPotrero(int potreroId);

    @Query("SELECT * FROM rotaciones WHERE potreroId = :potreroId ORDER BY fechaInicioGanado DESC LIMIT 1")
    Rotacion obtenerUltimaRotacionPorPotrero(int potreroId);
}