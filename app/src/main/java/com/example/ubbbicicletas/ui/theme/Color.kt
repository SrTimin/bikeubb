package com.example.ubbbicicletas.ui.theme

import androidx.compose.ui.graphics.Color

// Identidad institucional UBB: Azul Marino + Blanco + Celeste
val UbbNavy = Color(0xFF002D54)
val UbbNavyDeep = Color(0xFF001D38)
val UbbBlueMid = Color(0xFF155694)
val UbbSky = Color(0xFF3898EC)        // Celeste luminoso sobre fondo azul oscuro
val UbbSkyText = Color(0xFF1565C0)    // Celeste/azul medio legible sobre fondo blanco
val UbbSkySoft = Color(0xFFEAF4FD)    // Tinte celeste muy suave para superficies

// Estados semánticos discretos (solo para disponibilidad/alertas)
val StatusSuccess = Color(0xFF15803D)
val StatusSuccessSurface = Color(0xFFECF8F0)
val StatusWarning = Color(0xFFB45309)
val StatusWarningSurface = Color(0xFFFEF6E7)
val StatusDanger = Color(0xFFB91C1C)
val StatusDangerSurface = Color(0xFFFDF0F0)

// Superficies modo claro institucional UBB
val LightBackground = Color(0xFFF4F7FA)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceSubtle = Color(0xFFEAF0F7)
val LightBorder = Color(0xFFD6E0EC)
val LightTextPrimary = Color(0xFF0F1B29)
val LightTextSecondary = Color(0xFF4F6074)

fun resolveVehicleColorSwatch(colorName: String): Color {
    val c = colorName.lowercase()
    return when {
        c.contains("azul") -> Color(0xFF1D4ED8)
        c.contains("celeste") -> UbbSky
        c.contains("rojo") || c.contains("carmes") -> Color(0xFFDC2626)
        c.contains("verde") -> Color(0xFF15803D)
        c.contains("amarill") || c.contains("dorad") -> Color(0xFFEAB308)
        c.contains("naranj") -> Color(0xFFEA580C)
        c.contains("negro") || c.contains("mate") -> Color(0xFF1F2937)
        c.contains("blanco") -> Color(0xFFE5E7EB)
        c.contains("gris") || c.contains("plata") || c.contains("grafito") -> Color(0xFF64748B)
        c.contains("morad") || c.contains("violet") -> Color(0xFF7C3AED)
        else -> UbbBlueMid
    }
}
