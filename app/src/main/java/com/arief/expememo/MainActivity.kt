package com.arief.expememo

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Switch
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt

private val MONTH_NAMES = listOf(
    "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
    "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
)

private val DAY_NAMES = listOf(
    "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"
)

private val RedPrimary = Color(0xFFD32F2F)
private val RedContainer = Color(0xFF93000A)
private val RedOnContainer = Color(0xFFFFDAD6)
private val RedAmount = Color(0xFFFF6E63)
private val GrayText = Color(0xFFA0A0A0)
private val DarkBg = Color(0xFF1E1E1E)
private val DarkSurface = Color(0xFF2A2A2A)
private val DarkBadge = Color(0xFF3A3A3A)
private val CardBorder = Color(0xFF3D3D3D)
private val Maroon = Color(0xFF800000)
private val White = Color.White

private fun makeIcon(name: String, pathData: String): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        addPath(
            pathData = addPathNodes(pathData),
            fill = SolidColor(Color.Black)
        )
    }.build()

private val IconReceipt = makeIcon(
    "Receipt",
    "M18 17H6v-2h12v2zm0-4H6v-2h12v2zm0-4H6V7h12v2zM3 22l1.5-1.5L6 22l1.5-1.5L9 22l1.5-1.5L12 22l1.5-1.5L15 22l1.5-1.5L18 22l1.5-1.5L21 22V2l-1.5 1.5L18 2l-1.5 1.5L15 2l-1.5 1.5L12 2l-1.5 1.5L9 2 7.5 3.5 6 2 4.5 3.5 3 2v20z"
)

private val IconBarChart = makeIcon(
    "BarChart",
    "M5 9.2h3V19H5zM10.6 5h2.8v14h-2.8zm5.6 8H19v6h-2.8z"
)

private val IconBank = makeIcon(
    "Bank",
    "M4 10h3v7H4zm6.5 0h3v7h-3zM2 19h20v3H2zm15.5-9h3v7h-3zM12 1L2 6v2h20V6z"
)

private val IconLock = makeIcon(
    "Lock",
    "M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zM9 8V6c0-1.66 1.34-3 3-3s3 1.34 3 3v2H9z"
)

private val IconLockOpen = makeIcon(
    "LockOpen",
    "M12 17c1.1 0 2-.9 2-2s-.9-2-2-2-2 .9-2 2 .9 2 2 2zm6-9h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6h2c0-1.66 1.34-3 3-3s3 1.34 3 3v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm0 12H6V10h12v10z"
)

private val IconBackspace = makeIcon(
    "Backspace",
    "M22 3H7c-.69 0-1.23.35-1.59.88L0 12l5.41 8.11c.36.53.9.89 1.59.89h15c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-3 12.59L17.59 17 14 13.41 10.41 17 9 15.59 12.59 12 9 8.41 10.41 7 14 10.59 17.59 7 19 8.41 15.41 12 19 15.59z"
)

private val IconEdit = makeIcon(
    "Edit",
    "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34a.9959.9959 0 0 0-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z"
)

private val IconCreditCard = makeIcon(
    "CreditCard",
    "M20 4H4c-1.11 0-1.99.89-1.99 2L2 18c0 1.11.89 2 2 2h16c1.11 0 2-.89 2-2V6c0-1.11-.89-2-2-2zm0 14H4v-6h16v6zm0-10H4V6h16v2z"
)

private val IconCalendar = makeIcon(
    "Calendar",
    "M17 12h-5v5h5v-5zM16 1v2H8V1H6v2H5c-1.11 0-1.99.9-1.99 2L3 19c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2h-1V3h-2v2zm2 16H5V8h14v11z"
)

private val IconLabel = makeIcon(
    "Label",
    "M17.63 5.84C17.27 5.33 16.67 5 16 5L5 5.01C3.9 5.01 3 5.9 3 7v10c0 1.1.9 1.99 2 1.99L16 19c.67 0 1.27-.33 1.63-.84L22 12l-4.37-6.16z"
)

private const val PREFS_NAME = "expememo_prefs"
private const val KEY_BIOMETRIC = "biometric_enabled"
private const val KEY_LOCK_METHOD = "lock_method"
private const val KEY_PIN_HASH = "pin_hash"
private const val KEY_PIN_SALT = "pin_salt"
private const val KEY_PIN_LENGTH = "pin_length"
private const val LOCK_METHOD_BIOMETRIC = "biometric"
private const val LOCK_METHOD_PIN = "pin"
private const val LOCK_GRACE_MS = 2 * 60 * 1000L
private const val RESUME_DELTA_MS = 10 * 60 * 1000L
private const val DELTA_BUFFER_DAYS = 3L

private val AUTHENTICATORS =
    BiometricManager.Authenticators.BIOMETRIC_WEAK or
        BiometricManager.Authenticators.DEVICE_CREDENTIAL

fun biometricAvailable(context: Context): Boolean =
    BiometricManager.from(context)
        .canAuthenticate(AUTHENTICATORS) == BiometricManager.BIOMETRIC_SUCCESS

fun biometricEnabled(context: Context): Boolean =
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getBoolean(KEY_BIOMETRIC, true)

fun setBiometricEnabled(context: Context, enabled: Boolean) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(KEY_BIOMETRIC, enabled)
        .apply()
}

fun lockMethod(context: Context): String =
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(KEY_LOCK_METHOD, LOCK_METHOD_BIOMETRIC) ?: LOCK_METHOD_BIOMETRIC

fun setLockMethod(context: Context, method: String) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_LOCK_METHOD, method)
        .apply()
}

fun savedPin(context: Context): Pair<String, Int>? {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val hash = prefs.getString(KEY_PIN_HASH, null)
    val len = prefs.getInt(KEY_PIN_LENGTH, 0)
    return if (hash.isNullOrEmpty() || len < 4) null else hash to len
}

fun savePin(context: Context, pin: String) {
    val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        .joinToString("") { "%02x".format(it) }
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_PIN_SALT, salt)
        .putString(KEY_PIN_HASH, sha256Hex(salt + pin))
        .putInt(KEY_PIN_LENGTH, pin.length)
        .apply()
}

fun verifyPin(context: Context, pin: String): Boolean {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val hash = prefs.getString(KEY_PIN_HASH, null) ?: return false
    val salt = prefs.getString(KEY_PIN_SALT, "") ?: ""
    return hash == sha256Hex(salt + pin)
}

fun lockActive(context: Context): Boolean =
    biometricEnabled(context) && when (lockMethod(context)) {
        LOCK_METHOD_PIN -> savedPin(context) != null
        else -> biometricAvailable(context)
    }

private fun sha256Hex(value: String): String =
    MessageDigest.getInstance("SHA-256")
        .digest(value.toByteArray())
        .joinToString("") { "%02x".format(it) }

private const val KEY_API_URL = "api_url"
private const val KEY_API_TOKEN = "api_token"

data class ApiConfig(val url: String, val token: String)

private fun apiPrefs(context: Context) =
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

fun apiValueSaved(context: Context, key: String): Boolean =
    !apiPrefs(context).getString(key, "")?.trim().isNullOrEmpty()

fun loadApiConfig(context: Context): ApiConfig? {
    val url = apiPrefs(context).getString(KEY_API_URL, "")?.trim().orEmpty()
    val token = apiPrefs(context).getString(KEY_API_TOKEN, "")?.trim().orEmpty()
    return if (url.isBlank() || token.isBlank()) null else ApiConfig(url, token)
}

fun saveApiConfig(context: Context, url: String, token: String) {
    apiPrefs(context).edit()
        .putString(KEY_API_URL, url)
        .putString(KEY_API_TOKEN, token)
        .apply()
}

private val CHART_COLORS = listOf(
    Color(0xFFE53935), Color(0xFFFB8C00), Color(0xFFFDD835),
    Color(0xFF43A047), Color(0xFF00ACC1), Color(0xFF1E88E5),
    Color(0xFF8E24AA), Color(0xFFD81B60), Color(0xFF6D4C41),
    Color(0xFF7CB342), Color(0xFF00897B), Color(0xFF3949AB),
    Color(0xFFF4511E), Color(0xFFC0CA33)
)

private val AppColors = darkColorScheme(
    primary = RedPrimary,
    onPrimary = White,
    primaryContainer = RedContainer,
    onPrimaryContainer = RedOnContainer,
    secondaryContainer = RedContainer,
    onSecondaryContainer = RedOnContainer,
    background = DarkBg,
    surface = DarkBg,
    surfaceVariant = DarkSurface
)

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = AppColors) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    App()
                }
            }
        }
    }
}

data class Txn(
    val id: String,
    val dt: LocalDateTime,
    val account: String,
    val category: String,
    val icon: String,
    val subcategory: String,
    val note: String,
    val description: String,
    val amount: Double,
    val type: String
)

data class DateGroup(val label: String, val items: List<Txn>)

data class CategoryStat(
    val name: String,
    val icon: String,
    val total: Double,
    val count: Int,
    val txs: List<Txn>
)

data class CategoryDef(
    val name: String,
    val icon: String,
    val keywords: List<String>,
    val used: Int
)

data class BankStat(
    val name: String,
    val total: Double,
    val count: Int
)

data class BankAvatar(val letter: String, val bg: Color, val fg: Color)

fun bankAvatar(account: String): BankAvatar = when {
    account.contains("bca", true) -> BankAvatar("B", Color(0xFF0A5CA8), White)
    account.contains("mandiri", true) -> BankAvatar("M", Color(0xFFF7B600), Color(0xFF0B2E6B))
    account.contains("jenius", true) -> BankAvatar("J", Color(0xFF00AAB8), White)
    else -> BankAvatar(
        account.trim().take(1).uppercase().ifBlank { "?" },
        Color(0xFF616161),
        White
    )
}

@Composable
fun LetterAvatar(
    label: String,
    size: Dp,
    fontSize: TextUnit,
    bg: Color = DarkBadge,
    fg: Color = White
) {
    Surface(shape = CircleShape, color = bg, modifier = Modifier.size(size)) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                label,
                color = fg,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize
            )
        }
    }
}

@Composable
fun rememberPeriodShiftAnim(key: Any?, dir: Int): Modifier {
    val distance = with(LocalDensity.current) { 56.dp.toPx() }
    val offX = remember { Animatable(0f) }
    val fade = remember { Animatable(1f) }
    LaunchedEffect(key, dir) {
        if (dir == 0) return@LaunchedEffect
        offX.snapTo(distance * dir)
        fade.snapTo(0.35f)
        launch {
            offX.animateTo(0f, tween(220, easing = FastOutSlowInEasing))
        }
        fade.animateTo(1f, tween(220, easing = FastOutSlowInEasing))
    }
    return Modifier.graphicsLayer {
        translationX = offX.value
        alpha = fade.value
    }
}

object Api {
    private fun enc(s: String): String =
        try {
            URLEncoder.encode(s, "UTF-8")
        } catch (_: Exception) {
            s
        }

    fun fetch(url: String, token: String, query: String): String {
        val sep = if (url.contains("?")) "&" else "?"
        val full = url + sep + "token=" + enc(token) + "&" + query
        val conn = URL(full).openConnection() as HttpURLConnection
        conn.connectTimeout = 15000
        conn.readTimeout = 45000
        try {
            return conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    fun update(
        url: String,
        token: String,
        id: String,
        date: String,
        category: String,
        subcategory: String,
        note: String,
        amount: Double,
        description: String,
        type: String
    ): String {
        val query = "action=update" +
            "&id=" + enc(id) +
            "&date=" + enc(date) +
            "&category=" + enc(category) +
            "&subcategory=" + enc(subcategory) +
            "&note=" + enc(note) +
            "&amount=" + amount +
            "&description=" + enc(description) +
            "&type=" + enc(type)
        return fetch(url, token, query)
    }

    fun add(
        url: String,
        token: String,
        id: String,
        date: String,
        category: String,
        account: String,
        note: String,
        amount: Double,
        description: String,
        type: String
    ): String {
        val query = "action=add" +
            "&id=" + enc(id) +
            "&date=" + enc(date) +
            "&category=" + enc(category) +
            "&account=" + enc(account) +
            "&note=" + enc(note) +
            "&amount=" + amount +
            "&description=" + enc(description) +
            "&type=" + enc(type)
        return fetch(url, token, query)
    }

    fun syncAll(url: String, token: String): String =
        fetch(url, token, "action=sync.all")

    fun convertToCicilan(
        url: String,
        token: String,
        id: String,
        item: String,
        tenor: Int,
        monthly: Double,
        startDate: String
    ): String {
        val query = "action=cicilan.convert" +
            "&id=" + enc(id) +
            "&item=" + enc(item) +
            "&tenor=" + tenor +
            "&monthly=" + monthly +
            "&startDate=" + enc(startDate)
        return fetch(url, token, query)
    }

    fun rulesList(url: String, token: String): String =
        fetch(url, token, "action=rules.list")

    fun rulesSave(
        url: String,
        token: String,
        old: String,
        name: String,
        icon: String,
        keywords: String
    ): String {
        val query = "action=rules.save" +
            "&name=" + enc(name) +
            "&icon=" + enc(icon) +
            "&keywords=" + enc(keywords) +
            (if (old.isNotBlank()) "&old=" + enc(old) else "")
        return fetch(url, token, query)
    }

    fun rulesDelete(url: String, token: String, name: String): String =
        fetch(url, token, "action=rules.delete&name=" + enc(name))
}

object Updater {
    private const val RELEASES_API =
        "https://api.github.com/repos/areepnanda/expememo-app/releases/latest"

    fun check(currentCode: Int): Pair<Int, String>? {
        val conn = URL(RELEASES_API).openConnection() as HttpURLConnection
        conn.connectTimeout = 15000
        conn.readTimeout = 30000
        conn.setRequestProperty("Accept", "application/vnd.github+json")
        try {
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val obj = JSONObject(body)
            val code = Regex("versionCode:\\s*(\\d+)")
                .find(obj.optString("body", ""))
                ?.groupValues?.get(1)?.toIntOrNull()
                ?: return null
            if (code <= currentCode) return null
            val assets = obj.getJSONArray("assets")
            for (i in 0 until assets.length()) {
                val a = assets.getJSONObject(i)
                if (a.getString("name").endsWith(".apk")) {
                    return code to a.getString("browser_download_url")
                }
            }
            return null
        } finally {
            conn.disconnect()
        }
    }

    fun download(url: String, target: File, onProgress: (Int) -> Unit): File {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 15000
        conn.readTimeout = 120000
        val total = conn.contentLengthLong
        try {
            target.parentFile?.mkdirs()
            target.outputStream().use { out ->
                conn.inputStream.use { input ->
                    val buf = ByteArray(64 * 1024)
                    var done = 0L
                    while (true) {
                        val read = input.read(buf)
                        if (read == -1) break
                        out.write(buf, 0, read)
                        done += read
                        onProgress(if (total > 0) (done * 100 / total).toInt() else -1)
                    }
                }
            }
        } finally {
            conn.disconnect()
        }
        return target
    }
}

fun canInstall(context: android.content.Context): Boolean =
    context.packageManager.canRequestPackageInstalls()

fun openUnknownSourcesSettings(context: android.content.Context) {
    context.startActivity(
        Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:" + context.packageName)
        )
    )
}

fun installApk(context: android.content.Context, file: File): Boolean {
    if (!canInstall(context)) return false
    val uri = FileProvider.getUriForFile(
        context,
        context.packageName + ".fileprovider",
        file
    )
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "application/vnd.android.package-archive")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
        .onFailure { return false }
    return true
}

fun txnsFromJsonArray(arr: JSONArray): List<Txn> =
    (0 until arr.length())
        .map { arr.getJSONObject(it) }
        .filter { it.optString("incomeExpense", "Expense").equals("Expense", true) }
        .mapNotNull { o ->
            // Row tanpa Message ID (data lama sebelum kolom ID diisi) dibuang,
            // kalau tidak akan menumpuk duplikat di cache setiap sync.
            val id = o.optString("id", "").trim()
            if (id.isBlank()) return@mapNotNull null
            val dt = runCatching { LocalDateTime.parse(o.getString("date")) }.getOrNull()
                ?: return@mapNotNull null
            Txn(
                id = id,
                dt = dt,
                account = o.getString("account"),
                category = o.getString("category").trim(),
                icon = o.optString("icon", "").trim(),
                subcategory = o.optString("subcategory", "").trim(),
                note = o.getString("note").trim(),
                description = o.optString("description", "").trim(),
                amount = o.getDouble("amount"),
                type = o.optString("incomeExpense", o.optString("type", "Expense")).trim()
            )
        }

fun parseRows(json: String): List<Txn> {
    val obj = JSONObject(json)
    if (!obj.optBoolean("ok", false)) {
        throw Exception(obj.optString("error", "respon tidak valid"))
    }
    return txnsFromJsonArray(obj.getJSONArray("rows"))
}

fun rulesFromJsonArray(arr: JSONArray): List<CategoryDef> =
    (0 until arr.length())
        .map { arr.getJSONObject(it) }
        .mapNotNull { o ->
            val name = o.optString("name", "").trim()
            if (name.isBlank()) return@mapNotNull null
            val kwArr = o.optJSONArray("keywords")
            CategoryDef(
                name = name,
                icon = o.optString("icon", "").trim(),
                keywords = if (kwArr == null) emptyList()
                else (0 until kwArr.length())
                    .map { kwArr.optString(it, "").trim() }
                    .filter { it.isNotBlank() },
                used = o.optInt("used", 0)
            )
        }
        .sortedBy { it.name.lowercase() }

fun parseCategoryDefs(json: String): List<CategoryDef> {
    val obj = JSONObject(json)
    if (!obj.optBoolean("ok", false)) {
        throw Exception(obj.optString("error", "respon tidak valid"))
    }
    return rulesFromJsonArray(obj.getJSONArray("categories"))
}

// null = server lama yang belum kirim "types" (jangan timpa list lama)
fun typesFromJson(obj: JSONObject): List<String>? {
    val arr = obj.optJSONArray("types") ?: return null
    val out = (0 until arr.length())
        .map { arr.optString(it, "").trim() }
        .filter { it.isNotBlank() }
    return out.distinctBy { it.uppercase() }.ifEmpty { null }
}

data class CicilanPlan(
    val id: String,
    val item: String,
    val account: String,
    val category: String,
    val total: Double,
    val tenor: Int,
    val monthly: Double,
    val startDate: String?,
    val status: String,
    val paid: Int,
    val paidTotal: Double,
    val remaining: Double,
    val nextDate: String?
)

fun plansFromJsonArray(arr: JSONArray?): List<CicilanPlan> =
    (arr ?: JSONArray()).let { a ->
        (0 until a.length())
            .map { a.optJSONObject(it) }
            .filterNotNull()
            .mapNotNull { o ->
                val id = o.optString("id", "").trim()
                val item = o.optString("item", "").trim()
                if (id.isBlank() || item.isBlank()) return@mapNotNull null
                CicilanPlan(
                    id = id,
                    item = item,
                    account = o.optString("account", "").trim(),
                    category = o.optString("category", "").trim(),
                    total = o.optDouble("total", 0.0),
                    tenor = o.optInt("tenor", 0),
                    monthly = o.optDouble("monthly", 0.0),
                    startDate = o.optString("startDate", "").trim().ifBlank { null },
                    status = o.optString("status", "ACTIVE").trim().uppercase(),
                    paid = o.optInt("paid", 0),
                    paidTotal = o.optDouble("paidTotal", 0.0),
                    remaining = o.optDouble("remaining", 0.0),
                    nextDate = o.optString("nextDate", "").trim().ifBlank { null }
                )
            }
    }

private fun txnToJson(t: Txn): JSONObject = JSONObject().apply {
    put("id", t.id)
    put("date", t.dt.toString())
    put("account", t.account)
    put("category", t.category)
    put("icon", t.icon)
    put("subcategory", t.subcategory)
    put("note", t.note)
    put("description", t.description)
    put("amount", t.amount)
    put("type", t.type)
}

private fun ruleToJson(d: CategoryDef): JSONObject = JSONObject().apply {
    put("name", d.name)
    put("icon", d.icon)
    put("keywords", JSONArray(d.keywords))
    put("used", d.used)
}

fun excludedIdsFromJson(obj: JSONObject): Set<String> =
    obj.optJSONArray("excludedIds")?.let { arr ->
        (0 until arr.length())
            .map { arr.optString(it, "").trim() }
            .filter { it.isNotBlank() }
            .toSet()
    } ?: emptySet()

// Semua id transaksi yang masih ada di sheet (null kalau server lama).
fun idsFromJson(obj: JSONObject): Set<String>? =
    obj.optJSONArray("ids")?.let { arr ->
        (0 until arr.length())
            .map { arr.optString(it, "").trim() }
            .filter { it.isNotBlank() }
            .toSet()
    }

fun windowFromOf(obj: JSONObject): LocalDate? {
    val s = obj.optString("windowFrom", "")
    return if (s.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) LocalDate.parse(s) else null
}

// Sinkron = replace semua row yang dikirim server (by id),
// hapus row yang server exclude secara eksplisit (excludedIds),
// row lama di luar window 24 bulan tetap disimpan di cache.
// Kalau server kirim ids (semua id di sheet) + windowFrom, row dalam window
// yang id-nya sudah tidak ada di sheet dianggap dihapus manual dan dibuang.
// Row tanpa id dibuang & fresh didupe by id (jaga-jaga sheet berisi dobel).
fun mergeTxns(
    current: List<Txn>,
    fresh: List<Txn>,
    excludedIds: Set<String> = emptySet(),
    serverIds: Set<String>? = null,
    windowStart: LocalDate? = null
): List<Txn> {
    val freshClean = fresh
        .filter { it.id.isNotBlank() && it.id !in excludedIds }
        .distinctBy { it.id }
    if (current.isEmpty()) return freshClean
    val freshIds = freshClean.map { it.id }.toHashSet()
    val kept = current.filter {
        it.id.isNotBlank() && it.id !in freshIds && it.id !in excludedIds &&
            (serverIds == null || windowStart == null ||
                it.id in serverIds || it.dt.toLocalDate().isBefore(windowStart))
    }
    return (kept + freshClean).sortedByDescending { it.dt }
}

private const val CACHE_FILE_NAME = "expememo_cache.json"

data class SyncCache(
    val txns: List<Txn>,
    val rules: List<CategoryDef>,
    val plans: List<CicilanPlan>,
    val lastSync: Long
)

object Cache {
    private fun file(context: Context) = File(context.filesDir, CACHE_FILE_NAME)

    fun load(context: Context): SyncCache? = runCatching {
        val f = file(context)
        if (!f.exists()) return null
        val obj = JSONObject(f.readText())
        SyncCache(
            txns = txnsFromJsonArray(obj.getJSONArray("txns")),
            rules = rulesFromJsonArray(obj.getJSONArray("rules")),
            plans = plansFromJsonArray(obj.optJSONArray("plans")),
            lastSync = obj.optLong("lastSync", 0L)
        )
    }.getOrNull()

    fun save(
        context: Context,
        txns: List<Txn>,
        rules: List<CategoryDef>,
        plans: List<CicilanPlan>,
        lastSync: Long
    ) {
        runCatching {
            val obj = JSONObject()
            obj.put("version", 1)
            obj.put("lastSync", lastSync)
            obj.put("txns", JSONArray().apply { txns.forEach { put(txnToJson(it)) } })
            obj.put("rules", JSONArray().apply { rules.forEach { put(ruleToJson(it)) } })
            obj.put(
                "plans",
                JSONArray().apply {
                    plans.forEach { p ->
                        put(
                            JSONObject().apply {
                                put("id", p.id)
                                put("item", p.item)
                                put("account", p.account)
                                put("category", p.category)
                                put("total", p.total)
                                put("tenor", p.tenor)
                                put("monthly", p.monthly)
                                put("startDate", p.startDate ?: "")
                                put("status", p.status)
                                put("paid", p.paid)
                                put("paidTotal", p.paidTotal)
                                put("remaining", p.remaining)
                                put("nextDate", p.nextDate ?: "")
                            }
                        )
                    }
                }
            )
            val tmp = File(context.filesDir, "$CACHE_FILE_NAME.tmp")
            tmp.writeText(obj.toString())
            val dst = file(context)
            if (dst.exists()) dst.delete()
            if (!tmp.renameTo(dst)) tmp.delete()
        }
    }

    fun clear(context: Context) {
        runCatching { file(context).delete() }
    }
}

fun rupiah(value: Double): String {
    val symbols = DecimalFormatSymbols().apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }
    val df = DecimalFormat("#,##0", symbols)
    return "Rp " + df.format(value)
}

private fun shortNum(n: Double): String {
    val rounded = (n * 10).roundToInt() / 10.0
    return if (rounded == rounded.toInt().toDouble()) rounded.toInt().toString()
    else rounded.toString().replace('.', ',')
}

fun shortRupiah(value: Double): String = when {
    value >= 1_000_000 -> shortNum(value / 1_000_000) + "jt"
    value >= 1_000 -> shortNum(value / 1_000) + "rb"
    else -> value.roundToInt().toString()
}

private fun niceCeil(v: Double): Double {
    if (v <= 0.0) return 1.0
    val base = 10.0.pow(floor(log10(v)))
    val f = v / base
    val nice = when {
        f <= 1.0 -> 1.0
        f <= 2.0 -> 2.0
        f <= 2.5 -> 2.5
        f <= 5.0 -> 5.0
        else -> 10.0
    }
    return nice * base
}

fun periodStart(dt: LocalDateTime): LocalDate {
    val base = LocalDate.of(dt.year, dt.month, 25)
    return if (dt.dayOfMonth >= 25) base else base.minusMonths(1)
}

sealed interface PeriodSelection {
    data class Monthly(val start: LocalDate) : PeriodSelection
    data class Custom(val start: LocalDate, val end: LocalDate) : PeriodSelection
    data object All : PeriodSelection
}

fun periodLabel(start: LocalDate): String =
    rangeLabel(start, start.plusMonths(1).minusDays(1))

fun rangeLabel(start: LocalDate, end: LocalDate): String {
    val startPart = start.dayOfMonth.toString() + " " + MONTH_NAMES[start.monthValue - 1] +
        (if (start.year != end.year) " " + start.year else "")
    val endPart = end.dayOfMonth.toString() + " " + MONTH_NAMES[end.monthValue - 1] + " " + end.year
    return "$startPart – $endPart"
}

fun selectionLabel(sel: PeriodSelection): String = when (sel) {
    is PeriodSelection.Monthly -> periodLabel(sel.start)
    is PeriodSelection.Custom -> rangeLabel(sel.start, sel.end)
    PeriodSelection.All -> "Semua periode"
}

fun recentPeriodOptions(count: Int = 3): List<LocalDate> {
    val cur = periodStart(LocalDate.now().atStartOfDay())
    return (0 until count).map { cur.minusMonths(it.toLong()) }
}

fun dayHeaderLabel(dt: LocalDateTime): String {
    val dayName = DAY_NAMES[dt.dayOfWeek.value - 1]
    return "$dayName, ${dt.dayOfMonth} ${MONTH_NAMES[dt.monthValue - 1]} ${dt.year}"
}

fun timeLabel(dt: LocalDateTime): String =
    "%02d:%02d".format(dt.hour, dt.minute)

fun categoryStats(txs: List<Txn>): List<CategoryStat> =
    txs.groupBy { it.category.ifBlank { "Tanpa kategori" } }
        .map { (name, items) ->
            CategoryStat(
                name = name,
                icon = items.firstOrNull { it.icon.isNotBlank() }?.icon ?: "",
                total = items.sumOf { it.amount },
                count = items.size,
                txs = items.sortedByDescending { it.dt }
            )
        }
        .sortedByDescending { it.total }

@Composable
fun CompactTopBar(
    onBack: (() -> Unit)? = null,
    onMenu: (() -> Unit)? = null,
    title: @Composable () -> Unit,
    actions: @Composable () -> Unit = {}
) {
    Surface(color = Maroon) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val step = 8.dp.toPx()
                val stroke = 1.dp.toPx()
                val h = size.height
                var x = -h
                while (x < size.width + h) {
                    drawLine(
                        color = White.copy(alpha = 0.08f),
                        start = Offset(x, 0f),
                        end = Offset(x + h, h),
                        strokeWidth = stroke
                    )
                    x += step
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .padding(start = if (onBack != null || onMenu != null) 4.dp else 16.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onMenu != null) {
                    IconButton(onClick = onMenu, modifier = Modifier.size(48.dp)) {
                        Icon(
                            Icons.Filled.Menu,
                            contentDescription = "Menu",
                            tint = White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else if (onBack != null) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) { title() }
                }
                Box { actions() }
            }
        }
    }
    HorizontalDivider(color = CardBorder)
}

@Composable
fun CompactBottomBar(tab: Int, onTabChange: (Int) -> Unit) {
    Surface(color = DarkSurface) {
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            BottomBarItem(IconReceipt, "Transaksi", tab == 0) { onTabChange(0) }
            BottomBarItem(IconBarChart, "Statistik", tab == 1) { onTabChange(1) }
            BottomBarItem(IconCreditCard, "Cicilan", tab == 2) { onTabChange(2) }
            BottomBarItem(IconBank, "Bank", tab == 3) { onTabChange(3) }
        }
    }
}

@Composable
fun RowScope.BottomBarItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier
            .weight(1f)
            .heightIn(min = 60.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = if (selected) RedContainer else Color.Transparent
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (selected) RedOnContainer else GrayText,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 3.dp)
                    .size(22.dp)
            )
        }
        Text(
            label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) RedAmount else GrayText,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    var rows by remember { mutableStateOf<List<Txn>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var selected: PeriodSelection by remember {
        mutableStateOf<PeriodSelection>(
            PeriodSelection.Monthly(periodStart(LocalDate.now().atStartOfDay()))
        )
    }
    var showCustomPeriod by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var tab by remember { mutableStateOf(0) }
    var detail by remember { mutableStateOf<Txn?>(null) }
    var editingTxn by remember { mutableStateOf<Txn?>(null) }
    var newTxn by remember { mutableStateOf<Txn?>(null) }
    var convertCicilanTxn by remember { mutableStateOf<Txn?>(null) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var cicilanDetail by remember { mutableStateOf<CicilanPlan?>(null) }
    var updateUrl by remember { mutableStateOf<String?>(null) }
    var updateCode by remember { mutableStateOf<Int?>(null) }
    var downloadProgress by remember { mutableStateOf<Int?>(null) }
    var pendingInstall by remember { mutableStateOf<File?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var bankFilter by remember { mutableStateOf<String?>(null) }
    var categoryFilter by remember { mutableStateOf<String?>(null) }
    var periodShiftDir by remember { mutableStateOf(0) }
    var checkingUpdate by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var locked by remember { mutableStateOf(lockActive(context)) }
    var lastStoppedAt by remember { mutableStateOf(0L) }
    var showSettings by remember { mutableStateOf(false) }
    var showCategories by remember { mutableStateOf(false) }
    var categoryDefs by remember { mutableStateOf<List<CategoryDef>?>(null) }
    var typeOptions by remember { mutableStateOf<List<String>?>(null) }
    var plans by remember { mutableStateOf<List<CicilanPlan>?>(null) }
    var lastSync by remember { mutableStateOf(0L) }
    var catAddOpen by remember { mutableStateOf(false) }
    var catEditTarget by remember { mutableStateOf<CategoryDef?>(null) }
    var catDeleteTarget by remember { mutableStateOf<CategoryDef?>(null) }
    var hasConfig by remember { mutableStateOf(loadApiConfig(context) != null) }
    var reloadTick by remember { mutableStateOf(0) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val txnListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    val catListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    val statsListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }

    var fetchSeq by remember { mutableStateOf(0) }

    fun persistCache() {
        val txns = rows ?: return
        val rules = categoryDefs ?: emptyList()
        val p = plans ?: emptyList()
        scope.launch(Dispatchers.IO) { Cache.save(context, txns, rules, p, lastSync) }
    }

    fun sync() {
        val cfg = loadApiConfig(context)
        if (cfg == null) {
            error = "URL & token API belum diatur. Buka menu ☰ → Pengaturan."
            return
        }
        loading = true
        error = null
        val seq = ++fetchSeq
        scope.launch {
            try {
                val body = withContext(Dispatchers.IO) { Api.syncAll(cfg.url, cfg.token) }
                val obj = JSONObject(body)
                if (!obj.optBoolean("ok", false)) {
                    throw Exception(obj.optString("error", "respon tidak valid"))
                }
                val fresh = txnsFromJsonArray(obj.getJSONArray("rows"))
                val rules = rulesFromJsonArray(obj.getJSONArray("categories"))
                val syncedAt = obj.optLong("serverTime", 0L).takeIf { it > 0 }
                    ?: runCatching {
                        Instant.parse(obj.getString("updated")).toEpochMilli()
                    }.getOrNull()
                    ?: System.currentTimeMillis()
                if (seq == fetchSeq) {
                    val merged = mergeTxns(
                        rows ?: emptyList(),
                        fresh,
                        excludedIdsFromJson(obj),
                        idsFromJson(obj),
                        windowFromOf(obj)
                    )
                    rows = merged
                    categoryDefs = rules
                    typeOptions = typesFromJson(obj) ?: typeOptions
                    if (obj.has("plans")) plans = plansFromJsonArray(obj.optJSONArray("plans"))
                    lastSync = syncedAt
                    withContext(Dispatchers.IO) {
                        Cache.save(context, merged, rules, plans ?: emptyList(), syncedAt)
                    }
                }
            } catch (e: Exception) {
                if (seq == fetchSeq) error = e.message ?: "gagal sinkronisasi"
            } finally {
                if (seq == fetchSeq) loading = false
            }
        }
    }

    // Sinkronisasi delta: ambil hanya transaksi sejak sync terakhir
    // (dikurangi buffer) untuk menangkap transaksi harian tanpa pull-to-refresh.
    // Tetap tampilkan loading bar seperti sync penuh.
    fun syncDelta() {
        val cfg = loadApiConfig(context) ?: return
        if (loading || lastSync == 0L) return
        loading = true
        val seq = ++fetchSeq
        scope.launch {
            try {
                val fromDate = Instant.ofEpochMilli(lastSync)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                    .minusDays(DELTA_BUFFER_DAYS)
                val body = withContext(Dispatchers.IO) {
                    Api.fetch(cfg.url, cfg.token, "from=$fromDate")
                }
                val obj = JSONObject(body)
                if (!obj.optBoolean("ok", false)) return@launch
                val fresh = txnsFromJsonArray(obj.getJSONArray("rows"))
                if (seq == fetchSeq) {
                    val merged = mergeTxns(
                        rows ?: emptyList(),
                        fresh,
                        excludedIdsFromJson(obj),
                        idsFromJson(obj),
                        windowFromOf(obj)
                    )
                    rows = merged
                    typeOptions = typesFromJson(obj) ?: typeOptions
                    if (obj.has("plans")) plans = plansFromJsonArray(obj.optJSONArray("plans"))
                    lastSync = System.currentTimeMillis()
                    withContext(Dispatchers.IO) {
                        Cache.save(
                            context, merged, categoryDefs ?: emptyList(),
                            plans ?: emptyList(), lastSync
                        )
                    }
                }
            } catch (_: Exception) {
                // silent: cache tetap dipakai
            } finally {
                if (seq == fetchSeq) loading = false
            }
        }
    }

    // Buka apps: baca cache dulu (instan, tanpa network).
    // Kalau cache ada → lanjut delta sync diam-diam.
    // Kalau cache kosong & config ada → sinkronisasi penuh sekali.
    fun initData() {
        scope.launch {
            val cached = withContext(Dispatchers.IO) { Cache.load(context) }
            if (loading) return@launch
            if (cached != null) {
                rows = cached.txns
                categoryDefs = cached.rules
                plans = cached.plans
                lastSync = cached.lastSync
                syncDelta()
            } else if (loadApiConfig(context) != null) {
                sync()
            }
        }
    }

    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                lastStoppedAt = SystemClock.elapsedRealtime()
            }
            if (event == Lifecycle.Event.ON_RESUME) {
                val f = pendingInstall
                if (f != null) {
                    pendingInstall = null
                    installApk(context, f)
                }
                val stopped = lastStoppedAt
                if (stopped > 0) {
                    lastStoppedAt = 0
                    if (SystemClock.elapsedRealtime() - stopped > LOCK_GRACE_MS &&
                        lockActive(context)
                    ) {
                        locked = true
                    }
                }
                if (hasConfig && lastSync > 0 &&
                    System.currentTimeMillis() - lastSync > RESUME_DELTA_MS
                ) {
                    syncDelta()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun saveSettings(newUrl: String, newToken: String): String? {
        val cur = loadApiConfig(context)
        val url = newUrl.ifBlank { cur?.url ?: "" }
        val token = newToken.ifBlank { cur?.token ?: "" }
        if (url.isBlank() || token.isBlank()) return "URL dan token wajib diisi"
        if (!url.startsWith("https://", true)) return "URL harus diawali https://"
        val changed = cur?.url != url || cur?.token != token
        saveApiConfig(context, url, token)
        hasConfig = true
        showSettings = false
        if (changed) {
            Cache.clear(context)
            rows = null
            categoryDefs = null
            lastSync = 0
            error = null
            reloadTick++
        }
        return null
    }

    val saveCategoryDef: suspend (String?, String, String, List<String>) -> String? = { old, name, icon, keywords ->
        val cfg = loadApiConfig(context)
        when {
            cfg == null -> "URL & token API belum diatur"
            else -> try {
                val body = withContext(Dispatchers.IO) {
                    Api.rulesSave(
                        url = cfg.url,
                        token = cfg.token,
                        old = old ?: "",
                        name = name,
                        icon = icon,
                        keywords = keywords.joinToString(",")
                    )
                }
                val obj = JSONObject(body)
                if (!obj.optBoolean("ok", false)) {
                    obj.optString("error", "").ifBlank { "gagal menyimpan" }
                } else null
            } catch (e: Exception) {
                e.message?.ifBlank { null } ?: "gagal menyimpan"
            }
        }
    }

    val deleteCategoryDef: suspend (CategoryDef) -> String? = { def ->
        val cfg = loadApiConfig(context)
        when {
            cfg == null -> "URL & token API belum diatur"
            else -> try {
                val body = withContext(Dispatchers.IO) {
                    Api.rulesDelete(cfg.url, cfg.token, def.name)
                }
                val obj = JSONObject(body)
                if (!obj.optBoolean("ok", false)) {
                    obj.optString("error", "").ifBlank { "gagal menghapus" }
                } else null
            } catch (e: Exception) {
                e.message?.ifBlank { null } ?: "gagal menghapus"
            }
        }
    }

    LaunchedEffect(Unit) {
        val update = runCatching {
            withContext(Dispatchers.IO) { Updater.check(BuildConfig.VERSION_CODE) }
        }.getOrNull()
        if (update != null) {
            updateCode = update.first
            updateUrl = update.second
        }
    }

    LaunchedEffect(hasConfig) {
        if (!hasConfig) showSettings = true
    }

    LaunchedEffect(hasConfig, reloadTick) {
        if (hasConfig) initData()
    }

    BackHandler(enabled = detail != null) { detail = null }
    BackHandler(enabled = detail == null && selectedCategory != null) { selectedCategory = null }
    BackHandler(enabled = detail == null && cicilanDetail != null) { cicilanDetail = null }
    BackHandler(enabled = showCategories && hasConfig) { showCategories = false }
    BackHandler(enabled = showSettings && hasConfig) { showSettings = false }

    val shiftPeriod: (Int) -> Unit = { dir ->
        when (val sel = selected) {
            is PeriodSelection.Monthly -> {
                periodShiftDir = dir
                selected = PeriodSelection.Monthly(sel.start.plusMonths(dir.toLong()))
            }
            is PeriodSelection.Custom -> {
                periodShiftDir = dir
                val len = sel.end.toEpochDay() - sel.start.toEpochDay() + 1
                val start = sel.start.plusDays(len * dir)
                selected = PeriodSelection.Custom(start, start.plusDays(len - 1))
            }
            PeriodSelection.All -> Unit
        }
    }

    LaunchedEffect(selected) {
        delay(260)
        periodShiftDir = 0
    }

    val checkUpdate: () -> Unit = {
        if (!checkingUpdate) {
            checkingUpdate = true
            scope.launch {
                val result = runCatching {
                    withContext(Dispatchers.IO) { Updater.check(BuildConfig.VERSION_CODE) }
                }
                checkingUpdate = false
                val update = result.getOrNull()
                when {
                    update != null -> {
                        updateCode = update.first
                        updateUrl = update.second
                    }
                    result.isSuccess ->
                        Toast.makeText(context, "Versi sudah terbaru", Toast.LENGTH_SHORT).show()
                    else ->
                        Toast.makeText(context, "Gagal memeriksa update", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val saveTxnEdit: suspend (Txn) -> String? = { updated ->
        val cfg = loadApiConfig(context)
        when {
            cfg == null -> "URL & token API belum diatur"
            else -> try {
                val body = withContext(Dispatchers.IO) {
                    Api.update(
                        url = cfg.url,
                        token = cfg.token,
                        id = updated.id,
                        date = updated.dt.toString(),
                        category = updated.category,
                        subcategory = updated.subcategory,
                        note = updated.note,
                        amount = updated.amount,
                        description = updated.description,
                        type = updated.type
                    )
                }
                val obj = JSONObject(body)
                if (!obj.optBoolean("ok", false)) {
                    obj.optString("error", "").ifBlank { "gagal menyimpan" }
                } else null
            } catch (e: Exception) {
                e.message?.ifBlank { null } ?: "gagal menyimpan"
            }
        }
    }

    val saveTxnAdd: suspend (Txn) -> String? = { t ->
        val cfg = loadApiConfig(context)
        when {
            cfg == null -> "URL & token API belum diatur"
            else -> try {
                val body = withContext(Dispatchers.IO) {
                    Api.add(
                        url = cfg.url,
                        token = cfg.token,
                        id = t.id,
                        date = t.dt.toString(),
                        category = t.category,
                        account = t.account,
                        note = t.note,
                        amount = t.amount,
                        description = t.description,
                        type = t.type
                    )
                }
                val obj = JSONObject(body)
                if (!obj.optBoolean("ok", false)) {
                    obj.optString("error", "").ifBlank { "gagal menyimpan" }
                } else null
            } catch (e: Exception) {
                e.message?.ifBlank { null } ?: "gagal menyimpan"
            }
        }
    }

    val sel = selected
    val convertCicilan: suspend (Txn, String, Int, Double, String) -> Pair<String?, String?> =
        { txn, item, tenor, monthly, start ->
            val cfg = loadApiConfig(context)
            when {
                cfg == null -> "URL & token API belum diatur" to null
                else -> try {
                    val body = withContext(Dispatchers.IO) {
                        Api.convertToCicilan(
                            url = cfg.url,
                            token = cfg.token,
                            id = txn.id,
                            item = item,
                            tenor = tenor,
                            monthly = monthly,
                            startDate = start
                        )
                    }
                    val obj = JSONObject(body)
                    if (!obj.optBoolean("ok", false)) {
                        (obj.optString("error", "").ifBlank { "gagal mengubah" }) to null
                    } else null to obj.optString("planId", "")
                } catch (e: Exception) {
                    (e.message?.ifBlank { null } ?: "gagal mengubah") to null
                }
            }
        }

    val shown = remember(rows, sel) {
        rows
            ?.filter {
                val d = it.dt.toLocalDate()
                when (sel) {
                    is PeriodSelection.All -> true
                    is PeriodSelection.Monthly ->
                        !d.isBefore(sel.start) && d.isBefore(sel.start.plusMonths(1))
                    is PeriodSelection.Custom ->
                        !d.isBefore(sel.start) && !d.isAfter(sel.end)
                }
            }
            ?.sortedByDescending { it.dt }
            ?: emptyList()
    }
    val categoryStat = remember(shown, selectedCategory) {
        selectedCategory?.let { target ->
            categoryStats(shown).firstOrNull { it.name == target }
                ?: CategoryStat(target, "", 0.0, 0, emptyList())
        }
    }

    if (locked) {
        LockScreen(onUnlocked = { locked = false })
    } else if (showSettings) {
        SettingsScreen(
            urlSaved = apiValueSaved(context, KEY_API_URL),
            tokenSaved = apiValueSaved(context, KEY_API_TOKEN),
            allowBack = hasConfig,
            onBack = { showSettings = false },
            onSave = { u, t -> saveSettings(u, t) },
            onClearCache = {
                Cache.clear(context)
                rows = null
                categoryDefs = null
                plans = null
                lastSync = 0
                error = null
                sync()
            }
        )
    } else if (showCategories) {
        CategoryManageScreen(
            categories = categoryDefs,
            loading = loading,
            error = error,
            onBack = { showCategories = false },
            onRetry = { sync() },
            onAdd = { catAddOpen = true },
            onEdit = { catEditTarget = it },
            onDelete = { catDeleteTarget = it }
        )
    } else if (detail != null) {
        DetailScreen(
            t = detail!!,
            onBack = { detail = null },
            onEdit = if (detail!!.id.isNotBlank()) {
                { editingTxn = detail }
            } else null,
            onConvertToCicilan = if (detail!!.id.isNotBlank() &&
                !detail!!.id.startsWith("cicilan-")
            ) {
                { convertCicilanTxn = detail }
            } else null
        )
    } else if (cicilanDetail != null) {
        val plan = cicilanDetail!!
        CicilanDetailScreen(
            plan = plan,
            icon = categoryDefs
                ?.firstOrNull { it.name.equals(plan.category, ignoreCase = true) }
                ?.icon ?: "",
            bills = rows.orEmpty()
                .filter { it.description.trim().equals("cicilan:" + plan.id, ignoreCase = true) }
                .sortedBy { it.dt },
            onBack = { cicilanDetail = null },
            onOpenTxn = { detail = it }
        )
    } else if (selectedCategory != null) {
        CategoryScreen(
            stat = categoryStat ?: CategoryStat(selectedCategory ?: "", "", 0.0, 0, emptyList()),
            listState = catListState,
            onBack = { selectedCategory = null },
            onOpenTxn = { detail = it },
            periodLabel = selectionLabel(selected),
            canShiftPeriod = selected != PeriodSelection.All,
            onShiftPeriod = { dir -> shiftPeriod(dir) },
            periodShiftDir = periodShiftDir
        )
    } else {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    modifier = Modifier.width(240.dp),
                    drawerContainerColor = DarkSurface
                ) {
                    Text(
                        "ExpeMemo",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = White,
                        modifier = Modifier.padding(16.dp)
                    )
                    Text(
                        if (lastSync == 0L) "Belum pernah sinkron"
                        else "Sinkron: " + Instant.ofEpochMilli(lastSync)
                            .atZone(ZoneId.systemDefault())
                            .format(DateTimeFormatter.ofPattern("d MMM yyyy HH:mm")),
                        fontSize = 10.sp,
                        color = GrayText,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                    )
                    HorizontalDivider(color = CardBorder)
                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                IconLabel,
                                contentDescription = null,
                                tint = GrayText,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = { Text("Kategori", fontSize = 13.sp, color = White) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            showCategories = true
                        },
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                Icons.Filled.Refresh,
                                contentDescription = null,
                                tint = GrayText,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = {
                            Text(
                                if (checkingUpdate) "Memeriksa update..." else "Cek Update",
                                fontSize = 13.sp,
                                color = White
                            )
                        },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            checkUpdate()
                        },
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                Icons.Filled.Settings,
                                contentDescription = null,
                                tint = GrayText,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = { Text("Pengaturan", fontSize = 13.sp, color = White) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            showSettings = true
                        },
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
        ) {
            MainScreen(
                tab = tab,
                txnListState = txnListState,
                statsListState = statsListState,
                onTabChange = { tab = it },
                loading = loading,
                error = error,
                rowsLoaded = rows != null,
                shown = shown,
                periods = recentPeriodOptions(),
                selectedPeriod = selected,
                onPeriodChange = { periodShiftDir = 0; selected = it },
                onShiftPeriod = { dir -> shiftPeriod(dir) },
                periodShiftDir = periodShiftDir,
                onPickCustomPeriod = { showCustomPeriod = true },
                searchQuery = searchQuery,
                onSearchChange = { searchQuery = it },
                bankFilter = bankFilter,
                onBankFilterChange = { bankFilter = it },
                categoryFilter = categoryFilter,
                onCategoryFilterChange = { categoryFilter = it },
                onReload = { sync() },
                onOpenTxn = { detail = it },
                onOpenCategory = { selectedCategory = it },
                onOpenPlan = { cicilanDetail = it },
                onOpenDrawer = { scope.launch { drawerState.open() } },
                onAddTxn = {
                    newTxn = Txn(
                        id = "MANUAL-" + UUID.randomUUID().toString(),
                        dt = LocalDateTime.now().withSecond(0).withNano(0),
                        account = "",
                        category = "",
                        icon = "",
                        subcategory = "",
                        note = "",
                        description = "",
                        amount = 0.0,
                        type = (typeOptions ?: emptyList()).firstOrNull {
                            it.equals("Expense", ignoreCase = true)
                        } ?: "Expense"
                    )
                },
                masterCategories = categoryDefs,
                plans = plans
            )
        }
    }

    if (updateUrl != null) {
        AlertDialog(
            onDismissRequest = { updateUrl = null },
            title = { Text("Update tersedia") },
            text = { Text("Versi baru (build #${updateCode}) tersedia. Download dan install sekarang?") },
            confirmButton = {
                TextButton(onClick = {
                    val url = updateUrl
                    updateUrl = null
                    if (url != null) {
                        downloadProgress = 0
                        scope.launch {
                            try {
                                val file = withContext(Dispatchers.IO) {
                                    val f = File(context.filesDir, "update/expememo-update.apk")
                                    if (f.exists()) f.delete()
                                    Updater.download(url, f) { p -> downloadProgress = p }
                                    f
                                }
                                downloadProgress = null
                                if (!installApk(context, file)) {
                                    pendingInstall = file
                                    openUnknownSourcesSettings(context)
                                }
                            } catch (e: Exception) {
                                downloadProgress = null
                                error = e.message ?: "download gagal"
                            }
                        }
                    }
                }) { Text("Download") }
            },
            dismissButton = {
                TextButton(onClick = { updateUrl = null }) { Text("Nanti") }
            }
        )
    }

    if (downloadProgress != null) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Mengunduh update") },
            text = {
                Column {
                    Text(
                        (if (downloadProgress ?: -1 < 0) "Mengunduh..." else "${downloadProgress}%"),
                        fontSize = 13.sp,
                        color = GrayText
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    LinearProgressIndicator(
                        progress = { (downloadProgress ?: 0) / 100f },
                        modifier = Modifier.fillMaxWidth(),
                        color = RedPrimary
                    )
                }
            },
            confirmButton = { }
        )
    }

    val categoryOptions = buildList {
        rows
            ?.groupBy { it.category }
            ?.filterKeys { it.isNotBlank() }
            ?.forEach { (name, txns) ->
                add(name to (txns.firstOrNull { it.icon.isNotBlank() }?.icon ?: ""))
            }
        categoryDefs?.forEach { def ->
            if (none { it.first.equals(def.name, ignoreCase = true) }) {
                add(def.name to def.icon)
            }
        }
    }
        .distinctBy { it.first.uppercase() }
        .sortedBy { it.first.lowercase() }

    val accountOptions = (rows ?: emptyList())
        .map { it.account }
        .filter { it.isNotBlank() }
        .distinct()
        .sorted()

    if (editingTxn != null) {
        EditTxnDialog(
            txn = editingTxn!!,
            categories = categoryOptions,
            typeOptions = typeOptions ?: emptyList(),
            title = "Edit Transaksi",
            onDismiss = { editingTxn = null },
            onSave = saveTxnEdit,
            onSaved = { updated ->
                val newIcon = rows
                    ?.filter { it.category.equals(updated.category, ignoreCase = true) }
                    ?.firstOrNull { it.icon.isNotBlank() }?.icon
                    ?: categoryDefs
                        ?.firstOrNull { it.name.equals(updated.category, ignoreCase = true) }
                        ?.icon
                    ?: ""
                val fixed = updated.copy(icon = newIcon)
                rows = rows?.map { if (it.id == fixed.id) fixed else it }
                if (detail?.id == fixed.id) detail = fixed
                editingTxn = null
                persistCache()
            }
        )
    }

    if (newTxn != null) {
        EditTxnDialog(
            txn = newTxn!!,
            categories = categoryOptions,
            accounts = accountOptions,
            typeOptions = typeOptions ?: emptyList(),
            title = "Tambah Transaksi",
            onDismiss = { newTxn = null },
            onSave = saveTxnAdd,
            onSaved = { added ->
                val newIcon = rows
                    ?.filter { it.category.equals(added.category, ignoreCase = true) }
                    ?.firstOrNull { it.icon.isNotBlank() }?.icon
                    ?: categoryDefs
                        ?.firstOrNull { it.name.equals(added.category, ignoreCase = true) }
                        ?.icon
                    ?: ""
                val fixed = added.copy(icon = newIcon)
                rows = listOf(fixed) + (rows ?: emptyList())
                newTxn = null
                persistCache()
            }
        )
    }

    if (convertCicilanTxn != null) {
        ConvertCicilanDialog(
            txn = convertCicilanTxn!!,
            onDismiss = { convertCicilanTxn = null },
            onSave = convertCicilan,
            onConverted = { planId ->
                val removed = convertCicilanTxn
                rows = rows?.filter { it.id != removed?.id }
                convertCicilanTxn = null
                detail = null
                persistCache()
                Toast.makeText(
                    context,
                    (if (planId.isNullOrBlank()) "" else planId + " • ") +
                        "Jadi cicilan, tagihan bulanan dibuat otomatis",
                    Toast.LENGTH_LONG
                ).show()
                sync()
            }
        )
    }

    if (showCategories && catAddOpen) {
        CategoryEditDialog(
            original = null,
            onDismiss = { catAddOpen = false },
            onSave = saveCategoryDef,
            onSaved = {
                catAddOpen = false
                sync()
            }
        )
    }

    if (showCategories && catEditTarget != null) {
        CategoryEditDialog(
            original = catEditTarget,
            onDismiss = { catEditTarget = null },
            onSave = saveCategoryDef,
            onSaved = {
                catEditTarget = null
                sync()
            },
            onStale = {
                catEditTarget = null
                sync()
            }
        )
    }

    if (showCategories && catDeleteTarget != null) {
        CategoryDeleteDialog(
            target = catDeleteTarget!!,
            onDismiss = { catDeleteTarget = null },
            onDelete = deleteCategoryDef,
            onDeleted = {
                val target = catDeleteTarget
                catDeleteTarget = null
                if (target != null) {
                    categoryDefs = (categoryDefs ?: emptyList())
                        .filterNot { it.name.equals(target.name, ignoreCase = true) }
                    persistCache()
                }
            },
            onStale = {
                catDeleteTarget = null
                sync()
            }
        )
    }

    if (showCustomPeriod) {
        val current = selected
        CustomPeriodDialog(
            initialStart = (current as? PeriodSelection.Custom)?.start,
            initialEnd = (current as? PeriodSelection.Custom)?.end,
            onDismiss = { showCustomPeriod = false },
            onConfirm = { start, end ->
                showCustomPeriod = false
                periodShiftDir = 0
                selected = PeriodSelection.Custom(start, end)
            }
        )
    }
}

private fun LocalDate.toUtcMillis(): Long =
    atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Long.toLocalDateUtc(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomPeriodDialog(
    initialStart: LocalDate?,
    initialEnd: LocalDate?,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate, LocalDate) -> Unit
) {
    val today = LocalDate.now()
    val minDate = today.minusYears(3)
    val state = rememberDateRangePickerState(
        initialSelectedStartDateMillis = initialStart?.toUtcMillis(),
        initialSelectedEndDateMillis = initialEnd?.toUtcMillis(),
        initialDisplayedMonthMillis = (initialStart ?: today).toUtcMillis(),
        yearRange = IntRange(minDate.year, today.year + 1),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                utcTimeMillis >= minDate.toUtcMillis()
        }
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = state.selectedStartDateMillis != null &&
                    state.selectedEndDateMillis != null,
                onClick = {
                    val s = state.selectedStartDateMillis
                    val e = state.selectedEndDateMillis
                    if (s != null && e != null) onConfirm(s.toLocalDateUtc(), e.toLocalDateUtc())
                }
            ) { Text("Pilih") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    ) {
        DateRangePicker(
            state = state,
            showModeToggle = false,
            title = {
                Text(
                    "Pilih rentang periode",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = White,
                    modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp)
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(460.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    tab: Int,
    txnListState: LazyListState,
    statsListState: LazyListState,
    onTabChange: (Int) -> Unit,
    loading: Boolean,
    error: String?,
    rowsLoaded: Boolean,
    shown: List<Txn>,
    periods: List<LocalDate>,
    selectedPeriod: PeriodSelection,
    onPeriodChange: (PeriodSelection) -> Unit,
    onShiftPeriod: (Int) -> Unit,
    periodShiftDir: Int,
    onPickCustomPeriod: () -> Unit,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    bankFilter: String?,
    onBankFilterChange: (String?) -> Unit,
    categoryFilter: String?,
    onCategoryFilterChange: (String?) -> Unit,
    onReload: () -> Unit,
    onOpenTxn: (Txn) -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenPlan: (CicilanPlan) -> Unit,
    onOpenDrawer: () -> Unit,
    onAddTxn: () -> Unit,
    masterCategories: List<CategoryDef>? = null,
    plans: List<CicilanPlan>? = null
) {
    val stats = remember(shown) { categoryStats(shown) }

    Scaffold(
        containerColor = DarkBg,
        topBar = {
            CompactTopBar(
                onMenu = onOpenDrawer,
                title = {
                    var open by remember { mutableStateOf(false) }

                    Box {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (selectedPeriod != PeriodSelection.All) {
                                IconButton(
                                    onClick = { onShiftPeriod(-1) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.KeyboardArrowLeft,
                                        contentDescription = "Periode sebelumnya",
                                        tint = White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { open = true },
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    selectionLabel(selectedPeriod),
                                    color = White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Icon(
                                    Icons.Filled.ArrowDropDown,
                                    contentDescription = "Pilih periode",
                                    tint = White
                                )
                            }
                            if (selectedPeriod != PeriodSelection.All) {
                                IconButton(
                                    onClick = { onShiftPeriod(1) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.KeyboardArrowRight,
                                        contentDescription = "Periode berikutnya",
                                        tint = White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                            periods.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text(periodLabel(p)) },
                                    onClick = {
                                        onPeriodChange(PeriodSelection.Monthly(p))
                                        open = false
                                    }
                                )
                            }

                            HorizontalDivider()

                            DropdownMenuItem(
                                text = { Text("Periode custom") },
                                onClick = {
                                    open = false
                                    onPickCustomPeriod()
                                }
                            )

                            HorizontalDivider()

                            DropdownMenuItem(
                                text = { Text("Semua periode") },
                                onClick = {
                                    onPeriodChange(PeriodSelection.All)
                                    open = false
                                }
                            )
                        }
                    }
                },
                actions = {
                    val ctx = LocalContext.current
                    var lockOn by remember { mutableStateOf(biometricEnabled(ctx)) }
                    IconButton(
                        onClick = {
                            if (lockOn) {
                                setBiometricEnabled(ctx, false)
                                lockOn = false
                            } else {
                                if (!lockActive(ctx) && biometricAvailable(ctx)) {
                                    setLockMethod(ctx, LOCK_METHOD_BIOMETRIC)
                                }
                                val ok = lockActive(ctx)
                                setBiometricEnabled(ctx, ok)
                                lockOn = ok
                            }
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            if (lockOn) IconLock else IconLockOpen,
                            contentDescription =
                                if (lockOn) "Matikan kunci aplikasi"
                                else "Aktifkan kunci aplikasi",
                            tint = if (lockOn) White else GrayText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            )
        },
        bottomBar = {
            CompactBottomBar(tab = tab, onTabChange = onTabChange)
        },
        floatingActionButton = {
            if (tab == 0) {
                FloatingActionButton(
                    onClick = onAddTxn,
                    shape = CircleShape,
                    containerColor = RedPrimary,
                    contentColor = White
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah transaksi")
                }
            }
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .fillMaxSize()
                .then(rememberPeriodShiftAnim(selectedPeriod, periodShiftDir))
                .pointerInput(selectedPeriod) {
                    var totalDrag = 0f
                    var startInEdge = false
                    detectHorizontalDragGestures(
                        onDragStart = { pos ->
                            totalDrag = 0f
                            startInEdge = pos.x < 40.dp.toPx()
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            if (!startInEdge) {
                                change.consume()
                                totalDrag += dragAmount
                            }
                        },
                        onDragEnd = {
                            if (!startInEdge) {
                                val threshold = size.width / 5f
                                when {
                                    totalDrag >= threshold -> onShiftPeriod(-1)
                                    totalDrag <= -threshold -> onShiftPeriod(1)
                                }
                            }
                        }
                    )
                }
        ) {
            PullToRefreshBox(
                isRefreshing = loading,
                onRefresh = onReload,
                modifier = Modifier.fillMaxSize()
            ) {
                when (tab) {
                    0 -> TransactionTab(
                        loading = loading,
                        error = error,
                        rowsLoaded = rowsLoaded,
                        shown = shown,
                        listState = txnListState,
                        searchQuery = searchQuery,
                        onSearchChange = onSearchChange,
                        bankFilter = bankFilter,
                        onBankFilterChange = onBankFilterChange,
                        categoryFilter = categoryFilter,
                        onCategoryFilterChange = onCategoryFilterChange,
                        onReload = onReload,
                        onOpenTxn = onOpenTxn,
                        masterCategories = masterCategories
                    )
                    1 -> StatistikTab(
                        shown = shown,
                        stats = stats,
                        listState = statsListState,
                        onOpenCategory = onOpenCategory
                    )
                    2 -> CicilanTab(
                        plans = plans,
                        loading = loading,
                        rowsLoaded = rowsLoaded,
                        error = error,
                        onOpenPlan = onOpenPlan,
                        masterCategories = masterCategories
                    )
                    3 -> BankTab(shown = shown)
                }
            }
        }
    }
}

@Composable
fun TransactionTab(
    loading: Boolean,
    error: String?,
    rowsLoaded: Boolean,
    shown: List<Txn>,
    listState: LazyListState,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    bankFilter: String?,
    onBankFilterChange: (String?) -> Unit,
    categoryFilter: String?,
    onCategoryFilterChange: (String?) -> Unit,
    onReload: () -> Unit,
    onOpenTxn: (Txn) -> Unit,
    masterCategories: List<CategoryDef>? = null
) {
    val banks = remember(shown) {
        shown.map { it.account }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val categories = remember(shown, masterCategories) {
        val txnCats = shown.map { it.category }.filter { it.isNotBlank() }.distinct()
        val defNames = masterCategories?.map { it.name } ?: emptyList()
        (txnCats + defNames.filter { d -> txnCats.none { it.equals(d, true) } })
            .distinctBy { it.uppercase() }
            .sortedBy { it.lowercase() }
    }
    val catIconOf = remember(shown, masterCategories) {
        val defMap = masterCategories?.associate { it.name to it.icon } ?: emptyMap()
        defMap + shown.groupBy { it.category }.mapValues { (_, v) ->
            v.firstOrNull { it.icon.isNotBlank() }?.icon ?: ""
        }
    }

    val filtered = remember(shown, searchQuery, bankFilter, categoryFilter) {
        shown.filter { t ->
            (searchQuery.isBlank() || t.note.contains(searchQuery, ignoreCase = true)) &&
                (bankFilter == null || t.account == bankFilter) &&
                (categoryFilter == null || t.category == categoryFilter)
        }
    }
    val totalExpense = remember(filtered) { filtered.sumOf { it.amount } }
    val dateGroups = remember(filtered) {
        filtered
            .groupBy { it.dt.toLocalDate() }
            .map { (_, items) ->
                DateGroup(dayHeaderLabel(items.first().dt), items)
            }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            loading && !rowsLoaded -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = RedPrimary
            )
            error != null && !rowsLoaded -> Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    error,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
                OutlinedButton(onClick = onReload) { Text("Coba lagi") }
            }
            rowsLoaded && shown.isEmpty() -> Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Belum ada transaksi di periode ini",
                    color = White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Tarik ke bawah untuk sinkron, atau pilih periode lain dari header",
                    color = GrayText,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 6.dp)
                )
                TextButton(onClick = onReload, modifier = Modifier.padding(top = 8.dp)) {
                    Text("Sinkron sekarang", color = RedAmount)
                }
            }
            else -> Column(modifier = Modifier.fillMaxSize()) {
                if (error != null) {
                    Text(
                        error + ", data terakhir tetap ditampilkan",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    singleLine = true,
                    placeholder = {
                        Text("Cari catatan…", fontSize = 13.sp, color = GrayText)
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Filled.Search,
                            contentDescription = "Cari",
                            tint = GrayText,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    textStyle = TextStyle(fontSize = 13.sp, color = White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterDropdownChip(
                        label = "Bank",
                        value = bankFilter,
                        options = banks,
                        onSelect = onBankFilterChange
                    )
                    FilterDropdownChip(
                        label = "Kategori",
                        value = categoryFilter,
                        options = categories,
                        optionLabel = { c ->
                            val ic = catIconOf[c] ?: ""
                            if (ic.isBlank()) c else "$ic $c"
                        },
                        onSelect = onCategoryFilterChange
                    )
                }
                HorizontalDivider(
                    color = CardBorder,
                    modifier = Modifier.padding(top = 6.dp)
                )
                if (filtered.isEmpty()) {
                    val hasFilter = searchQuery.isNotBlank() ||
                        bankFilter != null || categoryFilter != null
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            if (hasFilter) "Tidak ada yang cocok dengan filter"
                            else "Belum ada transaksi di periode ini",
                            color = White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            if (hasFilter) "Coba kata kunci lain, atau hapus filter"
                            else "Tarik ke bawah untuk sinkron, atau pilih periode lain dari header",
                            color = GrayText,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                        if (hasFilter) {
                            TextButton(
                                onClick = {
                                    onSearchChange("")
                                    onBankFilterChange(null)
                                    onCategoryFilterChange(null)
                                },
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Text("Hapus filter", color = RedAmount)
                            }
                        } else {
                            TextButton(onClick = onReload, modifier = Modifier.padding(top = 8.dp)) {
                                Text("Sinkron sekarang", color = RedAmount)
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Total Pengeluaran",
                                fontSize = 10.sp,
                                color = GrayText
                            )
                            Text(
                                rupiah(totalExpense),
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = RedAmount
                            )
                        }
                        Text(
                            "${filtered.size} transaksi",
                            fontSize = 10.sp,
                            color = GrayText
                        )
                    }
                    HorizontalDivider(color = CardBorder)
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 88.dp)
                    ) {
                        items(dateGroups, key = { it.label }) { group ->
                            DateGroupCard(group) { onOpenTxn(it) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FilterDropdownChip(
    label: String,
    value: String?,
    options: List<String>,
    optionLabel: (String) -> String = { it },
    onSelect: (String?) -> Unit
) {
    var open by remember { mutableStateOf(false) }

    Box {
        FilterChip(
            selected = value != null,
            onClick = { open = true },
            label = {
                Text(
                    if (value == null) label else optionLabel(value),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            trailingIcon = {
                Icon(
                    Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
            }
        )
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = { Text("$label: Semua") },
                onClick = {
                    onSelect(null)
                    open = false
                }
            )
            if (options.isNotEmpty()) HorizontalDivider()
            options.forEach { o ->
                DropdownMenuItem(
                    text = { Text(optionLabel(o), fontSize = 13.sp) },
                    onClick = {
                        onSelect(o)
                        open = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatistikTab(
    shown: List<Txn>,
    stats: List<CategoryStat>,
    listState: LazyListState,
    onOpenCategory: (String) -> Unit
) {
    if (shown.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Belum ada transaksi di periode ini",
                    color = White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Statistik muncul setelah transaksi tersinkron",
                    color = GrayText,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
        return
    }

    val totalExpense = shown.sumOf { it.amount }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DarkSurface,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Total Pengeluaran",
                        fontSize = 10.sp,
                        color = GrayText,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                    Text(
                        rupiah(totalExpense),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = RedAmount
                    )
                    Text(
                        "${shown.size} transaksi",
                        fontSize = 10.sp,
                        color = GrayText,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
            }
        }
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DarkSurface,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Column {
                    stats.forEachIndexed { i, s ->
                        if (i > 0) HorizontalDivider(color = CardBorder)
                        CategoryRow(
                            stat = s,
                            percent = (s.total / totalExpense * 100).toInt(),
                            fraction = if (totalExpense > 0) (s.total / totalExpense).toFloat() else 0f,
                            color = CHART_COLORS[i % CHART_COLORS.size],
                            onClick = { onOpenCategory(s.name) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CicilanTab(
    plans: List<CicilanPlan>?,
    loading: Boolean,
    rowsLoaded: Boolean,
    error: String?,
    onOpenPlan: (CicilanPlan) -> Unit,
    masterCategories: List<CategoryDef>? = null
) {
    Box(modifier = Modifier.fillMaxSize()) {
        when {
            loading && plans == null -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = RedPrimary
            )
            error != null && plans == null -> Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    error,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
                Text(
                    "Tarik ke bawah untuk coba lagi",
                    color = GrayText,
                    fontSize = 11.sp
                )
            }
            plans != null && plans.isEmpty() -> Text(
                "Belum ada cicilan\nUbah transaksi jadi cicilan dari detail transaksi",
                modifier = Modifier.align(Alignment.Center),
                color = GrayText,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
            plans != null -> {
                val active = plans.filter { it.status == "ACTIVE" }
                val monthlySum = active.sumOf { it.monthly }
                val remainingSum = active.sumOf { it.remaining }
                val iconOf = remember(masterCategories) {
                    masterCategories
                        ?.associate { it.name.uppercase() to it.icon }
                        ?: emptyMap()
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (active.isNotEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = RedContainer.copy(alpha = 0.35f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "Tagihan cicilan / bulan",
                                            fontSize = 10.sp,
                                            color = RedOnContainer
                                        )
                                        Text(
                                            rupiah(monthlySum),
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = White
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            "Sisa total",
                                            fontSize = 10.sp,
                                            color = RedOnContainer
                                        )
                                        Text(
                                            rupiah(remainingSum),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = White
                                        )
                                    }
                                }
                            }
                        }
                    }
                    items(plans, key = { it.id }) { plan ->
                        CicilanCard(
                            plan = plan,
                            icon = iconOf[plan.category.uppercase()] ?: "",
                            onClick = { onOpenPlan(plan) }
                        )
                    }
                }
            }
        }
    }
}

private fun isoDateLabel(iso: String?): String {
    val d = iso?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: return ""
    return d.dayOfMonth.toString() + " " + MONTH_NAMES[d.monthValue - 1] + " " + d.year
}

@Composable
fun CicilanCard(plan: CicilanPlan, icon: String, onClick: () -> Unit = {}) {
    val done = plan.status != "ACTIVE"
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .alpha(if (done) 0.55f else 1f)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon.isBlank()) {
                    LetterAvatar(
                        plan.item.trim().take(1).uppercase().ifBlank { "?" },
                        size = 26.dp,
                        fontSize = 13.sp
                    )
                } else {
                    Text(icon, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        plan.item,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        listOf(plan.account, plan.category)
                            .filter { it.isNotBlank() }
                            .joinToString(" • ")
                            .ifBlank { "-" },
                        fontSize = 10.sp,
                        color = GrayText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (done) DarkBadge else RedContainer
                ) {
                    Text(
                        if (done) "LUNAS" else "AKTIF",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (done) GrayText else RedOnContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 10.dp)
            ) {
                LinearProgressIndicator(
                    progress = {
                        if (plan.tenor > 0)
                            (plan.paid.toFloat() / plan.tenor).coerceIn(0f, 1f)
                        else 0f
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (done) GrayText else RedPrimary,
                    trackColor = DarkBadge
                )
                Text(
                    plan.paid.toString() + "/" + plan.tenor,
                    fontSize = 10.sp,
                    color = GrayText,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Per bulan", fontSize = 9.sp, color = GrayText)
                    Text(
                        rupiah(plan.monthly),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = White
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        if (done) "Terbayar" else "Tagihan berikutnya",
                        fontSize = 9.sp,
                        color = GrayText
                    )
                    Text(
                        if (done) isoDateLabel(plan.startDate)
                        else isoDateLabel(plan.nextDate).ifBlank { "-" },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = White
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Sisa", fontSize = 9.sp, color = GrayText)
                    Text(
                        if (done) rupiah(0.0) else rupiah(plan.remaining),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (done) GrayText else RedAmount
                    )
                }
            }
        }
    }
}

@Composable
fun CicilanDetailScreen(
    plan: CicilanPlan,
    icon: String,
    bills: List<Txn>,
    onBack: () -> Unit,
    onOpenTxn: (Txn) -> Unit
) {
    val done = plan.status != "ACTIVE"
    val start = plan.startDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

    // Jadwal lengkap: satu tagihan per bulan sejak startDate,
    // hari tagihan = tanggal mulai (di-clamp ke akhir bulan), sama dengan generator di server
    val schedule = remember(plan.id, start, plan.tenor) {
        if (start != null && plan.tenor > 0) {
            (0 until plan.tenor).map { i ->
                val m = start.plusMonths(i.toLong())
                (i + 1) to m.withDayOfMonth(minOf(start.dayOfMonth, m.lengthOfMonth()))
            }
        } else emptyList()
    }
    val billsByMonth = remember(bills) {
        bills.associateBy { it.dt.year * 100 + it.dt.monthValue }
    }

    Scaffold(
        containerColor = DarkBg,
        topBar = {
            CompactTopBar(
                onBack = onBack,
                title = {
                    Text(
                        "Detail Cicilan",
                        color = White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            )
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (icon.isBlank()) {
                LetterAvatar(
                    plan.item.trim().take(1).uppercase().ifBlank { "?" },
                    size = 56.dp,
                    fontSize = 24.sp
                )
            } else {
                Text(icon, fontSize = 26.sp)
            }
            Text(
                plan.item,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = White,
                modifier = Modifier.padding(top = 6.dp)
            )
            Text(
                listOf(plan.account, plan.category)
                    .filter { it.isNotBlank() }
                    .joinToString(" • ")
                    .ifBlank { "-" },
                fontSize = 11.sp,
                color = GrayText,
                modifier = Modifier.padding(top = 2.dp)
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = if (done) DarkBadge else RedContainer,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(
                    if (done) "LUNAS" else "AKTIF",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (done) GrayText else RedOnContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
            Text(
                rupiah(plan.total),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = RedAmount,
                modifier = Modifier.padding(top = 10.dp)
            )
            Text(
                "total cicilan",
                fontSize = 10.sp,
                color = GrayText
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DarkSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                Column(Modifier.padding(12.dp)) {
                    DetailRow("Per bulan", rupiah(plan.monthly))
                    DetailRow("Tenor", plan.tenor.toString() + " bulan")
                    DetailRow("Terbayar", plan.paid.toString() + "/" + plan.tenor + " tagihan")
                    DetailRow("Sudah tersalurkan", rupiah(plan.paidTotal))
                    DetailRow("Sisa", rupiah(if (done) 0.0 else plan.remaining))
                    DetailRow("Mulai", isoDateLabel(plan.startDate).ifBlank { "-" })
                    if (!done) {
                        DetailRow(
                            "Tagihan berikutnya",
                            isoDateLabel(plan.nextDate).ifBlank { "-" }
                        )
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DarkSurface,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    Text(
                        "Jadwal Tagihan",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GrayText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                    if (schedule.isEmpty()) {
                        Text(
                            "Jadwal tidak tersedia",
                            fontSize = 12.sp,
                            color = GrayText,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    } else {
                        schedule.forEachIndexed { idx, (no, date) ->
                            if (idx > 0) HorizontalDivider(color = CardBorder)
                            val bill = billsByMonth[date.year * 100 + date.monthValue]
                            val billed = no <= plan.paid
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(if (bill != null) Modifier.clickable { onOpenTxn(bill) } else Modifier)
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (billed) RedContainer else DarkBadge,
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            no.toString(),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (billed) RedOnContainer else GrayText
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        date.dayOfMonth.toString() + " " +
                                            MONTH_NAMES[date.monthValue - 1] + " " + date.year,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (billed) White else GrayText
                                    )
                                    Text(
                                        when {
                                            bill != null -> bill.note.ifBlank { "Tagihan ke-$no" }
                                            billed -> "Terbayar"
                                            else -> "Perkiraan"
                                        },
                                        fontSize = 10.sp,
                                        color = GrayText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    rupiah(plan.monthly),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (billed) White else GrayText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BankTab(shown: List<Txn>) {
    if (shown.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Belum ada transaksi di periode ini",
                    color = White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Rekap per bank muncul setelah transaksi tersinkron",
                    color = GrayText,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
        return
    }

    val total = shown.sumOf { it.amount }
    val bankStats = remember(shown) {
        shown.groupBy { it.account.trim().ifBlank { "Tanpa nama" } }
            .map { (name, items) -> BankStat(name, items.sumOf { it.amount }, items.size) }
            .sortedByDescending { it.total }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "Total Pengeluaran",
                    fontSize = 10.sp,
                    color = GrayText
                )
                Text(
                    rupiah(total),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = RedAmount
                )
            }
            Text(
                "${shown.size} transaksi",
                fontSize = 10.sp,
                color = GrayText
            )
        }
        HorizontalDivider(color = CardBorder)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DarkSurface,
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Column {
                        bankStats.forEachIndexed { i, b ->
                            if (i > 0) HorizontalDivider(color = CardBorder)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val avatar = bankAvatar(b.name)
                                Surface(
                                    shape = CircleShape,
                                    color = avatar.bg,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            avatar.letter,
                                            color = avatar.fg,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        b.name,
                                        fontWeight = FontWeight.Medium,
                                        color = White,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${b.count} transaksi",
                                        fontSize = 10.sp,
                                        color = GrayText
                                    )
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 4.dp)
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(DarkBadge)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(
                                                    if (total > 0) (b.total / total).toFloat() else 0f
                                                )
                                                .clip(RoundedCornerShape(50))
                                                .background(avatar.bg)
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        rupiah(b.total),
                                        fontWeight = FontWeight.SemiBold,
                                        color = RedAmount,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        "${(b.total / total * 100).toInt()}%",
                                        fontSize = 10.sp,
                                        color = GrayText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryRow(
    stat: CategoryStat,
    percent: Int,
    fraction: Float,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = color.copy(alpha = 0.2f),
            modifier = Modifier.size(26.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    stat.icon.ifBlank { stat.name.take(1).uppercase() },
                    fontSize = 13.sp
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                stat.name,
                fontWeight = FontWeight.Medium,
                color = White,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "$percent% • ${stat.count} transaksi",
                fontSize = 10.sp,
                color = GrayText
            )
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(DarkBadge)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction.coerceIn(0f, 1f))
                        .clip(RoundedCornerShape(50))
                        .background(color)
                )
            }
        }
        Text(
            rupiah(stat.total),
            fontWeight = FontWeight.SemiBold,
            color = RedAmount,
            fontSize = 13.sp
        )
    }
}

@Composable
fun DateGroupCard(group: DateGroup, onOpenDetail: (Txn) -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    group.label,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = RedOnContainer
                )
                Text(
                    rupiah(group.items.sumOf { it.amount }),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = RedAmount
                )
            }
            group.items.forEachIndexed { i, t ->
                if (i > 0) HorizontalDivider(color = CardBorder)
                TxnRow(t) { onOpenDetail(t) }
            }
        }
    }
}

@Composable
fun TxnRow(t: Txn, onClick: () -> Unit) {
    val avatar = bankAvatar(t.account)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = avatar.bg,
            modifier = Modifier.size(24.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    avatar.letter,
                    color = avatar.fg,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                t.note.ifBlank { "(tanpa catatan)" },
                fontWeight = FontWeight.Medium,
                color = White,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 2.dp)
            ) {
                Text(
                    timeLabel(t.dt),
                    fontSize = 10.sp,
                    color = GrayText
                )
                Spacer(modifier = Modifier.width(6.dp))
                if (t.icon.isNotBlank()) {
                    Text(
                        t.icon,
                        fontSize = 12.sp
                    )
                } else if (t.category.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = DarkBadge
                    ) {
                        Text(
                            t.category,
                            fontSize = 10.sp,
                            color = GrayText,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }
        Text(
            rupiah(t.amount),
            fontWeight = FontWeight.SemiBold,
            color = RedAmount,
            fontSize = 13.sp
        )
    }
}

@Composable
fun CategoryScreen(
    stat: CategoryStat,
    listState: LazyListState,
    onBack: () -> Unit,
    onOpenTxn: (Txn) -> Unit,
    periodLabel: String,
    canShiftPeriod: Boolean,
    onShiftPeriod: (Int) -> Unit,
    periodShiftDir: Int
) {
    val dateGroups = remember(stat.txs) {
        stat.txs
            .groupBy { it.dt.toLocalDate() }
            .map { (date, items) ->
                DateGroup(dayHeaderLabel(items.first().dt), items)
            }
    }

    LaunchedEffect(periodLabel) {
        if (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0) {
            listState.scrollToItem(0)
        }
    }

    Scaffold(
        containerColor = DarkBg,
        topBar = {
            CompactTopBar(
                onBack = onBack,
                title = {
                    Text(
                        (if (stat.icon.isNotBlank()) stat.icon + " " else "") + stat.name,
                        color = White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .fillMaxSize()
                .then(rememberPeriodShiftAnim(periodLabel, periodShiftDir))
                .pointerInput(canShiftPeriod) {
                    if (!canShiftPeriod) return@pointerInput
                    var totalDrag = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { totalDrag = 0f },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            totalDrag += dragAmount
                        },
                        onDragEnd = {
                            val threshold = size.width / 5f
                            when {
                                totalDrag >= threshold -> onShiftPeriod(-1)
                                totalDrag <= -threshold -> onShiftPeriod(1)
                            }
                        }
                    )
                }
        ) {
            if (canShiftPeriod) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onShiftPeriod(-1) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            Icons.Filled.KeyboardArrowLeft,
                            contentDescription = "Periode sebelumnya",
                            tint = White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        periodLabel,
                        color = GrayText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { onShiftPeriod(1) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            Icons.Filled.KeyboardArrowRight,
                            contentDescription = "Periode berikutnya",
                            tint = White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Total Pengeluaran",
                        fontSize = 10.sp,
                        color = GrayText
                    )
                    Text(
                        rupiah(stat.total),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = RedAmount
                    )
                }
                Text(
                    "${stat.count} transaksi",
                    fontSize = 10.sp,
                    color = GrayText
                )
            }
            HorizontalDivider(color = CardBorder)
            if (stat.txs.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Belum ada transaksi di kategori ini",
                            color = White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            if (canShiftPeriod) "Ganti periode dengan panah di atas atau geser layar"
                            else "Pilih periode lain dari beranda",
                            color = GrayText,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                        TextButton(onClick = onBack, modifier = Modifier.padding(top = 8.dp)) {
                            Text("Kembali", color = RedAmount)
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(dateGroups, key = { it.label }) { group ->
                        DateGroupCard(group) { onOpenTxn(it) }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryManageScreen(
    categories: List<CategoryDef>?,
    loading: Boolean,
    error: String?,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (CategoryDef) -> Unit,
    onDelete: (CategoryDef) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }

    Scaffold(
        containerColor = DarkBg,
        topBar = {
            CompactTopBar(
                onBack = onBack,
                title = {
                    Text(
                        "Kategori",
                        color = White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAdd,
                shape = CircleShape,
                containerColor = RedPrimary,
                contentColor = White
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah kategori")
            }
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .fillMaxSize()
        ) {
            when {
                categories == null && loading -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        CircularProgressIndicator(
                            color = RedPrimary,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
                categories == null && error != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            error!!,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        OutlinedButton(onClick = onRetry) { Text("Coba lagi") }
                    }
                }
                else -> {
                    PullToRefreshBox(
                        isRefreshing = loading,
                        onRefresh = onRetry,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            OutlinedTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                placeholder = {
                                    Text("Cari kategori…", fontSize = 13.sp, color = GrayText)
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Filled.Search,
                                        contentDescription = "Cari",
                                        tint = GrayText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                textStyle = TextStyle(fontSize = 13.sp, color = White),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                            val defs = categories ?: emptyList()
                            val filtered = if (query.isBlank()) defs
                            else defs.filter {
                                it.name.contains(query, true) ||
                                    it.keywords.any { k -> k.contains(query, true) }
                            }
                            if (filtered.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Text(
                                        if (defs.isEmpty()) "Belum ada kategori"
                                        else "Kategori tidak ditemukan",
                                        modifier = Modifier.align(Alignment.Center),
                                        color = GrayText
                                    )
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(
                                        start = 10.dp, end = 10.dp, top = 4.dp, bottom = 88.dp
                                    )
                                ) {
                                    items(filtered, key = { it.name }) { def ->
                                        CategoryDefRow(
                                            def = def,
                                            onEdit = { onEdit(def) },
                                            onDelete = { onDelete(def) }
                                        )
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

@Composable
fun CategoryDefRow(
    def: CategoryDef,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val actionWidthPx = with(density) { 84.dp.toPx() }
    val offsetX = remember { Animatable(0f) }

    fun closeRow() {
        scope.launch { offsetX.animateTo(0f, tween(200)) }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(RedContainer),
            contentAlignment = Alignment.CenterEnd
        ) {
            IconButton(
                onClick = {
                    closeRow()
                    onDelete()
                },
                modifier = Modifier.size(52.dp)
            ) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "Hapus",
                    tint = White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Surface(
            color = DarkSurface,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .pointerInput(actionWidthPx) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                offsetX.snapTo(
                                    (offsetX.value + dragAmount)
                                        .coerceIn(-actionWidthPx, 0f)
                                )
                            }
                        },
                        onDragEnd = {
                            scope.launch {
                                val target =
                                    if (offsetX.value <= -actionWidthPx / 2f) -actionWidthPx
                                    else 0f
                                offsetX.animateTo(target, tween(200))
                            }
                        },
                        onDragCancel = {
                            scope.launch {
                                val target =
                                    if (offsetX.value <= -actionWidthPx / 2f) -actionWidthPx
                                    else 0f
                                offsetX.animateTo(target, tween(200))
                            }
                        }
                    )
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = {
                            if (offsetX.value != 0f) closeRow()
                        }
                    )
                }
        ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = CircleShape, color = DarkBadge) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(34.dp)) {
                    Text(
                        def.icon.ifBlank { def.name.trim().take(1).uppercase().ifBlank { "?" } },
                        fontSize = 15.sp
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    def.name,
                    color = White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${def.keywords.size} keyword",
                    color = GrayText,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box {
                IconButton(
                    onClick = {
                        closeRow()
                        menuOpen = true
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.Filled.MoreVert,
                        contentDescription = "Menu",
                        tint = GrayText,
                        modifier = Modifier.size(16.dp)
                    )
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Edit", fontSize = 13.sp) },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        onClick = {
                            menuOpen = false
                            onEdit()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Hapus", fontSize = 13.sp, color = MaterialTheme.colorScheme.error) },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        onClick = {
                            closeRow()
                            menuOpen = false
                            onDelete()
                        }
                    )
                }
            }
        }
        }
    }
    Spacer(modifier = Modifier.height(6.dp))
}

@Composable
fun CategoryEditDialog(
    original: CategoryDef?,
    onDismiss: () -> Unit,
    onSave: suspend (old: String?, name: String, icon: String, keywords: List<String>) -> String?,
    onSaved: () -> Unit,
    onStale: () -> Unit = {}
) {
    val editing = original != null
    var name by remember(original) { mutableStateOf(original?.name ?: "") }
    var icon by remember(original) { mutableStateOf(original?.icon ?: "") }
    var keywords by remember(original) {
        mutableStateOf(original?.keywords ?: emptyList<String>())
    }
    var kwInput by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var confirmRename by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun addKeywords(raw: String) {
        raw.split(",", "|", "\n")
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .forEach { kw ->
                if (keywords.none { it.equals(kw, ignoreCase = true) }) {
                    keywords = keywords + kw
                }
            }
        kwInput = ""
        error = null
    }

    fun removeKeyword(index: Int) {
        keywords = keywords.filterIndexed { i, _ -> i != index }
        error = null
    }

    fun doSave(old: String?) {
        saving = true
        error = null
        scope.launch {
            val err = onSave(
                old,
                name.trim().uppercase(),
                icon.trim(),
                keywords
            )
            saving = false
            when {
                err == null -> onSaved()
                err.contains("tidak ditemukan") -> onStale()
                else -> error = err
            }
        }
    }

    fun submit() {
        when {
            saving -> return
            name.trim().isEmpty() -> error = "Nama kategori wajib diisi"
            editing && name.trim().uppercase() != original!!.name.uppercase() -> confirmRename = true
            else -> doSave(if (editing) original!!.name else null)
        }
    }

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = {
            Text(
                if (editing) "Edit Kategori" else "Tambah Kategori",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = icon,
                    onValueChange = { if (it.length <= 8) icon = it },
                    label = { Text("Icon (emoji)", fontSize = 12.sp, color = GrayText) },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 13.sp, color = White),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        error = null
                    },
                    label = { Text("Nama kategori", fontSize = 12.sp, color = GrayText) },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 13.sp, color = White),
                    modifier = Modifier.fillMaxWidth()
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Keyword", fontSize = 12.sp, color = GrayText)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DarkSurface,
                        border = BorderStroke(1.dp, CardBorder)
                    ) {
                        if (keywords.isEmpty()) {
                            Text(
                                "Belum ada keyword",
                                fontSize = 12.sp,
                                color = GrayText,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 150.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                keywords.forEachIndexed { index, kw ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 12.dp, end = 4.dp)
                                    ) {
                                        Text(
                                            kw,
                                            fontSize = 13.sp,
                                            color = White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = { removeKeyword(index) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                Icons.Filled.Close,
                                                contentDescription = "Hapus $kw",
                                                tint = GrayText,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = kwInput,
                            onValueChange = { kwInput = it },
                            placeholder = {
                                Text("tambah keyword", fontSize = 12.sp, color = GrayText)
                            },
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 13.sp, color = White),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { addKeywords(kwInput) }),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { addKeywords(kwInput) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                Icons.Filled.Add,
                                contentDescription = "Tambah keyword",
                                tint = GrayText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Text(
                    "Keyword dipakai untuk kategori otomatis dari email bank.",
                    fontSize = 11.sp,
                    color = GrayText
                )
                if (error != null) {
                    Text(
                        error!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !saving,
                onClick = { submit() }
            ) {
                Text(
                    if (saving) "Menyimpan…" else "Simpan",
                    color = RedAmount
                )
            }
        },
        dismissButton = {
            TextButton(
                enabled = !saving,
                onClick = onDismiss
            ) { Text("Batal") }
        }
    )

    if (confirmRename && original != null) {
        AlertDialog(
            onDismissRequest = { if (!saving) confirmRename = false },
            title = {
                Text("Ubah nama kategori?", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "Nama \"" + original.name + "\" diubah menjadi \"" +
                        name.trim().uppercase() + "\". " +
                        original.used + " transaksi lama akan diperbarui mengikuti nama baru.",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !saving,
                    onClick = {
                        confirmRename = false
                        doSave(original.name)
                    }
                ) {
                    Text("Ya, perbarui", color = RedAmount)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !saving,
                    onClick = { confirmRename = false }
                ) { Text("Batal") }
            }
        )
    }
}

@Composable
fun CategoryDeleteDialog(
    target: CategoryDef,
    onDismiss: () -> Unit,
    onDelete: suspend (CategoryDef) -> String?,
    onDeleted: () -> Unit,
    onStale: () -> Unit = {}
) {
    var deleting by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = { if (!deleting) onDismiss() },
        title = { Text("Hapus kategori?", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "Kategori \"" + target.name + "\" beserta " +
                        target.keywords.size + " keyword-nya akan dihapus.",
                    fontSize = 13.sp
                )
                if (target.used > 0) {
                    Text(
                        "Kategori ini masih dipakai " + target.used +
                            " transaksi dan tidak dapat dihapus.",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }
                if (error != null) {
                    Text(
                        error!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !deleting && target.used == 0,
                onClick = {
                    deleting = true
                    error = null
                    scope.launch {
                        val err = onDelete(target)
                        deleting = false
                        when {
                            err == null -> onDeleted()
                            err.contains("tidak ditemukan") -> onStale()
                            else -> error = err
                        }
                    }
                }
            ) {
                Text(
                    if (deleting) "Menghapus…" else "Hapus",
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        dismissButton = {
            TextButton(
                enabled = !deleting,
                onClick = onDismiss
            ) { Text("Batal") }
        }
    )
}

@Composable
fun LockScreen(onUnlocked: () -> Unit) {
    val context = LocalContext.current
    val bioAvailable = remember { biometricAvailable(context) }
    var usePin by remember {
        mutableStateOf(lockMethod(context) == LOCK_METHOD_PIN && savedPin(context) != null)
    }
    var errorText by remember { mutableStateOf<String?>(null) }

    fun showPrompt() {
        val frag = context as? FragmentActivity ?: return
        val prompt = BiometricPrompt(
            frag,
            ContextCompat.getMainExecutor(frag),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    errorText = null
                    onUnlocked()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    if (errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                        errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON &&
                        errorCode != BiometricPrompt.ERROR_CANCELED
                    ) {
                        errorText = errString.toString()
                    }
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Buka ExpeMemo")
            .setSubtitle("Gunakan sidik jari atau kunci layar Anda")
            .setAllowedAuthenticators(AUTHENTICATORS)
            .build()
        prompt.authenticate(info)
    }

    LaunchedEffect(usePin) {
        if (!usePin) showPrompt()
    }

    Scaffold(containerColor = DarkBg) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(shape = CircleShape, color = Maroon) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(72.dp)
                ) {
                    Icon(
                        IconLock,
                        contentDescription = "Terkunci",
                        tint = White,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                "ExpeMemo terkunci",
                color = White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            if (usePin) {
                Text(
                    "Masukkan PIN untuk membuka",
                    fontSize = 11.sp,
                    color = GrayText,
                    modifier = Modifier.padding(top = 4.dp)
                )
                PinEntryPad(
                    pinLength = savedPin(context)?.second ?: 6,
                    onError = { errorText = it },
                    onUnlocked = onUnlocked
                )
            } else {
                Text(
                    "Gunakan sidik jari atau kunci layar untuk membuka",
                    fontSize = 11.sp,
                    color = GrayText,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            if (errorText != null) {
                Text(
                    errorText!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            if (usePin) {
                if (bioAvailable) {
                    TextButton(
                        onClick = {
                            errorText = null
                            usePin = false
                        }
                    ) {
                        Text("Gunakan sidik jari", fontSize = 13.sp, color = RedAmount)
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        errorText = null
                        showPrompt()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedPrimary)
                ) {
                    Text("Coba buka lagi", fontSize = 13.sp)
                }
                if (savedPin(context) != null) {
                    TextButton(
                        onClick = {
                            errorText = null
                            usePin = true
                        }
                    ) {
                        Text("Gunakan PIN", fontSize = 13.sp, color = GrayText)
                    }
                }
            }
        }
    }
}

@Composable
fun PinEntryPad(pinLength: Int, onUnlocked: () -> Unit, onError: (String) -> Unit) {
    val context = LocalContext.current
    var entered by remember { mutableStateOf("") }

    fun onKey(digit: String) {
        if (entered.length >= pinLength) return
        entered += digit
        if (entered.length == pinLength) {
            if (verifyPin(context, entered)) {
                onUnlocked()
            } else {
                entered = ""
                onError("PIN salah")
            }
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(top = 16.dp)
    ) {
        Row(
            modifier = Modifier.semantics {
                contentDescription = "PIN telah diisi ${entered.length} dari $pinLength digit"
                liveRegion = LiveRegionMode.Polite
            },
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            repeat(pinLength) { i ->
                val filled = i < entered.length
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(if (filled) RedAmount else Color.Transparent, CircleShape)
                        .border(
                            1.5.dp,
                            if (filled) RedAmount else GrayText,
                            CircleShape
                        )
                )
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("", "0", "DEL")
            ).forEach { rowKeys ->
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    rowKeys.forEach { key ->
                        when {
                            key.isEmpty() -> Spacer(modifier = Modifier.size(62.dp))
                            key == "DEL" -> Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .clickable { entered = entered.dropLast(1) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    IconBackspace,
                                    contentDescription = "Hapus",
                                    tint = GrayText,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            else -> Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .background(DarkSurface)
                                    .clickable { onKey(key) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    key,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailScreen(
    t: Txn,
    onBack: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onConvertToCicilan: (() -> Unit)? = null
) {
    Scaffold(
        containerColor = DarkBg,
        topBar = {
            CompactTopBar(
                onBack = onBack,
                title = {
                    Text(
                        "Detail Transaksi",
                        color = White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                },
                actions = {
                    if (onEdit != null) {
                        IconButton(onClick = onEdit, modifier = Modifier.size(48.dp)) {
                            Icon(
                                IconEdit,
                                contentDescription = "Edit transaksi",
                                tint = White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            )
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                rupiah(t.amount),
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = RedAmount
            )
            Text(
                dayHeaderLabel(t.dt) + " • " + timeLabel(t.dt),
                fontSize = 11.sp,
                color = GrayText,
                modifier = Modifier.padding(top = 2.dp, bottom = 14.dp)
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DarkSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp)) {
                    DetailRow("Bank", t.account)
                    DetailRow(
                        "Kategori",
                        (if (t.icon.isNotBlank()) t.icon + " " else "") + t.category.ifBlank { "-" }
                    )
                    if (t.subcategory.isNotBlank()) {
                        DetailRow("Subkategori", t.subcategory)
                    }
                    DetailRow("Catatan", t.note.ifBlank { "-" })
                    if (t.description.isNotBlank()) {
                        DetailRow("Keterangan", t.description)
                    }
                }
            }
            if (onConvertToCicilan != null) {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = onConvertToCicilan,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = White),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Icon(
                        IconCreditCard,
                        contentDescription = "Ubah ke cicilan",
                        tint = RedAmount,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Ubah ke Cicilan",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Text(
                    "Sembunyikan dari list & buat tagihan bulanan otomatis",
                    fontSize = 10.sp,
                    color = GrayText,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            label,
            color = GrayText,
            fontSize = 11.sp,
            modifier = Modifier.width(96.dp)
        )
        Text(
            value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = White,
            modifier = Modifier.weight(1f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConvertCicilanDialog(
    txn: Txn,
    onDismiss: () -> Unit,
    onSave: suspend (Txn, String, Int, Double, String) -> Pair<String?, String?>,
    onConverted: (String?) -> Unit
) {
    var item by remember(txn.id) { mutableStateOf(txn.note) }
    var tenorStr by remember(txn.id) { mutableStateOf("") }
    var monthlyStr by remember(txn.id) { mutableStateOf("") }
    var startDate by remember(txn.id) { mutableStateOf<LocalDate?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val tenor = tenorStr.toIntOrNull()
    val monthly = monthlyStr.toDoubleOrNull()

    fun submit() {
        when {
            saving -> return
            item.isBlank() -> error = "Item wajib diisi"
            startDate == null -> error = "Pilih tanggal tagihan pertama"
            tenor == null || tenor < 1 -> error = "Tenor tidak valid"
            monthly == null || monthly <= 0 -> error = "Nominal bulanan tidak valid"
            else -> {
                saving = true
                error = null
                val start = startDate!!.format(DateTimeFormatter.ISO_LOCAL_DATE)
                scope.launch {
                    val (err, planId) = onSave(txn, item.trim(), tenor!!, monthly!!, start)
                    saving = false
                    if (err == null) onConverted(planId) else error = err
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text("Ubah ke Cicilan", fontSize = 17.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(
                    "Total " + rupiah(txn.amount) + if (tenor != null && tenor > 0 &&
                        monthly != null && monthly > 0
                    ) " • " + rupiah(monthly) + "/bulan × " + tenor + "x" else "",
                    fontSize = 12.sp,
                    color = GrayText
                )
                OutlinedTextField(
                    value = item,
                    onValueChange = {
                        item = it
                        error = null
                    },
                    label = { Text("Item", fontSize = 12.sp, color = GrayText) },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 13.sp, color = White),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = startDate?.let {
                        it.dayOfMonth.toString() + " " + MONTH_NAMES[it.monthValue - 1] + " " + it.year
                    } ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tagihan pertama", fontSize = 12.sp, color = GrayText) },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 13.sp, color = White),
                    trailingIcon = {
                        IconButton(
                            onClick = { showDatePicker = true },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                IconCalendar,
                                contentDescription = "Pilih tanggal tagihan pertama",
                                tint = GrayText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tenorStr,
                    onValueChange = {
                        if (it.length <= 2 && it.all { ch -> ch.isDigit() }) {
                            tenorStr = it
                            error = null
                        }
                    },
                    label = { Text("Tenor (bulan)", fontSize = 12.sp, color = GrayText) },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 13.sp, color = White),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = monthlyStr,
                    onValueChange = {
                        if (it.length <= 15 && it.all { ch -> ch.isDigit() }) {
                            monthlyStr = it
                            error = null
                        }
                    },
                    label = { Text("Nominal per bulan (Rp)", fontSize = 12.sp, color = GrayText) },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 13.sp, color = White),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Transaksi disembunyikan dari list & jadi plan cicilan " +
                        "dengan tagihan bulanan otomatis.",
                    fontSize = 10.sp,
                    color = GrayText
                )
                if (error != null) {
                    Text(
                        error!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !saving,
                onClick = { submit() }
            ) {
                Text(
                    if (saving) "Menyimpan…" else "Ubah",
                    color = RedAmount
                )
            }
        },
        dismissButton = {
            TextButton(
                enabled = !saving,
                onClick = onDismiss
            ) { Text("Batal") }
        }
    )

    if (showDatePicker) {
        val today = LocalDate.now()
        val minDate = today.minusYears(3)
        val initial = startDate ?: today
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = initial.toUtcMillis(),
            initialDisplayedMonthMillis = initial.toUtcMillis(),
            yearRange = IntRange(minDate.year, today.year + 2),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis >= minDate.toUtcMillis()
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    enabled = pickerState.selectedDateMillis != null,
                    onClick = {
                        pickerState.selectedDateMillis?.let {
                            startDate = it.toLocalDateUtc()
                            error = null
                        }
                        showDatePicker = false
                    }
                ) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(
                state = pickerState,
                title = {
                    Text(
                        "Tagihan pertama",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = White,
                        modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTxnDialog(
    txn: Txn,
    categories: List<Pair<String, String>>,
    accounts: List<String> = emptyList(),
    typeOptions: List<String> = emptyList(),
    title: String,
    onDismiss: () -> Unit,
    onSave: suspend (Txn) -> String?,
    onSaved: (Txn) -> Unit
) {
    var dt by remember(txn.id) { mutableStateOf(txn.dt) }
    var showDateTimePick by remember(txn.id) { mutableStateOf(false) }
    var category by remember(txn.id) { mutableStateOf(txn.category) }
    var account by remember(txn.id) { mutableStateOf(txn.account) }
    var type by remember(txn.id) { mutableStateOf(txn.type.ifBlank { "Expense" }) }
    var note by remember(txn.id) { mutableStateOf(txn.note) }
    var amountStr by remember(txn.id) {
        mutableStateOf(
            when {
                txn.amount == 0.0 -> ""
                txn.amount % 1.0 == 0.0 -> txn.amount.toLong().toString()
                else -> txn.amount.toString()
            }
        )
    }
    var description by remember(txn.id) { mutableStateOf(txn.description) }
    var catOpen by remember(txn.id) { mutableStateOf(false) }
    var bankOpen by remember(txn.id) { mutableStateOf(false) }
    var typeOpen by remember(txn.id) { mutableStateOf(false) }
    var catQuery by remember(txn.id) { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val catFieldInteraction = remember(txn.id) { MutableInteractionSource() }
    val catFieldPressed by catFieldInteraction.collectIsPressedAsState()
    LaunchedEffect(catFieldPressed) {
        if (catFieldPressed) {
            catOpen = true
            catQuery = null
        }
    }

    val bankFieldInteraction = remember(txn.id) { MutableInteractionSource() }
    val bankFieldPressed by bankFieldInteraction.collectIsPressedAsState()
    LaunchedEffect(bankFieldPressed) {
        if (bankFieldPressed) bankOpen = true
    }

    val typeFieldInteraction = remember(txn.id) { MutableInteractionSource() }
    val typeFieldPressed by typeFieldInteraction.collectIsPressedAsState()
    LaunchedEffect(typeFieldPressed) {
        if (typeFieldPressed) typeOpen = true
    }

    val query = catQuery
    val catOptions = if (query.isNullOrBlank()) categories
    else categories.filter { it.first.contains(query, true) }

    fun submit() {
        val amount = amountStr.toDoubleOrNull()
        when {
            saving -> return
            category.isBlank() -> error = "Kategori wajib diisi"
            type.isBlank() -> error = "Tipe wajib diisi"
            amount == null || amount <= 0 -> error = "Nominal tidak valid"
            else -> {
                saving = true
                error = null
                val updated = txn.copy(
                    dt = dt.withSecond(0).withNano(0),
                    category = category.trim(),
                    account = account.trim(),
                    subcategory = txn.subcategory,
                    note = note.trim(),
                    amount = amount,
                    description = description.trim(),
                    type = type.trim()
                )
                scope.launch {
                    val err = onSave(updated)
                    saving = false
                    if (err == null) onSaved(updated) else error = err
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = category,
                    onValueChange = {
                        category = it
                        catQuery = it
                        error = null
                    },
                    label = { Text("Kategori", fontSize = 12.sp, color = GrayText) },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 13.sp, color = White),
                    interactionSource = catFieldInteraction,
                    trailingIcon = {
                        if (categories.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    catOpen = !catOpen
                                    catQuery = null
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    Icons.Filled.ArrowDropDown,
                                    contentDescription = "Pilih kategori",
                                    tint = GrayText,
                                    modifier = Modifier.rotate(if (catOpen) 180f else 0f)
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (catOpen && catOptions.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DarkSurface,
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp)
                    ) {
                        LazyColumn {
                            items(catOptions, key = { it.first }) { (name, ic) ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            category = name
                                            catOpen = false
                                            catQuery = null
                                            error = null
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    if (ic.isBlank()) {
                                        LetterAvatar(
                                            name.trim().take(1).uppercase().ifBlank { "?" },
                                            size = 24.dp,
                                            fontSize = 12.sp
                                        )
                                    } else {
                                        Text(ic, fontSize = 14.sp)
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        name,
                                        fontSize = 13.sp,
                                        color = White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = {
                        if (it.length <= 15 && it.all { ch -> ch.isDigit() }) {
                            amountStr = it
                            error = null
                        }
                    },
                    label = { Text("Nominal (Rp)", fontSize = 12.sp, color = GrayText) },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 13.sp, color = White),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { if (!saving) submit() }
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = {
                        note = it
                        error = null
                    },
                    label = { Text("Catatan", fontSize = 12.sp, color = GrayText) },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 13.sp, color = White),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = { if (!saving) submit() }
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dt.dayOfMonth.toString() + " " +
                        MONTH_NAMES[dt.monthValue - 1] + " " + dt.year + " " + timeLabel(dt),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tanggal & Jam", fontSize = 12.sp, color = GrayText) },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 13.sp, color = White),
                    trailingIcon = {
                        IconButton(
                            onClick = { showDateTimePick = true },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                IconCalendar,
                                contentDescription = "Pilih tanggal dan jam",
                                tint = GrayText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (accounts.isNotEmpty()) {
                    OutlinedTextField(
                        value = account,
                        onValueChange = {
                            account = it
                            error = null
                        },
                        label = { Text("Bank / Akun", fontSize = 12.sp, color = GrayText) },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 13.sp, color = White),
                        interactionSource = bankFieldInteraction,
                        trailingIcon = {
                            IconButton(
                                onClick = { bankOpen = !bankOpen },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    Icons.Filled.ArrowDropDown,
                                    contentDescription = "Pilih bank",
                                    tint = GrayText,
                                    modifier = Modifier.rotate(if (bankOpen) 180f else 0f)
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (bankOpen) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DarkSurface,
                            border = BorderStroke(1.dp, CardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 220.dp)
                        ) {
                            LazyColumn {
                                items(accounts, key = { it }) { b ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                account = b
                                                bankOpen = false
                                                error = null
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        LetterAvatar(
                                            b.trim().take(1).uppercase(),
                                            size = 24.dp,
                                            fontSize = 12.sp
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            b,
                                            fontSize = 13.sp,
                                            color = White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                        error = null
                    },
                    label = { Text("Keterangan", fontSize = 12.sp, color = GrayText) },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 13.sp, color = White),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = { if (!saving) submit() }
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                if (typeOptions.isNotEmpty()) {
                    OutlinedTextField(
                        value = type,
                        onValueChange = {
                            type = it
                            typeOpen = false
                            error = null
                        },
                        label = { Text("Tipe", fontSize = 12.sp, color = GrayText) },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 13.sp, color = White),
                        interactionSource = typeFieldInteraction,
                        trailingIcon = {
                            IconButton(
                                onClick = { typeOpen = !typeOpen },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    Icons.Filled.ArrowDropDown,
                                    contentDescription = "Pilih tipe",
                                    tint = GrayText,
                                    modifier = Modifier.rotate(if (typeOpen) 180f else 0f)
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (typeOpen) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DarkSurface,
                            border = BorderStroke(1.dp, CardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 220.dp)
                        ) {
                            LazyColumn {
                                items(typeOptions, key = { it }) { t ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                type = t
                                                typeOpen = false
                                                error = null
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            t,
                                            fontSize = 13.sp,
                                            color = White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = type,
                        onValueChange = {
                            type = it
                            error = null
                        },
                        label = { Text("Tipe", fontSize = 12.sp, color = GrayText) },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 13.sp, color = White),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (error != null) {
                    Text(
                        error!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !saving,
                onClick = { submit() }
            ) {
                Text(
                    if (saving) "Menyimpan…" else "Simpan",
                    color = RedAmount
                )
            }
        },
        dismissButton = {
            TextButton(
                enabled = !saving,
                onClick = onDismiss
            ) { Text("Batal") }
        }
    )

    if (showDateTimePick) {
        val today = LocalDate.now()
        val minDate = today.minusYears(3)
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = dt.toLocalDate().toUtcMillis(),
            initialDisplayedMonthMillis = dt.toLocalDate().toUtcMillis(),
            yearRange = IntRange(minDate.year, today.year + 2),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis >= minDate.toUtcMillis()
            }
        )
        var hourStr by remember { mutableStateOf("%02d".format(dt.hour)) }
        var minStr by remember { mutableStateOf("%02d".format(dt.minute)) }
        var timeErr by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showDateTimePick = false },
            title = {
                Text(
                    "Tanggal & Jam",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = White
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val h = hourStr.toIntOrNull()
                        val m = minStr.toIntOrNull()
                        if (h == null || m == null || h > 23 || m > 59) {
                            timeErr = true
                            return@TextButton
                        }
                        val d = pickerState.selectedDateMillis
                            ?.let { it.toLocalDateUtc() }
                            ?: dt.toLocalDate()
                        dt = d.atTime(h, m)
                        error = null
                        showDateTimePick = false
                    }
                ) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showDateTimePick = false }) { Text("Batal") }
            },
            text = {
                Column {
                    DatePicker(
                        state = pickerState,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = hourStr,
                            onValueChange = { v ->
                                hourStr = v.filter { c -> c.isDigit() }.take(2)
                                timeErr = false
                            },
                            label = { Text("Jam") },
                            singleLine = true,
                            isError = timeErr,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(12.dp))
                        OutlinedTextField(
                            value = minStr,
                            onValueChange = { v ->
                                minStr = v.filter { c -> c.isDigit() }.take(2)
                                timeErr = false
                            },
                            label = { Text("Menit") },
                            singleLine = true,
                            isError = timeErr,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        )
    }
}

@Composable
fun SettingsScreen(
    urlSaved: Boolean,
    tokenSaved: Boolean,
    allowBack: Boolean,
    onBack: () -> Unit,
    onSave: (String, String) -> String?,
    onClearCache: () -> Unit
) {
    var url by remember { mutableStateOf("") }
    var token by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val ctx = LocalContext.current
    val bioAvailable = remember { biometricAvailable(ctx) }
    var lockOn by remember { mutableStateOf(biometricEnabled(ctx)) }
    var method by remember { mutableStateOf(lockMethod(ctx)) }
    var pendingEnable by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = DarkBg,
        topBar = {
            CompactTopBar(
                onBack = if (allowBack) onBack else null,
                title = {
                    Text(
                        "Pengaturan",
                        color = White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            )
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "Koneksi Google Apps Script",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = White
            )
            ConfigStatusRow("URL", urlSaved)
            ConfigStatusRow("Token", tokenSaved)
            OutlinedTextField(
                value = url,
                onValueChange = {
                    url = it
                    error = null
                },
                label = { Text("URL", fontSize = 12.sp, color = GrayText) },
                placeholder = {
                    Text(
                        "https://script.google.com/macros/s/…/exec",
                        fontSize = 12.sp,
                        color = GrayText
                    )
                },
                singleLine = true,
                textStyle = TextStyle(fontSize = 13.sp, color = White),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = token,
                onValueChange = {
                    token = it
                    error = null
                },
                label = { Text("Token", fontSize = 12.sp, color = GrayText) },
                singleLine = true,
                textStyle = TextStyle(fontSize = 13.sp, color = White),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )
            if (error != null) {
                Text(
                    error!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp
                )
            }
            Button(
                onClick = {
                    val err = onSave(url.trim(), token.trim())
                    if (err != null) error = err
                },
                enabled = url.isNotBlank() || token.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simpan", fontSize = 13.sp)
            }
            Text(
                "Isi minimal satu kolom untuk menyimpan. Kolom yang dikosongkan tidak diubah. " +
                    "Nilai yang tersimpan tidak dapat dilihat kembali.",
                fontSize = 11.sp,
                color = GrayText
            )
            OutlinedButton(
                onClick = onClearCache,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = White),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Bersihkan Cache & Sinkron Ulang", fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = CardBorder)
            Text(
                "Kunci Aplikasi",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = White
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Aktifkan kunci aplikasi", fontSize = 13.sp, color = White)
                Spacer(modifier = Modifier.weight(1f))
                Switch(
                    checked = lockOn,
                    onCheckedChange = { want ->
                        when {
                            !want -> {
                                setBiometricEnabled(ctx, false)
                                lockOn = false
                            }
                            lockActive(ctx) -> {
                                setBiometricEnabled(ctx, true)
                                lockOn = true
                            }
                            else -> {
                                pendingEnable = true
                                showPinDialog = true
                            }
                        }
                    }
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Metode buka:", fontSize = 12.sp, color = GrayText)
                FilterChip(
                    selected = method == LOCK_METHOD_BIOMETRIC,
                    enabled = bioAvailable,
                    onClick = {
                        method = LOCK_METHOD_BIOMETRIC
                        setLockMethod(ctx, LOCK_METHOD_BIOMETRIC)
                    },
                    label = { Text("Sidik jari", fontSize = 12.sp) }
                )
                FilterChip(
                    selected = method == LOCK_METHOD_PIN,
                    onClick = {
                        if (savedPin(ctx) != null) {
                            method = LOCK_METHOD_PIN
                            setLockMethod(ctx, LOCK_METHOD_PIN)
                        } else {
                            showPinDialog = true
                        }
                    },
                    label = { Text("PIN", fontSize = 12.sp) }
                )
            }
            if (method == LOCK_METHOD_PIN && savedPin(ctx) != null) {
                OutlinedButton(
                    onClick = { showPinDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RedPrimary)
                ) {
                    Text("Ubah PIN", fontSize = 13.sp)
                }
            }
        }
    }
    if (showPinDialog) {
        PinSetupDialog(
            onDismiss = {
                showPinDialog = false
                pendingEnable = false
            },
            onSave = { pin ->
                savePin(ctx, pin)
                setLockMethod(ctx, LOCK_METHOD_PIN)
                if (pendingEnable) {
                    setBiometricEnabled(ctx, true)
                    lockOn = true
                    pendingEnable = false
                }
                method = LOCK_METHOD_PIN
                showPinDialog = false
            }
        )
    }
}

@Composable
fun ConfigStatusRow(label: String, saved: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 12.sp, color = GrayText)
        Spacer(modifier = Modifier.weight(1f))
        Text(
            if (saved) "tersimpan" else "belum diatur",
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = if (saved) RedOnContainer else GrayText
        )
    }
}

@Composable
fun PinSetupDialog(onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Atur PIN") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "PIN terdiri dari 4–6 angka dan dipakai untuk membuka aplikasi.",
                    fontSize = 12.sp,
                    color = GrayText
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        if (it.length <= 6 && it.all { ch -> ch.isDigit() }) {
                            pin = it
                            error = null
                        }
                    },
                    label = { Text("PIN baru", fontSize = 12.sp, color = GrayText) },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 14.sp, color = White),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                )
                OutlinedTextField(
                    value = confirm,
                    onValueChange = {
                        if (it.length <= 6 && it.all { ch -> ch.isDigit() }) {
                            confirm = it
                            error = null
                        }
                    },
                    label = { Text("Konfirmasi PIN", fontSize = 12.sp, color = GrayText) },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 14.sp, color = White),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                )
                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    when {
                        pin.length < 4 -> error = "PIN minimal 4 angka"
                        pin != confirm -> error = "Konfirmasi PIN tidak sama"
                        else -> onSave(pin)
                    }
                }
            ) { Text("Simpan", color = RedAmount) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
