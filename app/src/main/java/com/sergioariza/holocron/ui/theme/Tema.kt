package com.sergioariza.holocron.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sergioariza.holocron.R

// paleta rojo pastel
val RojoPastel = Color(0xFFF28B82)
val RojoPastelSuave = Color(0xFFF8B4AE)
val RojoPastelClaro = Color(0xFFFDE3E0)
val RojoProfundo = Color(0xFFB3443C)
val RojoOscuro = Color(0xFF4A1714)
val FondoCrema = Color(0xFFFFF7F5)
val TextoPrincipal = Color(0xFF3B2A2A)
val TextoSecundario = Color(0xFF7A5F5C)

// degradado que usan los encabezados de las pantallas
val DegradadoEncabezado = Brush.linearGradient(listOf(RojoPastel, RojoPastelSuave))

private val esquemaRojoPastel = lightColorScheme(
    primary = RojoPastel,
    onPrimary = RojoOscuro,
    primaryContainer = RojoPastelClaro,
    onPrimaryContainer = RojoOscuro,
    secondary = RojoProfundo,
    onSecondary = Color.White,
    background = FondoCrema,
    onBackground = TextoPrincipal,
    surface = Color.White,
    onSurface = TextoPrincipal,
    surfaceVariant = RojoPastelClaro,
    onSurfaceVariant = TextoSecundario,
    outline = RojoPastelSuave,
    error = Color(0xFFC62828),
    onError = Color.White
)

// fuente poppins guardada en res/font
val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold)
)

private val tipografia = Typography(
    headlineLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 40.sp),
    headlineMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 34.sp),
    titleLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 24.sp),
    titleSmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 16.sp)
)

private val formas = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun HolocronTema(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = esquemaRojoPastel,
        typography = tipografia,
        shapes = formas,
        content = content
    )
}
