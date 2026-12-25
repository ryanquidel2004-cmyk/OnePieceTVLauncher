package com.onepiece.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import coil.compose.rememberAsyncImagePainter
import java.text.SimpleDateFormat
import java.util.*

data class AppInfo(
    val label: String,
    val packageName: String,
    val icon: Drawable?,
    val isFavorite: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OnePieceLauncherTheme {
                HomeScreen()
            }
        }
    }
}

@Composable
fun OnePieceLauncherTheme(content: @Composable () -> Unit) {
    content()
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val apps by remember { mutableStateOf(getInstalledApps(context)) }
    val favorites = apps.filter { it.isFavorite }

    var currentTime by remember { mutableStateOf(getCurrentTime()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTime = getCurrentTime()
            kotlinx.coroutines.delay(1000)
        }
    }

    val isWifiConnected = remember { isWifiConnected(context) }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.background_sunny),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_onepiece),
                    contentDescription = "One Piece Logo",
                    modifier = Modifier.height(80.dp)
                )
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = currentTime, color = Color(0xFFD4AF37), fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text(text = if (isWifiConnected) "Wi-Fi Conectado" else "Sin Wi-Fi", color = Color.White, fontSize = 16.sp)
                    Text(text = "Android TV", color = Color.White, fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            LazyColumn {
                item { SectionTitle("Tripulación - Favoritos") }
                item { AppRow(apps = favorites.ifEmpty { apps.take(5) }, context = context) }

                item { SectionTitle("Grand Line - Aplicaciones") }
                item { AppRow(apps = apps, context = context) }

                item { SectionTitle("Tesoros - Películas y Series") }
                item {
                    AppRow(
                        apps = apps.filter {
                            it.label.contains("Netflix", true) ||
                            it.label.contains("YouTube", true) ||
                            it.label.contains("Disney", true) ||
                            it.label.contains("Prime", true) ||
                            it.label.contains("Crunchyroll", true)
                        },
                        context = context
                    )
                }

                item { SectionTitle("Wanted - Novedades") }
                item { AppRow(apps = apps.take(3), context = context) }

                item { SectionTitle("Den Den Mushi - Buscador") }
                item { SearchPlaceholder() }

                item { SectionTitle("Mapa - Categorías") }
                item { Text("Categorías de apps (implementar filtros adicionales)", color = Color.White) }

                item { SectionTitle("Configuración") }
                item { Text("Personalización de fondo, colores y favoritos mediante SharedPreferences", color = Color.White) }
            }
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        color = Color(0xFFD4AF37),
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
fun AppRow(apps: List<AppInfo>, context: Context) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(apps) { app ->
            AppIcon(app = app, context = context)
        }
    }
}

@Composable
fun AppIcon(app: AppInfo, context: Context) {
    var isFocused by remember { mutableStateOf(false) }
    val scale = if (isFocused) 1.2f else 1f

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(140.dp)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                launchApp(context, app.packageName)
            }
            .scale(scale)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isFocused) Color(0xFFD4AF37).copy(alpha = 0.4f) else Color.Transparent)
            .padding(8.dp)
    ) {
        if (app.icon != null) {
            Image(
                painter = rememberAsyncImagePainter(model = app.icon),
                contentDescription = app.label,
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        }
        Text(
            text = app.label,
            color = Color.White,
            fontSize = 14.sp,
            maxLines = 2
        )
        if (isFocused) {
            Text(
                text = "OK para abrir",
                color = Color(0xFFD4AF37),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun SearchPlaceholder() {
    Text(
        text = "Buscador: integra un TextField con el teclado del TV y filtra la lista de apps. Añade SpeechRecognizer para voz cuando esté disponible.",
        color = Color.White,
        modifier = Modifier.padding(16.dp)
    )
}

fun getInstalledApps(context: Context): List<AppInfo> {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
    }
    val resolveInfos = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
    return resolveInfos.mapNotNull { info ->
        val packageName = info.activityInfo.packageName
        if (packageName == context.packageName) null else {
            AppInfo(
                label = info.loadLabel(pm).toString(),
                packageName = packageName,
                icon = info.loadIcon(pm)
            )
        }
    }.sortedBy { it.label }
}

fun getCurrentTime(): String {
    val sdf = SimpleDateFormat("HH:mm | dd MMM", Locale.getDefault())
    return sdf.format(Date())
}

fun isWifiConnected(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = cm.activeNetwork ?: return false
    val capabilities = cm.getNetworkCapabilities(network) ?: return false
    return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
}

fun launchApp(context: Context, packageName: String) {
    val intent = context.packageManager.getLaunchIntentForPackage(packageName)
    intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    intent?.let { context.startActivity(it) }
}
