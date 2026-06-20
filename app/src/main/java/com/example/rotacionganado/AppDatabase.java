package com.example.rotacionganado;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(
        entities = {Potrero.class, Rotacion.class},
        version = 2
)
public abstract class AppDatabase extends RoomDatabase {
    public abstract PotreroDao potreroDao();
    public abstract RotacionDao rotacionDao();
}