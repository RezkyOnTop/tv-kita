package id.rezky.tvkita

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.rezky.tvkita.data.Channel
import id.rezky.tvkita.data.ChannelRepository
import id.rezky.tvkita.data.FavoritesStore
import id.rezky.tvkita.ui.HomeScreen
import id.rezky.tvkita.ui.HomeViewModel
import id.rezky.tvkita.ui.theme.TvKitaTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

private const val PREFS_NAME = "tvkita"
private const val KEY_CACHE = "channels_cache"
private const val KEY_FAVORITES = "favorites"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TvKitaTheme {
                TvKitaRoot()
            }
        }
    }
}

@Composable
private fun TvKitaRoot() {
    val context = LocalContext.current
    val prefs = remember {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    val favoritesStore = remember { prefsFavoritesStore(prefs) }
    val repository = remember { createRepository(context.applicationContext, prefs) }

    val homeViewModel: HomeViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeViewModel(
                    initial = { repository.loadInitial() },
                    favorites = favoritesStore,
                    refresher = { repository.refresh() }
                ) as T
            }
        }
    )

    val state by homeViewModel.state.collectAsStateWithLifecycle()

    var selected by remember { mutableStateOf<Channel?>(null) }

    LaunchedEffect(Unit) {
        homeViewModel.refresh()
    }

    val current = selected
    if (current == null) {
        HomeScreen(
            state = state,
            onChannelClick = { selected = it },
            onToggleFavorite = homeViewModel::toggleFavorite,
            onSettings = { }
        )
    } else {
        BackHandler { selected = null }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Memutar ${current.name}",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 24.sp
            )
        }
    }
}

private fun prefsFavoritesStore(prefs: android.content.SharedPreferences): FavoritesStore =
    object : FavoritesStore {
        override fun get(): Set<String> =
            prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()

        override fun set(ids: Set<String>) {
            prefs.edit().putStringSet(KEY_FAVORITES, ids).apply()
        }
    }

private fun createRepository(
    context: Context,
    prefs: android.content.SharedPreferences
): ChannelRepository {
    val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    return ChannelRepository(
        bundledLoader = {
            context.assets.open("channels.json").bufferedReader().use { it.readText() }
        },
        cacheGet = { prefs.getString(KEY_CACHE, null) },
        cachePut = { prefs.edit().putString(KEY_CACHE, it).apply() },
        fetcher = { url ->
            withContext(Dispatchers.IO) {
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "TVKita/1.0")
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IllegalStateException("HTTP ${response.code} for $url")
                    }
                    response.body?.string() ?: ""
                }
            }
        }
    )
}
