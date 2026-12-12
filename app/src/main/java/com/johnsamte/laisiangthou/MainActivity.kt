package com.johnsamte.laisiangthou

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.johnsamte.laisiangthou.data.local.BibleDatabase
import com.johnsamte.laisiangthou.data.model.SearchTarget
import com.johnsamte.laisiangthou.notification.DailyVerseScheduler
import com.johnsamte.laisiangthou.ui.home.HomeScreen
import com.johnsamte.laisiangthou.ui.home.SearchScreen
import com.johnsamte.laisiangthou.ui.theme.LaisiangthouTheme

import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

class MainActivity : ComponentActivity() {

    private var currentIntentState by mutableStateOf<Intent?>(null)

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            com.johnsamte.laisiangthou.notification.DailyVerseReceiver.createNotificationChannel(this)
            DailyVerseScheduler.scheduleDailyNotification(this)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Create notification channel & schedule daily verse notification at 8:40 AM
        com.johnsamte.laisiangthou.notification.DailyVerseReceiver.createNotificationChannel(this)
        DailyVerseScheduler.scheduleDailyNotification(this)

        // Request notification permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        currentIntentState = intent

        setContent {
            LaisiangthouTheme {
                var showSearchScreen by rememberSaveable {
                    mutableStateOf(false)
                }

                var searchTarget by remember {
                    mutableStateOf<SearchTarget?>(null)
                }

                LaunchedEffect(currentIntentState) {
                    val target = parseNotificationTarget(currentIntentState)
                    if (target != null) {
                        searchTarget = target
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (showSearchScreen) {
                        SearchScreen(
                            onBackClick = {
                                showSearchScreen = false
                            },
                            onVerseClick = { book, chapter, verse ->
                                searchTarget = SearchTarget(
                                    book = book,
                                    chapter = chapter,
                                    verse = verse
                                )
                                showSearchScreen = false
                            }
                        )
                    } else {
                        HomeScreen(
                            onBookClick = {},
                            onVerseClick = { _, _, _ -> },
                            onSearchClick = {
                                showSearchScreen = true
                            },
                            searchTarget = searchTarget,
                            onSearchTargetHandled = {
                                searchTarget = null
                                currentIntentState = null
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        currentIntentState = intent
    }

    private suspend fun parseNotificationTarget(intent: Intent?): SearchTarget? {
        if (intent == null) return null
        val bookId = intent.getIntExtra("book_id", -1)
        val chapter = intent.getIntExtra("chapter", -1)
        val verse = intent.getIntExtra("verse", -1)

        if (bookId != -1 && chapter != -1 && verse != -1) {
            val db = BibleDatabase.getDatabase(applicationContext)
            val book = db.bibleDao().getBookById(bookId)
            if (book != null) {
                return SearchTarget(book = book, chapter = chapter, verse = verse)
            }
        }
        return null
    }
}
