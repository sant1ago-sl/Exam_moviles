package com.crud_salas.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.crud_salas.data.repository.InstructorRepository

class InstructorViewModelFactory(private val repository: InstructorRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(InstructorViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return InstructorViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}