package com.tablas.app

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Bundle
import android.util.Base64
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import com.tablas.R
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// ---------------------------------------------------------------------------
// ¡A Multiplicar! — app de tablas para un niño de 7 años.
// Idea central: entender la lógica, no solo memorizar.
//   a × b  =  a sumado b veces  =  a + a + ... (b veces)
// Sin anuncios, sin compras y sin cuentas. La voz de Dian (API de Gemini)
// es opcional: sin llave o sin internet, la app funciona igual en local.
// ---------------------------------------------------------------------------

// Dirección de arte v2.3.0 «Edición Calabozo» (rediseño Dungeons de Gemini,
// adaptado a vertical): obsidiana y basalto, pergamino rúnico legible,
// fósforo CRT, esmeralda, oro, furia y carmesí de jefe. Botones voxel con
// bisel y sombra dura; paneles de piedra y pergamino, sin blur en vivo
// (Android 12 del realme): el «cristal» sigue siendo la escena borrosa
// pre-renderizada tras el pergamino.
private val Obsidiana = Color(0xFF0B0E14)
private val Abismo = Color(0xFF06080C)
private val Basalto = Color(0xFF171C25)
private val Pizarra = Color(0xFF222936)
private val Piedra = Color(0xFF2F394A)
private val PiedraClara = Color(0xFF445269)
private val BordePiedra = Color(0xFF556680)
private val SombraDura = Color(0xFF05070A)
private val Pergamino = Color(0xFFF4EAD2)
private val PergaminoSombra = Color(0xFFD8C49C)
private val Fosforo = Color(0xFF48E5C2)
private val FosforoBrillo = Color(0xFF8AFFDF)
private val Esmeralda = Color(0xFF22C583)
private val EsmeraldaOsc = Color(0xFF11754C)
private val Oro = Color(0xFFFFC82E)
private val OroLuz = Color(0xFFFFF0A8)
private val Furia = Color(0xFFFF5722)
private val FuriaLuz = Color(0xFFFFAA75)
private val JefeRojo = Color(0xFFD93848)
private val JefeOsc = Color(0xFF72131D)
private val JefeLag = Color(0xFFFFE5A3)
private val ParryAzul = Color(0xFF48D1FF)
private val ParryOsc = Color(0xFF0E6F99)
// Colores pedagógicos de «a sumado b veces»: a celeste, b rosa. Sobre
// pergamino se usan las variantes oscuras para que se lean bien.
private val MultA = Color(0xFF57C4FF)
private val MultAOsc = Color(0xFF0E6F99)
private val MultB = Color(0xFFFF7CA8)
private val MultBOsc = Color(0xFFC2185B)

// Alias históricos remapeados a la paleta del calabozo: todas las
// pantallas heredan el rediseño sin perder legibilidad.
private val Cacao = Color(0xFF221712)
private val CacaoOscuro = SombraDura
private val CremaCRT = Color(0xFFEFE3C8)
private val Papel = Pergamino
private val RojoCorbata = Color(0xFFD62828)
private val DoradoChispa = Oro
private val VerdeTaller = EsmeraldaOsc
private val AzulCRT = ParryOsc
private val PizarraCRT = Basalto
private val Ink = Cacao
private val Cream = Papel
private val SoftBlue = Fosforo
private val Blue = MultAOsc
private val Amber = Oro
private val Orange = Color(0xFFD96C27)
private val Green = EsmeraldaOsc
private val Pink = MultBOsc
private val Purple = Color(0xFF7B3FA0)
private val RedSoft = JefeRojo

private val TableColors = listOf(
    Color(0xFF1E8A5A), Color(0xFFD96C27), Color(0xFF2E7FB8), Color(0xFF0F8A7D),
    Color(0xFF3E7CB1), Color(0xFFB8860B), Color(0xFF7B3FA0), Color(0xFFC24A24),
    Color(0xFFA86F00)
)

private fun objetoLugar(table: Int): String = when (table) {
    2 -> "✨"; 3 -> "🧺"; 4 -> "🏰"; 5 -> "⭐"; 6 -> "🚠"
    7 -> "🌴"; 8 -> "💡"; 9 -> "💎"; else -> "👑"
}

private fun tableColor(table: Int): Color = TableColors[(table - 2).coerceIn(0, TableColors.lastIndex)]

// ------------------------- Reino de los Números ----------------------------
// Dian es el guardián de la Multiplicación y su pantalla se apagó por
// zonas: cada lugar guarda una chispa de luz que se enciende al completar
// la misión de su tabla.

private data class Lugar(
    val table: Int,
    val nombre: String,
    val emoji: String,
    val mision: String,
    val fondo: Int,
    val fondoBlur: Int,
    val lore: String,
    val tono: String,
    val enemigo: String,
    val enemigoEmoji: String,
    val subtitulo: String = "",
    val jefeTitulo: String = "",
    val hpBase: Int = 260,
    val colorA: Color = Esmeralda,
    val colorB: Color = EsmeraldaOsc
)

private val Lugares = listOf(
    Lugar(
        2, "Bosque de los Dúos", "🌲",
        "Forja de los Pares",
        R.drawable.escena_bosque, R.drawable.escena_bosque_blur,
        "Shhh… en el Bosque de los Dúos las luciérnagas vuelan de dos en dos. " +
            "Si cuentas bien, ¡encenderán la primera chispa!",
        "misterioso y susurrante, como contando un secreto mágico",
        "Búho de Piedra Rúnica", "🦉", "Senda de los Pinos Gemelos", "Guardián del Bosque", 260, Color(0xFF2EB872), Color(0xFF145338)
    ),
    Lugar(
        3, "Aldea de las Tres Casas", "🏡",
        "Linternas de a Tres",
        R.drawable.escena_aldea, R.drawable.escena_aldea_blur,
        "¡Bienvenido a la Aldea de las Tres Casas! En el mercadito todo se vende " +
            "de tres en tres. Ayúdame a contar, campeón.",
        "cálido y alegre, como un vecino amable del mercado",
        "Golem de Farol", "🏮", "Mercado de Faroles", "Vigilante del Mercado", 320, Color(0xFFF08A4B), Color(0xFF8F3D16)
    ),
    Lugar(
        4, "Puente de las Cuatro Torres", "🏰",
        "Escudos Cuádruples",
        R.drawable.escena_puente, R.drawable.escena_puente_blur,
        "Este puente lleva al castillo, y sus torres se cuentan de cuatro en cuatro. " +
            "¡Crucemos con valentía, campeón!",
        "valiente y aventurero, como un caballero amable",
        "Caballero del Puente", "🏰", "Fortaleza del Río", "Custodio de las Torres", 380, Color(0xFF4EA8DE), Color(0xFF1E4F7A)
    ),
    Lugar(
        5, "Playa de las Cinco Estrellas", "⭐",
        "Estrellas del Faro",
        R.drawable.escena_playa, R.drawable.escena_playa_blur,
        "¡Qué bonita playa! Las estrellas de mar llegan de cinco en cinco con las olas. " +
            "Vamos a juntarlas todas.",
        "alegre y soleado, relajado como un día de playa",
        "Cangrejo de Obsidiana", "🦀", "Faro de Turquesa", "Rey de la Marea", 440, Color(0xFF2EC4B6), Color(0xFF0F6E68)
    ),
    Lugar(
        6, "Montaña de los Seis Picos", "🏔️",
        "Cristales de Seis Puntas",
        R.drawable.escena_montana, R.drawable.escena_montana_blur,
        "¡Brrr, qué frío en la Montaña de los Seis Picos! El teleférico sube contando " +
            "de seis en seis. ¡Agárrate fuerte!",
        "fresco y aventurero, con mucha emoción",
        "Yeti de Cristal", "🏔️", "Cumbre del Teleférico", "Coloso de la Nieve", 500, Color(0xFF8ECAE6), Color(0xFF2B5D82)
    ),
    Lugar(
        7, "Desierto de las Siete Dunas", "🏜️",
        "Sellos de la Pirámide",
        R.drawable.escena_desierto, R.drawable.escena_desierto_blur,
        "En el Desierto de las Siete Dunas hay un oasis escondido. " +
            "Las dunas se cuentan de siete en siete… ¿lo encontraremos?",
        "tranquilo y mágico, como contando un cuento del desierto",
        "Faraón de Arenisca", "🏜️", "Oasis de la Pirámide", "Guardia del Oasis", 560, Color(0xFFF4B942), Color(0xFF9C620E)
    ),
    Lugar(
        8, "Ciudad de las Ocho Luces", "🌃",
        "Circuitos del Ocho",
        R.drawable.escena_ciudad, R.drawable.escena_ciudad_blur,
        "¡Mira la Ciudad de las Ocho Luces! Cuando cae la noche, las luces se encienden " +
            "de ocho en ocho. ¡A iluminarla, campeón!",
        "emocionante y con energía, como una noche de fiesta en la ciudad",
        "Autómata de Neón", "🌆", "Rascacielos de Neón", "Centinela Nocturno", 620, Color(0xFFC77DFF), Color(0xFF5A189A)
    ),
    Lugar(
        9, "Volcán de los Nueve Ríos", "🌋",
        "Brasas del Nueve",
        R.drawable.escena_volcan, R.drawable.escena_volcan_blur,
        "El Volcán de los Nueve Ríos guarda cristales que brillan de nueve en nueve. " +
            "No da miedo, campeón: ¡es una aventura!",
        "épico y valiente, emocionante pero sin dar miedo",
        "Dragón de Magma Manso", "🌋", "Caverna de Cristales", "Señor de los Cristales", 680, Color(0xFFFF6B35), Color(0xFF8F1D0E)
    ),
    Lugar(
        10, "Reino del Diez", "👑",
        "Corona de los Dieces",
        R.drawable.escena_reino, R.drawable.escena_reino_blur,
        "¡Llegamos al Reino del Diez, el lugar más majestuoso de todos! " +
            "Aquí te espera el jefe final con todas las tablas revueltas.",
        "majestuoso y épico, como un heraldo real anunciando a un héroe",
        "Guardián Solar del Diez", "👑", "Palacio del Atardecer", "Campeón del Reino", 760, Color(0xFFFFD60A), Color(0xFFA86400)
    )
)

private fun lugarDe(table: Int): Lugar = Lugares.first { it.table == table }

// ----------------------------- Sonidos suaves ------------------------------

private object Sounds {
    @Volatile var enabled: Boolean = true
    private fun playNotes(notes: List<Pair<Double, Int>>) {
        if (!enabled) return
        Thread {
            try {
                val sampleRate = 44100
                val totalMs = notes.sumOf { it.second }
                val totalSamples = sampleRate * totalMs / 1000
                val buffer = ShortArray(totalSamples)
                var pos = 0
                for ((freq, ms) in notes) {
                    val count = sampleRate * ms / 1000
                    for (i in 0 until count) {
                        if (pos >= totalSamples) break
                        val t = i.toDouble() / sampleRate
                        val envelope = sin(PI * i / count.coerceAtLeast(1))
                        val sample = (sin(2 * PI * freq * t) + 0.35 * sin(4 * PI * freq * t)) * envelope * 0.28
                        buffer[pos++] = (sample * Short.MAX_VALUE).toInt().toShort()
                    }
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(buffer, 0, buffer.size)
                track.play()
                Thread.sleep(totalMs.toLong() + 80)
                track.release()
            } catch (_: Exception) {
                // Si el sonido falla, la app sigue igual de alegre en silencio.
            }
        }.start()
    }

    fun correct() = playNotes(listOf(659.25 to 130, 880.0 to 200))
    fun wrong() = playNotes(listOf(329.63 to 180, 261.63 to 240))
    fun tap() = playNotes(listOf(523.25 to 70))
    fun fanfare() = playNotes(
        listOf(
            523.25 to 140, 659.25 to 140, 783.99 to 140,
            1046.5 to 220, 783.99 to 120, 1046.5 to 380
        )
    )
    fun hint() = playNotes(listOf(783.99 to 110, 1046.5 to 170))
    fun pop() = playNotes(listOf(392.0 to 60, 587.33 to 90))
    fun star() = playNotes(listOf(1318.5 to 120, 1567.98 to 200))
    fun hit() = playNotes(listOf(392.0 to 70, 196.0 to 160, 880.0 to 120))
    fun block() = playNotes(listOf(220.0 to 120, 220.0 to 160))

    // --- Sonidos del calabozo (portados del motor-audio de Gemini) ---
    // Mezcla tonos con ruido filtrado a mano: piedra, espada, clang.
    private fun playFx(
        durMs: Int,
        tones: List<Triple<Double, Int, Double>>, // frec, inicio ms, volumen
        noiseVol: Double = 0.0,
        noiseSmooth: Double = 0.25
    ) {
        if (!enabled) return
        Thread {
            try {
                val sampleRate = 44100
                val totalSamples = sampleRate * durMs / 1000
                val buffer = ShortArray(totalSamples)
                var smoothed = 0.0
                for (i in 0 until totalSamples) {
                    val ms = i * 1000 / sampleRate
                    var sample = 0.0
                    for ((freq, startMs, vol) in tones) {
                        if (ms >= startMs) {
                            val t = (ms - startMs) / 1000.0
                            val decay = kotlin.math.exp(-t * 9.0)
                            sample += sin(2 * PI * freq * t) * decay * vol
                            sample += sin(4 * PI * freq * t) * decay * vol * 0.3
                        }
                    }
                    if (noiseVol > 0) {
                        val raw = Random.nextDouble(-1.0, 1.0)
                        smoothed += noiseSmooth * (raw - smoothed)
                        val env = sin(PI * i / totalSamples.coerceAtLeast(1))
                        sample += smoothed * env * noiseVol
                    }
                    buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.8)
                        .toInt().toShort()
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(buffer, 0, buffer.size)
                track.play()
                Thread.sleep(durMs.toLong() + 80)
                track.release()
            } catch (_: Exception) {
                // Silencio amable si el audio falla.
            }
        }.start()
    }

    /** Clic de bloque de piedra tallada. */
    fun piedra() = playFx(110, listOf(Triple(165.0, 0, 0.35), Triple(92.0, 10, 0.3)),
        noiseVol = 0.35, noiseSmooth = 0.18)

    /** Tajo de espada rúnica (crítico = más brillo y golpe grave). */
    fun espada(critico: Boolean = false) = playFx(
        if (critico) 420 else 300,
        listOf(
            Triple(if (critico) 220.0 else 180.0, 0, 0.4),
            Triple(if (critico) 660.0 else 440.0, 20, 0.22),
            Triple(88.0, 0, if (critico) 0.5 else 0.25)
        ),
        noiseVol = if (critico) 0.7 else 0.5, noiseSmooth = 0.55
    )

    /** ¡CLANG! Parry perfecto estilo Sekiro. */
    fun parryClang() = playFx(
        620,
        listOf(
            Triple(987.0, 0, 0.42), Triple(1480.0, 0, 0.34),
            Triple(2217.0, 0, 0.18), Triple(740.0, 30, 0.2)
        ),
        noiseVol = 0.4, noiseSmooth = 0.8
    )

    fun esquiva() = playFx(260, listOf(Triple(320.0, 0, 0.25), Triple(180.0, 60, 0.2)),
        noiseVol = 0.4, noiseSmooth = 0.3)

    fun posturaRota() = playFx(
        560,
        listOf(Triple(110.0, 0, 0.5), Triple(587.0, 30, 0.3), Triple(880.0, 80, 0.3)),
        noiseVol = 0.45, noiseSmooth = 0.4
    )

    fun remate() = playFx(
        700,
        listOf(
            Triple(90.0, 0, 0.6), Triple(440.0, 40, 0.3),
            Triple(880.0, 160, 0.32), Triple(1318.0, 240, 0.22)
        ),
        noiseVol = 0.6, noiseSmooth = 0.35
    )

    fun furia() = playFx(
        650,
        listOf(Triple(65.0, 0, 0.55), Triple(130.0, 50, 0.35), Triple(196.0, 120, 0.3)),
        noiseVol = 0.4, noiseSmooth = 0.15
    )

    fun estus() = playNotes(listOf(440.0 to 130, 660.0 to 150, 880.0 to 240))

    fun telegrafo() = playNotes(listOf(540.0 to 120, 720.0 to 140))

    fun rescate() = playNotes(listOf(523.25 to 160, 659.25 to 160, 783.99 to 320))

    fun cofre() = playFx(
        750,
        listOf(
            Triple(523.0, 0, 0.3), Triple(659.0, 90, 0.3),
            Triple(784.0, 180, 0.3), Triple(1046.0, 270, 0.34)
        ),
        noiseVol = 0.18, noiseSmooth = 0.7
    )

    /** Nota al contar cada grupo de puntitos, sube por la escala. */
    fun contar(indice: Int) {
        val escala = listOf(261.63, 293.66, 329.63, 349.23, 392.0, 440.0, 493.88, 523.25, 587.33, 659.25)
        playNotes(listOf(escala[indice % escala.size] to 150))
    }
}

// ------------------------------ Progreso -----------------------------------

private class Progress(context: Context) {
    private val prefs = context.getSharedPreferences("tablas", Context.MODE_PRIVATE)

    fun bestStars(table: Int?): Int =
        prefs.getInt(if (table == null) "best_reto" else "best_$table", 0)

    fun saveStars(table: Int?, stars: Int) {
        val key = if (table == null) "best_reto" else "best_$table"
        if (stars > prefs.getInt(key, 0)) prefs.edit().putInt(key, stars).apply()
    }

    fun totalStars(): Int =
        (2..10).sumOf { bestStars(it) } + bestStars(null)

    // Chispas de luz: un lugar se enciende al completar su misión.
    // Migra solo: si ya tenía estrellitas de versiones anteriores, cuenta.
    fun chispaEncendida(table: Int): Boolean =
        prefs.getBoolean("chispa_$table", false) || bestStars(table) > 0

    fun encenderChispa(table: Int) {
        prefs.edit().putBoolean("chispa_$table", true).apply()
    }

    fun totalChispas(): Int = (2..10).count { chispaEncendida(it) }

    // La batalla del jefe se desbloquea DESPUÉS de completar la misión
    // del lugar. Migra solo: estrellitas previas cuentan como misión hecha.
    fun misionCompletada(table: Int): Boolean =
        prefs.getBoolean("mision_$table", false) || bestStars(table) > 0

    fun completarMision(table: Int) {
        prefs.edit().putBoolean("mision_$table", true).apply()
        encenderChispa(table)
    }

    var introVista: Boolean
        get() = prefs.getBoolean("intro_vista", false)
        set(value) = prefs.edit().putBoolean("intro_vista", value).apply()

    // Llave de Gemini: la pega un adulto en Ajustes y vive solo en el
    // teléfono. Nunca va escrita en el código ni en el repo.
    var geminiApiKey: String
        get() = prefs.getString("gemini_api_key", "") ?: ""
        set(value) = prefs.edit().putString("gemini_api_key", value.trim()).apply()

    var soundEnabled: Boolean
        get() = prefs.getBoolean("sound_enabled", true)
        set(value) = prefs.edit().putBoolean("sound_enabled", value).apply()

    var modoHeroe: Boolean
        get() = prefs.getBoolean("modo_heroe", false)
        set(value) = prefs.edit().putBoolean("modo_heroe", value).apply()

    var voiceEnabled: Boolean
        get() = prefs.getBoolean("voice_enabled", true)
        set(value) = prefs.edit().putBoolean("voice_enabled", value).apply()

    // Coronas del botín: una por cada chispa encendida (máx. 9), como en
    // el rediseño. Desbloquean las skins de espada/escudo de Dian.
    fun coronas(): Int = totalChispas()

    var skinEquipada: String
        get() = prefs.getString("skin_equipada", "fosforo") ?: "fosforo"
        set(value) = prefs.edit().putString("skin_equipada", value).apply()

    /**
     * Reiniciar el juego (pedido de Diego, solo adultos): borra progreso,
     * estrellitas, chispas, coronas (derivan de las chispas), misión,
     * intro vista y skin equipada. NO toca la llave de Gemini ni el
     * interruptor de voz: esas dos claves ni se nombran aquí.
     */
    fun reiniciarJuego() {
        val editor = prefs.edit()
        for (table in 2..10) {
            editor.remove("best_$table")
            editor.remove("chispa_$table")
            editor.remove("mision_$table")
        }
        editor.remove("best_reto")
        editor.remove("intro_vista")
        editor.remove("skin_equipada")
        editor.apply()
    }
}

// ------------------------- Botín: skins de Dian ----------------------------
// Las coronas desbloquean 4 apariencias de espada/escudo rúnico.

private data class Skin(
    val id: String,
    val nombre: String,
    val desc: String,
    val coronasReq: Int,
    val hoja: Color,
    val brillo: Color,
    val escudo: Color
)

private val Skins = listOf(
    Skin(
        "fosforo", "Hierro y Fósforo", "Tu hoja inicial encendida por la amistad.",
        0, Fosforo, Color(0xFFB8FFF0), Color(0xFF38A38C)
    ),
    Skin(
        "esmeralda", "Filo Esmeralda", "Tallada en los bosques del Dos y el Cinco.",
        2, Esmeralda, Color(0xFFA6FFD9), Color(0xFF178759)
    ),
    Skin(
        "solar", "Hoja de Oro Solar", "Forjada con coronas del desierto y el diez.",
        5, Oro, Color(0xFFFFF5B8), Color(0xFFC48400)
    ),
    Skin(
        "neon", "Obsidiana Neón", "Leyenda secreta de la Ciudad de las Ocho Luces.",
        8, Color(0xFFD957FF), Color(0xFF6EF7FF), Color(0xFF8F21B8)
    )
)

private fun skinDe(progress: Progress): Skin =
    Skins.firstOrNull { it.id == progress.skinEquipada } ?: Skins[0]

// --------------------------- Voz de Dian (Gemini) --------------------------
// Frases cortas en momentos clave, con tono emotivo según el lugar.
// Para que Dian empiece a hablar casi al instante:
//   * las frases del momento siguiente se precargan mientras el niño juega,
//   * el audio se cachea en memoria Y en disco (entre sesiones suena ya),
//   * la cola nunca descarta el diálogo nuevo: espera su turno cortito.
// Sin llave, sin internet o con cuota agotada, no pasa nada: la app sigue
// con sus sonidos y el globo de texto, sin errores para el niño.

private object DianVoice {
    data class Line(val phrase: String, val tone: String = "alegre y cálido")

    private val memCache = HashMap<String, ByteArray>()
    private val queue = ArrayDeque<Line>()
    private val inFlight = HashSet<String>()
    @Volatile private var workerRunning = false
    @Volatile private var epoch = 0
    @Volatile private var currentTrack: AudioTrack? = null
    private val fetchGate = java.util.concurrent.Semaphore(2)
    @Volatile private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private fun cacheKey(line: Line): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("${line.tone}|${line.phrase}".toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun speak(progress: Progress, phrase: String, tone: String = "alegre y cálido") {
        if (!progress.voiceEnabled || progress.geminiApiKey.isBlank()) return
        val line = Line(phrase, tone)
        synchronized(queue) {
            if (queue.any { it.phrase == phrase }) return
            queue.addLast(line)
            // Cola cortita: si algo se acumula, se va lo más viejo.
            while (queue.size > 2) queue.removeFirst()
            startWorkerLocked(progress)
        }
    }

    /** Diálogo importante (felicitar/animar): limpia la cola y habla ya. */
    fun speakNow(progress: Progress, phrase: String, tone: String = "alegre y cálido") {
        if (!progress.voiceEnabled || progress.geminiApiKey.isBlank()) return
        // Interrumpe lo que Dian esté diciendo/pidiendo: la felicitación
        // nunca espera detrás de la pregunta anterior.
        epoch++
        try { currentTrack?.pause(); currentTrack?.flush(); currentTrack?.stop() } catch (_: Exception) {}
        synchronized(queue) {
            queue.clear()
            queue.addLast(Line(phrase, tone))
            startWorkerLocked(progress)
        }
    }

    /** Precarga frases en segundo plano para que suenen al instante. */
    fun preload(progress: Progress, lines: List<Line>) {
        if (!progress.voiceEnabled || progress.geminiApiKey.isBlank()) return
        val key = progress.geminiApiKey
        Thread {
            for (line in lines) {
                try {
                    // Máx. 2 peticiones a la vez: cuidar cuota y red.
                    fetchGate.acquire()
                    try { loadOrFetch(key, line) } finally { fetchGate.release() }
                } catch (_: Exception) {
                    // Precargar es un extra: si falla, se pide al hablar.
                }
            }
        }.start()
    }

    private fun startWorkerLocked(progress: Progress) {
        if (workerRunning) return
        workerRunning = true
        val key = progress.geminiApiKey
        Thread {
            while (true) {
                val line = synchronized(queue) {
                    if (queue.isEmpty()) {
                        workerRunning = false
                        null
                    } else {
                        queue.removeFirst()
                    }
                } ?: break
                val myEpoch = epoch
                try {
                    val pcm = loadOrFetch(key, line)
                    if (pcm != null && myEpoch == epoch) playPcm(pcm, myEpoch)
                } catch (_: Exception) {
                    // Respaldo silencioso: sonidos y globo siguen como siempre.
                }
            }
        }.start()
    }

    private fun loadOrFetch(apiKey: String, line: Line): ByteArray? {
        val id = cacheKey(line)
        synchronized(memCache) { memCache[id]?.let { return it } }
        readDisk(id)?.let { pcm ->
            synchronized(memCache) { memCache[id] = pcm }
            return pcm
        }
        val alreadyComing = synchronized(inFlight) {
            if (id in inFlight) true else { inFlight.add(id); false }
        }
        if (alreadyComing) {
            // Ya viene en camino (precarga): esperar sin bloquear y usar la caché.
            var waited = 0
            while (synchronized(inFlight) { id in inFlight } && waited < 15000) {
                Thread.sleep(120)
                waited += 120
            }
            synchronized(memCache) { memCache[id]?.let { return it } }
            readDisk(id)?.let { return it }
            // La precarga falló o tardó demasiado: pedirlo aquí mismo
            // en vez de perder la frase en silencio.
            val retry = synchronized(inFlight) {
                if (id in inFlight) false else { inFlight.add(id); true }
            }
            if (!retry) return null
            try {
                val pcm = fetchPcm(apiKey, line) ?: return null
                synchronized(memCache) { memCache[id] = pcm }
                writeDisk(id, pcm)
                return pcm
            } finally {
                synchronized(inFlight) { inFlight.remove(id) }
            }
        }
        try {
            val pcm = fetchPcm(apiKey, line) ?: return null
            synchronized(memCache) { memCache[id] = pcm }
            writeDisk(id, pcm)
            return pcm
        } finally {
            synchronized(inFlight) { inFlight.remove(id) }
        }
    }

    private fun cacheDir(): File? {
        val ctx = appContext ?: return null
        return File(ctx.cacheDir, "voz-dian").apply { mkdirs() }
    }

    private fun readDisk(id: String): ByteArray? = try {
        val file = cacheDir()?.let { File(it, "$id.pcm") }
        if (file != null && file.exists() && file.length() > 0) file.readBytes() else null
    } catch (_: Exception) {
        null
    }

    private fun writeDisk(id: String, pcm: ByteArray) {
        try {
            val dir = cacheDir() ?: return
            File(dir, "$id.pcm").writeBytes(pcm)
            // Tope amable: se quedan las ~120 frases más recientes.
            val files = dir.listFiles()?.sortedBy { it.lastModified() } ?: return
            if (files.size > 120) {
                files.take(files.size - 120).forEach { it.delete() }
            }
        } catch (_: Exception) {
            // Sin caché en disco la voz igual funciona.
        }
    }

    private fun fetchPcm(apiKey: String, line: Line): ByteArray? {
        val prompt = "Di con voz de maestro para un niño de 7 años, en español de México, " +
            "con tono ${line.tone}, a ritmo vivo y ágil, un poco rápido pero muy claro, " +
            "solo esta frase: ${line.phrase}"
        val body = JSONObject().apply {
            put("contents", JSONArray().put(JSONObject().apply {
                put("parts", JSONArray().put(JSONObject().put("text", prompt)))
            }))
            put("generationConfig", JSONObject().apply {
                put("responseModalities", JSONArray().put("AUDIO"))
                put("speechConfig", JSONObject().apply {
                    put("voiceConfig", JSONObject().apply {
                        put("prebuiltVoiceConfig", JSONObject().put("voiceName", "Puck"))
                    })
                })
            })
        }
        val url = URL(
            "https://generativelanguage.googleapis.com/v1beta/models/" +
                "gemini-2.5-flash-preview-tts:generateContent"
        )
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 6000
            readTimeout = 15000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("x-goog-api-key", apiKey)
        }
        conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        val code = conn.responseCode
        if (code !in 200..299) {
            // Un reintento corto ante saturación del servicio gratuito.
            if (code == 429 || code >= 500) {
                Thread.sleep(900)
                return fetchPcmOnce(apiKey, body)
            }
            return null
        }
        val json = JSONObject(conn.inputStream.bufferedReader().readText())
        // El audio no siempre viene en la primera parte: buscar inlineData.
        val parts = json.optJSONArray("candidates")
            ?.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")
        var data = ""
        if (parts != null) {
            for (i in 0 until parts.length()) {
                val d = parts.optJSONObject(i)?.optJSONObject("inlineData")
                    ?.optString("data").orEmpty()
                if (d.isNotEmpty()) { data = d; break }
            }
        }
        if (data.isEmpty()) return null
        return Base64.decode(data, Base64.DEFAULT)
    }

    private fun fetchPcmOnce(apiKey: String, body: JSONObject): ByteArray? {
        val url = URL(
            "https://generativelanguage.googleapis.com/v1beta/models/" +
                "gemini-2.5-flash-preview-tts:generateContent"
        )
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"; connectTimeout = 6000; readTimeout = 15000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("x-goog-api-key", apiKey)
        }
        conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        if (conn.responseCode !in 200..299) return null
        val json = JSONObject(conn.inputStream.bufferedReader().readText())
        val parts = json.optJSONArray("candidates")
            ?.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")
        if (parts != null) {
            for (i in 0 until parts.length()) {
                val d = parts.optJSONObject(i)?.optJSONObject("inlineData")
                    ?.optString("data").orEmpty()
                if (d.isNotEmpty()) return Base64.decode(d, Base64.DEFAULT)
            }
        }
        return null
    }

    // Gemini devuelve PCM crudo: 24 kHz, mono, 16 bits. Se reproduce un
    // pelito más rápido (×1.07) para que no se oiga lento, sin apurarlo.
    private fun playPcm(pcm: ByteArray, myEpoch: Int = epoch) {
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(24000)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(pcm.size.coerceAtLeast(4096))
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        currentTrack = track
        track.write(pcm, 0, pcm.size)
        track.playbackRate = 25700
        track.play()
        var remaining = (pcm.size * 1000L / (24000 * 2) * 100 / 107) + 120
        while (remaining > 0 && myEpoch == epoch) {
            val step = minOf(remaining, 90L)
            Thread.sleep(step); remaining -= step
        }
        try { track.stop() } catch (_: Exception) {}
        track.release()
        if (currentTrack === track) currentTrack = null
    }
}

// ------------------------------ Pantallas ----------------------------------

// ------------------------------ Pantallas ----------------------------------
// v2.4.0 HORIZONTAL fiel a la referencia HTML de Diego
// (a-multiplicar-dungeons-demo): Campamento 44/56, Mapa diorama con
// tarjeta flotante derecha y rail x2-x10, Misión 47/53, Batalla con
// HUD Souls arriba + arena + deck inferior 31/27/42, Celebración 38/62,
// Secreto 44/56, Botín 36/64 y Ajustes 1fr/1fr. Paleta «Calabozo de
// Obsidiana y Fósforo», botones voxel con bisel y sombra dura.

private sealed interface Screen {
    data object Inicio : Screen
    data object Intro : Screen
    data object Mapa : Screen
    data object QueEs : Screen
    data object Ajustes : Screen
    data object Botin : Screen
    data class Batalla(val table: Int) : Screen
    data class Practicar(val table: Int?, val jefeFinal: Boolean = false) : Screen
    data class Resultado(
        val table: Int?, val correct: Int, val total: Int,
        val jefeFinal: Boolean = false, val batalla: Boolean = false
    ) : Screen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pantallaCompleta()
        setContent { TablasApp() }
    }

    override fun onResume() {
        super.onResume()
        pantallaCompleta()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) pantallaCompleta()
    }

    /**
     * Pantalla completa de verdad: sin barra de notificaciones ni de
     * navegación durante todo el juego. Al deslizar desde el borde
     * aparecen un instante y se vuelven a esconder solas.
     */
    private fun pantallaCompleta() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = false
        if (android.os.Build.VERSION.SDK_INT >= 28) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
    }
}

@Composable
private fun TablasApp() {
    val context = LocalContext.current
    val progress = remember { Progress(context) }
    remember { DianVoice.init(context); Sounds.enabled = progress.soundEnabled }
    var screen by remember { mutableStateOf<Screen>(Screen.Inicio) }
    var refresh by remember { mutableIntStateOf(0) }
    BackHandler(enabled = screen !is Screen.Inicio) {
        screen = when (screen) {
            Screen.Mapa, Screen.Intro, Screen.QueEs, Screen.Ajustes, Screen.Botin -> Screen.Inicio
            else -> Screen.Mapa
        }
        refresh++
    }
    Box(Modifier.fillMaxSize().background(Abismo)) {
        // Solo se respeta el notch/cámara; las barras del sistema van ocultas.
        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.displayCutout)) {
            when (val s = screen) {
                Screen.Inicio -> InicioScreen(progress, refresh,
                    onAventura = { screen = if (progress.introVista) Screen.Mapa else Screen.Intro },
                    onMapa = { screen = Screen.Mapa },
                    onSecreto = { screen = Screen.QueEs },
                    onBotin = { screen = Screen.Botin },
                    onAjustes = { screen = Screen.Ajustes })
                Screen.Intro -> IntroScreen(progress) {
                    progress.introVista = true; screen = Screen.Mapa
                }
                Screen.Mapa -> MapaScreen(progress, refresh,
                    onBack = { screen = Screen.Inicio },
                    onMision = { screen = Screen.Practicar(it) },
                    onBatalla = { screen = Screen.Batalla(it) })
                Screen.QueEs -> SecretoScreen(progress) { screen = Screen.Inicio }
                Screen.Botin -> BotinScreen(progress) { screen = Screen.Inicio }
                Screen.Ajustes -> AjustesScreen(progress,
                    onBack = { screen = Screen.Inicio },
                    onReiniciado = { refresh++; screen = Screen.Inicio })
                is Screen.Batalla -> BatallaScreen(progress, s.table,
                    onBack = { screen = Screen.Mapa },
                    onVictoria = { correct, total ->
                        screen = Screen.Resultado(s.table, correct, total, batalla = true)
                    })
                is Screen.Practicar -> MisionScreen(progress, s.table, s.jefeFinal,
                    onBack = { screen = Screen.Mapa },
                    onFinish = { c, t -> screen = Screen.Resultado(s.table, c, t, s.jefeFinal) })
                is Screen.Resultado -> CelebracionScreen(progress, s,
                    onMapa = { refresh++; screen = Screen.Mapa },
                    onBatalla = { s.table?.let { screen = Screen.Batalla(it) } },
                    onOtraVez = {
                        screen = if (s.batalla && s.table != null) Screen.Batalla(s.table)
                        else Screen.Practicar(s.table, s.jefeFinal)
                    })
            }
        }
    }
}

// ------------------------- Componentes voxel -------------------------------

private val DisplayFont = FontFamily.SansSerif

@Composable
private fun VoxelButton(
    text: String,
    top: Color, bottom: Color,
    modifier: Modifier = Modifier,
    fontSize: Int = 15,
    enabled: Boolean = true,
    fillHeight: Boolean = false,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val baja = if (pressed && enabled) 4.dp else 0.dp
    Box(modifier) {
        Box(
            Modifier.matchParentSize().offset(y = if (pressed && enabled) 1.dp else 5.dp)
                .clip(RoundedCornerShape(8.dp)).background(SombraDura)
        )
        Box(
            Modifier.fillMaxWidth()
                .then(if (fillHeight) Modifier.fillMaxHeight() else Modifier)
                .offset(y = baja)
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.verticalGradient(
                    if (enabled) listOf(top, bottom) else listOf(Color(0xFF3A4353), Color(0xFF232B38))))
                .border(3.dp, SombraDura, RoundedCornerShape(8.dp))
                .clickable(interactionSource = interaction, indication = null, enabled = enabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    Sounds.piedra(); onClick()
                }
                .padding(horizontal = 8.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            // Brillo especular superior del bloque voxel.
            Box(Modifier.align(Alignment.TopCenter).fillMaxWidth().height(4.dp)
                .background(Color.White.copy(alpha = if (enabled) 0.22f else 0.06f)))
            Text(text, color = if (enabled) Color(0xFFFFFEF6) else Color(0xFF9FB0C8),
                fontFamily = DisplayFont, fontWeight = FontWeight.Black,
                fontSize = fontSize.sp, lineHeight = (fontSize * 1.08f).sp,
                letterSpacing = 0.4.sp,
                textAlign = TextAlign.Center, maxLines = 2,
                overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun PanelPiedra(
    modifier: Modifier = Modifier, fillHeight: Boolean = false,
    content: @Composable () -> Unit
) {
    Box(modifier) {
        Box(Modifier.matchParentSize().offset(y = 6.dp)
            .clip(RoundedCornerShape(12.dp)).background(SombraDura))
        Column(
            Modifier.fillMaxWidth()
                .then(if (fillHeight) Modifier.fillMaxHeight() else Modifier)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF283141), Color(0xFF191F2A))))
                .border(3.dp, SombraDura, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) { content() }
    }
}

@Composable
private fun Globo(text: String, modifier: Modifier = Modifier, fontSize: Int = 13) {
    Box(modifier) {
        Box(Modifier.matchParentSize().offset(y = 5.dp)
            .clip(RoundedCornerShape(12.dp)).background(SombraDura))
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFFFFF9EC), Pergamino)))
            .border(3.dp, Cacao, RoundedCornerShape(12.dp))
            .padding(horizontal = 11.dp, vertical = 7.dp)) {
            Text(text, color = Cacao, fontWeight = FontWeight.ExtraBold,
                fontSize = fontSize.sp, lineHeight = (fontSize * 1.25f).sp)
        }
    }
}

@Composable
private fun HudStats(progress: Progress, refresh: Int = 0) {
    remember(refresh) { }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("⭐ ${progress.totalStars()}", "✨ ${progress.totalChispas()}/9", "👑 ${progress.coronas()}")
            .forEach { t ->
                Box(Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xE60B0E14))
                    .border(2.dp, PiedraClara, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)) {
                    Text(t, color = Pergamino, fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
            }
    }
}

@Composable
private fun TopBar(
    backLabel: String, title: String, chip: String? = null,
    progress: Progress, refresh: Int = 0, onBack: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().height(48.dp)
            .background(Brush.verticalGradient(listOf(Color(0xF5181E29), Color(0xEB0B0E14))))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        VoxelButton("◀ $backLabel", Piedra, Color(0xFF1B2230), Modifier.width(138.dp), 12) { onBack() }
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, color = Pergamino, fontFamily = DisplayFont,
                fontWeight = FontWeight.Black, fontSize = 16.sp, maxLines = 1,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
            if (chip != null) {
                Box(Modifier.clip(RoundedCornerShape(5.dp)).background(Color(0xFF0D121A))
                    .border(2.dp, Oro, RoundedCornerShape(5.dp))
                    .padding(horizontal = 7.dp, vertical = 2.dp)) {
                    Text(chip, color = OroLuz, fontWeight = FontWeight.Black, fontSize = 10.sp)
                }
            }
        }
        HudStats(progress, refresh)
    }
}

@Composable
private fun FondoEscena(res: Int, velo: Float = 0.35f) {
    Box(Modifier.fillMaxSize()) {
        Image(painterResource(res), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(
                Color(0xFF06080C).copy(alpha = velo * 0.85f),
                Color(0xFF06080C).copy(alpha = velo * 0.22f),
                Color(0xFF06080C).copy(alpha = velo)))))
    }
}

@Composable
private fun DianImg(res: Int, modifier: Modifier = Modifier) {
    val tr = rememberInfiniteTransition(label = "dian")
    val bob by tr.animateFloat(0f, -5f, infiniteRepeatable(
        tween(1300), RepeatMode.Reverse), label = "bob")
    Image(painterResource(res), null,
        modifier.offset(y = bob.dp), contentScale = ContentScale.Fit)
}

private fun opcionesPara(respuesta: Int, a: Int): List<Int> {
    val set = linkedSetOf(respuesta)
    val candidatos = listOf(respuesta + a, respuesta - a, respuesta + 1, respuesta - 1,
        respuesta + 10, respuesta - 10, respuesta + 2, respuesta * 2)
    for (c in candidatos.shuffled()) {
        if (set.size >= 4) break
        if (c > 0 && c != respuesta) set.add(c)
    }
    var extra = respuesta + 3
    while (set.size < 4) { set.add(extra); extra += 2 }
    return set.shuffled()
}

private val Felicitaciones = listOf(
    "¡Eso es! ¡Le diste justo en el blanco!",
    "¡Uff, qué crack! Esa runa brilló riquísimo.",
    "¡Brutal! Tu cerebro está a nivel leyenda.",
    "¡Exacto! Así se forja un verdadero héroe.",
    "¡Boom! ¡Esa respuesta brilló más que mi monitor!",
    "¡Sí, sí, sí! ¡Mis píxeles están bailando de emoción!"
)
private val Animos = listOf(
    "¡Cerca, hermano! Mira los puntitos conmigo, verás qué fácil.",
    "¡Nada pasa! Todos fallamos antes de brillar. Checa los grupos:",
    "Tranqui, sin prisa. Suma el celeste las veces del rosa y la clavas.",
    "¡Casi, casi! Mira los puntitos, tú puedes.",
    "¡Tranquilo! Equivocarse es parte de subir de nivel."
)

// --------------------------- 1. Campamento ---------------------------------
// Referencia: grid 44% Dian junto a la fogata / 56% logo + CTA héroe,
// engrane esquina superior derecha, versión abajo a la derecha.

@Composable
private fun CampamentoCanvas(progress: Progress, refresh: Int) {
    val tr = rememberInfiniteTransition(label = "fogata")
    val flick by tr.animateFloat(0.85f, 1.15f, infiniteRepeatable(
        tween(420), RepeatMode.Reverse), label = "flick")
    Canvas(Modifier.fillMaxSize()) {
        drawRect(Brush.verticalGradient(listOf(Color(0xFF0E1622), Color(0xFF16283A), Color(0xFF0B0E14))))
        // suelo de piedra
        drawRect(Color(0xFF1C2531), topLeft = Offset(0f, size.height * 0.78f),
            size = Size(size.width, size.height * 0.22f))
        drawRect(Color(0xFF11161F), topLeft = Offset(0f, size.height * 0.78f),
            size = Size(size.width, 6f))
        // 9 monolitos en arco al fondo, encendidos según chispas
        for (i in 0 until 9) {
            val x = size.width * (0.06f + i * 0.11f)
            val h = size.height * (0.30f + (if (i % 2 == 0) 0.07f else 0f))
            val on = progress.chispaEncendida(i + 2)
            drawRoundRect(if (on) Color(0xFF3A4A5E) else Color(0xFF232B38),
                topLeft = Offset(x, size.height * 0.78f - h),
                size = Size(size.width * 0.055f, h), cornerRadius = CornerRadius(8f, 8f))
            drawCircle(if (on) Oro else Color(0xFF39465A),
                radius = if (on) 11f * flick else 8f,
                center = Offset(x + size.width * 0.0275f, size.height * 0.78f - h + 26f))
            if (on) drawCircle(Oro.copy(alpha = 0.25f), radius = 30f * flick,
                center = Offset(x + size.width * 0.0275f, size.height * 0.78f - h + 26f))
        }
        // fogata rúnica centro-izquierda
        val fx = size.width * 0.22f; val fy = size.height * 0.86f
        drawCircle(Color(0xFFFF8A14).copy(alpha = 0.20f), 90f * flick, Offset(fx, fy - 30f))
        drawCircle(Color(0xFFFF5722), 34f * flick, Offset(fx, fy - 22f))
        drawCircle(Oro, 22f * flick, Offset(fx, fy - 34f))
        drawCircle(Color(0xFFFFF0A8), 11f * flick, Offset(fx, fy - 44f))
        // troncos
        drawRoundRect(Color(0xFF5B4636), Offset(fx - 55f, fy - 6f), Size(110f, 16f), CornerRadius(8f, 8f))
        // chispas flotantes
        val rnd = Random(42)
        repeat(26) {
            val px = rnd.nextFloat() * size.width
            val py = rnd.nextFloat() * size.height * 0.7f
            drawCircle(if (it % 3 == 0) Fosforo else Oro, 3.5f, Offset(px, py))
        }
    }
}

@Composable
private fun InicioScreen(
    progress: Progress, refresh: Int,
    onAventura: () -> Unit, onMapa: () -> Unit, onSecreto: () -> Unit,
    onBotin: () -> Unit, onAjustes: () -> Unit
) {
    var saludo by remember { mutableStateOf("¡Biiip! ¡Listo para la aventura!") }
    val saludos = listOf(
        "¡Biiip! ¡Qué bueno verte, campeón! La fogata está lista.",
        "Mis 9 chispas esperan en el mapa. ¡Tú y yo las recuperamos!",
        "¡Chócala! Hoy vamos a partir jefes con puras multiplicaciones."
    )
    LaunchedEffect(refresh) {
        DianVoice.preload(progress, saludos.map { DianVoice.Line(it) })
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val compacto = maxHeight < 390.dp
        CampamentoCanvas(progress, refresh)
        Row(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 10.dp)) {
            // 44% Dian junto a la fogata
            Box(Modifier.weight(0.44f).fillMaxHeight()) {
                Globo(saludo, Modifier.align(Alignment.TopCenter).fillMaxWidth(0.95f),
                    fontSize = if (compacto) 12 else 13)
                DianImg(R.drawable.dian_saludando_feliz,
                    Modifier.align(Alignment.BottomCenter).fillMaxHeight(if (compacto) 0.64f else 0.72f)
                        .clickable {
                            saludo = saludos.random()
                            Sounds.pop()
                            DianVoice.speakNow(progress, saludo)
                        })
            }
            Spacer(Modifier.width(16.dp))
            // 56% logo + CTA
            Column(Modifier.weight(0.56f).fillMaxHeight(),
                verticalArrangement = Arrangement.Center) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.size(if (compacto) 38.dp else 46.dp).graphicsLayer { rotationZ = -6f }
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFFFF5F6D), RojoCorbata, Color(0xFF7F1212))))
                        .border(3.dp, Oro, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center) {
                        Text("¡A", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
                    }
                    Box(Modifier.clip(RoundedCornerShape(5.dp)).background(Color(0xC70B0E14))
                        .border(2.dp, Color(0xFFA86F00), RoundedCornerShape(5.dp))
                        .padding(horizontal = 10.dp, vertical = 3.dp)) {
                        Text("EDICIÓN CALABOZO · 16:9", color = CremaCRT,
                            fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                    }
                }
                Text("MULTIPLICAR!", fontFamily = DisplayFont, fontWeight = FontWeight.Black,
                    fontSize = if (compacto) 40.sp else 52.sp,
                    lineHeight = if (compacto) 40.sp else 50.sp,
                    style = TextStyle(
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFFFFF3B0), Oro, Color(0xFFE85D04))),
                        shadow = Shadow(Color(0xFF7F2B00), Offset(0f, 5f), 0f)
                    ))
                Text("✦ EL REINO DE LOS NÚMEROS ✦", color = FosforoBrillo,
                    fontWeight = FontWeight.Black, fontSize = 14.sp)
                Spacer(Modifier.height(if (compacto) 6.dp else 10.dp))
                HudStats(progress, refresh)
                Spacer(Modifier.height(if (compacto) 8.dp else 12.dp))
                VoxelButton("▶ AVENTURA", Color(0xFF2BD98F), EsmeraldaOsc,
                    Modifier.fillMaxWidth(0.92f), if (compacto) 23 else 26) { onAventura() }
                Spacer(Modifier.height(9.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VoxelButton("🗺️ MAPA", Oro, Color(0xFFA86F00), Modifier.weight(1f), 12) { onMapa() }
                    VoxelButton("📺 SECRETO", ParryAzul, ParryOsc, Modifier.weight(1f), 12) { onSecreto() }
                    VoxelButton("🏆 BOTÍN", Furia, Color(0xFF9C2808), Modifier.weight(1f), 12) { onBotin() }
                    VoxelButton("⚙️ AJUSTES", PiedraClara, Color(0xFF232B38), Modifier.weight(1f), 12) { onAjustes() }
                }
            }
        }
        Text("v2.4.1 · Calabozo de Obsidiana y Fósforo",
            color = Pergamino.copy(alpha = 0.55f), fontSize = 10.sp,
            modifier = Modifier.align(Alignment.BottomStart).padding(8.dp))
    }
}

@Composable
private fun IntroScreen(progress: Progress, onTerminar: () -> Unit) {
    var paso by remember { mutableIntStateOf(0) }
    val textos = listOf(
        "¡Hola! Soy Dian, guardián de la Multiplicación 📺",
        "Mi pantalla se apagó por zonas y las 9 chispas de luz se escondieron en 9 lugares del Reino de los Números ✨",
        "Completa la misión de cada lugar, vence a su jefe y enciende su chispa. ¡Vamos, campeón! ⚔️"
    )
    val imagenes = listOf(R.drawable.dian_saludando_feliz,
        R.drawable.dian_encogido_sorpresa, R.drawable.dian_senalando_derecha_feliz)
    LaunchedEffect(paso) { DianVoice.speakNow(progress, textos[paso]) }
    Box(Modifier.fillMaxSize()) {
        FondoEscena(R.drawable.escena_reino, 0.30f)
        Row(Modifier.fillMaxSize().padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
            DianImg(imagenes[paso], Modifier.weight(0.42f).fillMaxHeight(0.85f))
            Column(Modifier.weight(0.58f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Globo(textos[paso], Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    textos.indices.forEach { i ->
                        Box(Modifier.size(if (i == paso) 16.dp else 11.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (i == paso) Oro else PiedraClara)
                            .border(2.dp, SombraDura, RoundedCornerShape(4.dp)))
                    }
                }
                VoxelButton(if (paso < 2) "▶ SIGUIENTE" else "▶ ¡A LA AVENTURA!",
                    Color(0xFF2BD98F), EsmeraldaOsc, Modifier.fillMaxWidth(0.8f), 20) {
                    if (paso < 2) paso++ else onTerminar()
                }
            }
        }
    }
}

// ------------------------------ 2. Mapa ------------------------------------
// Referencia: topbar, diorama horizontal arrastrable (stage 2180px) con
// nodos-pines, tarjeta flotante derecha (banner de misión) y rail x2-x10.

@Composable
private fun MapaScreen(
    progress: Progress, refresh: Int,
    onBack: () -> Unit, onMision: (Int) -> Unit, onBatalla: (Int) -> Unit
) {
    var sel by remember { mutableIntStateOf(2) }
    val lugar = lugarDe(sel)
    val misionOk = progress.misionCompletada(sel)
    var aviso by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().background(Abismo)) {
        TopBar("Campamento", "🗺️ Mapa del Reino", "TABLAS 2 – 10", progress, refresh) { onBack() }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val altoDiorama = maxHeight
            // Diorama arrastrable
            val scroll = rememberScrollState()
            Box(Modifier.fillMaxSize().horizontalScroll(scroll)) {
                Box(Modifier.width(1900.dp).fillMaxHeight()) {
                    Canvas(Modifier.fillMaxSize()) {
                        drawRect(Brush.verticalGradient(listOf(Color(0xFF0E1B2E), Color(0xFF1B2E42), Color(0xFF0B0E14))))
                        drawRect(Color(0xFF243447), Offset(0f, size.height * 0.72f),
                            Size(size.width, size.height * 0.28f))
                        // camino sinuoso entre nodos
                        val pts = Lugares.mapIndexed { i, _ ->
                            Offset(size.width * (0.05f + i * 0.1125f),
                                size.height * (0.30f + (if (i % 2 == 0) 0.22f else 0f)))
                        }
                        for (i in 0 until pts.lastIndex) {
                            drawLine(Color(0xFFE9C46A), pts[i], pts[i + 1], strokeWidth = 14f,
                                cap = StrokeCap.Round)
                            drawLine(Color(0xFF8A6D2F), pts[i], pts[i + 1], strokeWidth = 4f,
                                cap = StrokeCap.Round)
                        }
                        // siluetas de biomas
                        Lugares.forEachIndexed { i, l ->
                            val cx = pts[i].x
                            drawCircle(l.colorB.copy(alpha = 0.55f), 120f,
                                Offset(cx, size.height * 0.74f))
                            drawRoundRect(l.colorB.copy(alpha = 0.8f),
                                Offset(cx - 70f, size.height * 0.52f), Size(140f, size.height * 0.22f),
                                CornerRadius(18f, 18f))
                        }
                        val rnd = Random(7)
                        repeat(60) {
                            drawCircle(Oro.copy(alpha = 0.7f), 3f,
                                Offset(rnd.nextFloat() * size.width, rnd.nextFloat() * size.height * 0.5f))
                        }
                    }
                    Lugares.forEachIndexed { i, l ->
                        val conquistado = progress.chispaEncendida(l.table)
                        Column(
                            Modifier.offset(x = (1900 * (0.05f + i * 0.1125f) - 34).dp,
                                y = if (i % 2 == 0)
                                    (altoDiorama - 176.dp).coerceAtLeast(8.dp) else 10.dp)
                                .width(110.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (conquistado) Text("👑", fontSize = 18.sp)
                            Box(
                                Modifier.size(68.dp).clip(RoundedCornerShape(14.dp))
                                    .background(Brush.verticalGradient(listOf(l.colorA, l.colorB)))
                                    .border(if (sel == l.table) 4.dp else 3.dp,
                                        if (sel == l.table) FosforoBrillo
                                        else if (conquistado) Oro else SombraDura,
                                        RoundedCornerShape(14.dp))
                                    .clickable {
                                        sel = l.table; aviso = null; Sounds.tap()
                                        DianVoice.speak(progress, l.lore, l.tono)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${l.table}", color = Color.White, fontWeight = FontWeight.Black,
                                        fontSize = 26.sp, lineHeight = 26.sp)
                                    Text("×${l.table}", color = Color.White, fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp)
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Box(Modifier.clip(RoundedCornerShape(5.dp)).background(Color(0xE60B0E14))
                                .border(2.dp, PiedraClara, RoundedCornerShape(5.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)) {
                                Text(l.nombre, color = Pergamino, fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp, maxLines = 1)
                            }
                            Text("⭐".repeat(progress.bestStars(l.table)) +
                                "☆".repeat(3 - progress.bestStars(l.table)), fontSize = 11.sp)
                        }
                    }
                }
            }
            // Tarjeta flotante derecha
            PanelPiedra(Modifier.align(Alignment.TopEnd)
                .padding(top = 8.dp, end = 8.dp, bottom = 54.dp)
                .fillMaxWidth(0.35f).fillMaxHeight(), fillHeight = true) {
                Column(Modifier.fillMaxHeight().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.size(54.dp).clip(RoundedCornerShape(10.dp))
                            .background(Brush.verticalGradient(listOf(lugar.colorA, lugar.colorB)))
                            .border(3.dp, SombraDura, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center) {
                            Text(lugar.enemigoEmoji, fontSize = 28.sp)
                        }
                        Column {
                            Text("TABLA DEL ${lugar.table}", color = OroLuz,
                                fontWeight = FontWeight.Black, fontSize = 10.sp)
                            Text(lugar.nombre, color = OroLuz, fontFamily = DisplayFont,
                                fontWeight = FontWeight.Black, fontSize = 19.sp, lineHeight = 20.sp)
                            Text(lugar.subtitulo, color = Color(0xFFAEB9CB), fontSize = 11.sp,
                                fontWeight = FontWeight.Bold)
                        }
                    }
                    Globo(aviso ?: lugar.lore, Modifier.fillMaxWidth())
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                        .background(Color(0xB8080B10)).border(2.dp, PiedraClara, RoundedCornerShape(8.dp))
                        .padding(9.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("GUARDIÁN DEL LUGAR", color = Color(0xFFAEB9CB),
                                fontSize = 9.sp, fontWeight = FontWeight.Black)
                            Text(lugar.enemigo, color = OroLuz, fontFamily = DisplayFont,
                                fontWeight = FontWeight.Black, fontSize = 15.sp)
                            Text(lugar.jefeTitulo, color = Color(0xFFC7D3E3), fontSize = 11.sp)
                        }
                        Text("⚔️", fontSize = 24.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        EstadoBadge(if (misionOk) "✔ MISIÓN LISTA" else "⚒ PENDIENTE",
                            misionOk, Modifier.weight(1f))
                        EstadoBadge(if (misionOk) "⚔️ JEFE LISTO" else "🔒 BLOQUEADO",
                            misionOk, Modifier.weight(1f))
                    }
                    Spacer(Modifier.weight(1f))
                    VoxelButton("⚒ ¡MISIÓN (PRÁCTICA)!", Color(0xFF2BD98F), EsmeraldaOsc,
                        Modifier.fillMaxWidth(), 16) { onMision(sel) }
                    VoxelButton(
                        if (misionOk) "⚔️ ¡BATALLA CONTRA EL JEFE!" else "🔒 BLOQUEADO (HAZ MISIÓN)",
                        JefeRojo, JefeOsc, Modifier.fillMaxWidth(), 13, enabled = true) {
                        if (misionOk) onBatalla(sel) else {
                            aviso = "Primero cumple la misión de este lugar, campeón, " +
                                "y el sello del jefe se rompe. ¡Tú puedes! ⚒"
                            Sounds.block()
                            DianVoice.speakNow(progress, aviso!!, lugar.tono)
                        }
                    }
                }
            }
            // Rail x2-x10
            Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(8.dp)).background(Color(0xEB0B0E14))
                .border(2.dp, PiedraClara, RoundedCornerShape(8.dp))
                .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Lugares.forEach { l ->
                    val done = progress.chispaEncendida(l.table)
                    Box(Modifier.weight(1f).height(30.dp).clip(RoundedCornerShape(5.dp))
                        .background(when {
                            sel == l.table -> Oro
                            done -> Color(0xFF1C5F46)
                            else -> Piedra
                        })
                        .border(2.dp, if (done) Oro else SombraDura, RoundedCornerShape(5.dp))
                        .clickable {
                            sel = l.table; aviso = null; Sounds.tap()
                            DianVoice.speak(progress, l.lore, l.tono)
                        },
                        contentAlignment = Alignment.Center) {
                        Text("×${l.table}", fontFamily = DisplayFont, fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = if (sel == l.table) Color(0xFF221604) else Pergamino)
                    }
                }
            }
        }
    }
}

@Composable
private fun EstadoBadge(text: String, ok: Boolean, modifier: Modifier = Modifier) {
    Box(modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFF0D121A))
        .border(2.dp, if (ok) Esmeralda else Color(0xFF6F4A19), RoundedCornerShape(6.dp))
        .padding(vertical = 5.dp), contentAlignment = Alignment.Center) {
        Text(text, color = if (ok) Color(0xFF6CF0B8) else Color(0xFFFFCF82),
            fontWeight = FontWeight.Black, fontSize = 11.sp)
    }
}

// ------------------------- Puntitos «a sumado b veces» ----------------------

@Composable
private fun BandejaPuntitos(a: Int, b: Int, resaltado: Int = -1, modifier: Modifier = Modifier) {
    Box(modifier.clip(RoundedCornerShape(10.dp)).background(Color(0xB8090C12))
        .border(2.dp, PiedraClara, RoundedCornerShape(10.dp)).padding(8.dp),
        contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val porFila = when { b <= 4 -> b; b <= 6 -> 3; else -> 5 }
            (0 until b).chunked(porFila).forEach { fila ->
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    fila.forEachIndexed { idx, g ->
                        if (idx > 0) Text("+", color = Pergamino, fontWeight = FontWeight.Black, fontSize = 16.sp)
                        Column(
                            Modifier.clip(RoundedCornerShape(8.dp))
                                .background(if (g == resaltado) Color(0xFF4A3A10) else Color(0xEB222B3A))
                                .border(2.dp, if (g == resaltado) Oro else PiedraClara, RoundedCornerShape(8.dp))
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val cols = minOf(a, 5)
                            val dot = when { a * b > 60 -> 7.dp; a * b > 36 -> 8.dp; else -> 10.dp }
                            (0 until a).chunked(cols).forEach { dots ->
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    dots.forEach {
                                        Box(Modifier.size(dot).clip(RoundedCornerShape(3.dp))
                                            .background(Brush.radialGradient(
                                                listOf(Color(0xFFDFF7FF), MultA)))
                                            .border(1.dp, Color(0xFF062133), RoundedCornerShape(3.dp)))
                                    }
                                }
                                Spacer(Modifier.height(3.dp))
                            }
                            Text("$a", color = OroLuz, fontWeight = FontWeight.Black, fontSize = 11.sp)
                        }
                    }
                }
            }
            Text(List(b) { "$a" }.joinToString(" + ") + " = ${a * b}",
                color = Pergamino, fontWeight = FontWeight.ExtraBold,
                fontSize = if (b > 6) 11.sp else 13.sp, maxLines = 1,
                overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun PizarraCRT(
    a: Int, b: Int, mostrarResultado: Boolean = false,
    modifier: Modifier = Modifier, fontSize: Int = 34, etiquetas: Boolean = true
) {
    Column(modifier.clip(RoundedCornerShape(10.dp)).background(Color(0xFF0E1718))
        .border(3.dp, Color(0xFFC7B48D), RoundedCornerShape(10.dp))
        .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(buildAnnotatedString {
            withStyle(SpanStyle(color = MultA)) { append("$a") }
            withStyle(SpanStyle(color = Oro)) { append(" × ") }
            withStyle(SpanStyle(color = MultB)) { append("$b") }
            append(if (mostrarResultado) " = ${a * b}" else " = ?")
        }, color = Color(0xFFFFFEF6), fontFamily = DisplayFont,
            fontWeight = FontWeight.Black, fontSize = fontSize.sp,
            lineHeight = (fontSize * 1.05f).sp, maxLines = 1)
        if (etiquetas) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("● multiplicando (se suma)", color = MultA, fontSize = 9.sp,
                    fontWeight = FontWeight.Black, maxLines = 1)
                Text("● multiplicador (veces)", color = MultB, fontSize = 9.sp,
                    fontWeight = FontWeight.Black, maxLines = 1)
            }
        }
    }
}

@Composable
private fun OpcionBloque(
    valor: Int, estado: Int, // 0 normal, 1 ok, 2 mal
    modifier: Modifier = Modifier, onClick: () -> Unit
) {
    val (top, bottom) = when (estado) {
        1 -> Color(0xFF4FF5A8) to EsmeraldaOsc
        2 -> Color(0xFFFF9982) to Color(0xFF7C1F14)
        else -> PiedraClara to Color(0xFF232B38)
    }
    VoxelButton("$valor", top, bottom, modifier, 32, fillHeight = true) { onClick() }
}

// ------------------------------ 3. Misión ----------------------------------
// Referencia: grid 47% pizarra+bandeja+Dian / 53% progreso+2x2+acciones.

@Composable
private fun MisionScreen(
    progress: Progress, table: Int?, jefeFinal: Boolean,
    onBack: () -> Unit, onFinish: (Int, Int) -> Unit
) {
    val total = 6
    val preguntas = remember {
        if (table != null) (2..10).shuffled().take(total).map { table to it }
        else List(total) { Random.nextInt(2, 11) to Random.nextInt(2, 11) }
    }
    var idx by remember { mutableIntStateOf(0) }
    var correct by remember { mutableIntStateOf(0) }
    var answered by remember { mutableStateOf<Int?>(null) }
    var showHint by remember { mutableStateOf(false) }
    var resaltado by remember { mutableIntStateOf(-1) }
    var globo by remember { mutableStateOf("¡Ojo atento! Si contamos por grupitos, las tablas son pan comido.") }
    val (a, b) = preguntas[idx]
    val opciones = remember(idx) { opcionesPara(a * b, a) }
    val lugar = table?.let { lugarDe(it) }

    LaunchedEffect(idx) {
        globo = "A ver, campeón: ¿cuánto es $a por $b? El $a se suma $b veces."
        if (idx == 0 && lugar != null) {
            // Lore del lugar primero, luego la pregunta, sin encimarse.
            DianVoice.speak(progress, lugar.lore, lugar.tono)
        }
        DianVoice.speak(progress, globo, lugar?.tono ?: "alegre y cálido")
        // precarga la siguiente pregunta
        if (idx + 1 < total) {
            val (na, nb) = preguntas[idx + 1]
            DianVoice.preload(progress, listOf(DianVoice.Line(
                "A ver, campeón: ¿cuánto es $na por $nb? El $na se suma $nb veces.",
                lugar?.tono ?: "alegre y cálido")))
        }
    }

    fun responder(v: Int) {
        if (answered != null) return
        answered = v
        if (v == a * b) {
            correct++
            globo = "${Felicitaciones.random()} $a por $b es ${a * b}."
            Sounds.correct(); if (correct % 3 == 0) Sounds.star()
            DianVoice.speakNow(progress, globo, lugar?.tono ?: "alegre y cálido")
        } else {
            globo = "${Animos.random()} $a sumado $b veces es ${a * b}."
            showHint = true
            Sounds.wrong()
            DianVoice.speakNow(progress, globo, lugar?.tono ?: "alegre y cálido")
        }
    }

    Box(Modifier.fillMaxSize()) {
        FondoEscena(lugar?.fondo ?: R.drawable.escena_reino, 0.42f)
        Column(Modifier.fillMaxSize()) {
            TopBar("Mapa",
                if (jefeFinal) "👑 Jefe Final" else lugar?.mision ?: "Reto mezclado",
                if (table != null) "TABLA DEL $table" else "TODAS LAS TABLAS", progress) { onBack() }
            Row(Modifier.weight(1f).fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                // 47% izquierda
                Column(Modifier.weight(0.47f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PanelPiedra(Modifier.weight(1f), fillHeight = true) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            PizarraCRT(a, b, answered != null, Modifier.fillMaxWidth())
                            if (showHint || answered != null) {
                                BandejaPuntitos(a, b, resaltado, Modifier.fillMaxWidth().weight(1f))
                            } else {
                                Box(Modifier.fillMaxWidth().weight(1f)
                                    .clip(RoundedCornerShape(10.dp)).background(Color(0xB8090C12))
                                    .border(2.dp, PiedraClara, RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center) {
                                    Text("👀 Toca «Ver puntitos» si quieres una pista",
                                        color = Color(0xFFAEB9CB), fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DianImg(when {
                            answered != null && answered == a * b -> R.drawable.dian_senalando_derecha_feliz
                            answered != null -> R.drawable.dian_encogido_sorpresa
                            showHint -> R.drawable.dian_senalando_izquierda_idea
                            else -> R.drawable.dian_neutra_curiosidad
                        }, Modifier.width(78.dp).height(72.dp))
                        Globo(globo, Modifier.weight(1f), fontSize = 12)
                    }
                }
                // 53% derecha
                PanelPiedra(Modifier.weight(0.53f).fillMaxHeight(), fillHeight = true) {
                    Column(Modifier.fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("${idx + 1} / $total runas", color = OroLuz,
                                fontWeight = FontWeight.Black, fontSize = 12.sp)
                            Box(Modifier.weight(1f).height(22.dp).clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF0B0E14)).border(3.dp, SombraDura, RoundedCornerShape(6.dp))) {
                                Box(Modifier.fillMaxHeight()
                                    .fillMaxWidth((idx + if (answered != null) 1 else 0).toFloat() / total)
                                    .background(Brush.horizontalGradient(
                                        listOf(EsmeraldaOsc, Esmeralda, FosforoBrillo))))
                            }
                            Text("✨", fontSize = 18.sp)
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            opciones.chunked(2).forEach { fila ->
                                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    fila.forEach { v ->
                                        OpcionBloque(v, when {
                                            answered == null -> 0
                                            v == a * b -> 1
                                            v == answered -> 2
                                            else -> 0
                                        }, Modifier.weight(1f)) { responder(v) }
                                    }
                                }
                            }
                        }
                        if (answered != null) {
                            VoxelButton(if (idx + 1 < total) "▶ SIGUIENTE" else "🏆 TERMINAR MISIÓN",
                                Color(0xFF2BD98F), EsmeraldaOsc, Modifier.fillMaxWidth(), 17) {
                                if (idx + 1 < total) {
                                    // Reset síncrono: sin flash de colores de la anterior.
                                    answered = null; showHint = false; resaltado = -1; idx++
                                } else {
                                    if (table != null) {
                                        progress.completarMision(table)
                                        val stars = when { correct >= 6 -> 3; correct >= 5 -> 2; correct >= 3 -> 1; else -> 1 }
                                        progress.saveStars(table, stars)
                                    } else {
                                        progress.saveStars(null, when { correct >= 6 -> 3; correct >= 5 -> 2; else -> 1 })
                                    }
                                    onFinish(correct, total)
                                }
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                VoxelButton("👀 Ver puntitos", Oro, Color(0xFFA86F00),
                                    Modifier.weight(1f), 14) {
                                    showHint = true; Sounds.hint()
                                    globo = "El $a es el multiplicando: se suma $b veces, porque el multiplicador es $b."
                                    DianVoice.speakNow(progress, globo, lugar?.tono ?: "alegre y cálido")
                                }
                                VoxelButton("✨ Contar grupos", ParryAzul, ParryOsc,
                                    Modifier.weight(1f), 14) {
                                    showHint = true
                                    globo = "Cuenta conmigo: " +
                                        (1..b).joinToString(", ") { "${a * it}" } + ". ¡Son ${a * b}!"
                                    DianVoice.speakNow(progress, globo, lugar?.tono ?: "alegre y cálido")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    // conteo grupo por grupo con notas
    LaunchedEffect(showHint, idx) {
        if (showHint) {
            for (g in 0 until b) {
                resaltado = g; Sounds.contar(g); delay(420)
            }
            resaltado = -1
        }
    }
}

// ------------------------------ 4. Batalla ---------------------------------
// Referencia: HUD Souls arriba (nombre, fases, HP carmesí con lag,
// postura, reloj), arena central (Dian izq, jefe der, telegrafo, remate)
// y deck inferior 31% estado / 27% pregunta / 42% respuestas 2x2.

@Composable
private fun BatallaScreen(
    progress: Progress, table: Int,
    onBack: () -> Unit, onVictoria: (Int, Int) -> Unit
) {
    val lugar = lugarDe(table)
    val hpMax = remember { if (progress.modoHeroe) (lugar.hpBase * 1.2).toInt() else lugar.hpBase }
    var hp by remember { mutableIntStateOf(hpMax) }
    var postura by remember { mutableIntStateOf(0) }
    var animo by remember { mutableIntStateOf(100) }
    var estus by remember { mutableIntStateOf(3) }
    var furia by remember { mutableIntStateOf(0) }
    var furiaCargas by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var correct by remember { mutableIntStateOf(0) }
    var totalResp by remember { mutableIntStateOf(0) }
    var reloj by remember { mutableIntStateOf(150) }
    var pregunta by remember { mutableIntStateOf(0) }
    var answered by remember { mutableStateOf<Int?>(null) }
    var toast by remember { mutableStateOf("¡Ahí viene el jefe! Tranquilo, que es buena onda… ¡a multiplicar!") }
    var dmgPop by remember { mutableStateOf<String?>(null) }
    var teleActivo by remember { mutableStateOf(false) }
    var teleProgreso by remember { mutableFloatStateOf(0f) }
    var stagger by remember { mutableStateOf(false) }
    var pista by remember { mutableStateOf("👀 Pista de suma") }
    val a = table
    val b = remember(pregunta) { Random.nextInt(2, 11) }
    val opciones = remember(pregunta) { opcionesPara(a * b, a) }
    val fase2 = hp <= hpMax / 2

    LaunchedEffect(Unit) {
        DianVoice.speak(progress, toast, lugar.tono)
    }
    LaunchedEffect(pregunta) {
        // Dian dice qué multiplicación se está resolviendo en cada golpe.
        DianVoice.speak(progress, "¿Cuánto es $a por $b, campeón?", lugar.tono)
    }
    LaunchedEffect(reloj) {
        if (reloj == 0 && hp > 0) {
            // Sin estrés: el reloj no castiga, regala la pista y sigue.
            pista = List(b) { "$a" }.joinToString(" + ") + " = ?"
            toast = "¡Sin prisa, campeón! Te regalo la pista de suma y seguimos."
            DianVoice.speakNow(progress, toast, lugar.tono)
            reloj = 60
        }
    }
    LaunchedEffect(reloj, answered) {
        if (reloj > 0 && answered == null && hp > 0) {
            delay(1000); reloj--
        }
    }
    // Telegrafo periódico: aro que se contrae; parry en ventana verde.
    LaunchedEffect(pregunta) {
        delay(if (progress.modoHeroe) 5200 else 7000)
        if (hp > 0 && answered == null) {
            teleActivo = true; Sounds.telegrafo()
            val pasos = 20
            for (i in 0..pasos) {
                if (!teleActivo) break
                teleProgreso = i.toFloat() / pasos
                delay(if (progress.modoHeroe) 70 else 95)
            }
            if (teleActivo) {
                teleActivo = false
                animo = (animo - 12).coerceAtLeast(0)
                toast = "¡Uy! Te rozó el ataque. Sin estrés: toca el próximo golpe y te desquitas."
                Sounds.block()
                if (animo <= 0) {
                    animo = 60
                    toast = "¡Ey! Tu hermano mayor te cubre. ¡Batería arriba y seguimos!"
                    Sounds.rescate()
                    DianVoice.speakNow(progress, toast, lugar.tono)
                }
            }
        }
    }

    fun danar(dmg: Int, crit: Boolean) {
        hp = (hp - dmg).coerceAtLeast(0)
        dmgPop = if (crit) "¡-$dmg CRÍTICO!" else "-$dmg"
        if (hp <= 0) {
            Sounds.fanfare(); Sounds.cofre()
            progress.encenderChispa(table)
        }
    }

    fun responder(v: Int) {
        if (answered != null || hp <= 0) return
        teleActivo = false
        answered = v; totalResp++
        if (v == a * b) {
            correct++; combo++
            val crit = furiaCargas > 0
            if (crit) furiaCargas--
            val dmg = (36 + minOf(20, combo * 4)) * if (crit) 2 else 1
            Sounds.espada(crit)
            danar(dmg, crit)
            if (!stagger) {
                postura = minOf(100, postura + if (crit) 38 else 26)
                if (postura >= 100) {
                    stagger = true; Sounds.posturaRota()
                    toast = "¡ESTÁ MAREADO! ¡Toca el REMATE RÚNICO!"
                    DianVoice.speakNow(progress, toast, lugar.tono)
                }
            }
            furia = minOf(100, furia + 22)
            if (combo % 3 == 0 && estus < 3) estus++
            if (!stagger) {
                toast = "${listOf("¡TOMA! ¡Qué golpazo rúnico!", "¡ZAS! Le sacudiste la armadura.",
                    "¡Así se pelea! ¡Sigue ese combo!").random()} $a por $b es ${a * b}."
                DianVoice.speakNow(progress, toast, lugar.tono)
            }
        } else {
            combo = 0
            toast = "${listOf("¡Sin estrés! Toca el próximo golpe y te desquitas.",
                "¡Casi! Fíjate en la pista chiquita si la necesitas.",
                "¡Ánimo! El escudo aguanta, tú solo concéntrate.").random()} $a sumado $b veces es ${a * b}."
            pista = List(b) { "$a" }.joinToString(" + ") + " = ${a * b}"
            Sounds.wrong()
            DianVoice.speakNow(progress, toast, lugar.tono)
        }
    }

    Box(Modifier.fillMaxSize()) {
        FondoEscena(lugar.fondo, 0.38f)
        Column(Modifier.fillMaxSize()) {
            // HUD Souls
            Row(Modifier.fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xE006080C), Color.Transparent)))
                .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                VoxelButton("◀ Huir", Piedra, Color(0xFF1B2230), Modifier.width(110.dp), 13) { onBack() }
                Column(Modifier.weight(1f)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(lugar.enemigo.uppercase(), color = Color(0xFFFFF6DE),
                            fontFamily = DisplayFont, fontWeight = FontWeight.Black, fontSize = 16.sp)
                        Text("FASE ${if (fase2) "◆◇" else "◆◆"}", color = OroLuz,
                            fontWeight = FontWeight.Black, fontSize = 11.sp)
                    }
                    Box(Modifier.fillMaxWidth().height(22.dp).clip(RoundedCornerShape(5.dp))
                        .background(Color(0xFF0A0C10)).border(3.dp, SombraDura, RoundedCornerShape(5.dp))) {
                        val lag by animateFloatAsState(hp.toFloat() / hpMax,
                            tween(550, delayMillis = 180), label = "lag")
                        Box(Modifier.fillMaxHeight().fillMaxWidth(lag)
                            .background(Brush.verticalGradient(listOf(Color(0xFFFFF5C4), JefeLag))))
                        Box(Modifier.fillMaxHeight().fillMaxWidth(hp.toFloat() / hpMax)
                            .background(Brush.verticalGradient(listOf(Color(0xFFFF5E6C), JefeRojo, JefeOsc))))
                        Text("$hp / $hpMax", color = Color.White, fontWeight = FontWeight.Black,
                            fontSize = 12.sp, modifier = Modifier.align(Alignment.Center))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("⚡ POSTURA", color = OroLuz, fontWeight = FontWeight.Black, fontSize = 10.sp)
                        Box(Modifier.weight(1f).height(9.dp).clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF0A0C10)).border(2.dp, SombraDura, RoundedCornerShape(4.dp))) {
                            Box(Modifier.fillMaxHeight().fillMaxWidth(postura / 100f)
                                .background(Brush.horizontalGradient(
                                    listOf(Color(0xFFC98600), Oro, Color(0xFFFFF3A1)))))
                        }
                    }
                }
                Box(Modifier.clip(RoundedCornerShape(7.dp)).background(Color(0xE60B0E14))
                    .border(2.dp, PiedraClara, RoundedCornerShape(7.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)) {
                    Text("⏳ ${reloj / 60}:${"%02d".format(reloj % 60)}",
                        color = Pergamino, fontWeight = FontWeight.Black, fontSize = 14.sp)
                }
            }
            // Arena
            Box(Modifier.weight(1f).fillMaxWidth()) {
                Globo(toast, Modifier.align(Alignment.TopStart)
                    .padding(start = 14.dp, top = 4.dp).fillMaxWidth(0.31f), fontSize = 12)
                if (combo >= 2) {
                    Text("🔥 COMBO ×$combo", color = OroLuz, fontFamily = DisplayFont,
                        fontWeight = FontWeight.Black, fontSize = 20.sp,
                        modifier = Modifier.align(Alignment.TopEnd).padding(end = 22.dp, top = 8.dp))
                }
                DianImg(when {
                    furiaCargas > 0 -> R.drawable.dian_senalando_derecha_feliz
                    answered != null && answered == a * b -> R.drawable.dian_senalando_derecha_feliz
                    answered != null -> R.drawable.dian_encogido_sorpresa
                    else -> R.drawable.dian_neutra_curiosidad
                }, Modifier.align(Alignment.BottomStart)
                    .padding(start = 40.dp).fillMaxHeight(0.88f).width(148.dp))
                // Jefe derecha
                Column(Modifier.align(Alignment.BottomEnd).padding(end = 70.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                        dmgPop?.let {
                        Text(it, color = OroLuz, fontFamily = DisplayFont,
                            fontWeight = FontWeight.Black, fontSize = 24.sp)
                    }
                    Text(lugar.enemigoEmoji, fontSize = if (fase2) 96.sp else 86.sp,
                        lineHeight = if (fase2) 100.sp else 90.sp)
                    if (stagger) Text("💫💫💫", fontSize = 22.sp)
                    Text(lugar.enemigo, color = Pergamino, fontWeight = FontWeight.Black, fontSize = 13.sp)
                }
                // Telegrafo / parry
                if (teleActivo) {
                    Box(Modifier.align(Alignment.Center).offset(x = (-120).dp).size(112.dp),
                        contentAlignment = Alignment.Center) {
                        val ventana = teleProgreso in 0.72f..1f
                        Box(Modifier.size((110 - 56 * teleProgreso).dp)
                            .border(6.dp, if (ventana) Color(0xFF6CF0B8) else Oro, CircleShape))
                        Box(Modifier.size(54.dp).border(4.dp, Color.White.copy(alpha = 0.7f), CircleShape))
                        Text("¡PARRY!", color = OroLuz, fontWeight = FontWeight.Black, fontSize = 11.sp,
                            modifier = Modifier.align(Alignment.BottomCenter).offset(y = 16.dp)
                                .clip(RoundedCornerShape(5.dp)).background(Color(0xE60A0E14))
                                .border(2.dp, Oro, RoundedCornerShape(5.dp))
                                .padding(horizontal = 7.dp, vertical = 2.dp))
                    }
                }
                if (stagger && hp > 0) {
                    VoxelButton("⚡ ¡REMATE RÚNICO! ⚡", Oro, Color(0xFFA86F00),
                        Modifier.align(Alignment.Center).width(340.dp), 22) {
                        stagger = false; postura = 0
                        Sounds.remate()
                        furia = minOf(100, furia + 28)
                        toast = "¡REMATE RÚNICO! ¡Qué golpe de leyenda, campeón!"
                        DianVoice.speakNow(progress, toast, lugar.tono)
                        danar((hpMax * 0.28).toInt(), true)
                    }
                }
                if (hp <= 0) {
                    Column(Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("✨ ¡CHISPA ENCENDIDA! ✨", color = OroLuz, fontFamily = DisplayFont,
                            fontWeight = FontWeight.Black, fontSize = 30.sp)
                        VoxelButton("🏆 ¡ABRIR EL COFRE!", Color(0xFF2BD98F), EsmeraldaOsc,
                            Modifier.width(320.dp), 19) { onVictoria(correct, totalResp) }
                    }
                }
            }
            // Deck inferior 31/27/42
            Row(Modifier.fillMaxWidth().height(136.dp)
                .background(Brush.verticalGradient(listOf(Color(0xF0141922), Color(0xFA080A0F))))
                .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(0.31f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("💚 ÁNIMO", color = Color(0xFF6CF0B8), fontWeight = FontWeight.Black, fontSize = 11.sp)
                        Box(Modifier.weight(1f).height(15.dp).clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF090C11)).border(2.dp, SombraDura, RoundedCornerShape(4.dp))) {
                            Box(Modifier.fillMaxHeight().fillMaxWidth(animo / 100f)
                                .background(Brush.horizontalGradient(listOf(EsmeraldaOsc, Esmeralda, Fosforo))))
                        }
                    }
                    Box(Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF0A0C10)).border(2.dp, SombraDura, RoundedCornerShape(4.dp))) {
                        Box(Modifier.fillMaxHeight().fillMaxWidth(furia / 100f)
                            .background(Brush.horizontalGradient(listOf(Color(0xFFB82908), Furia, Oro))))
                    }
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        VoxelButton("🛡️\nPARRY", ParryAzul, ParryOsc, Modifier.weight(1f), 10, fillHeight = true) {
                            if (teleActivo) {
                                val perfecto = teleProgreso in 0.72f..1f
                                teleActivo = false
                                if (perfecto) {
                                    Sounds.parryClang()
                                    postura = minOf(100, postura + 42)
                                    furia = minOf(100, furia + 22)
                                    toast = "¡¡CLANG!! ¡PARRY DE LEYENDA!"
                                    if (postura >= 100 && !stagger) {
                                        stagger = true; Sounds.posturaRota()
                                        toast = "¡ESTÁ MAREADO! ¡Toca el REMATE RÚNICO!"
                                    }
                                } else {
                                    Sounds.block()
                                    postura = minOf(100, postura + 14)
                                    toast = "¡Buen escudo! Espera a que el aro llegue al verde para el CLANG."
                                }
                                DianVoice.speakNow(progress, toast, lugar.tono)
                            } else {
                                toast = "Espera el aro del jefe, campeón: ¡parry cuando llegue al verde!"
                            }
                        }
                        VoxelButton("💨\nESQUIVA", PiedraClara, Color(0xFF232B38), Modifier.weight(1f), 10, fillHeight = true) {
                            if (teleActivo) {
                                teleActivo = false; Sounds.esquiva()
                                toast = "¡Qué rol tan fino! Ni te tocó."
                                DianVoice.speakNow(progress, toast, lugar.tono)
                            } else toast = "¡Puro estilo! Esquiva cuando venga el ataque."
                        }
                        VoxelButton("🔥\nFURIA ${if (furiaCargas > 0) "×$furiaCargas" else "$furia%"}",
                            Furia, Color(0xFF9C2808), Modifier.weight(1f), 10,
                            enabled = furia >= 100, fillHeight = true) {
                            furia = 0; furiaCargas = 2; Sounds.furia()
                            toast = "¡¡FURIA DEL FÓSFORO ACTIVADA!! ¡GOLPES ×2!"
                            DianVoice.speakNow(progress, toast, lugar.tono)
                        }
                        VoxelButton("🧪\nESTUS $estus", Color(0xFF2BD98F), EsmeraldaOsc,
                            Modifier.weight(1f), 10, enabled = estus > 0 && animo < 100,
                            fillHeight = true) {
                            estus--; animo = minOf(100, animo + 45); Sounds.estus()
                            toast = "¡Batería cargada al máximo! ¡A darle!"
                            DianVoice.speakNow(progress, toast, lugar.tono)
                        }
                    }
                }
                Column(Modifier.weight(0.27f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PizarraCRT(a, b, answered != null, Modifier.fillMaxWidth(),
                        fontSize = 27, etiquetas = false)
                    if (answered != null && hp > 0) {
                        VoxelButton("▶ SIGUIENTE GOLPE", Color(0xFF2BD98F), EsmeraldaOsc,
                            Modifier.fillMaxWidth().weight(1f), 14, fillHeight = true) {
                            answered = null; dmgPop = null; pista = "👀 Pista de suma"; pregunta++
                        }
                    } else {
                        VoxelButton(pista, Piedra, Color(0xFF1B2230),
                            Modifier.fillMaxWidth().weight(1f), 11, fillHeight = true) {
                            pista = List(b) { "$a" }.joinToString(" + ") + " = ?"
                            Sounds.hint()
                        }
                    }
                }
                Column(Modifier.weight(0.42f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    opciones.chunked(2).forEach { fila ->
                        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            fila.forEach { v ->
                                OpcionBloque(v, when {
                                    answered == null -> 0
                                    v == a * b -> 1
                                    v == answered -> 2
                                    else -> 0
                                }, Modifier.weight(1f)) { responder(v) }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --------------------------- 5. Celebración --------------------------------
// Referencia: 38% Dian / 62% panel cofre con cinta, estrellas, stats.

@Composable
private fun CelebracionScreen(
    progress: Progress, s: Screen.Resultado,
    onMapa: () -> Unit, onBatalla: () -> Unit, onOtraVez: () -> Unit
) {
    val lugar = s.table?.let { lugarDe(it) }
    val stars = when { s.correct >= 6 -> 3; s.correct >= 5 -> 2; else -> 1 }
    val cinta = when {
        s.batalla -> "✨ ¡CHISPA ENCENDIDA!"
        s.jefeFinal -> "👑 ¡JEFE FINAL VENCIDO!"
        s.table != null -> "⚔️ ¡BATALLA DESBLOQUEADA!"
        else -> "🏆 ¡RETO COMPLETADO!"
    }
    val globo = when {
        s.batalla -> "¡INCREÍBLE! ¡Encendiste esta chispa y abriste el cofre dorado! ¡Estoy orgulloso de ti!"
        s.table != null -> "¡Misión completada! ¡El sello del jefe ya se rompió! ¿Listo para la batalla?"
        else -> "¡Qué gran aventura hoy! Descansa tus ojos, yo cuido las chispas."
    }
    LaunchedEffect(Unit) {
        Sounds.fanfare(); Sounds.cofre()
        DianVoice.speak(progress, globo, lugar?.tono ?: "alegre y cálido")
    }
    Box(Modifier.fillMaxSize()) {
        FondoEscena(lugar?.fondo ?: R.drawable.escena_reino, 0.35f)
        Column(Modifier.fillMaxSize()) {
            TopBar("Mapa", "🏆 Botín del Reino", null, progress) { onMapa() }
            Row(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 32.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                Column(Modifier.weight(0.38f), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DianImg(R.drawable.dian_saludando_encanto, Modifier.fillMaxHeight(0.55f))
                    Globo(globo, Modifier.fillMaxWidth(), fontSize = 12)
                }
                PanelPiedra(Modifier.weight(0.62f).fillMaxHeight(), fillHeight = true) {
                    Column(Modifier.fillMaxHeight().verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.clip(RoundedCornerShape(8.dp))
                            .background(Brush.verticalGradient(listOf(JefeRojo, JefeOsc)))
                            .border(3.dp, SombraDura, RoundedCornerShape(8.dp))
                            .padding(horizontal = 18.dp, vertical = 7.dp)) {
                            Text(cinta, color = Color.White, fontFamily = DisplayFont,
                                fontWeight = FontWeight.Black, fontSize = 20.sp)
                        }
                        Text("⭐".repeat(stars) + "☆".repeat(3 - stars), fontSize = 36.sp,
                            lineHeight = 38.sp)
                        Text("🎁", fontSize = 48.sp, lineHeight = 50.sp,
                            modifier = Modifier.clickable { Sounds.cofre() })
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("${s.correct}/${s.total}" to "aciertos",
                                "✨ ${progress.totalChispas()}/9" to "chispas",
                                "⭐ ${progress.totalStars()}" to "estrellitas").forEach { (v, l) ->
                                Column(Modifier.weight(1f).clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF0C1118))
                                    .border(2.dp, PiedraClara, RoundedCornerShape(8.dp))
                                    .padding(7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(v, color = OroLuz, fontFamily = DisplayFont,
                                        fontWeight = FontWeight.Black, fontSize = 18.sp)
                                    Text(l, color = Color(0xFFAEB9CB), fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (s.table != null && !s.batalla) {
                                VoxelButton("⚔️ ¡A LA BATALLA!", JefeRojo, JefeOsc,
                                    Modifier.weight(1.4f), 16) { onBatalla() }
                            } else {
                                VoxelButton("▶ SIGUIENTE", Color(0xFF2BD98F), EsmeraldaOsc,
                                    Modifier.weight(1.4f), 16) { onMapa() }
                            }
                            VoxelButton("🗺️ MAPA", Oro, Color(0xFFA86F00),
                                Modifier.weight(1f), 15) { onMapa() }
                            VoxelButton("🔄 OTRA VEZ", PiedraClara, Color(0xFF232B38),
                                Modifier.weight(1f), 14) { onOtraVez() }
                        }
                    }
                }
            }
        }
    }
}

// ------------------------------ 6. Secreto ---------------------------------
// Referencia: 44% controles / 56% bandeja de bloques rúnicos.

@Composable
private fun SecretoScreen(progress: Progress, onBack: () -> Unit) {
    var a by remember { mutableIntStateOf(4) }
    var b by remember { mutableIntStateOf(3) }
    var resaltado by remember { mutableIntStateOf(-1) }
    var globo by remember {
        mutableStateOf("El celeste es el multiplicando, el que se suma. " +
            "El rosa es el multiplicador: cuántas veces se suma.")
    }
    LaunchedEffect(Unit) { DianVoice.speak(progress, globo) }
    LaunchedEffect(a, b) {
        for (g in 0 until b) { resaltado = g; Sounds.contar(g); delay(380) }
        resaltado = -1
    }
    Box(Modifier.fillMaxSize()) {
        FondoEscena(R.drawable.escena_bosque, 0.45f)
        Column(Modifier.fillMaxSize()) {
            TopBar("Campamento", "📺 El Secreto de Dian", "FORJA MÁGICA", progress) { onBack() }
            Row(Modifier.weight(1f).fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                PanelPiedra(Modifier.weight(0.44f).fillMaxHeight(), fillHeight = true) {
                    Column(Modifier.fillMaxHeight().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        PizarraCRT(a, b, true, Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Stepper("Multiplicando (a)", MultA, a, Modifier.weight(1f)) {
                                a = (a + it).coerceIn(2, 10)
                            }
                            Stepper("Multiplicador (b)", MultB, b, Modifier.weight(1f)) {
                                b = (b + it).coerceIn(2, 10)
                            }
                        }
                        VoxelButton("🔄 ¡GÍRALO! (a × b = b × a)", Oro, Color(0xFFA86F00),
                            Modifier.fillMaxWidth(), 17) {
                            val t = a; a = b; b = t; Sounds.pop()
                            globo = "¡Girado! Ahora el $a se suma $b veces… ¡y da lo mismo: ${a * b}!"
                            DianVoice.speakNow(progress, globo)
                        }
                        Row(verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DianImg(R.drawable.dian_presentando_analitica,
                                Modifier.width(78.dp).height(72.dp))
                            Globo(globo, Modifier.weight(1f), fontSize = 12)
                        }
                    }
                }
                PanelPiedra(Modifier.weight(0.56f).fillMaxHeight(), fillHeight = true) {
                    Column(Modifier.fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("✦ Bandeja de Bloques Rúnicos", color = OroLuz,
                            fontFamily = DisplayFont, fontWeight = FontWeight.Black, fontSize = 16.sp)
                        BandejaPuntitos(a, b, resaltado, Modifier.fillMaxWidth().weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun Stepper(label: String, color: Color, valor: Int,
                    modifier: Modifier = Modifier, onDelta: (Int) -> Unit) {
    Column(modifier.clip(RoundedCornerShape(10.dp)).background(Color(0xFF0E131C))
        .border(2.dp, PiedraClara, RoundedCornerShape(10.dp)).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = color, fontSize = 11.sp, fontWeight = FontWeight.Black)
        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VoxelButton("−", Piedra, Color(0xFF1B2230), Modifier.width(52.dp), 20) { onDelta(-1) }
            Text("$valor", color = color, fontFamily = DisplayFont,
                fontWeight = FontWeight.Black, fontSize = 28.sp)
            VoxelButton("+", ParryAzul, ParryOsc, Modifier.width(52.dp), 20) { onDelta(1) }
        }
    }
}

// ------------------------------- 7. Botín ----------------------------------
// Referencia: 36% vista previa Dian / 64% chispas + skins.

@Composable
private fun BotinScreen(progress: Progress, onBack: () -> Unit) {
    var refresh by remember { mutableIntStateOf(0) }
    val equipada = remember(refresh) { skinDe(progress) }
    Box(Modifier.fillMaxSize()) {
        FondoEscena(R.drawable.escena_ciudad, 0.45f)
        Column(Modifier.fillMaxSize()) {
            TopBar("Campamento", "🏆 Armería y Chispas", null, progress, refresh) { onBack() }
            Row(Modifier.weight(1f).fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                PanelPiedra(Modifier.weight(0.36f).fillMaxHeight(), fillHeight = true) {
                    Column(Modifier.fillMaxHeight().verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("VISTA PREVIA DE DIAN", color = OroLuz,
                            fontWeight = FontWeight.Black, fontSize = 11.sp)
                        Box(contentAlignment = Alignment.BottomEnd) {
                            DianImg(R.drawable.dian_saludando_feliz, Modifier.fillMaxHeight(0.58f))
                            Text("🗡️", fontSize = 40.sp,
                                color = equipada.hoja,
                                modifier = Modifier.offset(x = (-6).dp, y = (-30).dp))
                        }
                        Text("Hoja equipada: ${equipada.nombre}", color = Pergamino,
                            fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                        HudStats(progress, refresh)
                    }
                }
                Column(Modifier.weight(0.64f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PanelPiedra(Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("✨ Las 9 Chispas de Luz", color = OroLuz,
                                fontFamily = DisplayFont, fontWeight = FontWeight.Black, fontSize = 15.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Lugares.forEach { l ->
                                    val on = progress.chispaEncendida(l.table)
                                    Column(Modifier.weight(1f).clip(RoundedCornerShape(7.dp))
                                        .background(if (on) Color(0x24FFC82E) else Color(0xFF0C1017))
                                        .border(2.dp, if (on) Oro else Piedra, RoundedCornerShape(7.dp))
                                        .padding(vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(if (on) "✨" else "🌑", fontSize = 16.sp)
                                        Text("×${l.table}", color = if (on) OroLuz else Color(0xFFAEB9CB),
                                            fontWeight = FontWeight.Black, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                    PanelPiedra(Modifier.fillMaxWidth().weight(1f), fillHeight = true) {
                        Column(Modifier.fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("⚔️ Hojas y Escudos Rúnicos (por Coronas)", color = OroLuz,
                                fontFamily = DisplayFont, fontWeight = FontWeight.Black, fontSize = 15.sp)
                            Skins.chunked(2).forEach { fila ->
                                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    fila.forEach { skin ->
                                        val desbloqueada = progress.coronas() >= skin.coronasReq
                                        val esEquipada = equipada.id == skin.id
                                        Row(Modifier.weight(1f).fillMaxHeight()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFF10151E))
                                            .border(3.dp, if (esEquipada) Esmeralda else Piedra,
                                                RoundedCornerShape(10.dp))
                                            .clickable(enabled = desbloqueada) {
                                                progress.skinEquipada = skin.id
                                                Sounds.star(); refresh++
                                            }
                                            .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Box(Modifier.size(34.dp).clip(RoundedCornerShape(7.dp))
                                                .background(Brush.verticalGradient(
                                                    listOf(skin.brillo, skin.hoja)))
                                                .border(2.dp, SombraDura, RoundedCornerShape(7.dp)),
                                                contentAlignment = Alignment.Center) {
                                                Text(if (desbloqueada) "🗡️" else "🔒", fontSize = 17.sp)
                                            }
                                            Column {
                                                Text(skin.nombre, color = Pergamino,
                                                    fontWeight = FontWeight.Black, fontSize = 14.sp)
                                                Text(if (esEquipada) "✔ Equipada"
                                                    else if (desbloqueada) skin.desc
                                                    else "Necesitas ${skin.coronasReq} coronas 👑",
                                                    color = Color(0xFFAEB9CB), fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ------------------------------ 8. Ajustes ---------------------------------
// Referencia: grid 1fr/1fr, toggles rúnicos, llave Gemini solo adultos,
// borrar progreso. Conserva reinicio sin borrar llave ni voz.

@Composable
private fun AjustesScreen(progress: Progress, onBack: () -> Unit, onReiniciado: () -> Unit) {
    var sonido by remember { mutableStateOf(progress.soundEnabled) }
    var voz by remember { mutableStateOf(progress.voiceEnabled) }
    var heroe by remember { mutableStateOf(progress.modoHeroe) }
    var llave by remember { mutableStateOf(progress.geminiApiKey) }
    var confirmando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf<String?>(null) }
    Box(Modifier.fillMaxSize()) {
        FondoEscena(R.drawable.escena_puente, 0.5f)
        Column(Modifier.fillMaxSize()) {
            TopBar("Campamento", "⚙️ Ajustes del Calabozo", null, progress) { onBack() }
            Row(Modifier.weight(1f).fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                PanelPiedra(Modifier.weight(1f).fillMaxHeight(), fillHeight = true) {
                    Column(Modifier.fillMaxHeight().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        ToggleRuna("🔊 Sonidos y clangs de combate", sonido) {
                            sonido = it; progress.soundEnabled = it; Sounds.enabled = it
                            if (it) Sounds.pop()
                        }
                        ToggleRuna("🗣️ Voz de Dian (Gemini)", voz) {
                            voz = it; progress.voiceEnabled = it
                        }
                        ToggleRuna("⚔️ Modo Héroe — jefes más fuertes y telegrafos rápidos", heroe) {
                            heroe = it; progress.modoHeroe = it
                        }
                        Spacer(Modifier.height(8.dp))
                        VoxelButton("▶ Probar la voz de Dian", Color(0xFF2BD98F), EsmeraldaOsc,
                            Modifier.fillMaxWidth(), 15) {
                            if (progress.geminiApiKey.isBlank()) {
                                mensaje = "Pega primero la llave de Gemini (solo adultos) y guarda."
                            } else if (!progress.voiceEnabled) {
                                mensaje = "La voz está apagada en el interruptor de arriba."
                            } else {
                                mensaje = "Dian está saludando… si no se oye, revisa internet y la llave."
                                DianVoice.speakNow(progress,
                                    "¡Biiip! ¡Hola, campeón! Mi voz funciona de maravilla.")
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        if (!confirmando) {
                            VoxelButton("🗑️ Reiniciar el juego", JefeRojo, JefeOsc,
                                Modifier.fillMaxWidth(), 15) { confirmando = true }
                        } else {
                            Globo("¿Seguro? Se borran estrellitas, chispas, coronas y progreso. " +
                                "La llave de Gemini y la voz NO se tocan.", Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                VoxelButton("✔ SÍ, REINICIAR", JefeRojo, JefeOsc,
                                    Modifier.weight(1f), 14) {
                                    progress.reiniciarJuego(); onReiniciado()
                                }
                                VoxelButton("✖ CANCELAR", PiedraClara, Color(0xFF232B38),
                                    Modifier.weight(1f), 14) { confirmando = false }
                            }
                        }
                        mensaje?.let {
                            Spacer(Modifier.height(8.dp))
                            Globo(it, Modifier.fillMaxWidth())
                        }
                    }
                }
                PanelPiedra(Modifier.weight(1f).fillMaxHeight(), fillHeight = true) {
                    Column(Modifier.fillMaxHeight().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text("🔑 Llave API de Gemini (solo adultos)", color = OroLuz,
                            fontFamily = DisplayFont, fontWeight = FontWeight.Black, fontSize = 16.sp)
                        Text("La voz real de Dian usa esta llave gratuita de Google AI Studio " +
                            "y vive solo en este teléfono. Sin llave o sin internet, el juego " +
                            "sigue igual con sonidos y globos de texto.",
                            color = Color(0xFFC7D3E3), fontSize = 12.sp, lineHeight = 16.sp)
                        OutlinedTextField(
                            value = llave, onValueChange = { llave = it },
                            placeholder = { Text("Pega aquí la llave…", color = Color(0xFF8A95A8)) },
                            singleLine = true, modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Pergamino,
                                unfocusedTextColor = Pergamino,
                                focusedContainerColor = Color(0xFF0E131C),
                                unfocusedContainerColor = Color(0xFF0E131C),
                                cursorColor = Fosforo,
                                focusedBorderColor = Fosforo,
                                unfocusedBorderColor = PiedraClara
                            )
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            VoxelButton("💾 Guardar llave", Color(0xFF2BD98F), EsmeraldaOsc,
                                Modifier.weight(1f), 14) {
                                progress.geminiApiKey = llave
                                mensaje = if (llave.isBlank()) "Llave borrada. Dian seguirá con globos y sonidos."
                                    else "¡Llave guardada solo en este teléfono! Prueba la voz."
                                Sounds.star()
                            }
                            VoxelButton("🗑️ Borrar llave", PiedraClara, Color(0xFF232B38),
                                Modifier.weight(1f), 14) {
                                llave = ""; progress.geminiApiKey = ""
                                mensaje = "Llave borrada."
                            }
                        }
                        Row(verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DianImg(R.drawable.dian_pensando_analitica,
                                Modifier.width(78.dp).height(72.dp))
                            Globo("¡Biiip! Aquí un adulto ajusta mi equipo. " +
                                "En batalla toca PARRY cuando el aro llegue al verde.",
                                Modifier.weight(1f), fontSize = 12)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleRuna(label: String, on: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Pergamino, fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp, modifier = Modifier.weight(1f))
        Box(Modifier.width(58.dp).height(32.dp).clip(RoundedCornerShape(6.dp))
            .background(if (on) Color(0xFF144D38) else Color(0xFF10151D))
            .border(3.dp, SombraDura, RoundedCornerShape(6.dp))
            .clickable { onChange(!on) }) {
            Box(Modifier.offset(x = if (on) 27.dp else 3.dp, y = 2.dp)
                .size(22.dp).clip(RoundedCornerShape(4.dp))
                .background(if (on) Esmeralda else Color(0xFF8A95A8))
                .border(2.dp, SombraDura, RoundedCornerShape(4.dp)))
        }
    }
}
