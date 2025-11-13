package com.crud_salas.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.crud_salas.data.local.Instructor
import com.crud_salas.ui.InstructorViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    navController: NavController,
    viewModel: InstructorViewModel,
    instructorId: Int? = null
) {
    val sdf = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val context = LocalContext.current

    var apellido by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var dni by remember { mutableStateOf("") }
    var sueldo by remember { mutableStateOf("") }
    val fechaIngreso by remember { mutableStateOf(sdf.format(Date())) }

    LaunchedEffect(instructorId) {
        if (instructorId != null) {
            viewModel.loadInstructor(instructorId)
        } else {
            viewModel.clearSelectedInstructor()
        }
    }

    val selectedInstructor by viewModel.selectedInstructor.collectAsState()
    LaunchedEffect(selectedInstructor) {
        selectedInstructor?.let {
            apellido = it.apellido
            nombre = it.nombre
            dni = it.dni
            sueldo = it.sueldo.toString()
        }
    }
    
    DisposableEffect(Unit) {
        onDispose { viewModel.clearSelectedInstructor() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (instructorId == null) "Nuevo " else "Editar ") },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, "Volver")
                } },
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(value = apellido, onValueChange = { apellido = it }, label = { Text("Apellido") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = dni, onValueChange = { dni = it }, label = { Text("DNI (8 dígitos)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = sueldo, onValueChange = { sueldo = it }, label = { Text("Sueldo") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = fechaIngreso, onValueChange = {}, label = { Text("Fecha de Ingreso") }, readOnly = true, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = {
                val sueldoDouble = sueldo.toDoubleOrNull()
                if (apellido.isBlank() || nombre.isBlank() || dni.length != 8 || sueldoDouble == null || sueldoDouble <= 0) {
                    Toast.makeText(context, "ERROR - FALTA DE DATOS", Toast.LENGTH_LONG).show()
                    return@Button
                }

                val instructor = Instructor(
                    idInstructor = instructorId ?: 0,
                    apellido = apellido.trim(),
                    nombre = nombre.trim(),
                    dni = dni.trim(),
                    sueldo = sueldoDouble,
                    fechaIngreso = sdf.parse(fechaIngreso) ?: Date()
                )

                if (instructorId == null) {
                    viewModel.addInstructor(instructor)
                } else {
                    viewModel.updateInstructor(instructor)
                }
                navController.popBackStack()
            }, modifier = Modifier.fillMaxWidth()) {
                Text(if (instructorId == null) "Guardar" else "Actualizar Datos")
            }
        }
    }
}
