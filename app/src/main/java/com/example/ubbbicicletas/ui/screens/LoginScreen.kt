package com.example.ubbbicicletas.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ubbbicicletas.R
import com.example.ubbbicicletas.data.local.UserRole
import com.example.ubbbicicletas.ui.theme.UbbNavy
import com.example.ubbbicicletas.ui.theme.UbbSky

@Composable
fun LoginScreen(
    onLoginDemoRole: (UserRole) -> Unit,
    onLoginEmail: (String, (String) -> Unit) -> Unit,
    onRegisterStudent: (
        nombre: String,
        rut: String,
        carrera: String,
        anioIngreso: String,
        telefono: String,
        correoInstitucional: String,
        correoPersonal: String,
        campus: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit
) {
    var rutOrEmail by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var loginError by remember { mutableStateOf<String?>(null) }
    var showRegisterDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UbbNavy)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(72.dp))

            // Escudo oficial de la Universidad del Bío-Bío
            Image(
                painter = painterResource(id = R.drawable.ic_ubb_shield),
                contentDescription = "Escudo Universidad del Bío-Bío",
                contentScale = ContentScale.FillHeight,
                modifier = Modifier.height(98.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "UNIVERSIDAD DEL BÍO-BÍO",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                ),
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(84.dp))

            // Input RUT (estilo exacto app UBB: blanco limpio rectangular)
            UbbWhiteTextField(
                value = rutOrEmail,
                onValueChange = {
                    rutOrEmail = it
                    loginError = null
                },
                placeholder = "RUT",
                keyboardType = KeyboardType.Text
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Input Contraseña Intranet
            UbbWhiteTextField(
                value = password,
                onValueChange = {
                    password = it
                    loginError = null
                },
                placeholder = "Contraseña Intranet",
                keyboardType = KeyboardType.Password,
                isPassword = true,
                passwordVisible = passwordVisible,
                onTogglePassword = { passwordVisible = !passwordVisible }
            )

            if (loginError != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = loginError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFFFB4AB),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(42.dp))

            // Botón blanco centrado INGRESAR con texto azul UBB
            Button(
                onClick = {
                    if (rutOrEmail.isBlank()) {
                        loginError = "Ingresa tu RUT o correo institucional."
                    } else if (password.isBlank()) {
                        loginError = "Ingresa tu contraseña."
                    } else {
                        onLoginEmail(rutOrEmail) { err -> loginError = err }
                    }
                },
                modifier = Modifier
                    .width(190.dp)
                    .height(46.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = UbbNavy
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) {
                Text(
                    text = "INGRESAR",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Opciones discretas (registro y cuentas de prueba) sin romper el diseño UBB
            Text(
                text = "Crear cuenta de estudiante",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = Color.White.copy(alpha = 0.82f),
                modifier = Modifier
                    .clickable { showRegisterDialog = true }
                    .padding(vertical = 6.dp, horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Demo: ",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.55f)
                )
                Text(
                    text = "Estudiante",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = UbbSky,
                    modifier = Modifier
                        .clickable { onLoginDemoRole(UserRole.STUDENT) }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
                Text(
                    text = "·",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.45f)
                )
                Text(
                    text = "Guardia",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = UbbSky,
                    modifier = Modifier
                        .clickable { onLoginDemoRole(UserRole.GUARD) }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(32.dp))

            // Emblema oficial de la app BIKE UBB en la zona inferior
            Image(
                painter = painterResource(id = R.drawable.ic_bikeubb_logo_white),
                contentDescription = "BIKE UBB",
                modifier = Modifier
                    .padding(bottom = 24.dp)
                    .height(64.dp)
            )
        }
    }

    if (showRegisterDialog) {
        RegisterStudentDialog(
            onDismiss = { showRegisterDialog = false },
            onSubmit = { nombre, rut, carrera, anio, telefono, correoInst, correoPers, campus, onErr ->
                onRegisterStudent(
                    nombre, rut, carrera, anio, telefono, correoInst, correoPers, campus,
                    { showRegisterDialog = false },
                    onErr
                )
            }
        )
    }
}

@Composable
private fun UbbWhiteTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePassword: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .background(Color.White, RoundedCornerShape(2.dp))
            .padding(start = 12.dp, end = if (isPassword) 4.dp else 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = TextStyle(
                            color = Color(0xFF9EA6B2),
                            fontSize = 15.sp
                        )
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = Color(0xFF101828),
                        fontSize = 15.sp
                    ),
                    cursorBrush = SolidColor(UbbNavy),
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    visualTransformation = if (isPassword && !passwordVisible) {
                        PasswordVisualTransformation()
                    } else {
                        VisualTransformation.None
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (isPassword && onTogglePassword != null) {
                IconButton(
                    onClick = onTogglePassword,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = "Mostrar contraseña",
                        tint = Color(0xFF7B8794),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RegisterStudentDialog(
    onDismiss: () -> Unit,
    onSubmit: (
        nombre: String,
        rut: String,
        carrera: String,
        anioIngreso: String,
        telefono: String,
        correoInstitucional: String,
        correoPersonal: String,
        campus: String,
        onError: (String) -> Unit
    ) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var rut by remember { mutableStateOf("") }
    var carrera by remember { mutableStateOf("Ingeniería Civil en Informática") }
    var anioIngreso by remember { mutableStateOf("2025-1") }
    var telefono by remember { mutableStateOf("+56 9 ") }
    var correoInst by remember { mutableStateOf("") }
    var correoPers by remember { mutableStateOf("") }
    var campus by remember { mutableStateOf("Concepción") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registro de estudiante") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it; errorMsg = null },
                    label = { Text("Nombre completo *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rut,
                    onValueChange = { rut = it },
                    label = { Text("RUT") },
                    placeholder = { Text("20.123.456-7") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = carrera,
                    onValueChange = { carrera = it; errorMsg = null },
                    label = { Text("Carrera *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = anioIngreso,
                        onValueChange = { anioIngreso = it },
                        label = { Text("Ingreso") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = campus,
                        onValueChange = { campus = it },
                        label = { Text("Campus") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = correoInst,
                    onValueChange = { correoInst = it; errorMsg = null },
                    label = { Text("Correo institucional *") },
                    placeholder = { Text("usuario@alumnos.ubiobio.cl") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = telefono,
                    onValueChange = { telefono = it },
                    label = { Text("Teléfono") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = correoPers,
                    onValueChange = { correoPers = it },
                    label = { Text("Correo personal") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(
                        nombre, rut, carrera, anioIngreso, telefono, correoInst, correoPers, campus
                    ) { errorMsg = it }
                }
            ) {
                Text("Crear cuenta")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
