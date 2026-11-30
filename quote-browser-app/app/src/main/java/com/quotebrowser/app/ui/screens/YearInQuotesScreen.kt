package com.quotebrowser.app.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.quotebrowser.app.data.DatabaseManager
import com.quotebrowser.app.data.Quote
import com.quotebrowser.app.data.YearStats
import com.quotebrowser.app.ui.YearCardRenderer
import com.quotebrowser.app.ui.repoFor
import com.quotebrowser.app.ui.rememberCappedFlingBehavior
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.Month
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class YearData(
    val summary: YearStats.Summary,
    val distinctQuotes: Int,
    val favoritesAdded: Int,
    val topDbLabel: String?,
    val topDbViews: Int,
    val topQuote: Quote?,
    val topQuoteDbId: String?,
    val topQuoteViews: Int,
    val historyStartNote: String?
)

/**
 * v1.92: "Year in Quotes" — the year's reading recap from the view log
 * (history_views), favorites added, and the pure YearStats aggregation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YearInQuotesScreen(
    manager: DatabaseManager,
    onBack: () -> Unit,
    onOpenQuote: (String, Int) -> Unit
) {
    val context = LocalContext.current
    var years by remember { mutableStateOf<List<Int>>(emptyList()) }
    var selectedYear by remember { mutableStateOf<Int?>(null) }
    var data by remember { mutableStateOf<YearData?>(null) }
    var loaded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val ys = withContext(Dispatchers.IO) { manager.metaDb.metaDao().viewYears() }
        years = ys
        selectedYear = ys.firstOrNull() ?: LocalDate.now().year
    }

    LaunchedEffect(selectedYear) {
        val year = selectedYear ?: return@LaunchedEffect
        data = null
        loaded = false
        val zone = ZoneId.systemDefault()
        val start = LocalDate.of(year, 1, 1).atStartOfDay(zone)
            .toInstant().toEpochMilli()
        val end = LocalDate.of(year + 1, 1, 1).atStartOfDay(zone)
            .toInstant().toEpochMilli()
        data = withContext(Dispatchers.IO) {
            val dao = manager.metaDb.metaDao()
            val stamps = dao.viewTimestampsInRange(start, end)
            val summary = YearStats.summarize(stamps, zone)
            val byDb = dao.viewCountsByDbInRange(start, end)
            val top = dao.topViewedInRange(start, end)
            val topQuote = top?.let {
                runCatching { manager.repoFor(it.dbId).getQuote(it.number) }
                    .getOrNull()
            }
            val startNote = if (stamps.isNotEmpty() &&
                year == (years.minOrNull() ?: year)
            ) {
                val first = java.time.Instant.ofEpochMilli(stamps.first())
                    .atZone(zone).toLocalDate()
                if (first.month != Month.JANUARY) {
                    "Reading history starts " +
                        first.month.getDisplayName(TextStyle.FULL, Locale.getDefault()) +
                        " $year — earlier reading wasn't recorded."
                } else null
            } else null
            YearData(
                summary = summary,
                distinctQuotes = dao.distinctQuotesInRange(start, end),
                favoritesAdded = dao.favoritesAddedInRange(start, end),
                topDbLabel = byDb.firstOrNull()?.let { manager.shortLabel(it.dbId) },
                topDbViews = byDb.firstOrNull()?.c ?: 0,
                topQuote = topQuote,
                topQuoteDbId = top?.dbId,
                topQuoteViews = top?.c ?: 0,
                historyStartNote = startNote
            )
        }
        loaded = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Year in Quotes") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            flingBehavior = rememberCappedFlingBehavior(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (years.size > 1) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(years) { y ->
                            FilterChip(
                                selected = y == selectedYear,
                                onClick = { selectedYear = y },
                                label = { Text(y.toString()) }
                            )
                        }
                    }
                }
            }
            val d = data
            when {
                !loaded -> item { Text("Loading…") }
                d == null || d.summary.totalViews == 0 -> item {
                    Text(
                        "No reading recorded for ${selectedYear ?: ""} yet. " +
                            "Quotes you open will build your recap as you go.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                else -> {
                    d.historyStartNote?.let { note ->
                        item {
                            Text(
                                note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatCard(
                                Modifier.weight(1f),
                                d.summary.totalViews.toString(),
                                "quotes read"
                            )
                            StatCard(
                                Modifier.weight(1f),
                                d.distinctQuotes.toString(),
                                "different quotes"
                            )
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatCard(
                                Modifier.weight(1f),
                                d.summary.activeDays.toString(),
                                "reading days"
                            )
                            StatCard(
                                Modifier.weight(1f),
                                d.summary.longestStreak.toString(),
                                "longest streak (days)"
                            )
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatCard(
                                Modifier.weight(1f),
                                d.favoritesAdded.toString(),
                                "favorites added"
                            )
                            StatCard(
                                Modifier.weight(1f),
                                d.topDbLabel ?: "—",
                                "most-read database (${d.topDbViews} reads)"
                            )
                        }
                    }
                    item { MonthBars(d.summary.monthCounts) }
                    val q = d.topQuote
                    val qDb = d.topQuoteDbId
                    if (q != null && qDb != null) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenQuote(qDb, q.number) }
                            ) {
                                Column(Modifier.padding(16.dp)) {
                                    Text(
                                        "Your most-read quote — ${d.topQuoteViews} times",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        q.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 4,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Button(
                            onClick = {
                                val year = selectedYear ?: return@Button
                                val lines = listOf(
                                    d.summary.totalViews.toString() to "quotes read",
                                    d.distinctQuotes.toString() to "different quotes",
                                    d.summary.activeDays.toString() to "reading days",
                                    d.favoritesAdded.toString() to "favorites added",
                                    (d.topDbLabel ?: "—") to "most-read database"
                                )
                                Thread {
                                    try {
                                        val bmp = YearCardRenderer.render(year, lines)
                                        val dir = File(context.cacheDir, "year_cards")
                                            .apply { mkdirs() }
                                        val file = File(dir, "year-$year.png")
                                        FileOutputStream(file).use { out ->
                                            bmp.compress(
                                                android.graphics.Bitmap.CompressFormat.PNG,
                                                100, out
                                            )
                                        }
                                        val uri = FileProvider.getUriForFile(
                                            context,
                                            "com.quotebrowser.app.fileprovider",
                                            file
                                        )
                                        val send = Intent(Intent.ACTION_SEND).apply {
                                            type = "image/png"
                                            putExtra(Intent.EXTRA_STREAM, uri)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(
                                            Intent.createChooser(send, "Share your year")
                                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    } catch (e: Exception) {
                                        android.os.Handler(
                                            android.os.Looper.getMainLooper()
                                        ).post {
                                            Toast.makeText(
                                                context,
                                                "Couldn't share the recap card.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }.start()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Share my ${selectedYear ?: ""} recap card")
                        }
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                }
            }
        }
    }
}

@Composable
private fun StatCard(modifier: Modifier, value: String, label: String) {
    Card(modifier = modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium)
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MonthBars(monthCounts: List<Int>) {
    val max = (monthCounts.maxOrNull() ?: 0).coerceAtLeast(1)
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Reads by month", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                monthCounts.forEachIndexed { i, count ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .width(14.dp)
                                .height((4 + 76 * count / max).dp)
                                .background(
                                    MaterialTheme.colorScheme.primary,
                                    RoundedCornerShape(3.dp)
                                )
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "JFMAMJJASOND"[i].toString(),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}
