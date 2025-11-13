package com.crud_salas.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import androidx.room.OnConflictStrategy
import kotlinx.coroutines.flow.Flow

@Dao
interface InstructorDao {
    
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(instructor: Instructor)
    
    @Update
    suspend fun update(instructor: Instructor)
    
    @Delete
    suspend fun delete(instructor: Instructor)
    
    @Query("SELECT * FROM instructores ORDER BY apellido, nombre")
    fun getAllInstructors(): Flow<List<Instructor>>
    
    @Query("SELECT * FROM instructores WHERE id_instructor = :id")
    suspend fun getInstructorById(id: Int): Instructor?
    
    @Query("SELECT * FROM instructores WHERE apellido LIKE '%' || :search || '%' OR nombre LIKE '%' || :search || '%' ORDER BY apellido, nombre")
    fun searchInstructors(search: String): Flow<List<Instructor>>
    
    @Query("SELECT COUNT(*) FROM instructores WHERE dni = :dni")
    suspend fun countByDni(dni: String): Int
    
    @Query("SELECT COUNT(*) FROM instructores WHERE dni = :dni AND id_instructor != :excludeId")
    suspend fun countByDniExcludingId(dni: String, excludeId: Int): Int
}