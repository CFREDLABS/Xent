@file:OptIn(ExperimentalMaterial3Api::class)

package app.xent.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

@Composable
fun XentApp(vm: XentViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    when (val s = state) {
        UiState.Loading -> Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        UiState.NoPlan -> SetupScreen(
            first = true,
            initialCurrency = "\$",
            onStart = vm::startPlan,
            onCancel = null
        )
        is UiState.Ready -> MainScaffold(s, vm)
    }
}

@Composable
private fun MainScaffold(s: UiState.Ready, vm: XentViewModel) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var newPlan by rememberSaveable { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val sym = s.plan.currency

    if (newPlan) {
        BackHandler { newPlan = false }
        SetupScreen(
            first = false,
            initialCurrency = sym,
            onStart = { cents, days, cur ->
                vm.startPlan(cents, days, cur)
                newPlan = false
                tab = 0
            },
            onCancel = { newPlan = false }
        )
    } else {
        val onAdd: (Long, String) -> Unit = { cents, note ->
            val t = s.pacing.today
            vm.addExpense(cents, note)
            if (t != null) {
                val spent = t.spentCents + cents
                val msg = when (statusOf(spent, t.limitCents)) {
                    Status.OVER -> "Over today's limit by ${money(spent - t.limitCents, sym)}"
                    Status.WARN -> "Careful: ${money(t.limitCents - spent, sym)} left today"
                    Status.OK -> null
                }
                if (msg != null) {
                    scope.launch {
                        snackbar.currentSnackbarData?.dismiss()
                        snackbar.showSnackbar(msg)
                    }
                }
            }
        }

        val tabs: List<Triple<String, ImageVector, Int>> = listOf(
            Triple("Today", Icons.Default.Home, 0),
            Triple("History", Icons.AutoMirrored.Filled.List, 1),
            Triple("Plan", Icons.Default.Settings, 2)
        )

        Scaffold(
            snackbarHost = { SnackbarHost(snackbar) },
            bottomBar = {
                NavigationBar {
                    tabs.forEach { (label, icon, i) ->
                        NavigationBarItem(
                            selected = tab == i,
                            onClick = { tab = i },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { pad ->
            Box(Modifier.padding(pad).fillMaxSize()) {
                when (tab) {
                    0 -> TodayScreen(s, onAdd = onAdd, onDelete = vm::deleteExpense)
                    1 -> HistoryScreen(s)
                    else -> PlanScreen(s, onNewPlan = { newPlan = true })
                }
            }
        }
    }
}
