package com.epn.accidentestransitoapp

import android.Manifest
import android.content.Context
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberPermissionState
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun FormAccidente() {
    val context = LocalContext.current

    // Estados del formulario
    var tipoAccidente by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf("") }
    var matricula by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var cedula by remember { mutableStateOf("") }
    var observaciones by remember { mutableStateOf("") }

    // Imagen capturada
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var capturedBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }

    // Ubicación
    var ubicacionText by remember { mutableStateOf("Ubicación no obtenida") }

    // Permisos
    val cameraPermission = rememberPermissionState(Manifest.permission.CAMERA)
    val locationPermission = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)

    // Launcher para tomar foto
    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            imageUri?.let { uri ->
                capturedBitmap = context.contentResolver
                    .openInputStream(uri)?.use { inputStream ->
                        android.graphics.BitmapFactory.decodeStream(inputStream)
                    }
            }
        }
    }

    // Función para crear archivo temporal de foto
    fun createImageFile(): Uri {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = context.getExternalFilesDir(null)
        val imageFile = File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", imageFile)
    }

    // Lista de accidentes para dropdown
    val accidentes = listOf("Choque", "Colisión", "Atropello")
    var expanded by remember { mutableStateOf(false) }

    // DatePicker
    val calendar = Calendar.getInstance()
    val datePickerDialog = android.app.DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            fecha = "${dayOfMonth}/${month + 1}/$year"
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Registro de Accidente de Tránsito",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Dropdown de tipo de accidente
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = tipoAccidente,
                onValueChange = {},
                readOnly = true,
                label = { Text("Tipo de accidente") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded } // <- clave para desplegar menú
                    .menuAnchor()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                accidentes.forEach { accidente ->
                    DropdownMenuItem(
                        text = { Text(accidente) },
                        onClick = {
                            tipoAccidente = accidente
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // DatePicker
        OutlinedTextField(
            value = fecha,
            onValueChange = {},
            readOnly = true,
            label = { Text("Fecha del siniestro") },
            trailingIcon = {
                IconButton(onClick = { datePickerDialog.show() }) {
                    Icon(Icons.Default.DateRange, contentDescription = null)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Campos de texto
        OutlinedTextField(
            value = matricula,
            onValueChange = { matricula = it },
            label = { Text("Matrícula del vehículo") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre del conductor") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = cedula,
            onValueChange = { cedula = it },
            label = { Text("Cédula del conductor") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = observaciones,
            onValueChange = { observaciones = it },
            label = { Text("Observaciones") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Botón para tomar foto
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (cameraPermission.status.isGranted) {
                    val uri = createImageFile()
                    imageUri = uri
                    takePictureLauncher.launch(uri)
                } else {
                    cameraPermission.launchPermissionRequest()
                }
            }
        ) {
            Text("Tomar Fotografía")
        }

        // Estado permiso cámara
        Text(
            text = "Permiso cámara: ${if (cameraPermission.status.isGranted) "Concedido" else "No concedido"}",
            modifier = Modifier.padding(vertical = 8.dp)
        )

        // Mostrar foto
        capturedBitmap?.let { bitmap ->
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Foto capturada",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .padding(bottom = 16.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Botón obtener ubicación
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (locationPermission.status.isGranted) {
                    val fusedLocationClient =
                        com.google.android.gms.location.LocationServices.getFusedLocationProviderClient(context)
                    fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                        if (location != null) {
                            ubicacionText = "Lat: ${location.latitude}, Lng: ${location.longitude}"
                        } else {
                            ubicacionText = "No se pudo obtener ubicación"
                        }
                    }
                } else {
                    locationPermission.launchPermissionRequest()
                }
            }
        ) {
            Text("Obtener Ubicación GPS")
        }

        // Estado permiso ubicación
        Text(
            text = "Permiso ubicación: ${if (locationPermission.status.isGranted) "Concedido" else "No concedido"}",
            modifier = Modifier.padding(vertical = 8.dp)
        )

        // Mostrar ubicación
        Text(text = ubicacionText, modifier = Modifier.padding(bottom = 16.dp))

        // Guardar accidente
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                vibrarTelefono(context)
                Toast.makeText(context, "Accidente guardado", Toast.LENGTH_SHORT).show()
                // Aquí se puede guardar en base de datos
            }
        ) {
            Text("Guardar Accidente")
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
