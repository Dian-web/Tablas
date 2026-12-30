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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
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
    val enemigoEmoji: String
)

private val Lugares = listOf(
    Lugar(
        2, "Bosque de los Dúos", "🌲",
        "Enciende las luciérnagas contando de 2 en 2.",
        R.drawable.escena_bosque, R.drawable.escena_bosque_blur,
        "Shhh… en el Bosque de los Dúos las luciérnagas vuelan de dos en dos. " +
            "Si cuentas bien, ¡encenderán la primera chispa!",
        "misterioso y susurrante, como contando un secreto mágico",
        "Búho de las Sombras", "🦉"
    ),
    Lugar(
        3, "Aldea de las Tres Casas", "🏡",
        "Ayuda en el mercadito sumando de 3 en 3.",
        R.drawable.escena_aldea, R.drawable.escena_aldea_blur,
        "¡Bienvenido a la Aldea de las Tres Casas! En el mercadito todo se vende " +
            "de tres en tres. Ayúdame a contar, campeón.",
        "cálido y alegre, como un vecino amable del mercado",
        "Mapache Travieso", "🦝"
    ),
    Lugar(
        4, "Puente de las Cuatro Torres", "🏰",
        "Cruza el puente contando las torres de 4 en 4.",
        R.drawable.escena_puente, R.drawable.escena_puente_blur,
        "Este puente lleva al castillo, y sus torres se cuentan de cuatro en cuatro. " +
            "¡Crucemos con valentía, campeón!",
        "valiente y aventurero, como un caballero amable",
        "Dragón del Puente", "🐲"
    ),
    Lugar(
        5, "Playa de las Cinco Estrellas", "⭐",
        "Junta estrellas de mar de 5 en 5.",
        R.drawable.escena_playa, R.drawable.escena_playa_blur,
        "¡Qué bonita playa! Las estrellas de mar llegan de cinco en cinco con las olas. " +
            "Vamos a juntarlas todas.",
        "alegre y soleado, relajado como un día de playa",
        "Cangrejo Pincitas", "🦀"
    ),
    Lugar(
        6, "Montaña de los Seis Picos", "🏔️",
        "Sube en teleférico sumando de 6 en 6.",
        R.drawable.escena_montana, R.drawable.escena_montana_blur,
        "¡Brrr, qué frío en la Montaña de los Seis Picos! El teleférico sube contando " +
            "de seis en seis. ¡Agárrate fuerte!",
        "fresco y aventurero, con mucha emoción",
        "Cabra de la Cumbre", "🐐"
    ),
    Lugar(
        7, "Desierto de las Siete Dunas", "🏜️",
        "Encuentra el oasis contando de 7 en 7.",
        R.drawable.escena_desierto, R.drawable.escena_desierto_blur,
        "En el Desierto de las Siete Dunas hay un oasis escondido. " +
            "Las dunas se cuentan de siete en siete… ¿lo encontraremos?",
        "tranquilo y mágico, como contando un cuento del desierto",
        "Camello Gruñón", "🐫"
    ),
    Lugar(
        8, "Ciudad de las Ocho Luces", "🌃",
        "Enciende las luces de la ciudad de 8 en 8.",
        R.drawable.escena_ciudad, R.drawable.escena_ciudad_blur,
        "¡Mira la Ciudad de las Ocho Luces! Cuando cae la noche, las luces se encienden " +
            "de ocho en ocho. ¡A iluminarla, campeón!",
        "emocionante y con energía, como una noche de fiesta en la ciudad",
        "Robot Apagaluces", "🤖"
    ),
    Lugar(
        9, "Volcán de los Nueve Ríos", "🌋",
        "Junta cristales brillantes de 9 en 9.",
        R.drawable.escena_volcan, R.drawable.escena_volcan_blur,
        "El Volcán de los Nueve Ríos guarda cristales que brillan de nueve en nueve. " +
            "No da miedo, campeón: ¡es una aventura!",
        "épico y valiente, emocionante pero sin dar miedo",
        "Lagarto de Lava", "🦎"
    ),
    Lugar(
        10, "Reino del Diez", "👑",
        "¡El jefe final! Todas las tablas revueltas.",
        R.drawable.escena_reino, R.drawable.escena_reino_blur,
        "¡Llegamos al Reino del Diez, el lugar más majestuoso de todos! " +
            "Aquí te espera el jefe final con todas las tablas revueltas.",
        "majestuoso y épico, como un heraldo real anunciando a un héroe",
        "Dragón Dorado", "🐉"
    )
)

private fun lugarDe(table: Int): Lugar = Lugares.first { it.table == table }

// ----------------------------- Sonidos suaves ------------------------------

private object Sounds {
    private fun playNotes(notes: List<Pair<Double, Int>>) {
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
                    loadOrFetch(key, line)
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
                try {
                    val pcm = loadOrFetch(key, line)
                    if (pcm != null) playPcm(pcm)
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
            return readDisk(id)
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
            connectTimeout = 8000
            readTimeout = 20000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("x-goog-api-key", apiKey)
        }
        conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        if (conn.responseCode !in 200..299) return null
        val json = JSONObject(conn.inputStream.bufferedReader().readText())
        val data = json.optJSONArray("candidates")
            ?.optJSONObject(0)
            ?.optJSONObject("content")
            ?.optJSONArray("parts")
            ?.optJSONObject(0)
            ?.optJSONObject("inlineData")
            ?.optString("data")
            .orEmpty()
        if (data.isEmpty()) return null
        return Base64.decode(data, Base64.DEFAULT)
    }

    // Gemini devuelve PCM crudo: 24 kHz, mono, 16 bits. Se reproduce un
    // pelito más rápido (×1.07) para que no se oiga lento, sin apurarlo.
    private fun playPcm(pcm: ByteArray) {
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
        track.write(pcm, 0, pcm.size)
        track.playbackRate = 25700
        track.play()
        Thread.sleep((pcm.size * 1000L / (24000 * 2) * 100 / 107) + 120)
        track.release()
    }
}

// ------------------------------ Pantallas ----------------------------------

private sealed interface Screen {
    data object Inicio : Screen
    data object Intro : Screen
    data object Mapa : Screen
    data object QueEs : Screen
    data object Ajustes : Screen
    data object Botin : Screen
    data class Aprender(val table: Int) : Screen
    data class Batalla(val table: Int) : Screen
    data class Practicar(val table: Int?, val jefeFinal: Boolean = false) : Screen
    data class Resultado(
        val table: Int?,
        val correct: Int,
        val total: Int,
        val jefeFinal: Boolean = false
    ) : Screen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TablasApp() }
    }
}

@Composable
private fun TablasApp() {
    val context = LocalContext.current
    val progress = remember { Progress(context) }
    remember { DianVoice.init(context) }
    var screen by remember { mutableStateOf<Screen>(Screen.Inicio) }
    var homeRefresh by remember { mutableIntStateOf(0) }

    BackHandler(enabled = screen !is Screen.Inicio) {
        screen = when (screen) {
            Screen.Mapa, Screen.Intro, Screen.QueEs, Screen.Ajustes, Screen.Botin -> Screen.Inicio
            else -> Screen.Mapa
        }
        homeRefresh++
    }

    Box(Modifier.fillMaxSize()) {
        Fondo()
        Box(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
        ) {
            when (val s = screen) {
                Screen.Inicio -> InicioScreen(
                    progress = progress,
                    refreshKey = homeRefresh,
                    onJugar = {
                        screen = if (progress.introVista) Screen.Mapa else Screen.Intro
                    },
                    onQueEs = { screen = Screen.QueEs },
                    onReto = { screen = Screen.Practicar(null) },
                    onBotin = { screen = Screen.Botin },
                    onAjustes = { screen = Screen.Ajustes }
                )
                Screen.Intro -> IntroScreen(
                    progress = progress,
                    onTerminar = {
                        progress.introVista = true
                        screen = Screen.Mapa
                    }
                )
                Screen.Mapa -> MapaScreen(
                    progress = progress,
                    refreshKey = homeRefresh,
                    onBack = { screen = Screen.Inicio },
                    onLugar = { screen = Screen.Aprender(it) },
                    onReto = { screen = Screen.Practicar(null) }
                )
                Screen.QueEs -> QueEsScreen(progress = progress, onBack = { screen = Screen.Inicio })
                Screen.Botin -> BotinScreen(
                    progress = progress,
                    onBack = { screen = Screen.Inicio }
                )
                Screen.Ajustes -> AjustesScreen(
                    progress = progress,
                    onBack = { screen = Screen.Inicio },
                    onReiniciado = {
                        // Juego nuevo: al inicio, y la intro vuelve a salir
                        // al tocar ¡JUGAR! (intro_vista se borró).
                        homeRefresh++
                        screen = Screen.Inicio
                    }
                )
                is Screen.Aprender -> AprenderScreen(
                    progress = progress,
                    table = s.table,
                    onBack = { screen = Screen.Mapa },
                    onPracticar = { screen = Screen.Practicar(s.table) },
                    onJefeFinal = { screen = Screen.Practicar(null, jefeFinal = true) },
                    onBatalla = { screen = Screen.Batalla(s.table) }
                )
                is Screen.Batalla -> BatallaScreen(
                    progress = progress,
                    table = s.table,
                    onBack = { screen = Screen.Aprender(s.table) },
                    onMapa = {
                        screen = Screen.Mapa
                        homeRefresh++
                    }
                )
                is Screen.Practicar -> PracticarScreen(
                    progress = progress,
                    table = s.table,
                    jefeFinal = s.jefeFinal,
                    onBack = { screen = Screen.Mapa },
                    onFinish = { correct, total ->
                        screen = Screen.Resultado(s.table, correct, total, s.jefeFinal)
                    }
                )
                is Screen.Resultado -> ResultadoScreen(
                    table = s.table,
                    correct = s.correct,
                    total = s.total,
                    jefeFinal = s.jefeFinal,
                    progress = progress,
                    onOtraVez = { screen = Screen.Practicar(s.table, s.jefeFinal) },
                    onBatalla = { s.table?.let { screen = Screen.Batalla(it) } },
                    onHome = {
                        screen = Screen.Mapa
                        homeRefresh++
                    }
                )
            }
        }
    }
}

// ------------------------------- Fondo -------------------------------------

@Composable
private fun Fondo() {
    val transition = rememberInfiniteTransition(label = "fondo")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift"
    )
    Canvas(Modifier.fillMaxSize()) {
        // Obsidiana cálida con resplandor de antorcha y fósforo CRT.
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF1C2432), Obsidiana, Abismo)
            )
        )
        val glows = listOf(
            Triple(0.14f, 0.10f, 150f) to Fosforo,
            Triple(0.88f, 0.16f, 170f) to Oro,
            Triple(0.82f, 0.84f, 190f) to Furia,
            Triple(0.08f, 0.88f, 150f) to ParryAzul,
            Triple(0.55f, 0.45f, 220f) to Esmeralda
        )
        glows.forEachIndexed { i, (pos, color) ->
            val wobble = sin((drift * 2 * PI + i).toDouble()).toFloat() * 16f
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(color.copy(alpha = 0.16f), Color.Transparent)
                ),
                radius = pos.third,
                center = Offset(size.width * pos.first, size.height * pos.second + wobble)
            )
        }
        // Viñeta de cueva: bordes más oscuros, centro vivo.
        drawRect(
            brush = Brush.radialGradient(
                listOf(Color.Transparent, Abismo.copy(alpha = 0.55f)),
                center = Offset(size.width / 2, size.height * 0.45f),
                radius = size.maxDimension * 0.75f
            )
        )
    }
}

// ---------------------------- Piezas comunes -------------------------------

@Composable
private fun BigButton(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    textColor: Color = Color.White,
    fontSize: Int = 24,
    onClick: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val shape = RoundedCornerShape(8.dp)
    // Botón bloque voxel (Dungeons): bisel luminoso arriba, sombra dura
    // desplazada y squash físico al presionar, sin blur.
    Box(modifier.padding(bottom = 7.dp)) {
        Box(
            Modifier
                .matchParentSize()
                .offset(y = if (pressed) 2.dp else 7.dp)
                .clip(shape)
                .background(SombraDura)
        )
        Box(
            Modifier
                .fillMaxWidth()
                .offset(y = if (pressed) 5.dp else 0.dp)
                .clip(shape)
                .background(color)
                .border(3.dp, SombraDura, shape)
                .clickable(
                    interactionSource = interaction,
                    indication = null
                ) {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                }
                .padding(horizontal = 18.dp, vertical = 15.dp),
            contentAlignment = Alignment.Center
        ) {
            // Brillo de bisel superior, duro y recto.
            Box(
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.28f),
                                Color.White.copy(alpha = 0f),
                                Color.Black.copy(alpha = 0.14f)
                            )
                        )
                    )
            )
            Text(
                text,
                color = textColor,
                fontSize = fontSize.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BackButton(onBack: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    Box(Modifier.padding(bottom = 5.dp)) {
        Box(
            Modifier
                .matchParentSize()
                .offset(y = 5.dp)
                .clip(shape)
                .background(CacaoOscuro)
        )
        Box(
            Modifier
                .height(54.dp)
                .clip(shape)
                .background(Papel)
                .border(3.dp, Cacao, shape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { Sounds.piedra(); onBack() }
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("⬅️ Atrás", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Ink)
        }
    }
}

@Composable
private fun StarsRow(earned: Int, total: Int = 3, size: Int = 30) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(total) { i ->
            Text(if (i < earned) "⭐" else "☆", fontSize = size.sp)
        }
    }
}

/**
 * Dibujo de la lógica: a sumado b veces, o sea b filas
 * con a puntitos en cada fila. Así se VE qué significa a × b.
 */
@Composable
private fun GruposVisual(
    a: Int,
    b: Int,
    color: Color,
    modifier: Modifier = Modifier,
    showCount: Boolean = true,
    fondoBlur: Int? = null
) {
    val dot = when {
        maxOf(a, b) <= 5 -> 26.dp
        maxOf(a, b) <= 7 -> 21.dp
        else -> 16.dp
    }
    // Conteo uno por uno: cada grupo se enciende con su nota, en orden,
    // para que se vea y se oiga «a sumado b veces» (misión y secreto).
    var grupoActivo by remember(a, b) { mutableIntStateOf(-1) }
    LaunchedEffect(a, b) {
        grupoActivo = -1
        delay(280)
        for (i in 0 until b) {
            grupoActivo = i
            Sounds.contar(i)
            delay(360)
        }
        grupoActivo = b // todos encendidos al terminar de contar
    }
    Cristal(modifier = modifier, fondoBlur = fondoBlur, shape = RoundedCornerShape(12.dp)) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(color = MultAOsc)) { append("$a") }
                append(" sumado ")
                withStyle(SpanStyle(color = MultBOsc)) { append("$b") }
                append(if (b == 1) " vez" else " veces")
            },
            color = Ink,
            fontSize = 20.sp,
            fontWeight = FontWeight.Black
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                "multiplicando: $a",
                color = MultAOsc,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                "multiplicador: $b",
                color = MultBOsc,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(b) { row ->
                val encendido = row <= grupoActivo
                Row(
                    Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            MultB.copy(alpha = if (row == grupoActivo) 0.38f else 0.14f)
                        )
                        .border(
                            2.dp,
                            if (row == grupoActivo) MultBOsc else MultB.copy(alpha = 0.45f),
                            RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(a) {
                        Box(
                            Modifier
                                .size(dot)
                                .clip(CircleShape)
                                .background(if (encendido) MultA else MultA.copy(alpha = 0.25f))
                                .border(2.dp, MultAOsc, CircleShape)
                        )
                    }
                    Text(
                        "= $a",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = if (encendido) MultAOsc else Ink.copy(alpha = 0.4f)
                    )
                }
            }
        }
        if (showCount) {
            Text(
                sumaRepetida(a, b) + " = ${a * b}",
                color = Ink.copy(alpha = 0.8f),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
    }
}

/** "3 + 3 + 3 + 3" para 3 × 4 (el a repetido b veces). */
private fun sumaRepetida(a: Int, b: Int): String =
    if (b <= 6) List(b) { a.toString() }.joinToString(" + ")
    else "$a + $a + $a + … + $a"


/**
 * Panel «Taller de Cartón y Fósforo»: papel crema, borde cacao grueso y
 * sombra dura desplazada. La escena se intuye apenas tras el papel.
 */
@Composable
private fun Cristal(
    modifier: Modifier = Modifier,
    fondoBlur: Int? = null,
    shape: Shape = RoundedCornerShape(18.dp),
    content: @Composable () -> Unit
) {
    Box(modifier.padding(bottom = 6.dp, end = 4.dp)) {
        Box(
            Modifier
                .matchParentSize()
                .offset(x = 4.dp, y = 6.dp)
                .clip(shape)
                .background(CacaoOscuro.copy(alpha = 0.85f))
        )
        Box(
            Modifier
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFF9F1DE), Pergamino, Color(0xFFE4D3B0))
                    )
                )
                .border(3.dp, Cacao, shape)
        ) {
            if (fondoBlur != null) {
                Image(
                    painter = painterResource(fondoBlur),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer(alpha = 0.16f)
                )
            }
            content()
        }
    }
}

// --------------------------- Fondo de escenario ----------------------------

@Composable
private fun FondoEscena(fondo: Int, velo: Float = 0.30f) {
    // Fondo vivo con Ken Burns lento: zoom y paneo suaves, sin marear.
    val transition = rememberInfiniteTransition(label = "kenburns")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kenburns-drift"
    )
    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(fondo),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = 1.07f + 0.05f * drift,
                    scaleY = 1.07f + 0.05f * drift,
                    translationX = (drift - 0.5f) * 26f
                )
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Obsidiana.copy(alpha = velo),
                            Obsidiana.copy(alpha = velo * 0.35f),
                            Abismo.copy(alpha = 0.45f)
                        )
                    )
                )
        )
    }
}

/** Chispas doradas flotando hacia arriba, como fósforos encendidos. */
@Composable
private fun ChispasFlotando(modifier: Modifier = Modifier, cantidad: Int = 26) {
    val transition = rememberInfiniteTransition(label = "chispas")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "chispas-t"
    )
    val semillas = remember {
        List(cantidad) {
            Triple(Random.nextFloat(), Random.nextFloat(), 0.5f + Random.nextFloat())
        }
    }
    Canvas(modifier) {
        semillas.forEach { (x0, fase, velocidad) ->
            val progreso = (t * velocidad + fase) % 1f
            val x = x0 * size.width +
                sin((progreso * 6.28 + fase * 20).toDouble()).toFloat() * 18f
            val y = size.height * (1f - progreso)
            val alpha = (sin((progreso * PI).toDouble()).toFloat()).coerceIn(0f, 1f)
            drawCircle(
                color = DoradoChispa.copy(alpha = alpha * 0.85f),
                radius = 3f + 3f * alpha,
                center = Offset(x, y)
            )
            drawCircle(
                color = Color.White.copy(alpha = alpha * 0.7f),
                radius = 1.6f,
                center = Offset(x, y)
            )
        }
    }
}

/** Título esculpido dorado con extrusión cacao, estilo menú de aventura. */
@Composable
private fun TituloEsculpido(texto: String, fontSize: Int = 54) {
    Box(contentAlignment = Alignment.Center) {
        listOf(6 to 6, 4 to 4, 2 to 2).forEach { (dx, dy) ->
            Text(
                texto,
                fontSize = fontSize.sp,
                fontWeight = FontWeight.Black,
                color = CacaoOscuro,
                textAlign = TextAlign.Center,
                modifier = Modifier.offset(x = dx.dp, y = dy.dp)
            )
        }
        Text(
            texto,
            fontSize = fontSize.sp,
            fontWeight = FontWeight.Black,
            color = DoradoChispa,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun TarjetaTitulo(
    texto: String,
    fontSize: Int = 42,
    fondoBlur: Int? = null,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Box(modifier.padding(bottom = 6.dp)) {
        Box(
            Modifier
                .matchParentSize()
                .offset(y = 6.dp)
                .clip(shape)
                .background(CacaoOscuro)
        )
        Box(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(DoradoChispa)
                .border(3.dp, Cacao, shape)
                .padding(horizontal = 16.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                texto,
                fontSize = fontSize.sp,
                fontWeight = FontWeight.Black,
                color = CacaoOscuro,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ---------------------- Piezas del calabozo -------------------------------

/** Panel de piedra tallada con remaches de hierro (Dungeons). */
@Composable
private fun PanelPiedra(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    Box(modifier.padding(bottom = 6.dp)) {
        Box(
            Modifier
                .matchParentSize()
                .offset(y = 6.dp)
                .clip(shape)
                .background(SombraDura)
        )
        Box(
            Modifier
                .clip(shape)
                .background(Brush.verticalGradient(listOf(Piedra, Basalto)))
                .border(3.dp, SombraDura, shape)
        ) {
            Canvas(Modifier.matchParentSize()) {
                val r = 4f
                val inset = 12f
                listOf(
                    Offset(inset, inset), Offset(size.width - inset, inset),
                    Offset(inset, size.height - inset),
                    Offset(size.width - inset, size.height - inset)
                ).forEach { c ->
                    drawCircle(Color(0xFF6C7B94), radius = r, center = c)
                    drawCircle(Obsidiana, radius = r * 0.45f, center = c)
                }
            }
            content()
        }
    }
}

/** Pastilla de estadística oscura: ⭐, ✨ chispas, 👑 coronas. */
@Composable
private fun StatPill(texto: String, color: Color = Pergamino) {
    Box(
        Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF10151D))
            .border(2.dp, PiedraClara, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(texto, fontSize = 18.sp, fontWeight = FontWeight.Black, color = color)
    }
}

/**
 * Fogata rúnica del Campamento Vivo: círculo de runas, piedras, troncos
 * y llamas animadas. El fuego crece con las chispas encendidas.
 */
@Composable
private fun FogataRunica(chispas: Int, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "fogata")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fogata-t"
    )
    Canvas(modifier) {
        val cx = size.width / 2
        val baseY = size.height * 0.82f
        val escala = 0.75f + chispas * 0.045f
        // Resplandor cálido
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Furia.copy(alpha = 0.35f), Color.Transparent)
            ),
            radius = size.minDimension * 0.62f * escala,
            center = Offset(cx, baseY - size.height * 0.22f)
        )
        // Círculo rúnico en el suelo
        drawOval(
            color = Fosforo.copy(alpha = 0.55f + 0.3f * t),
            topLeft = Offset(cx - size.width * 0.42f, baseY - size.height * 0.10f),
            size = Size(size.width * 0.84f, size.height * 0.20f),
            style = Stroke(width = 3f)
        )
        for (i in 0 until 9) {
            val ang = i * (2 * PI / 9) + t * 0.25
            val rx = cx + cos(ang).toFloat() * size.width * 0.42f
            val ry = baseY + sin(ang).toFloat() * size.height * 0.10f
            drawCircle(
                if (i < chispas) FosforoBrillo else PiedraClara,
                radius = if (i < chispas) 5f else 3.5f,
                center = Offset(rx, ry)
            )
        }
        // Piedras del fogón
        for (i in 0 until 7) {
            val ang = PI * (0.08 + i * 0.14)
            val rx = cx + cos(ang).toFloat() * size.width * 0.30f
            val ry = baseY + sin(ang).toFloat() * size.height * 0.055f
            drawRoundRect(
                color = Piedra,
                topLeft = Offset(rx - 13f, ry - 9f),
                size = Size(26f, 18f),
                cornerRadius = CornerRadius(5f, 5f)
            )
            drawRoundRect(
                color = BordePiedra,
                topLeft = Offset(rx - 13f, ry - 9f),
                size = Size(26f, 6f),
                cornerRadius = CornerRadius(5f, 5f)
            )
        }
        // Troncos cruzados
        listOf(-0.5f, 0.45f, 0.05f).forEach { inclinacion ->
            drawLine(
                color = Color(0xFF5B4636),
                start = Offset(cx - size.width * 0.20f, baseY + inclinacion * 14f),
                end = Offset(cx + size.width * 0.20f, baseY - inclinacion * 14f),
                strokeWidth = 13f,
                cap = StrokeCap.Round
            )
        }
        // Llamas en capas, bailando
        val altura = size.height * 0.58f * escala
        listOf(
            Triple(Furia, 1f, 0f),
            Triple(Color(0xFFFF8A3D), 0.72f, 0.6f),
            Triple(Oro, 0.46f, 1.2f),
            Triple(OroLuz, 0.26f, 1.8f)
        ).forEach { (color, factor, fase) ->
            val balanceo = sin((t * 2 * PI + fase).toDouble()).toFloat() * 9f
            val ancho = size.width * 0.20f * factor
            val alto = altura * factor * (0.92f + 0.14f * t)
            val path = Path().apply {
                moveTo(cx - ancho, baseY - 4f)
                quadraticBezierTo(
                    cx - ancho * 0.7f, baseY - alto * 0.55f,
                    cx + balanceo, baseY - alto
                )
                quadraticBezierTo(
                    cx + ancho * 0.7f, baseY - alto * 0.55f,
                    cx + ancho, baseY - 4f
                )
                quadraticBezierTo(cx, baseY + 8f, cx - ancho, baseY - 4f)
                close()
            }
            drawPath(path, color.copy(alpha = 0.92f))
        }
        // Brasas subiendo
        for (i in 0 until 10) {
            val fase = (t + i * 0.137f) % 1f
            val ex = cx + sin((fase * 9 + i * 2.4).toDouble()).toFloat() * size.width * 0.13f
            val ey = baseY - fase * altura * 1.25f
            drawCircle(
                Oro.copy(alpha = (1f - fase) * 0.9f),
                radius = 3.2f * (1f - fase) + 1f,
                center = Offset(ex, ey)
            )
        }
    }
}

/** Los 9 monolitos del campamento: se encienden con cada chispa. */
@Composable
private fun Monolitos(chispas: Int, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "monolitos")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "monolitos-t"
    )
    Row(
        modifier,
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        for (i in 0 until 9) {
            val encendido = i < chispas
            val alto = 34 + (i % 3) * 12
            val flota = sin((t * 2 * PI + i * 0.8).toDouble()).toFloat() * 3f
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (encendido) "✨" else "·",
                    fontSize = 15.sp,
                    color = if (encendido) FosforoBrillo else PiedraClara
                )
                Box(
                    Modifier
                        .offset(y = flota.dp)
                        .width(24.dp)
                        .height(alto.dp)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(
                            Brush.verticalGradient(
                                if (encendido) listOf(PiedraClara, Piedra)
                                else listOf(Pizarra, Basalto)
                            )
                        )
                        .border(
                            2.dp,
                            if (encendido) Fosforo else SombraDura,
                            RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "${i + 2}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = if (encendido) FosforoBrillo else BordePiedra
                    )
                }
            }
        }
    }
}

/**
 * Dian con espada y escudo rúnicos de la skin equipada (equivalente del
 * rig de Gemini con las imágenes existentes): la hoja a su derecha y el
 * escudo a su izquierda, dibujados en Canvas sin tapar su cara.
 */
@Composable
private fun DianConArmas(
    imageRes: Int,
    skin: Skin,
    imageHeight: Int = 200,
    furia: Boolean = false,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "dian-armas")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dian-armas-t"
    )
    Box(modifier, contentAlignment = Alignment.Center) {
        if (furia) {
            Canvas(Modifier.size((imageHeight * 1.25f).dp)) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Furia.copy(alpha = 0.45f), Color.Transparent)
                    ),
                    radius = size.minDimension / 2,
                    center = center
                )
            }
        }
        Image(
            painter = painterResource(imageRes),
            contentDescription = "Dian con espada y escudo",
            modifier = Modifier
                .height(imageHeight.dp)
                .offset(y = (-4 * t).dp)
        )
        // Escudo rúnico a la izquierda, espada a la derecha.
        Canvas(
            Modifier
                .matchParentSize()
                .offset(y = (-4 * t).dp)
        ) {
            val h = size.height
            val w = size.width
            // Escudo
            val escX = w * 0.06f
            val escY = h * 0.52f
            val escW = w * 0.20f
            val escH = h * 0.34f
            val escudoPath = Path().apply {
                moveTo(escX, escY)
                lineTo(escX + escW, escY)
                lineTo(escX + escW, escY + escH * 0.55f)
                quadraticBezierTo(
                    escX + escW, escY + escH * 0.9f,
                    escX + escW / 2, escY + escH
                )
                quadraticBezierTo(
                    escX, escY + escH * 0.9f,
                    escX, escY + escH * 0.55f
                )
                close()
            }
            drawPath(escudoPath, skin.escudo)
            drawPath(escudoPath, SombraDura, style = Stroke(width = 5f))
            drawCircle(skin.brillo, radius = escW * 0.20f,
                center = Offset(escX + escW / 2, escY + escH * 0.42f))
            drawCircle(skin.hoja, radius = escW * 0.11f,
                center = Offset(escX + escW / 2, escY + escH * 0.42f))
            // Espada en diagonal, punta arriba
            val baseX = w * 0.86f
            val baseY = h * 0.88f
            val puntaX = w * 0.99f
            val puntaY = h * 0.30f
            val hojaPath = Path().apply {
                moveTo(baseX - 7f, baseY)
                lineTo(puntaX - 9f, puntaY + 26f)
                lineTo(puntaX, puntaY)
                lineTo(puntaX + 4f, puntaY + 30f)
                lineTo(baseX + 8f, baseY)
                close()
            }
            drawPath(hojaPath, skin.hoja)
            drawPath(hojaPath, SombraDura, style = Stroke(width = 4f))
            drawLine(
                skin.brillo,
                Offset(baseX, baseY - 6f), Offset(puntaX - 2f, puntaY + 22f),
                strokeWidth = 4f, cap = StrokeCap.Round
            )
            // Guarda y mango
            drawLine(
                Oro, Offset(baseX - 20f, baseY + 4f), Offset(baseX + 20f, baseY - 8f),
                strokeWidth = 10f, cap = StrokeCap.Round
            )
            drawLine(
                Color(0xFF5B4636), Offset(baseX, baseY + 2f),
                Offset(baseX - 8f, baseY + h * 0.10f),
                strokeWidth = 11f, cap = StrokeCap.Round
            )
            drawCircle(skin.brillo, radius = 7f,
                center = Offset(baseX - 9f, baseY + h * 0.11f))
        }
    }
}

/** Operación protagonista: a celeste, b rosa, sobre piedra oscura. */
@Composable
private fun OperacionColoreada(a: Int, b: Int, fontSize: Int = 58) {
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(color = MultA)) { append("$a") }
            append(" × ")
            withStyle(SpanStyle(color = MultB)) { append("$b") }
            append(" = ?")
        },
        fontSize = fontSize.sp,
        fontWeight = FontWeight.Black,
        color = Pergamino,
        textAlign = TextAlign.Center
    )
}

// ------------------------- Pantalla de inicio ------------------------------

@Composable
private fun InicioScreen(
    progress: Progress,
    refreshKey: Int,
    onJugar: () -> Unit,
    onQueEs: () -> Unit,
    onReto: () -> Unit,
    onBotin: () -> Unit,
    onAjustes: () -> Unit
) {
    val totalStars = remember(refreshKey) { progress.totalStars() }
    val chispas = remember(refreshKey) { progress.totalChispas() }
    val coronas = remember(refreshKey) { progress.coronas() }
    val skin = remember(refreshKey) { skinDe(progress) }
    // Dian entra con salto elástico y «encendido CRT» de su pantalla.
    val entrada = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entrada.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 160f))
        DianVoice.speak(progress, "¡Hola! Soy Dian. ¿Jugamos a multiplicar?")
        DianVoice.preload(
            progress,
            listOf(
                DianVoice.Line(
                    "Soy el guardián de la Multiplicación en el Reino de los Números.",
                    "alegre y orgulloso"
                ),
                DianVoice.Line(
                    "Elige un lugar del reino, campeón. ¿Por dónde empezamos?",
                    "alegre y curioso"
                )
            )
        )
    }
    Box(Modifier.fillMaxSize()) {
        FondoEscena(R.drawable.escena_reino, velo = 0.34f)
        ChispasFlotando(Modifier.fillMaxSize())
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Marcadores del campamento: estrellas, chispas y coronas.
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatPill("⭐ $totalStars", OroLuz)
                    StatPill("✨ $chispas/9", FosforoBrillo)
                    StatPill("👑 $coronas", OroLuz)
                }
                // Engrane grande y visible: ajustes para adultos (voz).
                Box(
                    Modifier
                        .size(62.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Pergamino)
                        .border(3.dp, SombraDura, RoundedCornerShape(10.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { Sounds.piedra(); onAjustes() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("⚙️", fontSize = 32.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            TituloEsculpido("¡A MULTIPLICAR!", fontSize = 44)
            Text(
                "🔥 Campamento del Reino de los Números 🔥",
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = FosforoBrillo,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.weight(1f))
            // Dian protagonista con su espada/escudo, junto a la fogata
            // rúnica; los 9 monolitos se encienden con cada chispa.
            Box(contentAlignment = Alignment.BottomCenter) {
                FogataRunica(
                    chispas = chispas,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(128.dp)
                )
                DianConArmas(
                    imageRes = R.drawable.dian_saludando_feliz,
                    skin = skin,
                    imageHeight = 188,
                    modifier = Modifier
                        .graphicsLayer(
                            scaleX = 0.6f + 0.4f * entrada.value,
                            scaleY = (0.15f + 0.85f * entrada.value).coerceAtLeast(0.05f),
                            translationY = (1f - entrada.value) * 90f
                        )
                        .offset(y = (-52).dp)
                )
            }
            Monolitos(chispas = chispas, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Cristal(shape = RoundedCornerShape(12.dp)) {
                Text(
                    "¡Hola! Soy Dian, el guardián de la Multiplicación ✨",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                )
            }
            Spacer(Modifier.weight(1f))
            // Botón principal voxel, gigante y al alcance del pulgar.
            BigButton(
                text = "▶️ ¡JUGAR!",
                color = EsmeraldaOsc,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 40
            ) { Sounds.piedra(); onJugar() }
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BigButton(
                    text = "🔑 El secreto",
                    color = Purple,
                    modifier = Modifier.weight(1f),
                    fontSize = 21
                ) { Sounds.piedra(); onQueEs() }
                BigButton(
                    text = "🚀 Reto mezclado",
                    color = JefeRojo,
                    modifier = Modifier.weight(1f),
                    fontSize = 21
                ) { Sounds.piedra(); onReto() }
            }
            Spacer(Modifier.height(10.dp))
            BigButton(
                text = "🎁 Botín: espada y escudo",
                color = ParryOsc,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 20
            ) { Sounds.cofre(); onBotin() }
        }
    }
}

// --------------------------- Botín y skins ---------------------------------

@Composable
private fun BotinScreen(progress: Progress, onBack: () -> Unit) {
    var equipada by remember { mutableStateOf(progress.skinEquipada) }
    val coronas = progress.coronas()
    val chispas = progress.totalChispas()
    val skinActual = Skins.firstOrNull { it.id == equipada } ?: Skins[0]
    LaunchedEffect(Unit) {
        DianVoice.speak(
            progress,
            "¡Este es tu botín, campeón! Con coronas desbloqueas espadas y escudos nuevos.",
            "alegre y orgulloso"
        )
    }
    Box(Modifier.fillMaxSize()) {
        FondoEscena(R.drawable.escena_reino, velo = 0.38f)
        ChispasFlotando(Modifier.fillMaxSize(), cantidad = 18)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                BackButton(onBack)
                Spacer(Modifier.width(12.dp))
                TarjetaTitulo(
                    "🎁 Botín del héroe",
                    fontSize = 27,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatPill("👑 $coronas coronas", OroLuz)
                StatPill("✨ $chispas/9 chispas", FosforoBrillo)
            }
            Spacer(Modifier.height(6.dp))
            DianConArmas(
                imageRes = R.drawable.dian_saludando_encanto,
                skin = skinActual,
                imageHeight = 215
            )
            Cristal(shape = RoundedCornerShape(12.dp)) {
                Text(
                    "⚔️ ${skinActual.nombre} equipada",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black,
                    color = Ink,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            // Vitrina de chispas: los 9 monolitos del reino.
            PanelPiedra(modifier = Modifier.fillMaxWidth()) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "✨ Chispas del reino",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = FosforoBrillo
                    )
                    Spacer(Modifier.height(8.dp))
                    Monolitos(chispas = chispas, modifier = Modifier.fillMaxWidth())
                }
            }
            Spacer(Modifier.height(14.dp))
            Skins.forEach { skin ->
                val desbloqueada = coronas >= skin.coronasReq
                val esEquipada = equipada == skin.id
                PanelPiedra(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (desbloqueada) {
                                    equipada = skin.id
                                    progress.skinEquipada = skin.id
                                    Sounds.espada()
                                    DianVoice.speakNow(
                                        progress,
                                        "¡${skin.nombre} equipada! ¡Qué bien te queda, campeón!",
                                        "feliz y celebrando"
                                    )
                                } else {
                                    Sounds.block()
                                    DianVoice.speakNow(
                                        progress,
                                        "Esa hoja pide ${skin.coronasReq} coronas. " +
                                            "Enciende más chispas y será tuya, campeón.",
                                        "cariñoso y animando, sin regañar"
                                    )
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Muestra de la hoja y el escudo de la skin.
                        Canvas(Modifier.size(width = 54.dp, height = 64.dp)) {
                            val hojaPath = Path().apply {
                                moveTo(size.width * 0.62f, size.height * 0.92f)
                                lineTo(size.width * 0.88f, size.height * 0.16f)
                                lineTo(size.width * 0.98f, 0f)
                                lineTo(size.width * 0.98f, size.height * 0.22f)
                                lineTo(size.width * 0.74f, size.height * 0.92f)
                                close()
                            }
                            drawPath(hojaPath, if (desbloqueada) skin.hoja else PiedraClara)
                            drawPath(hojaPath, SombraDura, style = Stroke(width = 3f))
                            val escPath = Path().apply {
                                moveTo(0f, size.height * 0.28f)
                                lineTo(size.width * 0.52f, size.height * 0.28f)
                                lineTo(size.width * 0.52f, size.height * 0.66f)
                                quadraticBezierTo(
                                    size.width * 0.52f, size.height * 0.9f,
                                    size.width * 0.26f, size.height
                                )
                                quadraticBezierTo(
                                    0f, size.height * 0.9f, 0f, size.height * 0.66f
                                )
                                close()
                            }
                            drawPath(escPath, if (desbloqueada) skin.escudo else Pizarra)
                            drawPath(escPath, SombraDura, style = Stroke(width = 3f))
                            drawCircle(
                                if (desbloqueada) skin.brillo else BordePiedra,
                                radius = 6f,
                                center = Offset(size.width * 0.26f, size.height * 0.55f)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                skin.nombre,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Black,
                                color = if (desbloqueada) Pergamino else BordePiedra
                            )
                            Text(
                                when {
                                    esEquipada -> "✅ Equipada"
                                    desbloqueada -> skin.desc
                                    else -> "🔒 Requiere ${skin.coronasReq} 👑 coronas"
                                },
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (esEquipada) FosforoBrillo
                                else Pergamino.copy(alpha = 0.75f)
                            )
                        }
                        if (desbloqueada && !esEquipada) {
                            Text("👆", fontSize = 26.sp)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

// ------------------------------ La trama -----------------------------------

@Composable
private fun IntroScreen(progress: Progress, onTerminar: () -> Unit) {
    var paso by remember { mutableIntStateOf(0) }
    val pasos = listOf(
        Triple(
            R.drawable.dian_saludando_feliz,
            "¡Hola! Soy Dian ✨",
            "Soy el guardián de la Multiplicación en el Reino de los Números."
        ),
        Triple(
            R.drawable.dian_encogido_sorpresa,
            "¡Mi pantalla se apagó! 😲",
            "Una noche, las 9 chispas de luz del reino se escondieron en 9 lugares."
        ),
        Triple(
            R.drawable.dian_senalando_derecha_feliz,
            "¿Me ayudas? 💪",
            "Viaja conmigo, resuelve las tablas de cada lugar y enciende todas las chispas."
        )
    )
    val tonos = listOf(
        "alegre y orgulloso",
        "sorprendido y un poco preocupado, sin dar miedo",
        "valiente y animoso, invitando a la aventura"
    )
    val (imagen, titulo, texto) = pasos[paso]
    LaunchedEffect(paso) {
        DianVoice.speak(progress, texto, tonos[paso])
        if (paso < pasos.lastIndex) {
            DianVoice.preload(
                progress,
                listOf(DianVoice.Line(pasos[paso + 1].third, tonos[paso + 1]))
            )
        }
    }
    Box(Modifier.fillMaxSize()) {
        FondoEscena(R.drawable.escena_bosque, velo = 0.12f)
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Mascot(imageRes = imagen, message = titulo, imageHeight = 220, fondoBlur = R.drawable.escena_bosque_blur)
            Spacer(Modifier.height(20.dp))
            Cristal(
                modifier = Modifier.fillMaxWidth(),
                fondoBlur = R.drawable.escena_bosque_blur,
                shape = RoundedCornerShape(26.dp)
            ) {
                Text(
                    texto,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                )
            }
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(pasos.size) { i ->
                    Text(if (i == paso) "🌟" else "☆", fontSize = 26.sp)
                }
            }
            Spacer(Modifier.height(18.dp))
            BigButton(
                text = if (paso == pasos.lastIndex) "🗺️ ¡A la aventura!" else "➡️ Siguiente",
                color = Green,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 28
            ) {
                Sounds.tap()
                if (paso == pasos.lastIndex) onTerminar() else paso++
            }
        }
    }
}

// --------------------------- Mapa del reino --------------------------------

@Composable
private fun MapaScreen(
    progress: Progress,
    refreshKey: Int,
    onBack: () -> Unit,
    onLugar: (Int) -> Unit,
    onReto: () -> Unit
) {
    val chispas = remember(refreshKey) { progress.totalChispas() }
    LaunchedEffect(Unit) {
        DianVoice.speak(
            progress,
            if (chispas >= 9) "¡El reino está encendido, campeón! ¡Lo lograste!"
            else "Elige un lugar del reino, campeón. ¿Por dónde empezamos?",
            "alegre y curioso"
        )
    }
    Box(Modifier.fillMaxSize()) {
        FondoEscena(R.drawable.escena_puente, velo = 0.18f)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                BackButton(onBack)
                Spacer(Modifier.width(12.dp))
                TarjetaTitulo(
                    "🗺️ Mapa del Reino",
                    fontSize = 27,
                    fondoBlur = R.drawable.escena_puente_blur,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Cristal(fondoBlur = R.drawable.escena_puente_blur, shape = RoundedCornerShape(12.dp)) {
                Text(
                    if (chispas >= 9) "✨ ¡Reino encendido! ¡Lo lograste! 🎉"
                    else "✨ Chispas: $chispas de 9   ·   👑 Coronas: ${progress.coronas()}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = MultBOsc,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                )
            }
            Spacer(Modifier.height(14.dp))

            Lugares.forEachIndexed { indiceLugar, lugar ->
                val stars = remember(refreshKey, lugar.table) { progress.bestStars(lugar.table) }
                val encendida = remember(refreshKey, lugar.table) {
                    progress.chispaEncendida(lugar.table)
                }
                // Camino sinuoso: las tarjetas alternan lado como un sendero.
                val aLaIzquierda = indiceLugar % 2 == 0
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            start = if (aLaIzquierda) 0.dp else 42.dp,
                            end = if (aLaIzquierda) 42.dp else 0.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                // Monolito del camino: se enciende en fósforo con su chispa.
                Box(
                    Modifier
                        .width(52.dp)
                        .height(66.dp)
                        .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                        .background(
                            Brush.verticalGradient(
                                if (encendida) listOf(PiedraClara, Piedra)
                                else listOf(Pizarra, Basalto)
                            )
                        )
                        .border(
                            3.dp,
                            if (encendida) Fosforo else SombraDura,
                            RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (encendida) "✨" else "🌑", fontSize = 16.sp)
                        Text(
                            "${lugar.table}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = if (encendida) FosforoBrillo else BordePiedra
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Box(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .border(3.dp, Cacao, RoundedCornerShape(18.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { Sounds.tap(); onLugar(lugar.table) }
                ) {
                    Image(
                        painter = painterResource(lugar.fondo),
                        contentDescription = lugar.nombre,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                    )
                    Cristal(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth(),
                        fondoBlur = lugar.fondoBlur,
                        shape = RoundedCornerShape(
                            topStart = 0.dp, topEnd = 0.dp,
                            bottomStart = 28.dp, bottomEnd = 28.dp
                        )
                    ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "${lugar.emoji} ${lugar.nombre}",
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Black,
                                color = Ink,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                if (encendida) "✨" else "🌑",
                                fontSize = 24.sp
                            )
                        }
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Tabla del ${lugar.table}" +
                                    if (lugar.table == 10) " · 👑 Jefe final" else "",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = tableColor(lugar.table)
                            )
                            StarsRow(earned = stars, size = 17)
                        }
                        Text(
                            if (progress.misionCompletada(lugar.table))
                                "⚔️ Batalla desbloqueada"
                            else "🔒 Batalla: completa la misión",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = if (progress.misionCompletada(lugar.table))
                                VerdeTaller else RojoCorbata
                        )
                    }
                    }
                }
                }
                // Huellitas del sendero entre lugar y lugar.
                Text("·  ·  ·", fontSize = 22.sp, fontWeight = FontWeight.Black, color = CremaCRT)
                Spacer(Modifier.height(8.dp))
            }

            BigButton(
                text = "🚀 ¡Reto mezclado!",
                color = Pink,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 26
            ) { Sounds.tap(); onReto() }
            Spacer(Modifier.height(20.dp))
        }
    }
}

// ------------------------- ¿Qué es multiplicar? ----------------------------

@Composable
private fun QueEsScreen(progress: Progress, onBack: () -> Unit) {
    LaunchedEffect(Unit) {
        DianVoice.speak(
            progress,
            "Te enseño mi truco: el multiplicando es el número que se suma, " +
                "y el multiplicador dice cuántas veces se suma.",
            "alegre y orgulloso"
        )
    }
    var a by remember { mutableIntStateOf(3) }
    var b by remember { mutableIntStateOf(4) }

    Box(Modifier.fillMaxSize()) {
        FondoEscena(R.drawable.escena_ciudad, velo = 0.42f)
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BackButton(onBack)
            Spacer(Modifier.width(12.dp))
            TarjetaTitulo(
                "🔑 El secreto de Dian",
                fontSize = 26,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(14.dp))
        Mascot(imageRes = R.drawable.dian_presentando_analitica, message = "Te enseño mi truco para multiplicar ✨")
        Spacer(Modifier.height(14.dp))
        Text(
            "Multiplicar es sumar el mismo número varias veces 🎁",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Pergamino,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(18.dp))

        // La operación con sus partes, cada una de un color.
        Row(verticalAlignment = Alignment.Top) {
            ParteOperacion("$a", "multiplicando", MultA)
            Text(" × ", fontSize = 44.sp, fontWeight = FontWeight.Black, color = Pergamino)
            ParteOperacion("$b", "multiplicador", MultB)
            Text(" = ", fontSize = 44.sp, fontWeight = FontWeight.Black, color = Pergamino)
            ParteOperacion("${a * b}", "producto", Fosforo)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "El multiplicando es el número que se suma 🎁\n" +
                "El multiplicador dice cuántas veces se suma 🔁\n" +
                "Y el resultado es el producto ✨",
            fontSize = 18.sp,
            color = Pergamino.copy(alpha = 0.85f),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(18.dp))

        GruposVisual(a = a, b = b, color = Blue, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        Text(
            "$a × $b quiere decir: $a sumado $b veces",
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            color = Pergamino,
            textAlign = TextAlign.Center
        )
        Text(
            "También es un arreglo: $b filas con $a en cada fila 🧱",
            fontSize = 17.sp,
            color = Pergamino.copy(alpha = 0.85f),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))

        Text("¡Pruébalo tú! Cambia los números 👇", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Pergamino)
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Stepper(value = a, color = MultAOsc, onChange = { a = it })
            Text("×", fontSize = 34.sp, fontWeight = FontWeight.Black, color = Pergamino)
            Stepper(value = b, color = MultBOsc, onChange = { b = it })
        }
        Spacer(Modifier.height(20.dp))

        BigButton(
            text = "🔄 ¡Gíralo! $b × $a también es ${a * b}",
            color = Orange,
            modifier = Modifier.fillMaxWidth(),
            fontSize = 21
        ) {
            Sounds.pop()
            DianVoice.speak(
                progress,
                "¡Mira! Ahora el multiplicando es $b y el multiplicador es $a, " +
                    "y también da ${a * b}. Los puntitos son los mismos.",
                "sorprendido y alegre"
            )
            val tmp = a; a = b; b = tmp
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "Si giras el arreglo, los puntitos son los mismos 😲",
            fontSize = 17.sp,
            color = Pergamino.copy(alpha = 0.85f),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
    }
    }
}

@Composable
private fun ParteOperacion(numero: String, nombre: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(color)
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(numero, fontSize = 40.sp, fontWeight = FontWeight.Black, color = Obsidiana)
        }
        Spacer(Modifier.height(4.dp))
        Text(nombre, fontSize = 16.sp, fontWeight = FontWeight.Black, color = color)
    }
}

@Composable
private fun Stepper(value: Int, color: Color, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        StepButton("−", color) { if (value > 2) { Sounds.tap(); onChange(value - 1) } }
        Text(
            "$value",
            fontSize = 38.sp,
            fontWeight = FontWeight.Black,
            color = Pergamino,
            modifier = Modifier.width(52.dp),
            textAlign = TextAlign.Center
        )
        StepButton("+", color) { if (value < 6) { Sounds.tap(); onChange(value + 1) } }
    }
}

@Composable
private fun StepButton(text: String, color: Color, onClick: () -> Unit) {
    Box(
        Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(color)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 30.sp, fontWeight = FontWeight.Black, color = Color.White)
    }
}

// ------------------------------- Aprender ----------------------------------

@Composable
private fun AprenderScreen(
    progress: Progress,
    table: Int,
    onBack: () -> Unit,
    onPracticar: () -> Unit,
    onJefeFinal: () -> Unit,
    onBatalla: () -> Unit
) {
    val color = tableColor(table)
    val lugar = lugarDe(table)
    var expanded by remember { mutableIntStateOf(-1) }
    var avisoBloqueo by remember { mutableStateOf(false) }
    val batallaDesbloqueada = progress.misionCompletada(table)

    // Dian cuenta el lore del lugar con su tono emotivo al entrar.
    LaunchedEffect(table) {
        DianVoice.speak(progress, lugar.lore, lugar.tono)
    }

    Box(Modifier.fillMaxSize()) {
        FondoEscena(lugar.fondo, velo = 0.16f)
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BackButton(onBack)
            Spacer(Modifier.width(12.dp))
            TarjetaTitulo(
                    "${lugar.emoji} ${lugar.nombre}",
                    fontSize = 21,
                    fondoBlur = lugar.fondoBlur,
                    modifier = Modifier.weight(1f)
                )
        }
        Spacer(Modifier.height(10.dp))
        // Panel de misión tipo pizarra CRT con los objetos del lugar.
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.verticalGradient(listOf(Piedra, Basalto)))
                .border(3.dp, SombraDura, RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "🎯 Misión: ${lugar.mision}",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black,
                    color = CremaCRT,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    List(table) { objetoLugar(table) }.joinToString(" "),
                    fontSize = if (table > 7) 17.sp else 21.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Mascot(
            imageRes = R.drawable.dian_presentando_dato,
            message = "Mira la tabla del $table y luego ¡cumple la misión! 🗺️",
            imageHeight = 140,
            fondoBlur = lugar.fondoBlur
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "$table × un número = el $table sumado ese número de veces 🎁\nToca una fila para ver los puntitos 👇",
            fontSize = 17.sp,
            color = Pergamino.copy(alpha = 0.9f),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(12.dp))

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        for (b in 1..10) {
            val isOpen = expanded == b
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isOpen) Pergamino else Pergamino.copy(alpha = 0.92f))
                    .border(3.dp, if (isOpen) color else SombraDura, RoundedCornerShape(10.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        Sounds.tap()
                        expanded = if (isOpen) -1 else b
                    }
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "$table × $b",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black,
                        color = Ink
                    )
                    Text(
                        "= ${table * b}",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black,
                        color = color
                    )
                }
                Text(
                    sumaRepetida(table, b) + " = ${table * b}",
                    fontSize = 16.sp,
                    color = Ink.copy(alpha = 0.65f),
                    fontWeight = FontWeight.Bold
                )
                if (isOpen) {
                    Spacer(Modifier.height(10.dp))
                    GruposVisual(
                        a = table,
                        b = b,
                        color = color,
                        modifier = Modifier.fillMaxWidth(),
                        fondoBlur = lugar.fondoBlur
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BigButton(
                text = "🎮 ¡Misión!",
                color = color,
                modifier = Modifier.weight(1f),
                fontSize = 26
            ) { Sounds.tap(); onPracticar() }
            BigButton(
                text = if (batallaDesbloqueada) "⚔️ ¡Batalla!" else "🔒 Batalla",
                color = if (batallaDesbloqueada) RedSoft else Color(0xFF8A7A68),
                modifier = Modifier.weight(1f),
                fontSize = 26
            ) {
                if (batallaDesbloqueada) {
                    Sounds.hit(); onBatalla()
                } else {
                    // Bloqueada hasta completar la misión: Dian lo explica.
                    Sounds.block()
                    avisoBloqueo = true
                    DianVoice.speakNow(
                        progress,
                        "¡Alto, campeón! Primero completa la misión de " +
                            "${lugar.nombre} y luego se abrirá la batalla contra " +
                            "el ${lugar.enemigo}. ¡Tú puedes!",
                        "cariñoso y animando, sin regañar"
                    )
                }
            }
        }
        if (avisoBloqueo && !batallaDesbloqueada) {
            Spacer(Modifier.height(10.dp))
            Cristal(modifier = Modifier.fillMaxWidth(), fondoBlur = lugar.fondoBlur) {
                Text(
                    "🔒 Primero completa la misión 🎮 y luego se abrirá la " +
                        "batalla contra el ${lugar.enemigoEmoji} ${lugar.enemigo}.",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                )
            }
        }
        if (table == 10) {
            Spacer(Modifier.height(12.dp))
            BigButton(
                text = if (batallaDesbloqueada) "👑 ¡Jefe final! Todas las tablas"
                else "🔒 Jefe final: completa la misión",
                color = if (batallaDesbloqueada) Pink else Color(0xFF8A7A68),
                modifier = Modifier.fillMaxWidth(),
                fontSize = 24
            ) {
                if (batallaDesbloqueada) {
                    Sounds.fanfare(); onJefeFinal()
                } else {
                    Sounds.block()
                    avisoBloqueo = true
                    DianVoice.speakNow(
                        progress,
                        "El jefe final te espera, campeón, pero primero completa " +
                            "la misión del Reino del Diez.",
                        "cariñoso y animando, sin regañar"
                    )
                }
            }
        }
    }
    }
}

// ------------------------------- Practicar ---------------------------------

private fun makeQuestions(table: Int?): List<Pair<Int, Int>> =
    if (table != null) {
        (1..10).shuffled().map { table to it }
    } else {
        List(10) { Random.nextInt(2, 11) to Random.nextInt(2, 11) }
    }

private fun makeOptions(a: Int, b: Int): List<Int> {
    val correct = a * b
    val candidates = listOf(
        correct + a, correct - a, correct + b, correct - b,
        correct + 1, correct - 1, correct + 2, correct - 2,
        (a + 1) * b, a * (b + 1), correct + 10, correct - 10
    ).filter { it > 0 && it != correct }.distinct().shuffled()
    return (listOf(correct) + candidates.take(3)).shuffled()
}

private val MascotCheers = listOf(
    "¡Esooo! 🎉", "¡Muy bien, campeón! 🏆", "¡Lo lograste! ⭐",
    "¡Eres rapidísimo! 🚀", "¡Genial! 🎈", "¡Súper! 🌈",
    "¡Mi pantalla brilló! ✨", "¡Ese cerebro echa chispas! ⚡"
)
private val MascotEncourage = listOf(
    "¡Casi! Mira los puntitos 👀", "No pasa nada, ¡a la otra! 💪",
    "¡Buen intento! Fíjate bien 👀", "¡Tú puedes! Cuenta la suma 🎁",
    "Respira, campeón, vas bien 🌈", "Equivocarse también enciende ideas 💡"
)

@Composable
private fun Mascot(
    imageRes: Int,
    message: String,
    modifier: Modifier = Modifier,
    imageHeight: Int = 175,
    fondoBlur: Int? = null
) {
    val transition = rememberInfiniteTransition(label = "mascot")
    val bounce by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounce"
    )
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = "Dian",
            modifier = Modifier
                .height(imageHeight.dp)
                .offset(y = (-6 * bounce).dp)
        )
        Spacer(Modifier.width(8.dp))
        Cristal(
            modifier = Modifier.weight(1f, fill = false),
            fondoBlur = fondoBlur,
            shape = RoundedCornerShape(20.dp)
        ) {
            Text(
                message,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Ink,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }
}


private fun frasePregunta(a: Int, b: Int): String = when ((a + b) % 4) {
    0 -> "A ver, campeón: ¿cuánto es $a por $b?"
    1 -> "¡Tu turno! ¿Cuánto es $a por $b?"
    2 -> "Piensa con calma… ¿cuánto es $a por $b?"
    else -> "¡Vamos, tú puedes! ¿Cuánto es $a por $b?"
}

private fun fraseAcierto(a: Int, b: Int, streak: Int): String = when {
    streak >= 4 -> "¡Increíble racha, campeón! $a por $b es ${a * b}."
    streak == 3 -> "¡Tres seguidas! ¡Estás encendido! $a por $b es ${a * b}."
    else -> when ((a + b) % 4) {
        0 -> "¡Esooo! $a por $b es ${a * b}."
        1 -> "¡Muy bien, campeón! $a por $b es ${a * b}."
        2 -> "¡Lo lograste! $a por $b es ${a * b}."
        else -> "¡Genial! $a por $b es ${a * b}. ¡Sigue así!"
    }
}

private fun fraseCasi(a: Int, b: Int): String = when ((a + b) % 3) {
    0 -> "¡Casi! $a por $b es ${a * b}. Mira los puntitos y lo verás."
    1 -> "No pasa nada, campeón. $a por $b es ${a * b}. ¡A la otra!"
    else -> "¡Buen intento! El multiplicando $a, sumado $b veces por el multiplicador $b, da ${a * b}."
}

private fun frasePista(a: Int, b: Int): String =
    "El $a es el multiplicando: se suma $b ${if (b == 1) "vez" else "veces"}, " +
        "porque el multiplicador es $b. Cuenta los puntitos, ¡tú puedes!"

@Composable
private fun PracticarScreen(
    progress: Progress,
    table: Int?,
    jefeFinal: Boolean = false,
    onBack: () -> Unit,
    onFinish: (correct: Int, total: Int) -> Unit
) {
    val color = if (table != null) tableColor(table) else Pink
    val fondo = if (table != null) lugarDe(table).fondo else R.drawable.escena_reino
    val fondoBlur = if (table != null) lugarDe(table).fondoBlur else R.drawable.escena_reino_blur
    val tonoLugar = if (table != null) lugarDe(table).tono else "emocionante y con energía"
    val sessionId = remember { Random.nextInt() }
    val questions = remember(sessionId) { makeQuestions(table) }
    var index by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(-1) } // -1 = sin responder
    var showGroups by remember { mutableStateOf(false) }
    var confettiKey by remember { mutableIntStateOf(0) }

    val (a, b) = questions[index]
    val answer = a * b
    val options = remember(sessionId, index) { makeOptions(a, b) }
    val answered = selected != -1
    val wasCorrect = answered && selected == answer

    // Dian dice qué multiplicación se está resolviendo, con el tono del
    // lugar, y precarga la siguiente pregunta para hablar al instante.
    LaunchedEffect(index) {
        if (index == 0 && jefeFinal) {
            DianVoice.speak(
                progress,
                "¡El jefe final ha llegado! Todas las tablas revueltas. ¡A luchar, campeón!",
                "épico y emocionante, como una batalla final de cuento"
            )
        }
        DianVoice.speak(progress, frasePregunta(a, b), tonoLugar)
        val precarga = mutableListOf(
            DianVoice.Line(fraseAcierto(a, b, streak + 1), "feliz y celebrando")
        )
        if (index < questions.lastIndex) {
            val (na, nb) = questions[index + 1]
            precarga.add(DianVoice.Line(frasePregunta(na, nb), tonoLugar))
        }
        DianVoice.preload(progress, precarga)
    }
    // Diálogos recuperados: Dian SIEMPRE felicita al acertar y da ánimos
    // al fallar, en el globo y con voz prioritaria que nunca se descarta.
    LaunchedEffect(answered) {
        if (answered) {
            if (wasCorrect) {
                DianVoice.speakNow(progress, fraseAcierto(a, b, streak), "feliz y celebrando")
            } else {
                DianVoice.speakNow(progress, fraseCasi(a, b), "cariñoso y animando, sin regañar")
            }
        }
    }
    LaunchedEffect(showGroups) {
        if (showGroups && !answered) {
            DianVoice.speak(progress, frasePista(a, b), "paciente y alentador")
        }
    }

    Box(Modifier.fillMaxSize()) {
        FondoEscena(fondo, velo = 0.14f)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BackButton(onBack)
                Text(
                    when {
                        jefeFinal -> "👑 ¡Jefe final!"
                        table != null -> "${lugarDe(table).emoji} ${lugarDe(table).nombre}"
                        else -> "🚀 Reto mezclado"
                    },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = Pergamino,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                )
                Text(
                    if (streak >= 2) "🔥 $streak" else "⭐ $correctCount",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = OroLuz
                )
            }
            Spacer(Modifier.height(12.dp))

            // Camino de estrellitas: una por pregunta.
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                repeat(questions.size) { i ->
                    Text(
                        when {
                            i < index -> "⭐"
                            i == index -> "🌟"
                            else -> "☆"
                        },
                        fontSize = 24.sp
                    )
                }
            }
            if (table != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    List(questions.size) { i ->
                        if (i < correctCount) objetoLugar(table) else "·"
                    }.joinToString(" "),
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(10.dp))

            Mascot(
                imageRes = when {
                    wasCorrect -> R.drawable.dian_senalando_derecha_feliz
                    answered -> R.drawable.dian_encogido_sorpresa
                    showGroups -> R.drawable.dian_senalando_izquierda_idea
                    else -> R.drawable.dian_neutra_curiosidad
                },
                message = when {
                    wasCorrect -> MascotCheers[index % MascotCheers.size] +
                        " $a × $b = $answer ✨"
                    answered -> MascotEncourage[index % MascotEncourage.size] +
                        " Era $answer 💪"
                    showGroups -> "Cuenta los puntitos, ¡tú puedes! 👀"
                    else -> "¿Cuánto es $a × $b? ¡Tú sabes! 🧠"
                },
                imageHeight = if (showGroups) 118 else 138,
                fondoBlur = fondoBlur
            )
            Spacer(Modifier.height(16.dp))

            // La pregunta, protagonista gigante, sobre piedra del calabozo:
            // a celeste (multiplicando), b rosa (multiplicador).
            PanelPiedra(modifier = Modifier.fillMaxWidth()) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = if (showGroups) 10.dp else 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OperacionColoreada(a, b, fontSize = if (showGroups) 50 else 62)
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            "multiplicando",
                            color = MultA,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            "multiplicador",
                            color = MultB,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            // Opciones grandes, 2 × 2.
            options.chunked(2).forEach { rowOptions ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowOptions.forEach { option ->
                        val isCorrectOption = option == answer
                        val bg = when {
                            !answered -> color
                            isCorrectOption -> Green
                            option == selected -> RedSoft
                            else -> color.copy(alpha = 0.35f)
                        }
                        Box(
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(bg)
                                .border(3.dp, SombraDura, RoundedCornerShape(8.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    enabled = !answered
                                ) {
                                    selected = option
                                    if (option == answer) {
                                        correctCount++
                                        streak++
                                        confettiKey++
                                        if (streak >= 3) Sounds.star() else Sounds.correct()
                                    } else {
                                        streak = 0
                                        showGroups = true
                                        Sounds.wrong()
                                    }
                                }
                                .padding(vertical = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "$option" + if (answered && isCorrectOption) " ✅" else "",
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            if (!showGroups) {
                BigButton(
                    text = "👀 Ver los puntitos",
                    color = Blue,
                    fontSize = 20
                ) { Sounds.hint(); showGroups = true }
                Spacer(Modifier.height(12.dp))
            } else {
                GruposVisual(
                    a = a,
                    b = b,
                    color = color,
                    modifier = Modifier.fillMaxWidth(),
                    showCount = answered,
                    fondoBlur = fondoBlur
                )
                Spacer(Modifier.height(14.dp))
            }

            if (answered) {
                Cristal(
                    modifier = Modifier.fillMaxWidth(),
                    fondoBlur = fondoBlur,
                    shape = RoundedCornerShape(22.dp)
                ) {
                Text(
                    if (wasCorrect) {
                        "$a sumado $b ${if (b == 1) "vez" else "veces"}: ${sumaRepetida(a, b)} = $answer 🎁"
                    } else {
                        "Era $answer: $a sumado $b ${if (b == 1) "vez" else "veces"}, ${sumaRepetida(a, b)} = $answer 🎁"
                    },
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                )
                }
                Spacer(Modifier.height(14.dp))
                BigButton(
                    text = if (index == questions.lastIndex) "🏁 ¡Terminar!" else "➡️ Siguiente",
                    color = Green,
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 26
                ) {
                    Sounds.tap()
                    if (index == questions.lastIndex) {
                        onFinish(correctCount, questions.size)
                    } else {
                        index++
                        selected = -1
                        showGroups = false
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }

        if (confettiKey > 0) {
            Confetti(trigger = confettiKey, modifier = Modifier.fillMaxSize())
        }
    }
}

// ------------------------------- Batalla -----------------------------------
// Edición Calabozo: jefe estilo Souls amable para 7 años. Barra carmesí
// con daño fantasma y diamantes de fase, Postura/Stagger + ¡REMATE
// RÚNICO!, Parry/Esquive con telégrafo táctil (aro que se contrae),
// Furia del Fósforo (críticos x2), Batería Estus y Rescate de Hermano
// Mayor: nunca hay Game Over, Dian siempre te levanta el ánimo.

@Composable
private fun BatallaScreen(
    progress: Progress,
    table: Int,
    onBack: () -> Unit,
    onMapa: () -> Unit
) {
    val lugar = lugarDe(table)
    val color = tableColor(table)
    val skin = remember { skinDe(progress) }
    val sessionId = remember { Random.nextInt() }
    var round by remember { mutableIntStateOf(0) }
    val questions = remember(sessionId, round) {
        if (table == 10) List(14) { Random.nextInt(2, 11) to Random.nextInt(2, 11) }
        else (1..10).shuffled().map { table to it } +
            (1..10).shuffled().take(4).map { table to it }
    }
    var index by remember(round) { mutableIntStateOf(0) }
    var hp by remember(round) { mutableIntStateOf(100) }
    var secondsLeft by remember(round) { mutableIntStateOf(150) }
    var selected by remember(round) { mutableIntStateOf(-1) }
    var hits by remember(round) { mutableIntStateOf(0) }
    var finished by remember(round) { mutableStateOf(false) }
    var victory by remember(round) { mutableStateOf(false) }
    var hitKey by remember(round) { mutableIntStateOf(0) }
    var confettiKey by remember(round) { mutableIntStateOf(0) }
    var combo by remember(round) { mutableIntStateOf(0) }
    // Mecánicas del calabozo
    var postura by remember(round) { mutableIntStateOf(0) }
    var stagger by remember(round) { mutableStateOf(false) }
    var animo by remember(round) { mutableIntStateOf(100) }
    var estus by remember(round) { mutableIntStateOf(3) }
    var furia by remember(round) { mutableIntStateOf(0) }
    var furiaCargas by remember(round) { mutableIntStateOf(0) }
    var teleActivo by remember(round) { mutableStateOf(false) }
    var teleT by remember(round) { mutableFloatStateOf(0f) }
    var respuestasDesdeTele by remember(round) { mutableIntStateOf(0) }
    var banner by remember(round) { mutableStateOf("") }
    var ultimoDano by remember(round) { mutableIntStateOf(0) }
    var ultimoCrit by remember(round) { mutableStateOf(false) }
    var flashKey by remember(round) { mutableIntStateOf(0) }

    val (a, b) = questions[index % questions.size]
    val answer = a * b
    val options = remember(sessionId, round, index) { makeOptions(a, b) }
    val answered = selected != -1
    val wasCorrect = answered && selected == answer
    val fase = when {
        hp > 66 -> 1
        hp > 33 -> 2
        else -> 3
    }

    fun rescate(motivo: String) {
        animo = 65
        banner = "💖 ¡Rescate de Hermano Mayor! Dian te pasa energía de su monitor."
        Sounds.rescate()
        DianVoice.speakNow(
            progress,
            "¡Ey, campeón! Tu hermano mayor te cubre. $motivo ¡Ánimo arriba y seguimos!",
            "cariñoso y animando, sin regañar"
        )
    }

    fun checkStagger() {
        if (postura >= 100 && !stagger && hp > 0) {
            postura = 100
            stagger = true
            Sounds.posturaRota()
            banner = "💫 ¡Postura rota! El ${lugar.enemigo} está mareado…"
            DianVoice.speakNow(
                progress,
                "¡Está mareado, campeón! ¡Toca el Remate Rúnico dorado!",
                "emocionado y animando"
            )
        }
    }

    fun victoria() {
        finished = true
        victory = true
        teleActivo = false
        progress.completarMision(table)
        progress.saveStars(table, if (secondsLeft >= 60) 3 else 2)
        Sounds.fanfare()
        Sounds.cofre()
        DianVoice.speak(
            progress,
            "¡Victoria, campeón! Venciste al ${lugar.enemigo} y encendiste la chispa de " +
                "${lugar.nombre}. ¡Ganaste una corona para tu botín!",
            "majestuoso y épico, celebrando a un héroe"
        )
    }

    fun golpeRecibido() {
        teleActivo = false
        animo -= 18
        Sounds.block()
        if (animo <= 0) {
            rescate("No pasa nada por caer: aquí nadie pierde.")
        } else {
            banner = "🌀 ¡Te tocó suavecito! Usa 🛡️ Parry o 💨 Esquiva cuando se acerque."
            DianVoice.speakNow(
                progress,
                "¡Uuuy! Casi, campeón. La próxima, parry en el aro verde.",
                "cariñoso y animando, sin regañar"
            )
        }
    }

    // Reloj generoso y sin Game Over: si se acaba, Dian rescata y da más
    // tiempo. Se pausa mientras se ve el resultado o el telégrafo.
    LaunchedEffect(round, finished, answered, teleActivo) {
        while (!finished && !answered && !teleActivo && secondsLeft > 0) {
            delay(1000)
            if (!finished && !answered && !teleActivo) secondsLeft--
        }
        if (secondsLeft <= 0 && !finished) {
            secondsLeft = 90
            animo = 100
            banner = "⏳ ¡Dian te da más tiempo y ánimo lleno! Sin prisa, campeón."
            Sounds.rescate()
            DianVoice.speakNow(
                progress,
                "¡Sin prisa, campeón! Te doy más tiempo. El ${lugar.enemigo} " +
                    "sigue ahí y tú ya sabes más. ¡Seguimos!",
                "cariñoso y animando, sin regañar"
            )
        }
    }

    LaunchedEffect(round) {
        DianVoice.speak(
            progress,
            "¡Batalla! El ${lugar.enemigo} guarda la chispa. Resuelve las " +
                "multiplicaciones, rompe su postura y haz parry cuando te avise. " +
                "¡Tú puedes, campeón!",
            "épico y emocionante, como una batalla de cuento"
        )
        DianVoice.preload(
            progress,
            listOf(DianVoice.Line(frasePregunta(a, b), lugar.tono))
        )
    }
    LaunchedEffect(index, round) {
        if (!finished && index > 0) {
            DianVoice.speak(progress, frasePregunta(a, b), lugar.tono)
        }
    }

    // Avance automático tras ver el golpe; cada 2 respuestas el jefe
    // anuncia su ataque amigable con el aro telégrafo.
    LaunchedEffect(answered, index, round) {
        if (answered && !finished) {
            delay(1400)
            if (!finished) {
                index++
                selected = -1
                if (respuestasDesdeTele >= 2 && hp > 0) {
                    respuestasDesdeTele = 0
                    teleT = 0f
                    teleActivo = true
                    Sounds.telegrafo()
                    banner = "⚠️ ¡El ${lugar.enemigo} prepara ${lugar.enemigoEmoji} su ataque! " +
                        "¡Parry en el aro verde o esquiva!"
                }
            }
        }
    }

    // El aro se contrae en 2.6 s generosos; si nadie toca nada, golpe
    // suavecito al ánimo (y rescate si llega a cero, nunca Game Over).
    LaunchedEffect(teleActivo, round) {
        if (teleActivo) {
            teleT = 0f
            val inicio = System.currentTimeMillis()
            while (teleActivo && teleT < 1f) {
                delay(40)
                teleT = ((System.currentTimeMillis() - inicio) / 2600f).coerceAtMost(1f)
            }
            if (teleActivo && teleT >= 1f && !finished) golpeRecibido()
        }
    }

    val hpFraction by animateFloatAsState(
        targetValue = hp / 100f,
        animationSpec = tween(450),
        label = "hp"
    )
    // Daño fantasma diferido: la barra crema persigue despacio a la carmesí.
    val lagFraction by animateFloatAsState(
        targetValue = hp / 100f,
        animationSpec = tween(1500),
        label = "hp-lag"
    )
    val chispaVuelo = remember { Animatable(1f) }
    LaunchedEffect(hitKey) {
        if (hitKey > 0) {
            chispaVuelo.snapTo(0f)
            chispaVuelo.animateTo(1f, tween(480, easing = LinearEasing))
        }
    }
    val shake = remember { Animatable(0f) }
    LaunchedEffect(hitKey) {
        if (hitKey > 0) {
            shake.animateTo(14f, tween(60))
            shake.animateTo(-12f, tween(70))
            shake.animateTo(8f, tween(60))
            shake.animateTo(0f, tween(70))
        }
    }
    // Hitstop del parry perfecto: destello breve que congela el momento.
    val flash = remember { Animatable(0f) }
    LaunchedEffect(flashKey) {
        if (flashKey > 0) {
            flash.snapTo(0.55f)
            flash.animateTo(0f, tween(420))
        }
    }
    val pulsoRemate = rememberInfiniteTransition(label = "remate")
    val escalaRemate by pulsoRemate.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "remate-escala"
    )

    Box(Modifier.fillMaxSize()) {
        FondoEscena(lugar.fondo, velo = 0.30f)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BackButton(onBack)
                Text(
                    "⚔️ Batalla",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Pergamino
                )
                Cristal(fondoBlur = lugar.fondoBlur, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        "⏳ ${secondsLeft / 60}:${"%02d".format(secondsLeft % 60)}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = if (secondsLeft <= 20) JefeRojo else Ink,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))

            if (!finished) {
                // HUD de jefe Souls: nombre en estandarte carmesí, barra
                // carmesí + fantasma crema + diamantes Fase I/II, postura.
                PanelPiedra(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    Brush.verticalGradient(listOf(JefeRojo, JefeOsc))
                                )
                                .border(3.dp, SombraDura, RoundedCornerShape(8.dp))
                                .padding(horizontal = 16.dp, vertical = 5.dp)
                        ) {
                            Text(
                                "${lugar.enemigoEmoji} ${lugar.enemigo.uppercase()}",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                lugar.enemigoEmoji,
                                fontSize = (72 + fase * 8).sp,
                                modifier = Modifier.offset(x = shake.value.dp)
                            )
                            if (stagger) {
                                Text(
                                    "💫 ⭐ 💫",
                                    fontSize = 30.sp,
                                    modifier = Modifier.offset(y = (-52).dp)
                                )
                            }
                            if (answered && wasCorrect) {
                                Text(
                                    "💥 -$ultimoDano" + if (ultimoCrit) " ¡CRÍTICO!" else "",
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (ultimoCrit) Furia else JefeRojo,
                                    modifier = Modifier.offset(x = 72.dp, y = (-34).dp)
                                )
                            }
                            if (answered && !wasCorrect) {
                                Text(
                                    "🛡️ ¡Se defendió!",
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.Black,
                                    color = ParryAzul,
                                    modifier = Modifier.offset(y = (-50).dp)
                                )
                            }
                        }
                        // Barra Souls con diamantes de fase en 66 y 33.
                        BoxWithConstraints(
                            Modifier
                                .fillMaxWidth()
                                .height(26.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Abismo)
                                .border(3.dp, SombraDura, RoundedCornerShape(6.dp))
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth(lagFraction.coerceIn(0f, 1f))
                                    .height(26.dp)
                                    .background(JefeLag)
                            )
                            Box(
                                Modifier
                                    .fillMaxWidth(hpFraction.coerceIn(0f, 1f))
                                    .height(26.dp)
                                    .background(
                                        Brush.horizontalGradient(listOf(JefeOsc, JefeRojo))
                                    )
                            )
                            listOf(0.33f, 0.66f).forEach { marca ->
                                Box(
                                    Modifier
                                        .offset(x = maxWidth * marca - 7.dp, y = 6.dp)
                                        .size(14.dp)
                                        .graphicsLayer(rotationZ = 45f)
                                        .background(Oro)
                                        .border(2.dp, SombraDura)
                                )
                            }
                            Text(
                                "$hp / 100",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                        Spacer(Modifier.height(5.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("I", "II", "III").forEachIndexed { i, romano ->
                                    Text(
                                        "◆ Fase $romano",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (fase == i + 1) OroLuz
                                        else Pergamino.copy(alpha = 0.45f)
                                    )
                                }
                            }
                            if (combo >= 2) {
                                Text(
                                    "🔥 Combo x$combo",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = FuriaLuz
                                )
                            }
                        }
                        Spacer(Modifier.height(7.dp))
                        // Postura / Stagger
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "💫 Postura",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = OroLuz
                            )
                            Spacer(Modifier.width(8.dp))
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Abismo)
                                    .border(2.dp, SombraDura, RoundedCornerShape(5.dp))
                            ) {
                                Box(
                                    Modifier
                                        .fillMaxWidth((postura / 100f).coerceIn(0f, 1f))
                                        .height(14.dp)
                                        .background(if (stagger) Furia else Oro)
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (stagger) "¡ROTA!" else "$postura%",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = if (stagger) FuriaLuz else OroLuz
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))

                // Dian con espada/escudo y su globo: nunca tapa la pregunta.
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DianConArmas(
                        imageRes = when {
                            teleActivo -> R.drawable.dian_encogido_sorpresa
                            answered && wasCorrect -> R.drawable.dian_senalando_derecha_feliz
                            answered -> R.drawable.dian_encogido_sorpresa
                            else -> R.drawable.dian_neutra_curiosidad
                        },
                        skin = skin,
                        imageHeight = 112,
                        furia = furiaCargas > 0
                    )
                    Spacer(Modifier.width(8.dp))
                    Cristal(
                        modifier = Modifier.weight(1f),
                        fondoBlur = lugar.fondoBlur,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            when {
                                teleActivo -> "¡Ahí viene! ¡Parry en el verde! 🛡️"
                                stagger -> "¡Está mareado! ¡REMATE RÚNICO! 💥"
                                answered && wasCorrect ->
                                    MascotCheers[index % MascotCheers.size] +
                                        " ¡Pum! $a × $b = $answer 💥"
                                answered ->
                                    MascotEncourage[index % MascotEncourage.size] +
                                        " Se defendió: era $answer 🛡️"
                                else -> "¿Cuánto es $a × $b? ¡Atácalo! ⚔️"
                            },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Ink,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))

                // Ánimo y Furia del Fósforo
                PanelPiedra(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "❤️ Ánimo",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = FosforoBrillo,
                                modifier = Modifier.width(86.dp)
                            )
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Abismo)
                                    .border(2.dp, SombraDura, RoundedCornerShape(5.dp))
                            ) {
                                Box(
                                    Modifier
                                        .fillMaxWidth((animo / 100f).coerceIn(0f, 1f))
                                        .height(14.dp)
                                        .background(
                                            Brush.horizontalGradient(listOf(EsmeraldaOsc, Fosforo))
                                        )
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "$animo",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = FosforoBrillo
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "🔥 Furia",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = FuriaLuz,
                                modifier = Modifier.width(86.dp)
                            )
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Abismo)
                                    .border(2.dp, SombraDura, RoundedCornerShape(5.dp))
                            ) {
                                Box(
                                    Modifier
                                        .fillMaxWidth(
                                            if (furiaCargas > 0) 1f
                                            else (furia / 100f).coerceIn(0f, 1f)
                                        )
                                        .height(14.dp)
                                        .background(
                                            Brush.horizontalGradient(listOf(Furia, Oro))
                                        )
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (furiaCargas > 0) "x2 · $furiaCargas"
                                else "$furia%",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = FuriaLuz
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))

                if (banner.isNotEmpty()) {
                    Cristal(
                        modifier = Modifier.fillMaxWidth(),
                        fondoBlur = lugar.fondoBlur,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            banner,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            color = Ink,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 13.dp, vertical = 8.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }

                if (teleActivo) {
                    // Telégrafo: aro que se contrae hacia la zona verde.
                    PanelPiedra(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Canvas(Modifier.size(150.dp)) {
                                val centro = center
                                val radioMax = size.minDimension / 2 - 6f
                                val radioZona = radioMax * 0.42f
                                val radioAro = radioMax * (1f - teleT * 0.72f)
                                drawCircle(
                                    PiedraClara, radius = radioMax, center = centro,
                                    style = Stroke(width = 5f)
                                )
                                drawCircle(
                                    Esmeralda, radius = radioZona, center = centro,
                                    style = Stroke(width = 12f)
                                )
                                drawCircle(
                                    ParryAzul, radius = radioAro, center = centro,
                                    style = Stroke(width = 9f)
                                )
                            }
                            Text(
                                lugar.enemigoEmoji,
                                fontSize = 40.sp,
                                modifier = Modifier.offset(y = (-98).dp)
                            )
                            Text(
                                "🛡️ ¡PARRY cuando el aro azul toque el verde!",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = ParryAzul,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.offset(y = (-58).dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BigButton(
                            text = "🛡️ ¡PARRY!",
                            color = ParryOsc,
                            modifier = Modifier.weight(1f),
                            fontSize = 27
                        ) {
                            if (teleActivo) {
                                val perfecto = teleT >= 0.55f
                                teleActivo = false
                                if (perfecto) {
                                    flashKey++
                                    postura += 42
                                    furia = (furia + 22).coerceAtMost(100)
                                    Sounds.parryClang()
                                    banner = "🛡️ ¡¡CLANG!! ¡PARRY PERFECTO! ¡Ni un rasguño!"
                                    DianVoice.speakNow(
                                        progress,
                                        "¡Clang! ¡Parry de leyenda, campeón! ¡Le abriste la postura!",
                                        "emocionado y celebrando"
                                    )
                                    checkStagger()
                                } else {
                                    postura += 14
                                    Sounds.block()
                                    banner = "🛡️ ¡Bloqueo! Bien hecho, campeón."
                                    checkStagger()
                                }
                            }
                        }
                        BigButton(
                            text = "💨 Esquiva",
                            color = EsmeraldaOsc,
                            modifier = Modifier.weight(1f),
                            fontSize = 27
                        ) {
                            if (teleActivo) {
                                teleActivo = false
                                furia = (furia + 10).coerceAtMost(100)
                                Sounds.esquiva()
                                banner = "💨 ¡Qué rol tan fino! Ni te tocó."
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }

                if (stagger) {
                    Box(Modifier.scale(escalaRemate)) {
                        BigButton(
                            text = "💥 ¡REMATE RÚNICO!",
                            color = Color(0xFFC98600),
                            modifier = Modifier.fillMaxWidth(),
                            fontSize = 31
                        ) {
                            if (stagger && !finished) {
                                stagger = false
                                postura = 0
                                hits++
                                hitKey++
                                confettiKey++
                                ultimoDano = 30
                                ultimoCrit = true
                                furia = (furia + 28).coerceAtMost(100)
                                val hpAntes = hp
                                hp = (hp - 30).coerceAtLeast(0)
                                Sounds.remate()
                                banner = "💥 ¡REMATE RÚNICO! ¡Golpazo de leyenda!"
                                if (hp <= 0) {
                                    victoria()
                                } else {
                                    DianVoice.speakNow(
                                        progress,
                                        "¡Remate rúnico! ¡Qué golpazo, campeón!",
                                        "emocionado y celebrando"
                                    )
                                    if (hpAntes > 33 && hp in 1..33) {
                                        DianVoice.speak(
                                            progress,
                                            "¡Última fase, campeón! Ya casi enciendes la chispa.",
                                            "épico y emocionante"
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }

                // Botones tácticos grandes: Furia y Batería Estus.
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BigButton(
                        text = when {
                            furiaCargas > 0 -> "🔥 ¡FURIA x2! ($furiaCargas)"
                            furia >= 100 -> "🔥 ¡FURIA LISTA!"
                            else -> "🔥 Furia $furia%"
                        },
                        color = if (furia >= 100 || furiaCargas > 0) Furia
                        else Color(0xFF6E4A3A),
                        modifier = Modifier.weight(1f),
                        fontSize = 20
                    ) {
                        if (furia >= 100 && furiaCargas == 0) {
                            furia = 0
                            furiaCargas = 2
                            Sounds.furia()
                            banner = "🔥 ¡FURIA DEL FÓSFORO! ¡Próximos 2 golpes x2!"
                            DianVoice.speakNow(
                                progress,
                                "¡Furia del Fósforo activada! ¡Golpes por dos, campeón!",
                                "épico y emocionante"
                            )
                        } else if (furiaCargas == 0) {
                            Sounds.block()
                            banner = "🔥 La furia se carga acertando y haciendo parry."
                        }
                    }
                    BigButton(
                        text = "🧪 Estus x$estus",
                        color = if (estus > 0 && animo < 100) EsmeraldaOsc
                        else Color(0xFF4A5A52),
                        modifier = Modifier.weight(1f),
                        fontSize = 20
                    ) {
                        if (estus > 0 && animo < 100) {
                            estus--
                            animo = (animo + 45).coerceAtMost(100)
                            Sounds.estus()
                            banner = "🧪 ¡Batería Estus! Ánimo recargado."
                        } else if (estus <= 0) {
                            Sounds.block()
                            banner = "🧪 Sin Estus: un combo de 3 aciertos recarga una."
                        } else {
                            banner = "🧪 ¡Ánimo lleno, campeón! Guárdala."
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))

                PanelPiedra(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        OperacionColoreada(a, b, fontSize = 50)
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                "multiplicando",
                                color = MultA,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                "multiplicador",
                                color = MultB,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))

                options.chunked(2).forEach { rowOptions ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowOptions.forEach { option ->
                            val isCorrectOption = option == answer
                            val bg = when {
                                !answered -> color
                                isCorrectOption -> Green
                                option == selected -> RedSoft
                                else -> color.copy(alpha = 0.35f)
                            }
                            Box(
                                Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bg)
                                    .border(3.dp, SombraDura, RoundedCornerShape(8.dp))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        enabled = !answered && !teleActivo
                                    ) {
                                        selected = option
                                        respuestasDesdeTele++
                                        if (option == answer) {
                                            hits++
                                            hitKey++
                                            confettiKey++
                                            combo++
                                            val crit = furiaCargas > 0
                                            if (crit) furiaCargas--
                                            val base = 14 + (combo * 2).coerceAtMost(8)
                                            val dano = if (crit) base * 2 else base
                                            ultimoDano = dano
                                            ultimoCrit = crit
                                            postura += if (crit) 38 else 26
                                            furia = (furia + 22).coerceAtMost(100)
                                            if (combo % 3 == 0 && estus < 3) {
                                                estus++
                                                banner = "🧪 ¡+1 Batería Estus por combo de 3!"
                                            }
                                            val hpAntes = hp
                                            hp = (hp - dano).coerceAtLeast(0)
                                            Sounds.espada(crit)
                                            if (hp <= 0) {
                                                victoria()
                                            } else {
                                                DianVoice.speakNow(
                                                    progress,
                                                    fraseAcierto(a, b, combo) +
                                                        if (crit) " ¡Crítico de furia!"
                                                        else " ¡Golpe rúnico!",
                                                    "feliz y celebrando"
                                                )
                                                checkStagger()
                                                if (hpAntes > 66 && hp in 34..66) {
                                                    DianVoice.speak(
                                                        progress,
                                                        "¡Fase dos! El ${lugar.enemigo} se " +
                                                            "sacudió las chispas. ¡Sigue así!",
                                                        "emocionado y animando"
                                                    )
                                                }
                                                if (hpAntes > 33 && hp in 1..33) {
                                                    DianVoice.speak(
                                                        progress,
                                                        "¡Última fase, campeón! Ya casi " +
                                                            "enciendes la chispa.",
                                                        "épico y emocionante"
                                                    )
                                                }
                                            }
                                        } else {
                                            combo = 0
                                            animo -= 6
                                            Sounds.block()
                                            if (animo <= 0) {
                                                rescate("Equivocarse también es parte de la aventura.")
                                            } else {
                                                DianVoice.speakNow(
                                                    progress,
                                                    fraseCasi(a, b) +
                                                        " El ${lugar.enemigo} se defendió, " +
                                                        "pero no pasa nada.",
                                                    "cariñoso y animando, sin regañar"
                                                )
                                            }
                                        }
                                    }
                                    .padding(vertical = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "$option" + if (answered && isCorrectOption) " ✅" else "",
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            } else {
                // Fin de la batalla: celebración o ánimo, nunca castigo.
                Spacer(Modifier.height(10.dp))
                DianConArmas(
                    imageRes = if (victory) R.drawable.dian_saludando_encanto
                    else R.drawable.dian_encogido_feliz,
                    skin = skin,
                    imageHeight = 235
                )
                Spacer(Modifier.height(12.dp))
                Cristal(
                    modifier = Modifier.fillMaxWidth(),
                    fondoBlur = lugar.fondoBlur,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            if (victory) "🏆 ¡VICTORIA!" else "💪 ¡Buen intento!",
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Black,
                            color = Ink,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (victory) {
                                "Venciste al ${lugar.enemigoEmoji} ${lugar.enemigo} con $hits golpes " +
                                    "y encendiste la chispa de ${lugar.nombre} ✨\n" +
                                    "🎁 Cofre abierto: 👑 ${progress.coronas()} coronas. " +
                                    "Mira tu botín en el campamento."
                            } else {
                                "El ${lugar.enemigoEmoji} ${lugar.enemigo} se quedó con $hp de vida. " +
                                    "Diste $hits golpes. ¡A la otra lo vencemos, campeón!"
                            },
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = Ink,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                BigButton(
                    text = "⚔️ ¡Otra batalla!",
                    color = JefeRojo,
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 27
                ) { Sounds.espada(); round++ }
                Spacer(Modifier.height(12.dp))
                BigButton(
                    text = "🗺️ Mapa del Reino",
                    color = ParryOsc,
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 27
                ) { Sounds.piedra(); onMapa() }
            }
            Spacer(Modifier.height(20.dp))
        }
        // Sobrecarga CRT de la Furia: marco naranja + scanlines.
        if (furiaCargas > 0 && !finished) {
            Canvas(Modifier.fillMaxSize()) {
                var y = 0f
                while (y < size.height) {
                    drawRect(
                        Furia.copy(alpha = 0.07f),
                        topLeft = Offset(0f, y),
                        size = Size(size.width, 3f)
                    )
                    y += 9f
                }
                drawRect(
                    Furia.copy(alpha = 0.35f),
                    style = Stroke(width = 10f)
                )
            }
        }
        // Destello del parry perfecto (hitstop).
        if (flash.value > 0f) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(ParryAzul.copy(alpha = flash.value * 0.5f))
            )
        }
        // Chispa que vuela en curva Bézier hasta el enemigo al golpear.
        if (chispaVuelo.value < 1f) {
            Canvas(Modifier.fillMaxSize()) {
                val t = chispaVuelo.value
                val p0 = Offset(size.width * 0.5f, size.height * 0.92f)
                val p1 = Offset(size.width * 0.08f, size.height * 0.55f)
                val p2 = Offset(size.width * 0.5f, size.height * 0.30f)
                val x = (1 - t) * (1 - t) * p0.x + 2 * (1 - t) * t * p1.x + t * t * p2.x
                val y = (1 - t) * (1 - t) * p0.y + 2 * (1 - t) * t * p1.y + t * t * p2.y
                drawCircle(DoradoChispa, radius = 16f, center = Offset(x, y))
                drawCircle(Color.White, radius = 7f, center = Offset(x, y))
            }
        }
        if (confettiKey > 0) {
            Confetti(trigger = confettiKey, modifier = Modifier.fillMaxSize(), big = victory)
        }
    }
}

// ------------------------------- Resultado ---------------------------------

@Composable
private fun ResultadoScreen(
    table: Int?,
    correct: Int,
    total: Int,
    jefeFinal: Boolean = false,
    progress: Progress,
    onOtraVez: () -> Unit,
    onHome: () -> Unit,
    onBatalla: () -> Unit = {}
) {
    val stars = when {
        correct >= 8 -> 3
        correct >= 5 -> 2
        else -> 1
    }
    LaunchedEffect(Unit) {
        progress.saveStars(table, stars)
        if (table != null) progress.completarMision(table)
        Sounds.fanfare()
        Sounds.cofre()
        val medalla = when (stars) {
            3 -> "¡Medalla de oro!"
            2 -> "¡Medalla de plata!"
            else -> "¡Medalla de bronce!"
        }
        when {
            jefeFinal -> DianVoice.speak(
                progress,
                "¡Venciste al jefe final, campeón! El Reino de los Números brilla otra vez. $medalla",
                "majestuoso y épico, celebrando a un héroe"
            )
            table != null -> DianVoice.speak(
                progress,
                "¡Encendiste la chispa de ${lugarDe(table).nombre}! " +
                    "Mi pantalla brilla un poco más. $medalla",
                lugarDe(table).tono
            )
            else -> DianVoice.speak(
                progress,
                "¡Reto mezclado completado, campeón! $medalla",
                "feliz y celebrando"
            )
        }
    }
    val pop = remember { Animatable(0.4f) }
    LaunchedEffect(Unit) {
        pop.animateTo(1f, animationSpec = spring(dampingRatio = 0.45f, stiffness = 220f))
    }

    Box(Modifier.fillMaxSize()) {
        FondoEscena(
            if (table != null) lugarDe(table).fondo else R.drawable.escena_reino,
            velo = 0.12f
        )
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            DianConArmas(
                imageRes = R.drawable.dian_saludando_encanto,
                skin = skinDe(progress),
                imageHeight = 235,
                modifier = Modifier.scale(pop.value)
            )
            Spacer(Modifier.height(8.dp))
            Cristal(
                modifier = Modifier.fillMaxWidth(),
                fondoBlur = if (table != null) lugarDe(table).fondoBlur
                else R.drawable.escena_reino_blur,
                shape = RoundedCornerShape(28.dp)
            ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            Text(
                when (stars) {
                    3 -> "¡INCREÍBLE! 🎉"
                    2 -> "¡Muy bien! 🎈"
                    else -> "¡Buen trabajo! 💪"
                },
                fontSize = 42.sp,
                fontWeight = FontWeight.Black,
                color = Ink,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            StarsRow(earned = stars, size = 56)
            Spacer(Modifier.height(12.dp))
            Text(
                when {
                    jefeFinal ->
                        "👑 ¡Venciste al jefe final!\nAcertaste $correct de $total"
                    table != null ->
                        "✨ ¡Encendiste la chispa de ${lugarDe(table).nombre}!\nAcertaste $correct de $total"
                    else ->
                        "Completaste el Reto mezclado 🚀\nAcertaste $correct de $total"
                },
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = Ink,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(14.dp))
            Text(
                when (stars) {
                    3 -> "🥇 ¡Medalla de oro!"
                    2 -> "🥈 ¡Medalla de plata!"
                    else -> "🥉 ¡Medalla de bronce!"
                },
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                color = Orange
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "🎁 Cofre del calabozo: 👑 ${progress.coronas()} coronas · " +
                    "✨ ${progress.totalChispas()}/9 chispas",
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = MultBOsc,
                textAlign = TextAlign.Center
            )
            }
            }
            Spacer(Modifier.height(24.dp))
            if (table != null && !jefeFinal) {
                Text(
                    "⚔️ ¡Batalla desbloqueada! El jefe te espera…",
                    fontSize = 21.sp, fontWeight = FontWeight.Black, color = OroLuz,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                BigButton(
                    text = "⚔️ ¡A la batalla!",
                    color = RojoCorbata,
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 27
                ) { Sounds.hit(); onBatalla() }
                Spacer(Modifier.height(12.dp))
            }
            BigButton(
                text = "🔁 ¡Otra vez!",
                color = Green,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 27
            ) { Sounds.tap(); onOtraVez() }
            Spacer(Modifier.height(12.dp))
            BigButton(
                text = "🗺️ Mapa del Reino",
                color = Blue,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 27
            ) { Sounds.tap(); onHome() }
        }
        Confetti(trigger = 1, modifier = Modifier.fillMaxSize(), big = true)
    }
}

// --------------------------- Ajustes (adultos) -----------------------------

@Composable
private fun AjustesScreen(
    progress: Progress,
    onBack: () -> Unit,
    onReiniciado: () -> Unit = {}
) {
    var keyText by remember { mutableStateOf(progress.geminiApiKey) }
    var voiceOn by remember { mutableStateOf(progress.voiceEnabled) }
    var status by remember { mutableStateOf("") }
    var confirmarReinicio by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        FondoEscena(R.drawable.escena_bosque, velo = 0.45f)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                BackButton(onBack)
                Spacer(Modifier.width(12.dp))
                TarjetaTitulo(
                    "⚙️ Ajustes",
                    fontSize = 30,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(16.dp))
            Mascot(
                imageRes = R.drawable.dian_pensando_analitica,
                message = "Aquí un adulto puede darme voz 🔊",
                fondoBlur = R.drawable.escena_bosque_blur
            )
            Spacer(Modifier.height(18.dp))
            Cristal(
                modifier = Modifier.fillMaxWidth(),
                fondoBlur = R.drawable.escena_bosque_blur,
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Voz de Dian con Gemini (opcional)",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Black,
                        color = Ink,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Pega aquí tu llave gratuita de Google AI Studio. " +
                            "Se guarda solo en este teléfono, y las frases de Dian se " +
                            "guardan para sonar al instante. Sin llave o sin internet, " +
                            "la app funciona igual con sonidos y globos de texto.",
                        fontSize = 17.sp,
                        color = Ink.copy(alpha = 0.75f),
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = keyText,
                        onValueChange = { keyText = it },
                        label = { Text("Llave de Gemini") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Voz activada",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = Ink
                        )
                        Switch(
                            checked = voiceOn,
                            onCheckedChange = {
                                voiceOn = it
                                progress.voiceEnabled = it
                            }
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    BigButton(
                        text = "💾 Guardar llave",
                        color = Green,
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = 23
                    ) {
                        progress.geminiApiKey = keyText
                        status = if (keyText.isBlank()) {
                            "Sin llave: Dian sigue con sonidos y globos 🙂"
                        } else {
                            "Llave guardada en este teléfono ✅"
                        }
                        Sounds.piedra()
                    }
                    Spacer(Modifier.height(12.dp))
                    BigButton(
                        text = "🔊 Probar la voz",
                        color = Blue,
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = 23
                    ) {
                        progress.geminiApiKey = keyText
                        if (keyText.isBlank()) {
                            status = "Primero pega tu llave de Gemini 🙂"
                        } else {
                            status = "Probando… si no suena, revisa internet o la llave."
                            DianVoice.speak(progress, "¡Hola! Soy Dian, y ya tengo voz. ¿Jugamos?", "alegre y cálido")
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    BigButton(
                        text = "🗑️ Borrar llave",
                        color = RedSoft,
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = 21
                    ) {
                        keyText = ""
                        progress.geminiApiKey = ""
                        status = "Llave borrada de este teléfono."
                        Sounds.piedra()
                    }
                    if (status.isNotEmpty()) {
                        Spacer(Modifier.height(16.dp))
                        Text(
                            status,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Ink,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            // Reiniciar el juego (solo adultos): borra el progreso del
            // niño, nunca la llave de Gemini ni el interruptor de voz.
            PanelPiedra(modifier = Modifier.fillMaxWidth()) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "🧹 Empezar de nuevo",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = Pergamino,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Borra estrellitas, chispas, coronas, botín y la intro, " +
                            "como si el juego fuera nuevo. La llave de Gemini y " +
                            "la voz activada se quedan como están.",
                        fontSize = 16.sp,
                        color = Pergamino.copy(alpha = 0.8f),
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))
                    BigButton(
                        text = "🧹 Reiniciar el juego",
                        color = JefeRojo,
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = 22
                    ) {
                        Sounds.piedra()
                        confirmarReinicio = true
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }

        // Confirmación para adultos: hoja propia desde abajo con scrim
        // oscuro real (nada de AlertDialog genérico).
        if (confirmarReinicio) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Abismo.copy(alpha = 0.78f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { confirmarReinicio = false },
                contentAlignment = Alignment.BottomCenter
            ) {
                val sheetShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(sheetShape)
                        .background(Brush.verticalGradient(listOf(Piedra, Basalto)))
                        .border(3.dp, SombraDura, sheetShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { /* tocar la hoja no la cierra */ }
                        .padding(horizontal = 24.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier
                            .width(56.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(BordePiedra)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text("🧹", fontSize = 44.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "¿Reiniciar el juego?",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = Pergamino,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Se borrarán las estrellitas ⭐, las chispas ✨, las " +
                            "coronas 👑, el botín 🎁 y la intro vista. El juego " +
                            "volverá a empezar como nuevo.\n\n" +
                            "La llave de Gemini y la voz activada NO se borran.",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Pergamino.copy(alpha = 0.88f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(20.dp))
                    BigButton(
                        text = "🧹 Sí, reiniciar todo",
                        color = JefeRojo,
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = 23
                    ) {
                        progress.reiniciarJuego()
                        confirmarReinicio = false
                        Sounds.cofre()
                        onReiniciado()
                    }
                    Spacer(Modifier.height(12.dp))
                    BigButton(
                        text = "💚 No, dejarlo así",
                        color = EsmeraldaOsc,
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = 23
                    ) {
                        Sounds.piedra()
                        confirmarReinicio = false
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

// -------------------------------- Confeti ----------------------------------

private data class Particle(
    val x: Float,
    val speed: Float,
    val drift: Float,
    val size: Float,
    val color: Color,
    val circle: Boolean
)

@Composable
private fun Confetti(trigger: Int, modifier: Modifier = Modifier, big: Boolean = false) {
    val progress = remember(trigger) { Animatable(0f) }
    LaunchedEffect(trigger) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(if (big) 2200 else 1100, easing = LinearEasing))
    }
    val particles = remember(trigger) {
        val colors = listOf(Pink, Amber, Green, Blue, Purple, Orange, SoftBlue)
        List(if (big) 110 else 60) {
            Particle(
                x = Random.nextFloat(),
                speed = 0.55f + Random.nextFloat() * 0.7f,
                drift = (Random.nextFloat() - 0.5f) * 0.25f,
                size = 7f + Random.nextFloat() * 10f,
                color = colors.random(),
                circle = Random.nextBoolean()
            )
        }
    }
    if (progress.value >= 1f) return
    Canvas(modifier) {
        val p = progress.value
        particles.forEach { particle ->
            val y = (p * particle.speed - 0.08f) * size.height
            if (y < -30f || y > size.height + 30f) return@forEach
            val x = (particle.x + particle.drift * p) * size.width +
                sin((p * 9 + particle.x * 20).toDouble()).toFloat() * 16f
            val alpha = (1f - p * p).coerceIn(0f, 1f)
            if (particle.circle) {
                drawCircle(
                    color = particle.color.copy(alpha = alpha),
                    radius = particle.size / 2,
                    center = Offset(x, y)
                )
            } else {
                drawRect(
                    color = particle.color.copy(alpha = alpha),
                    topLeft = Offset(x, y),
                    size = androidx.compose.ui.geometry.Size(particle.size, particle.size * 0.6f)
                )
            }
        }
    }
}
