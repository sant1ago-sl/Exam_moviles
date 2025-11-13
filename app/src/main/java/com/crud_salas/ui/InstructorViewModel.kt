package com.crud_salas.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crud_salas.data.local.Instructor
import com.crud_salas.data.repository.InstructorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class InstructorViewModel(private val repository: InstructorRepository) : ViewModel() {
    
    private val _instructors = MutableStateFlow<List<Instructor>>(emptyList())
    val instructors: StateFlow<List<Instructor>> = _instructors.asStateFlow()
    
    private val _searchText = MutableStateFlow("")
    val searchText: StateFlow<String> = _searchText.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()
    
    private val _selectedInstructor = MutableStateFlow<Instructor?>(null)
    val selectedInstructor: StateFlow<Instructor?> = _selectedInstructor.asStateFlow()
    
    init {
        loadInstructors()
    }
    
    fun loadInstructors() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                if (_searchText.value.isBlank()) {
                    repository.getAllInstructors().collect { instructors ->
                        _instructors.value = instructors
                    }
                } else {
                    repository.searchInstructors(_searchText.value).collect { instructors ->
                        _instructors.value = instructors
                    }
                }
            } catch (e: Exception) {
                _message.value = "Error al cargar instructores: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun loadInstructor(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _selectedInstructor.value = repository.getInstructorById(id)
            _isLoading.value = false
        }
    }

    fun clearSelectedInstructor() {
        _selectedInstructor.value = null
    }

    fun searchInstructors(query: String) {
        _searchText.value = query
        loadInstructors()
    }
    
    fun clearSearch() {
        _searchText.value = ""
        loadInstructors()
    }
    
    fun addInstructor(instructor: Instructor) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val result = repository.insertInstructor(instructor)
                if (result.isSuccess) {
                    _message.value = "GUARDADO"
                    loadInstructors()
                } else {
                    _message.value = result.exceptionOrNull()?.message ?: "ERROR"
                }
            } catch (e: Exception) {
                _message.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun updateInstructor(instructor: Instructor) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val result = repository.updateInstructor(instructor)
                if (result.isSuccess) {
                    _message.value = "EXITO"
                    loadInstructors()
                } else {
                    _message.value = result.exceptionOrNull()?.message ?: "ERROR"
                }
            } catch (e: Exception) {
                _message.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun deleteInstructor(instructor: Instructor) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val result = repository.deleteInstructor(instructor)
                if (result.isSuccess) {
                    _message.value = "eliminado."
                    loadInstructors()
                } else {
                    _message.value = result.exceptionOrNull()?.message ?: "Error"
                }
            } catch (e: Exception) {
                _message.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun clearMessage() {
        _message.value = null
    }
}