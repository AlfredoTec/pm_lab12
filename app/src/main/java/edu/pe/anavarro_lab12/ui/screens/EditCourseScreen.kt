package edu.pe.anavarro_lab12.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditCourseScreen(
    courseId: String,
    onNavigateBack: () -> Unit,
    onCourseSaved: () -> Unit
) {
    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current

    var codigo by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var profesor by remember { mutableStateOf("") }
    var creditos by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var isLoadingData by remember { mutableStateOf(true) }

    LaunchedEffect(courseId) {
        db.collection("courses").document(courseId)
            .get()
            .addOnSuccessListener { document ->
                isLoadingData = false
                nombre = document.getString("nombre") ?: ""
                codigo = document.getString("codigo") ?: ""
                profesor = document.getString("profesor") ?: ""   // ← CORREGIDO
                creditos = document.getLong("creditos")?.toString() ?: ""
            }
            .addOnFailureListener {
                isLoadingData = false
                Toast.makeText(context, "Error al cargar curso", Toast.LENGTH_SHORT).show()
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar Curso") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF7F7F7)
                )
            )
        }
    ) { paddingValues ->

        if (isLoadingData) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {

                OutlinedTextField(
                    value = codigo,
                    onValueChange = { codigo = it },
                    label = { Text("Código del curso") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large
                )

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre del curso") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large
                )

                OutlinedTextField(
                    value = profesor,
                    onValueChange = { profesor = it },
                    label = { Text("Profesor del curso") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large
                )

                OutlinedTextField(
                    value = creditos,
                    onValueChange = { creditos = it },
                    label = { Text("Créditos") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large
                )

                Button(
                    onClick = {
                        if (nombre.isBlank() || codigo.isBlank() || creditos.isBlank()) {
                            Toast.makeText(context, "Complete todos los campos", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        val creditosInt = creditos.toIntOrNull()
                        if (creditosInt == null || creditosInt <= 0) {
                            Toast.makeText(context, "Créditos inválidos", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        isLoading = true
                        val updates = hashMapOf<String, Any>(
                            "nombre" to nombre,
                            "codigo" to codigo,
                            "profesor" to profesor,     // ← CORREGIDO
                            "creditos" to creditosInt
                        )

                        db.collection("courses").document(courseId)
                            .update(updates)
                            .addOnSuccessListener {
                                isLoading = false
                                Toast.makeText(context, "Curso actualizado", Toast.LENGTH_LONG).show()
                                onCourseSaved()
                            }
                            .addOnFailureListener { e ->
                                isLoading = false
                                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp),
                    shape = MaterialTheme.shapes.extraLarge
                ) {
                    Text(if (isLoading) "Actualizando..." else "Actualizar Curso")
                }
            }
        }
    }
}
