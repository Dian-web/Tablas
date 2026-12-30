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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import com.tablas.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

// ---------------------------------------------------------------------------
// ¡A Multiplicar! — app de tablas para un niño de 7 años.
// Idea central: entender la lógica, no solo memorizar.
//   a × b  =  a sumado b veces  =  a + a + ... (b veces)
// Sin anuncios, sin compras y sin cuentas. La voz de Dian (API de Gemini)
// es opcional: sin llave o sin internet, la app funciona igual en local.
// ---------------------------------------------------------------------------

private val Ink = Color(0xFF023047)
private val Cream = Color(0xFFFFF6E9)
private val SoftBlue = Color(0xFF8ECAE6)
private val Blue = Color(0xFF219EBC)
private val Amber = Color(0xFFFFB703)
private val Orange = Color(0xFFFB8500)
private val Green = Color(0xFF2A9D8F)
private val Pink = Color(0xFFEF476F)
private val Purple = Color(0xFF7B5EA7)
private val RedSoft = Color(0xFFE76F51)

private val TableColors = listOf(
    Color(0xFFEF476F), Color(0xFFFF8FA3), Color(0xFFFB8500), Color(0xFFFFB703),
    Color(0xFF2A9D8F), Color(0xFF219EBC), Color(0xFF4361EE), Color(0xFF7B5EA7),
    Color(0xFF9D4EDD)
)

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
    val fondo: Int
)

private val Lugares = listOf(
    Lugar(2, "Bosque de los Dúos", "🌲", "Enciende las luciérnagas contando de 2 en 2.", R.drawable.escena_bosque),
    Lugar(3, "Aldea de las Tres Casas", "🏡", "Ayuda en el mercadito sumando de 3 en 3.", R.drawable.escena_aldea),
    Lugar(4, "Puente de las Cuatro Torres", "🏰", "Cruza el puente contando las torres de 4 en 4.", R.drawable.escena_puente),
    Lugar(5, "Playa de las Cinco Estrellas", "⭐", "Junta estrellas de mar de 5 en 5.", R.drawable.escena_playa),
    Lugar(6, "Montaña de los Seis Picos", "🏔️", "Sube en teleférico sumando de 6 en 6.", R.drawable.escena_montana),
    Lugar(7, "Desierto de las Siete Dunas", "🏜️", "Encuentra el oasis contando de 7 en 7.", R.drawable.escena_desierto),
    Lugar(8, "Ciudad de las Ocho Luces", "🌃", "Enciende las luces de la ciudad de 8 en 8.", R.drawable.escena_ciudad),
    Lugar(9, "Volcán de los Nueve Ríos", "🌋", "Junta cristales brillantes de 9 en 9.", R.drawable.escena_volcan),
    Lugar(10, "Reino del Diez", "👑", "¡El jefe final! Todas las tablas revueltas.", R.drawable.escena_reino)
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
}

// --------------------------- Voz de Dian (Gemini) --------------------------
// Frases cortas en momentos clave. Las frases se cachean en memoria para
// cuidar la cuota gratuita: cada frase distinta se pide una sola vez por
// sesión. Sin llave, sin internet o con cuota agotada, no pasa nada: la
// app sigue con sus sonidos y el globo de texto, sin errores para el niño.

private object DianVoice {
    private val cache = HashMap<String, ByteArray>()
    @Volatile private var speaking = false

    fun speak(progress: Progress, phrase: String) {
        if (!progress.voiceEnabled) return
        val key = progress.geminiApiKey
        if (key.isBlank() || speaking) return
        speaking = true
        Thread {
            try {
                val pcm = synchronized(cache) { cache[phrase] }
                    ?: fetchPcm(key, phrase)?.also { synchronized(cache) { cache[phrase] = it } }
                if (pcm != null) playPcm(pcm)
            } catch (_: Exception) {
                // Respaldo silencioso: sonidos y globo siguen como siempre.
            } finally {
                speaking = false
            }
        }.start()
    }

    private fun fetchPcm(apiKey: String, phrase: String): ByteArray? {
        val prompt = "Di con voz alegre y cálida de maestro para un niño de 7 años, " +
            "en español de México, solo esta frase: $phrase"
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

    // Gemini devuelve PCM crudo: 24 kHz, mono, 16 bits.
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
        track.play()
        Thread.sleep(pcm.size * 1000L / (24000 * 2) + 120)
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
    data class Aprender(val table: Int) : Screen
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
    var screen by remember { mutableStateOf<Screen>(Screen.Inicio) }
    var homeRefresh by remember { mutableIntStateOf(0) }

    BackHandler(enabled = screen !is Screen.Inicio) {
        screen = when (screen) {
            Screen.Mapa, Screen.Intro, Screen.QueEs, Screen.Ajustes -> Screen.Inicio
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
                Screen.Ajustes -> AjustesScreen(progress = progress, onBack = { screen = Screen.Inicio })
                is Screen.Aprender -> AprenderScreen(
                    table = s.table,
                    onBack = { screen = Screen.Mapa },
                    onPracticar = { screen = Screen.Practicar(s.table) },
                    onJefeFinal = { screen = Screen.Practicar(null, jefeFinal = true) }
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
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFFFFF6E9), Color(0xFFFFE8C7), Color(0xFFDFF3FA))
            )
        )
        val bubbles = listOf(
            Triple(0.12f, 0.10f, 46f) to SoftBlue,
            Triple(0.88f, 0.16f, 60f) to Amber,
            Triple(0.80f, 0.82f, 72f) to Color(0xFFFFC8DD),
            Triple(0.08f, 0.88f, 54f) to Color(0xFFBDE0FE),
            Triple(0.55f, 0.05f, 30f) to Color(0xFFCDB4DB)
        )
        bubbles.forEachIndexed { i, (pos, color) ->
            val wobble = sin((drift * 2 * PI + i).toDouble()).toFloat() * 14f
            drawCircle(
                color = color.copy(alpha = 0.35f),
                radius = pos.third,
                center = Offset(size.width * pos.first, size.height * pos.second + wobble)
            )
        }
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
    Box(
        modifier
            .clip(RoundedCornerShape(28.dp))
            .background(color)
            .border(3.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(28.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .padding(horizontal = 20.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = textColor,
            fontSize = fontSize.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun BackButton(onBack: () -> Unit) {
    Box(
        Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.85f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { Sounds.tap(); onBack() },
        contentAlignment = Alignment.Center
    ) {
        Text("⬅️", fontSize = 26.sp)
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
    showCount: Boolean = true
) {
    val dot = when {
        maxOf(a, b) <= 5 -> 26.dp
        maxOf(a, b) <= 7 -> 21.dp
        else -> 16.dp
    }
    Column(
        modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.75f))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            "$a sumado $b ${if (b == 1) "vez" else "veces"}",
            color = Ink,
            fontSize = 20.sp,
            fontWeight = FontWeight.Black
        )
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(b) { row ->
                Row(
                    Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(color.copy(alpha = if (row % 2 == 0) 0.16f else 0.08f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    repeat(a) {
                        Box(
                            Modifier
                                .size(dot)
                                .clip(CircleShape)
                                .background(color)
                        )
                    }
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

/** "3 + 3 + 3 + 3" para 3 × 4 (el a repetido b veces). */
private fun sumaRepetida(a: Int, b: Int): String =
    if (b <= 6) List(b) { a.toString() }.joinToString(" + ")
    else "$a + $a + $a + … + $a"

// --------------------------- Fondo de escenario ----------------------------

@Composable
private fun FondoEscena(fondo: Int, velo: Float = 0.30f) {
    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(fondo),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Velo suave para que el texto y los botones se lean encima.
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = velo),
                            Color.White.copy(alpha = velo * 0.35f),
                            Color.White.copy(alpha = velo)
                        )
                    )
                )
        )
    }
}

@Composable
private fun TarjetaTitulo(texto: String, fontSize: Int = 42) {
    Box(
        Modifier
            .clip(RoundedCornerShape(28.dp))
            .background(Color.White.copy(alpha = 0.88f))
            .border(3.dp, Amber, RoundedCornerShape(28.dp))
            .padding(horizontal = 22.dp, vertical = 10.dp)
    ) {
        Text(
            texto,
            fontSize = fontSize.sp,
            fontWeight = FontWeight.Black,
            color = Ink,
            textAlign = TextAlign.Center
        )
    }
}

// ------------------------- Pantalla de inicio ------------------------------

@Composable
private fun InicioScreen(
    progress: Progress,
    refreshKey: Int,
    onJugar: () -> Unit,
    onQueEs: () -> Unit,
    onReto: () -> Unit,
    onAjustes: () -> Unit
) {
    val totalStars = remember(refreshKey) { progress.totalStars() }
    val chispas = remember(refreshKey) { progress.totalChispas() }
    LaunchedEffect(Unit) {
        DianVoice.speak(progress, "¡Hola! Soy Dian. ¿Jugamos a multiplicar?")
    }
    Box(Modifier.fillMaxSize()) {
        FondoEscena(R.drawable.escena_reino, velo = 0.18f)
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
                Spacer(Modifier.width(64.dp))
                TarjetaTitulo("¡A Multiplicar!", fontSize = 38)
                // Engrane grande y visible: ajustes para adultos (voz).
                Box(
                    Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.95f))
                        .border(3.dp, Amber, CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { Sounds.tap(); onAjustes() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("⚙️", fontSize = 32.sp)
                }
            }
            Spacer(Modifier.height(10.dp))
            Box(
                Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.White.copy(alpha = 0.88f))
                    .padding(horizontal = 16.dp, vertical = 7.dp)
            ) {
                Text(
                    "⭐ $totalStars estrellitas   ✨ $chispas de 9 chispas",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = Orange
                )
            }
            Spacer(Modifier.height(12.dp))
            Mascot(
                imageRes = R.drawable.dian_saludando_feliz,
                message = "¡Hola! Soy Dian, el guardián de la Multiplicación ✨",
                imageHeight = 215
            )
            Spacer(Modifier.height(18.dp))
            BigButton(
                text = "▶️ ¡JUGAR!",
                color = Green,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 36
            ) { Sounds.tap(); onJugar() }
            Spacer(Modifier.height(14.dp))
            BigButton(
                text = "🔑 El secreto de Dian",
                color = Purple,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 24
            ) { Sounds.tap(); onQueEs() }
            Spacer(Modifier.height(12.dp))
            BigButton(
                text = "🚀 ¡Reto mezclado!",
                color = Pink,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 24
            ) { Sounds.tap(); onReto() }
            Spacer(Modifier.height(12.dp))
            // Ajustes también como botón con texto, imposible de perder.
            BigButton(
                text = "⚙️ Ajustes (voz de Dian)",
                color = Blue,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 22
            ) { Sounds.tap(); onAjustes() }
            Spacer(Modifier.height(16.dp))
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
    val (imagen, titulo, texto) = pasos[paso]
    LaunchedEffect(paso) {
        DianVoice.speak(progress, texto)
    }
    Box(Modifier.fillMaxSize()) {
        FondoEscena(R.drawable.escena_bosque, velo = 0.22f)
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Mascot(imageRes = imagen, message = titulo, imageHeight = 230)
            Spacer(Modifier.height(20.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color.White.copy(alpha = 0.92f))
                    .border(3.dp, Amber, RoundedCornerShape(26.dp))
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Text(
                    texto,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    textAlign = TextAlign.Center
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
    Box(Modifier.fillMaxSize()) {
        FondoEscena(R.drawable.escena_puente, velo = 0.35f)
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
                TarjetaTitulo("🗺️ Mapa del Reino", fontSize = 30)
            }
            Spacer(Modifier.height(10.dp))
            Box(
                Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.White.copy(alpha = 0.9f))
                    .padding(horizontal = 16.dp, vertical = 7.dp)
            ) {
                Text(
                    if (chispas >= 9) "✨ ¡Reino encendido! ¡Lo lograste! 🎉"
                    else "✨ Chispas encendidas: $chispas de 9",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = Orange
                )
            }
            Spacer(Modifier.height(14.dp))

            Lugares.forEach { lugar ->
                val stars = remember(refreshKey, lugar.table) { progress.bestStars(lugar.table) }
                val encendida = remember(refreshKey, lugar.table) {
                    progress.chispaEncendida(lugar.table)
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .border(3.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(28.dp))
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
                            .height(132.dp)
                    )
                    Column(
                        Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .background(Color.White.copy(alpha = 0.88f))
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
                    }
                }
                Spacer(Modifier.height(14.dp))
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
        DianVoice.speak(progress, "Te enseño mi truco para multiplicar.")
    }
    var a by remember { mutableIntStateOf(3) }
    var b by remember { mutableIntStateOf(4) }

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
            Text(
                "El secreto de Dian 🔑",
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                color = Ink
            )
        }
        Spacer(Modifier.height(14.dp))
        Mascot(imageRes = R.drawable.dian_presentando_analitica, message = "Te enseño mi truco para multiplicar ✨")
        Spacer(Modifier.height(14.dp))
        Text(
            "Multiplicar es sumar el mismo número varias veces 🎁",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Ink,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(18.dp))

        // La operación con sus partes, cada una de un color.
        Row(verticalAlignment = Alignment.Top) {
            ParteOperacion("$a", "factor", Blue)
            Text(" × ", fontSize = 44.sp, fontWeight = FontWeight.Black, color = Ink)
            ParteOperacion("$b", "factor", Pink)
            Text(" = ", fontSize = 44.sp, fontWeight = FontWeight.Black, color = Ink)
            ParteOperacion("${a * b}", "producto", Green)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "Los factores se multiplican\ny el resultado es el producto ✨",
            fontSize = 18.sp,
            color = Ink.copy(alpha = 0.75f),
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
            color = Ink,
            textAlign = TextAlign.Center
        )
        Text(
            "También es un arreglo: $b filas con $a en cada fila 🧱",
            fontSize = 17.sp,
            color = Ink.copy(alpha = 0.75f),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))

        Text("¡Pruébalo tú! Cambia los números 👇", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Ink)
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Stepper(value = a, color = Blue, onChange = { a = it })
            Text("×", fontSize = 34.sp, fontWeight = FontWeight.Black, color = Ink)
            Stepper(value = b, color = Pink, onChange = { b = it })
        }
        Spacer(Modifier.height(20.dp))

        BigButton(
            text = "🔄 ¡Gíralo! $b × $a también es ${a * b}",
            color = Orange,
            modifier = Modifier.fillMaxWidth(),
            fontSize = 21
        ) {
            Sounds.pop()
            val tmp = a; a = b; b = tmp
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "Si giras el arreglo, los puntitos son los mismos 😲",
            fontSize = 17.sp,
            color = Ink.copy(alpha = 0.75f),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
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
            Text(numero, fontSize = 40.sp, fontWeight = FontWeight.Black, color = Color.White)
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
            color = Ink,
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
    table: Int,
    onBack: () -> Unit,
    onPracticar: () -> Unit,
    onJefeFinal: () -> Unit
) {
    val color = tableColor(table)
    val lugar = lugarDe(table)
    var expanded by remember { mutableIntStateOf(-1) }

    Box(Modifier.fillMaxSize()) {
        FondoEscena(lugar.fondo, velo = 0.38f)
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
            TarjetaTitulo("${lugar.emoji} ${lugar.nombre}", fontSize = 24)
        }
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White.copy(alpha = 0.92f))
                .border(3.dp, Amber, RoundedCornerShape(24.dp))
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text(
                "🎯 Misión: ${lugar.mision}",
                fontSize = 19.sp,
                fontWeight = FontWeight.Black,
                color = Ink,
                textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(10.dp))
        Mascot(imageRes = R.drawable.dian_presentando_dato, message = "Mira la tabla del $table y luego ¡cumple la misión! 🗺️")
        Spacer(Modifier.height(10.dp))
        Text(
            "$table × un número = el $table sumado ese número de veces 🎁\nToca una fila para ver los puntitos 👇",
            fontSize = 17.sp,
            color = Ink.copy(alpha = 0.75f),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))

        for (b in 1..10) {
            val isOpen = expanded == b
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(if (isOpen) color.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.8f))
                    .border(2.dp, color.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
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
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        Spacer(Modifier.height(8.dp))
        BigButton(
            text = "🎮 ¡Cumplir la misión!",
            color = color,
            modifier = Modifier.fillMaxWidth(),
            fontSize = 28
        ) { Sounds.tap(); onPracticar() }
        if (table == 10) {
            Spacer(Modifier.height(12.dp))
            BigButton(
                text = "👑 ¡Jefe final! Todas las tablas",
                color = Pink,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 24
            ) { Sounds.fanfare(); onJefeFinal() }
        }
        Spacer(Modifier.height(24.dp))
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
    "¡Eres rapidísimo! 🚀", "¡Genial! 🎈", "¡Súper! 🌈"
)
private val MascotEncourage = listOf(
    "¡Casi! Mira los puntitos 👀", "No pasa nada, ¡a la otra! 💪",
    "¡Buen intento! Fíjate bien 👀", "¡Tú puedes! Cuenta la suma 🎁"
)

@Composable
private fun Mascot(imageRes: Int, message: String, modifier: Modifier = Modifier, imageHeight: Int = 175) {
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
        Box(
            Modifier
                .weight(1f, fill = false)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White.copy(alpha = 0.9f))
                .border(2.dp, Amber, RoundedCornerShape(20.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                message,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )
        }
    }
}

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

    // Voz solo en momentos clave, con frases cortas que se cachean.
    LaunchedEffect(index, answered) {
        if (answered) {
            DianVoice.speak(
                progress,
                if (wasCorrect) listOf("¡Esooo!", "¡Muy bien, campeón!", "¡Lo lograste!")[index % 3]
                else listOf("¡Casi! Mira los puntitos.", "No pasa nada, ¡a la otra!", "¡Tú puedes!")[index % 3]
            )
        }
    }
    LaunchedEffect(showGroups) {
        if (showGroups && !answered) {
            DianVoice.speak(progress, "Cuenta los puntitos, ¡tú puedes!")
        }
    }

    Box(Modifier.fillMaxSize()) {
        FondoEscena(fondo, velo = 0.42f)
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
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = Ink
                )
                Text(
                    if (streak >= 2) "🔥 $streak" else "⭐ $correctCount",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = Orange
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
            Spacer(Modifier.height(14.dp))

            Mascot(
                imageRes = when {
                    wasCorrect -> R.drawable.dian_senalando_derecha_feliz
                    answered -> R.drawable.dian_encogido_sorpresa
                    showGroups -> R.drawable.dian_senalando_izquierda_idea
                    else -> R.drawable.dian_neutra_curiosidad
                },
                message = when {
                    wasCorrect -> MascotCheers[index % MascotCheers.size]
                    answered -> MascotEncourage[index % MascotEncourage.size]
                    showGroups -> "Cuenta los puntitos, ¡tú puedes! 👀"
                    else -> "¿Cuánto es…? ¡Tú sabes! 🧠"
                }
            )
            Spacer(Modifier.height(16.dp))

            // La pregunta, protagonista gigante.
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color.White.copy(alpha = 0.85f))
                    .border(3.dp, color.copy(alpha = 0.6f), RoundedCornerShape(32.dp))
                    .padding(vertical = 22.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "$a × $b = ?",
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Black,
                    color = Ink
                )
            }
            Spacer(Modifier.height(12.dp))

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
                    showCount = answered
                )
                Spacer(Modifier.height(14.dp))
            }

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
                                .clip(RoundedCornerShape(26.dp))
                                .background(bg)
                                .border(3.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(26.dp))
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

            if (answered) {
                Text(
                    if (wasCorrect) {
                        "$a sumado $b ${if (b == 1) "vez" else "veces"}: ${sumaRepetida(a, b)} = $answer 🎁"
                    } else {
                        "Era $answer: $a sumado $b ${if (b == 1) "vez" else "veces"}, ${sumaRepetida(a, b)} = $answer 🎁"
                    },
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    textAlign = TextAlign.Center
                )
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

// ------------------------------- Resultado ---------------------------------

@Composable
private fun ResultadoScreen(
    table: Int?,
    correct: Int,
    total: Int,
    jefeFinal: Boolean = false,
    progress: Progress,
    onOtraVez: () -> Unit,
    onHome: () -> Unit
) {
    val stars = when {
        correct >= 8 -> 3
        correct >= 5 -> 2
        else -> 1
    }
    LaunchedEffect(Unit) {
        progress.saveStars(table, stars)
        if (table != null) progress.encenderChispa(table)
        Sounds.fanfare()
        DianVoice.speak(
            progress,
            when (stars) {
                3 -> "¡Increíble! ¡Medalla de oro!"
                2 -> "¡Muy bien! ¡Medalla de plata!"
                else -> "¡Buen trabajo! ¡Medalla de bronce!"
            }
        )
    }
    val pop = remember { Animatable(0.4f) }
    LaunchedEffect(Unit) {
        pop.animateTo(1f, animationSpec = spring(dampingRatio = 0.45f, stiffness = 220f))
    }

    Box(Modifier.fillMaxSize()) {
        FondoEscena(
            if (table != null) lugarDe(table).fondo else R.drawable.escena_reino,
            velo = 0.30f
        )
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.dian_saludando_encanto),
                contentDescription = "Dian celebrando",
                modifier = Modifier
                    .height(270.dp)
                    .scale(pop.value)
            )
            Spacer(Modifier.height(8.dp))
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
            Spacer(Modifier.height(28.dp))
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
private fun AjustesScreen(progress: Progress, onBack: () -> Unit) {
    var keyText by remember { mutableStateOf(progress.geminiApiKey) }
    var voiceOn by remember { mutableStateOf(progress.voiceEnabled) }
    var status by remember { mutableStateOf("") }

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
            Text(
                "⚙️ Ajustes",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = Ink
            )
        }
        Spacer(Modifier.height(16.dp))
        Mascot(
            imageRes = R.drawable.dian_pensando_analitica,
            message = "Aquí un adulto puede darme voz 🔊"
        )
        Spacer(Modifier.height(18.dp))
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
                "Se guarda solo en este teléfono. Sin llave o sin internet, " +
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
            Sounds.tap()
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
                DianVoice.speak(progress, "¡Hola! Soy Dian, y ya tengo voz.")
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
            Sounds.tap()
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
        Spacer(Modifier.height(24.dp))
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
