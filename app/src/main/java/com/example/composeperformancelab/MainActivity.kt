package com.example.composeperformancelab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PerformanceLabScreen(
                        onRetainAndRecreate = {
                            // INTENTIONAL LEAK: retain this Activity, then recreate it.
                            ActivityLeakStore.retain(this)
                            recreate()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PerformanceLabScreen(
    onRetainAndRecreate: () -> Unit
) {
    var jankEnabled by remember { mutableStateOf(false) }
    var leakCount by remember { mutableIntStateOf(ActivityLeakStore.retainedCount()) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Compose Performance Lab", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Two intentional problems: an Activity leak and slow list composition.",
            style = MaterialTheme.typography.bodyMedium
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("1. Activity memory leak", style = MaterialTheme.typography.titleMedium)
                Text("Retained Activity references: $leakCount")
                Button(
                    onClick = {
                        onRetainAndRecreate()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Leak this Activity + recreate")
                }
                Text(
                    "Tap several times. Each old Activity remains strongly referenced by a singleton.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f)) {
                    Text("2. Deliberate UI jank", style = MaterialTheme.typography.titleMedium)
                    Text("Adds a blocking delay while composing list rows.")
                }
                Switch(checked = jankEnabled, onCheckedChange = { jankEnabled = it })
            }
        }

        Text(
            if (jankEnabled) "JANK IS ON — scroll the list slowly and quickly."
            else "Turn jank on, then scroll the list below.",
            color = if (jankEnabled) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
        )

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items((1..300).toList(), key = { it }) { number ->
                TransactionRow(number = number, introduceJank = jankEnabled)
            }
        }
    }
}

@Composable
private fun TransactionRow(number: Int, introduceJank: Boolean) {
    // INTENTIONAL UI PERFORMANCE BUG:
    // Composable functions should not block the main thread.
    // This sleep happens during composition and can cause missed frame deadlines.
    if (introduceJank) {
        Thread.sleep(28)
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Transaction #$number", style = MaterialTheme.typography.bodyLarge)
                Text("Everyday purchase", style = MaterialTheme.typography.bodySmall)
            }
            Text("-₹${number * 37}")
        }
    }
}
