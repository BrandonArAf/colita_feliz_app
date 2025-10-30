package com.example.colitafeliz.ui.register_dog

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.colitafeliz.util.CameraManager
import com.example.colitafeliz.viewmodel.RegisterDogViewModel

@Composable
fun RegisterDogScreen(nav: NavController, vm: RegisterDogViewModel = viewModel()) {
    val ui = vm.ui.collectAsState().value
    var showDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val imageCapture = remember { ImageCapture.Builder().build() }
    val cameraManager = remember { CameraManager(context) }
    var hasCamPermission by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        hasCamPermission = it
    }

    // New state to control camera visibility
    var showCamera by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(Unit) {
        val permission = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        hasCamPermission = permission == PackageManager.PERMISSION_GRANTED
        if (!hasCamPermission) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    if (showCamera) {
        Box(modifier = Modifier.fillMaxSize()) {
            CameraView(imageCapture, lifecycleOwner, cameraManager)
            // Button to close the camera
            IconButton(
                onClick = { showCamera = false },
                modifier = Modifier.align(Alignment.TopStart).padding(16.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Cerrar cámara", tint = Color.White)
            }
            // Button to take the photo
            IconButton(
                onClick = {
                    cameraManager.takePhoto(imageCapture, onImageCaptured = {
                        vm.onChange(avatarUri = it)
                        showCamera = false // Close camera after photo is taken
                    }) {}
                },
                modifier = Modifier.align(Alignment.BottomCenter).padding(32.dp)
            ) {
                Icon(Icons.Filled.CameraAlt, contentDescription = "Tomar Foto", tint = Color.White, modifier = Modifier.size(48.dp))
            }
        }
    } else {
        Scaffold(containerColor = Color.Transparent) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(24.dp)
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Registrar Perro", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

                // Image Box
                Box(
                    modifier = Modifier
                        .size(180.dp) // Reduced size
                        .background(Color.LightGray, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (ui.avatarUri != null) {
                        AsyncImage(model = ui.avatarUri, contentDescription = "Foto de la mascota", modifier = Modifier.fillMaxSize())
                    } else {
                        Icon(Icons.Filled.CameraAlt, contentDescription = "Cámara", modifier = Modifier.size(100.dp), tint = Color.Gray)
                    }
                }

                // Fields
                OutlinedTextField(ui.name, { vm.onChange(name = it) }, label = { Text("Nombre") }, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }))
                OutlinedTextField(ui.breed, { vm.onChange(breed = it) }, label = { Text("Raza") }, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }))
                OutlinedTextField(ui.ageYears, { vm.onChange(ageYears = it) }, label = { Text("Edad (años)") }, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next, keyboardType = KeyboardType.Number), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }))
                OutlinedTextField(ui.owner, { vm.onChange(owner = it) }, label = { Text("Propietario") }, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done), keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }))
                if (ui.error != null) Text(ui.error, color = MaterialTheme.colorScheme.error)

                // Photo Buttons
                val openCamera = {
                    if (hasCamPermission) {
                        showCamera = true
                    } else {
                        launcher.launch(Manifest.permission.CAMERA)
                    }
                }

                if (ui.avatarUri != null) {
                    TextButton(onClick = openCamera) {
                        Text("Tomar otra foto")
                    }
                } else {
                    Button(
                        onClick = openCamera,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Tomar fotografía")
                    }
                }

                // Save Button
                Button(
                    onClick = { vm.submit() },
                    enabled = !ui.isLoading && ui.avatarUri != null,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(if (ui.isLoading) "Guardando..." else "Guardar")
                }
            }
        }
    }


    LaunchedEffect(ui.done) {
        if (ui.done) showDialog = true
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { /* Do nothing, force user to accept */ },
            title = { Text("¡Éxito!") },
            text = {
                Text(buildAnnotatedString {
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(ui.name)
                    }
                    append(" ha sido registrado correctamente ✅")
                })
            },
            confirmButton = {
                TextButton(onClick = {
                    showDialog = false
                    vm.acknowledgeDone()
                    nav.popBackStack()
                }) { Text("Aceptar") }
            }
        )
    }
}

@Composable
private fun CameraView(imageCapture: ImageCapture, lifecycleOwner: LifecycleOwner, cameraManager: CameraManager) {
    val context = LocalContext.current
    val previewView = remember { PreviewView(context) }
    LaunchedEffect(Unit) {
        val cameraProvider = cameraManager.getCameraProvider()
        val preview = androidx.camera.core.Preview.Builder().build()
        preview.setSurfaceProvider(previewView.surfaceProvider)
        try {
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(lifecycleOwner, CameraManager.LENS_FACING, preview, imageCapture)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    AndroidView({ previewView }, modifier = Modifier.fillMaxSize())
}
