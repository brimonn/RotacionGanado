package com.example.rotacionganado;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "rotaciones",
        foreignKeys = @ForeignKey(
                entity = Potrero.class,
                parentColumns = "id",
                childColumns = "potreroId",
                onDelete = ForeignKey.CASCADE
        )
)
public class Rotacion {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int potreroId;


    public long fechaInicioGanado;


    public Long fechaFinGanado;


    public Rotacion(int potreroId, long fechaInicioGanado, Long fechaFinGanado) {
        this.potreroId = potreroId;
        this.fechaInicioGanado = fechaInicioGanado;
        this.fechaFinGanado = fechaFinGanado;
    }


    public Rotacion() {
    }
}