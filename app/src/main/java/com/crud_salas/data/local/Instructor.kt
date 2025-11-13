package com.crud_salas.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.Index
import java.util.Date

@Entity(
    tableName = "instructores",
    indices = [Index(value = ["dni"], unique = true)]
)
data class Instructor(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_instructor")
    val idInstructor: Int = 0,
    
    @ColumnInfo(name = "apellido")
    val apellido: String,
    
    @ColumnInfo(name = "nombre")
    val nombre: String,
    
    @ColumnInfo(name = "fecha_ingreso")
    val fechaIngreso: Date,
    
    @ColumnInfo(name = "sueldo")
    val sueldo: Double,
    
    @ColumnInfo(name = "dni")
    val dni: String
)