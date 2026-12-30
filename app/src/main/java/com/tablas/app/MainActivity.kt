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
import androidx.compose.ui.graphics.Shape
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
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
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

// Dirección de arte v2.2.0 «Taller de Cartón y Fósforo»: crema CRT, cacao,
// rojo corbata y dorado chispa. Bordes gruesos y sombras duras, sin blur.
private val Cacao = Color(0xFF3B2416)
private val CacaoOscuro = Color(0xFF241407)
private val CremaCRT = Color(0xFFF6E7C8)
private val Papel = Color(0xFFFFF3D6)
private val RojoCorbata = Color(0xFFC1272D)
private val DoradoChispa = Color(0xFFF2B705)
private val VerdeTaller = Color(0xFF3E7C4F)
private val AzulCRT = Color(0xFF1D6F77)
private val PizarraCRT = Color(0xFF102A2E)
private val Ink = Cacao
private val Cream = Papel
private val SoftBlue = Color(0xFF9FC6C0)
private val Blue = AzulCRT
private val Amber = DoradoChispa
private val Orange = Color(0xFFD97B29)
private val Green = VerdeTaller
private val Pink = Color(0xFFD1495B)
private val Purple = Color(0xFF6C4A7A)
private val RedSoft = RojoCorbata

private val TableColors = listOf(
    Color(0xFF3E7C4F), Color(0xFFD97B29), Color(0xFF8A5A2B), Color(0xFF1D6F77),
    Color(0xFF5B7C3A), Color(0xFFC98A1B), Color(0xFF355C96), Color(0xFFA63D2A),
    Color(0xFFB8860B)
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
}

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
    val shape = RoundedCornerShape(14.dp)
    // Botón tipo bloque: bisel duro, borde cacao grueso y sombra sólida
    // desplazada, sin blur. Como una pieza de cartón grueso del taller.
    Box(modifier.padding(bottom = 7.dp)) {
        Box(
            Modifier
                .matchParentSize()
                .offset(y = 7.dp)
                .clip(shape)
                .background(CacaoOscuro)
        )
        Box(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(color)
                .border(3.dp, Cacao, shape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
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
    val shape = RoundedCornerShape(12.dp)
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
                ) { Sounds.tap(); onBack() }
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
    Cristal(modifier = modifier, fondoBlur = fondoBlur, shape = RoundedCornerShape(24.dp)) {
    Column(
        Modifier
            .fillMaxWidth()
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
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                "multiplicando: $a",
                color = Blue,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                "multiplicador: $b",
                color = Pink,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black
            )
        }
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
                .background(Papel)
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
                            Color.White.copy(alpha = velo),
                            Color.White.copy(alpha = velo * 0.35f),
                            CacaoOscuro.copy(alpha = 0.28f)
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
        FondoEscena(R.drawable.escena_reino, velo = 0.04f)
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
                // Marcador de cartón: estrellitas y chispas.
                Box(
                    Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Papel)
                        .border(3.dp, Cacao, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        "⭐ $totalStars   ✨ $chispas/9",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Ink
                    )
                }
                // Engrane grande y visible: ajustes para adultos (voz).
                Box(
                    Modifier
                        .size(62.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Papel)
                        .border(3.dp, Cacao, RoundedCornerShape(14.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { Sounds.tap(); onAjustes() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("⚙️", fontSize = 32.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            TituloEsculpido("¡A MULTIPLICAR!", fontSize = 46)
            Text(
                "✨ El Reino de los Números ✨",
                fontSize = 19.sp,
                fontWeight = FontWeight.Black,
                color = CremaCRT
            )
            Spacer(Modifier.weight(1f))
            // Dian grande, protagonista del menú, con salto elástico.
            Image(
                painter = painterResource(R.drawable.dian_saludando_feliz),
                contentDescription = "Dian saludando",
                modifier = Modifier
                    .height(235.dp)
                    .graphicsLayer(
                        scaleX = 0.6f + 0.4f * entrada.value,
                        scaleY = (0.15f + 0.85f * entrada.value).coerceAtLeast(0.05f),
                        translationY = (1f - entrada.value) * 90f
                    )
            )
            Spacer(Modifier.height(6.dp))
            Cristal(shape = RoundedCornerShape(16.dp)) {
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
            // Botón principal tipo bloque, gigante y al alcance del pulgar.
            BigButton(
                text = "▶️ ¡JUGAR!",
                color = VerdeTaller,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 40
            ) { Sounds.tap(); onJugar() }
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
                ) { Sounds.tap(); onQueEs() }
                BigButton(
                    text = "🚀 Reto mezclado",
                    color = RojoCorbata,
                    modifier = Modifier.weight(1f),
                    fontSize = 21
                ) { Sounds.tap(); onReto() }
            }
            Spacer(Modifier.height(10.dp))
            BigButton(
                text = "⚙️ Ajustes (voz de Dian)",
                color = AzulCRT,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 20
            ) { Sounds.tap(); onAjustes() }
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
            Cristal(fondoBlur = R.drawable.escena_puente_blur, shape = RoundedCornerShape(22.dp)) {
                Text(
                    if (chispas >= 9) "✨ ¡Reino encendido! ¡Lo lograste! 🎉"
                    else "✨ Chispas encendidas: $chispas de 9",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = Orange,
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
                // Nodo del camino con el número de la tabla.
                Box(
                    Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(if (encendida) DoradoChispa else Papel)
                        .border(3.dp, Cacao, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "${lugar.table}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = CacaoOscuro
                    )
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
            ParteOperacion("$a", "multiplicando", Blue)
            Text(" × ", fontSize = 44.sp, fontWeight = FontWeight.Black, color = Ink)
            ParteOperacion("$b", "multiplicador", Pink)
            Text(" = ", fontSize = 44.sp, fontWeight = FontWeight.Black, color = Ink)
            ParteOperacion("${a * b}", "producto", Green)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "El multiplicando es el número que se suma 🎁\n" +
                "El multiplicador dice cuántas veces se suma 🔁\n" +
                "Y el resultado es el producto ✨",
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
                .clip(RoundedCornerShape(16.dp))
                .background(PizarraCRT)
                .border(3.dp, Cacao, RoundedCornerShape(16.dp))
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
            color = Ink.copy(alpha = 0.75f),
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
                    color = Ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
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

            // La pregunta, protagonista gigante, sobre cristal borroso.
            Cristal(
                modifier = Modifier.fillMaxWidth(),
                fondoBlur = fondoBlur,
                shape = RoundedCornerShape(32.dp)
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = if (showGroups) 10.dp else 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "$a × $b = ?",
                        fontSize = if (showGroups) 50.sp else 62.sp,
                        fontWeight = FontWeight.Black,
                        color = Ink,
                        textAlign = TextAlign.Center
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            "multiplicando",
                            color = Blue,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            "multiplicador",
                            color = Pink,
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
                                .clip(RoundedCornerShape(16.dp))
                                .background(bg)
                                .border(3.dp, Cacao, RoundedCornerShape(16.dp))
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
// Tipo God of War, amable para 7 años: un enemigo por lugar guarda la
// chispa; el niño resuelve operaciones contra reloj generoso y cada
// acierto le hace daño. Si falla, el enemigo se defiende sin castigo;
// si se acaba el tiempo, Dian anima a intentarlo otra vez.

@Composable
private fun BatallaScreen(
    progress: Progress,
    table: Int,
    onBack: () -> Unit,
    onMapa: () -> Unit
) {
    val lugar = lugarDe(table)
    val color = tableColor(table)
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
    var blockKey by remember(round) { mutableIntStateOf(0) }
    var confettiKey by remember(round) { mutableIntStateOf(0) }
    var combo by remember(round) { mutableIntStateOf(0) }

    val (a, b) = questions[index % questions.size]
    val answer = a * b
    val options = remember(sessionId, round, index) { makeOptions(a, b) }
    val answered = selected != -1
    val wasCorrect = answered && selected == answer

    // Reloj generoso: se pausa mientras Dian muestra el resultado.
    LaunchedEffect(round, finished, answered) {
        while (!finished && !answered && secondsLeft > 0) {
            delay(1000)
            if (!finished && !answered) secondsLeft--
        }
        if (secondsLeft <= 0 && !finished) {
            finished = true
            victory = false
            DianVoice.speak(
                progress,
                "¡Se acabó el tiempo, campeón! No pasa nada: el ${lugar.enemigo} " +
                    "sigue ahí y tú ya sabes más. ¡Inténtalo otra vez!",
                "cariñoso y animando, sin regañar"
            )
        }
    }

    LaunchedEffect(round) {
        DianVoice.speak(
            progress,
            "¡Batalla! El ${lugar.enemigo} guarda la chispa. Resuelve las " +
                "multiplicaciones y cada acierto le hará daño. ¡Tú puedes, campeón!",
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

    // Avance automático tras ver el golpe o la defensa.
    LaunchedEffect(answered, index, round) {
        if (answered && !finished) {
            delay(1400)
            if (!finished) {
                index++
                selected = -1
            }
        }
    }

    val hpFraction by animateFloatAsState(
        targetValue = hp / 100f,
        animationSpec = tween(450),
        label = "hp"
    )
    // Lag bar: la barra blanca persigue despacio a la de vida.
    val lagFraction by animateFloatAsState(
        targetValue = hp / 100f,
        animationSpec = tween(1500),
        label = "hp-lag"
    )
    val fase = when {
        hp > 66 -> 1
        hp > 33 -> 2
        else -> 3
    }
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

    Box(Modifier.fillMaxSize()) {
        FondoEscena(lugar.fondo, velo = 0.12f)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 16.dp),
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
                    color = Ink
                )
                Cristal(fondoBlur = lugar.fondoBlur, shape = RoundedCornerShape(20.dp)) {
                    Text(
                        "⏳ Sin prisa ${secondsLeft / 60}:${"%02d".format(secondsLeft % 60)}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = if (secondsLeft <= 20) RedSoft else Ink,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            if (!finished) {
                // El enemigo, protagonista, con su barra de vida.
                Cristal(
                    modifier = Modifier.fillMaxWidth(),
                    fondoBlur = lugar.fondoBlur,
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "${lugar.enemigoEmoji} ${lugar.enemigo}",
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Black,
                            color = Ink
                        )
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                lugar.enemigoEmoji,
                                fontSize = (84 + fase * 10).sp,
                                modifier = Modifier.offset(x = shake.value.dp)
                            )
                            if (answered && wasCorrect) {
                                Text(
                                    "💥 -20",
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.Black,
                                    color = RedSoft,
                                    modifier = Modifier.offset(x = 64.dp, y = (-30).dp)
                                )
                            }
                            if (answered && !wasCorrect) {
                                Text(
                                    "🛡️ ¡Se defendió!",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Blue,
                                    modifier = Modifier.offset(y = (-46).dp)
                                )
                            }
                        }
                        // Barra de vida con lag bar blanca detrás.
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(24.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(PizarraCRT)
                                .border(3.dp, Cacao, RoundedCornerShape(8.dp))
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth(lagFraction.coerceIn(0f, 1f))
                                    .height(24.dp)
                                    .background(Color.White.copy(alpha = 0.9f))
                            )
                            Box(
                                Modifier
                                    .fillMaxWidth(hpFraction.coerceIn(0f, 1f))
                                    .height(24.dp)
                                    .background(
                                        Brush.horizontalGradient(listOf(RedSoft, Orange))
                                    )
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "❤️ Vida: $hp de 100   ·   Fase $fase de 3" +
                                if (combo >= 2) "   ·   🔥 Combo x$combo" else "",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Ink
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))

                Mascot(
                    imageRes = when {
                        answered && wasCorrect -> R.drawable.dian_senalando_derecha_feliz
                        answered -> R.drawable.dian_encogido_sorpresa
                        else -> R.drawable.dian_neutra_curiosidad
                    },
                    message = when {
                        answered && wasCorrect ->
                            MascotCheers[index % MascotCheers.size] +
                                " ¡Pum! $a × $b = $answer 💥"
                        answered ->
                            MascotEncourage[index % MascotEncourage.size] +
                                " Se defendió: era $answer 🛡️"
                        else -> "¿Cuánto es $a × $b? ¡Atácalo! ⚔️"
                    },
                    imageHeight = 118,
                    fondoBlur = lugar.fondoBlur
                )
                Spacer(Modifier.height(12.dp))

                Cristal(
                    modifier = Modifier.fillMaxWidth(),
                    fondoBlur = lugar.fondoBlur,
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "$a × $b = ?",
                            fontSize = 52.sp,
                            fontWeight = FontWeight.Black,
                            color = Ink
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                "multiplicando",
                                color = Blue,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                "multiplicador",
                                color = Pink,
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
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(bg)
                                    .border(3.dp, Cacao, RoundedCornerShape(16.dp))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        enabled = !answered
                                    ) {
                                        selected = option
                                        if (option == answer) {
                                            hits++
                                            hitKey++
                                            confettiKey++
                                            combo++
                                            val hpAntes = hp
                                            val dano = if (combo >= 3) 25 else 20
                                            hp = (hp - dano).coerceAtLeast(0)
                                            Sounds.hit()
                                            if (hp > 0) {
                                                DianVoice.speakNow(
                                                    progress,
                                                    fraseAcierto(a, b, combo) +
                                                        " ¡Golpe de chispa!",
                                                    "feliz y celebrando"
                                                )
                                            }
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
                                            if (hp <= 0) {
                                                finished = true
                                                victory = true
                                                progress.completarMision(table)
                                                progress.saveStars(
                                                    table,
                                                    if (secondsLeft >= 60) 3 else 2
                                                )
                                                Sounds.fanfare()
                                                DianVoice.speak(
                                                    progress,
                                                    "¡Victoria, campeón! Venciste al " +
                                                        "${lugar.enemigo} y encendiste la chispa de " +
                                                        "${lugar.nombre}. ¡Eres un héroe!",
                                                    "majestuoso y épico, celebrando a un héroe"
                                                )
                                            }
                                        } else {
                                            blockKey++
                                            combo = 0
                                            Sounds.block()
                                            DianVoice.speakNow(
                                                progress,
                                                fraseCasi(a, b) +
                                                    " El ${lugar.enemigo} se defendió, " +
                                                    "pero no pasa nada.",
                                                "cariñoso y animando, sin regañar"
                                            )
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
                Image(
                    painter = painterResource(
                        if (victory) R.drawable.dian_saludando_encanto
                        else R.drawable.dian_encogido_feliz
                    ),
                    contentDescription = "Dian",
                    modifier = Modifier.height(240.dp)
                )
                Spacer(Modifier.height(12.dp))
                Cristal(
                    modifier = Modifier.fillMaxWidth(),
                    fondoBlur = lugar.fondoBlur,
                    shape = RoundedCornerShape(28.dp)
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
                                    "y encendiste la chispa de ${lugar.nombre} ✨"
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
                    color = RedSoft,
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 27
                ) { Sounds.hit(); round++ }
                Spacer(Modifier.height(12.dp))
                BigButton(
                    text = "🗺️ Mapa del Reino",
                    color = Blue,
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 27
                ) { Sounds.tap(); onMapa() }
            }
            Spacer(Modifier.height(20.dp))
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
            Image(
                painter = painterResource(R.drawable.dian_saludando_encanto),
                contentDescription = "Dian celebrando",
                modifier = Modifier
                    .height(245.dp)
                    .scale(pop.value)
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
            }
            }
            Spacer(Modifier.height(24.dp))
            if (table != null && !jefeFinal) {
                Text(
                    "⚔️ ¡Batalla desbloqueada! El jefe te espera…",
                    fontSize = 21.sp, fontWeight = FontWeight.Black, color = RojoCorbata,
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
