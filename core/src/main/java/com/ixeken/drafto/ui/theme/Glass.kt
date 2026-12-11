package com.ixeken.drafto.ui.theme

import android.app.ActivityManager
import android.content.Context
import android.os.PowerManager
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.LocalHazePerformanceMode
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials

/**
 * CompositionLocal que provee el [HazeState] global para compartir el efecto blur
 * en BottomSheets, Diálogos, TopBars y NavBar. Es `null` cuando el blur está desactivado.
 */
val LocalHazeState = compositionLocalOf<HazeState?> { null }

/**
 * CompositionLocal que provee si el efecto de desenfoque esmerilado está habilitado globalmente.
 */
val LocalDraftoBlurEnabled = compositionLocalOf { true }

/**
 * CompositionLocal que provee el perfil de calidad/rendimiento de blur activo en Drafto.
 */
val LocalDraftoBlurProfile = compositionLocalOf { DraftoBlurProfile.Default }

/**
 * CompositionLocal que provee si la descarga de previsualizaciones y favicons de internet está habilitada.
 * Se desacopla en un proveedor local para que las tarjetas de marcadores y componentes de visualización
 * supriman de inmediato las peticiones de red hacia imágenes y favicons externos sin requerir
 * recomposiciones pesadas ni consultar DataStore en cada elemento de lista.
 */
val LocalFetchWebMetadataEnabled = compositionLocalOf { true }

/**
 * CompositionLocal que provee el preset de material de vidrio activo para componentes esmerilados.
 */
val LocalDraftoGlassMaterial = compositionLocalOf { DraftoGlassMaterial.Default }

/**
 * Perfiles de calidad y rendimiento para el motor de desenfoque Haze 2.2.
 *
 * - [Auto]: Adapta dinámicamente entre [HazePerformanceMode.Balanced] y [HazePerformanceMode.Performance]
 *   según el modo de ahorro de energía, RAM del dispositivo o la preferencia de reducir animaciones.
 * - [Performance]: Prioriza FPS y menor consumo GPU/CPU (escala reducida y sin ruido shader).
 * - [Balanced]: Equilibrio recomendado entre nitidez visual y rendimiento.
 * - [Quality]: Máxima fidelidad y detalle sin submuestreo agresivo.
 */
enum class DraftoBlurProfile(val storageKey: String) {
    Auto("auto"),
    Performance("performance"),
    Balanced("balanced"),
    Quality("quality");

    /**
     * Resuelve el [HazePerformanceMode] de Haze 2.2 correspondiente a este perfil.
     * Evita [HazePerformanceMode.Adaptive] (deprecado en Haze 2.1+) y aplica heurísticas reales en [Auto].
     */
    fun resolvePerformanceMode(
        isReduceMotionEnabled: Boolean = false,
        isLowPowerOrLowRam: Boolean = false
    ): HazePerformanceMode = when (this) {
        Auto -> if (isReduceMotionEnabled || isLowPowerOrLowRam) {
            HazePerformanceMode.Performance
        } else {
            HazePerformanceMode.Balanced
        }
        Performance -> HazePerformanceMode.Performance
        Balanced -> HazePerformanceMode.Balanced
        Quality -> HazePerformanceMode.Quality
    }

    /**
     * Indica si el perfil resuelto debe operar en modo de ahorro máximo de shader (sin ruido adicional).
     */
    fun shouldDisableNoise(
        isReduceMotionEnabled: Boolean = false,
        isLowPowerOrLowRam: Boolean = false
    ): Boolean = resolvePerformanceMode(isReduceMotionEnabled, isLowPowerOrLowRam) == HazePerformanceMode.Performance

    companion object {
        val Default: DraftoBlurProfile = Auto

        fun fromStorageKey(key: String?): DraftoBlurProfile =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: Default

        /**
         * Evalúa condiciones del sistema (ahorro de batería o dispositivo de baja memoria)
         * para asistir al perfil [Auto].
         */
        fun isDeviceConstrained(context: Context): Boolean {
            val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            return (powerManager?.isPowerSaveMode == true) || (activityManager?.isLowRamDevice == true)
        }
    }
}

/**
 * Catálogo de materiales de vidrio esmerilado (Glassmorphism) para Drafto con Haze 2.2.
 * Permite alternar de manera inmediata entre diferentes niveles de transparencia y densidad.
 */
enum class DraftoGlassMaterial {
    UltraThin,   // Máxima transparencia y desenfoque sutil
    Thin,        // Equilibrio entre legibilidad, contraste y estética de vidrio
    Regular,     // Vidrio estándar con mayor densidad
    Thick,       // Vidrio grueso, ideal para paneles modales o fondos con mucho ruido visual
    UltraThick;  // Máxima opacidad con difuminado pronunciado

    companion object {
        /** Material predeterminado en todo el ecosistema Drafto */
        val Default: DraftoGlassMaterial = UltraThin
    }
}

/**
 * Convierte un [DraftoGlassMaterial] en su correspondiente [HazeBlurStyle] de Haze 2.2,
 * suprimiendo el pase de ruido shader cuando [disableNoise] está activo.
 */
@Composable
fun DraftoGlassMaterial.toHazeStyle(
    disableNoise: Boolean = false
): HazeBlurStyle {
    val baseStyle = when (this) {
        DraftoGlassMaterial.UltraThin -> HazeMaterials.ultraThin()
        DraftoGlassMaterial.Thin -> HazeMaterials.thin()
        DraftoGlassMaterial.Regular -> HazeMaterials.regular()
        DraftoGlassMaterial.Thick -> HazeMaterials.thick()
        DraftoGlassMaterial.UltraThick -> HazeMaterials.ultraThick()
    }
    return remember(this, baseStyle, disableNoise) {
        if (disableNoise) {
            baseStyle.then { noiseFactor(0f) }
        } else {
            baseStyle
        }
    }
}

/**
 * Modificador composable que aplica el efecto de superficie de cristal esmerilado Drafto
 * sobre cualquier elemento gráfico (botones, píldoras, tarjetas, barras de acción).
 *
 * Encapsula el recorte de forma, la evaluación condicional de blur mediante [LocalDraftoBlurEnabled],
 * la selección automática de entrada ([HazeInput.Backdrop] en la misma ventana o [HazeInput.Sources]
 * en ventanas modales/popup separadas) y la degradación a [fallbackColor] cuando el blur está deshabilitado.
 */
@Composable
fun Modifier.draftoGlass(
    shape: Shape = CircleShape,
    isBlurEnabled: Boolean = LocalDraftoBlurEnabled.current,
    hazeState: HazeState? = LocalHazeState.current,
    material: DraftoGlassMaterial = LocalDraftoGlassMaterial.current,
    surfaceColor: Color = DraftoTheme.colors.navBarSurfaceTranslucent,
    fallbackColor: Color = DraftoTheme.colors.cardSurface,
    useWindowBackdrop: Boolean = true
): Modifier {
    val shouldBlur = isBlurEnabled && hazeState != null
    val effectiveColor = if (shouldBlur) surfaceColor else fallbackColor
    val performanceMode = LocalHazePerformanceMode.current

    val blurModifier = if (shouldBlur) {
        val disableNoise = performanceMode == HazePerformanceMode.Performance
        val input = if (useWindowBackdrop) {
            HazeInput.Backdrop(hazeState!!)
        } else {
            HazeInput.Sources(hazeState!!)
        }
        Modifier.hazeBlur(
            input = input,
            style = material.toHazeStyle(disableNoise = disableNoise)
        )
    } else {
        Modifier
    }

    return this
        .clip(shape)
        .then(blurModifier)
        .background(effectiveColor)
}

/**
 * Crea un [HazeBlurStyle] con máscara progresiva vertical descendente (de 1f arriba a 0f abajo)
 * y máscara de gradiente de paradas para difuminar suavemente el borde inferior de las TopBars.
 * Suprime el ruido de shader por defecto para evitar parpadeos al scrollear texto debajo.
 */
@Composable
fun DraftoGlassMaterial.toProgressiveTopHazeStyle(
    startIntensity: Float = 1f,
    endIntensity: Float = 0f,
    fadeStartFraction: Float = 0.78f
): HazeBlurStyle {
    val baseStyle = toHazeStyle(disableNoise = true)
    return remember(this, baseStyle, startIntensity, endIntensity, fadeStartFraction) {
        baseStyle.then {
            progressive(
                HazeProgressive.verticalGradient(
                    startIntensity = startIntensity,
                    endIntensity = endIntensity
                )
            )
            mask(
                Brush.verticalGradient(
                    0.0f to Color.Black,
                    fadeStartFraction to Color.Black,
                    1.0f to Color.Transparent
                )
            )
        }
    }
}
