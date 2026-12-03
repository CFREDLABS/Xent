@file:OptIn(ExperimentalMaterial3Api::class)

package app.xent.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.xent.logic.DayStat
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val dayFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, MMM d")
private val fullFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy")

@Composable
fun HistoryScreen(s: UiState.Ready) {
    val sym = s.plan.currency
    val days = s.pacing.history.asReversed()
    val within = days.count { it.spentCents <= it.limitCents }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("History", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                if (days.isNotEmpty()) {
                    Text(
                        "$within of ${days.size} days within the limit",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        items(days, key = { it.epochDay }) { d -> DayRow(d, sym) }
    }
}

@Composable
private fun DayRow(d: DayStat, sym: String) {
    val status = statusOf(d.spentCents, d.limitCents)
    val date = LocalDate.ofEpochDay(d.epochDay).format(dayFmt)
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(date, fontWeight = FontWeight.SemiBold)
                Text(
                    money(d.spentCents, sym),
                    color = status.color(),
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { if (d.limitCents <= 0) 1f else (d.spentCents.toFloat() / d.limitCents).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                color = status.color(),
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Limit ${money(d.limitCents, sym)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun PlanScreen(s: UiState.Ready, onNewPlan: () -> Unit) {
    val sym = s.plan.currency
    val p = s.plan
    val start = LocalDate.ofEpochDay(p.startDay).format(fullFmt)
    val end = LocalDate.ofEpochDay(p.endDay).format(fullFmt)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Plan", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Starting amount", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(money(p.startCents, sym), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("From $start to $end", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${s.pacing.daysLeft} days left · ${money(s.pacing.remainingCents, sym)} remaining")
            }
        }

        Button(
            onClick = onNewPlan,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text("Start a new plan")
        }
    }
}

@Composable
fun SetupScreen(
    first: Boolean,
    initialCurrency: String,
    onStart: (Long, Int, String) -> Unit,
    onCancel: (() -> Unit)?
) {
    var moneyText by rememberSaveable { mutableStateOf("") }
    var daysText by rememberSaveable { mutableStateOf("") }
    var currency by rememberSaveable { mutableStateOf(initialCurrency) }

    val cents = parseCents(moneyText)
    val d = daysText.toIntOrNull()
    val valid = cents != null && cents > 0 && d != null && d > 0

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            if (first) "Set up your plan" else "New plan",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            "How much money do you have, and how many days must it last?",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = moneyText,
            onValueChange = { moneyText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
            label = { Text("Money you have") },
            prefix = { Text(currency) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = daysText,
            onValueChange = { daysText = it.filter { c -> c.isDigit() } },
            label = { Text("Number of days") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text("Currency", fontWeight = FontWeight.SemiBold)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("\$", "€", "£", "¥", "₦", "₹", "R").forEach { c ->
                FilterChip(selected = currency == c, onClick = { currency = c }, label = { Text(c) })
            }
        }

        if (valid) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("About", color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(
                        "${money(cents!! / d!!, currency)} per day",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        Button(
            onClick = { if (valid) onStart(cents!!, d!!, currency) },
            enabled = valid,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(if (first) "Get started" else "Start new plan")
        }
        if (onCancel != null) {
            TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) { Text("Cancel") }
        }
    }
}
