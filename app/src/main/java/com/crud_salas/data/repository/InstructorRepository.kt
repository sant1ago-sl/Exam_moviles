package com.crud_salas.data.repository

import com.crud_salas.data.local.Instructor
import com.crud_salas.data.local.InstructorDao
import kotlinx.coroutines.flow.Flow
import java.util.Date

class InstructorRepository(private val instructorDao: InstructorDao) {
    
    fun getAllInstructors(): Flow<List<Instructor>> {
        return instructorDao.getAllInstructors()
    }
    
    fun searchInstructors(search: String): Flow<List<Instructor>> {
        return instructorDao.searchInstructors(search)
    }
    
    suspend fun getInstructorById(id: Int): Instructor? {
        return instructorDao.getInstructorById(id)
    }
    
    suspend fun insertInstructor(instructor: Instructor): Result<Unit> {
        return try {
            if (instructor.dni.length != 8 || !instructor.dni.all { it.isDigit() }) {
                return Result.failure(Exception("El DNI debe ser un número de 8 dígitos."))
            }
            
            val existingCount = instructorDao.countByDni(instructor.dni)
            if (existingCount > 0) {
                return Result.failure(Exception("¡Ups! Este DNI ya está registrado."))
            }
            
            if (instructor.apellido.isBlank() || instructor.nombre.isBlank()) {
                return Result.failure(Exception("El nombre y el apellido no pueden estar vacíos."))
            }
            
            if (instructor.sueldo <= 0) {
                return Result.failure(Exception("El sueldo debe ser un número mayor a cero."))
            }
            
            instructorDao.insert(instructor)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Ocurrió un error inesperado al guardar."))
        }
    }
    
    suspend fun updateInstructor(instructor: Instructor): Result<Unit> {
        return try {
            if (instructor.dni.length != 8 || !instructor.dni.all { it.isDigit() }) {
                return Result.failure(Exception("El DNI debe ser un número de 8 dígitos."))
            }

            val existingCount = instructorDao.countByDniExcludingId(instructor.dni, instructor.idInstructor)
            if (existingCount > 0) {
                return Result.failure(Exception("¡Ups! Este DNI ya le pertenece a otro instructor."))
            }

            if (instructor.apellido.isBlank() || instructor.nombre.isBlank()) {
                return Result.failure(Exception("El nombre y el apellido no pueden estar vacíos."))
            }
            
            if (instructor.sueldo <= 0) {
                return Result.failure(Exception("El sueldo debe ser un número mayor a cero."))
            }
            
            instructorDao.update(instructor)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Ocurrió un error inesperado al actualizar."))
        }
    }
    
    suspend fun deleteInstructor(instructor: Instructor): Result<Unit> {
        return try {
            instructorDao.delete(instructor)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}