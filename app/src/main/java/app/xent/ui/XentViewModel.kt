package app.xent.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.xent.data.Expense
import app.xent.data.Plan
import app.xent.data.PlanStore
import app.xent.data.XentDb
import app.xent.logic.Pacing
import app.xent.logic.computePacing
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

sealed interface UiState {
    object Loading : UiState
    object NoPlan : UiState
    data class Ready(
        val plan: Plan,
        val pacing: Pacing,
        val expenses: List<Expense>,
        val todayEpoch: Long
    ) : UiState
}

class XentViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = XentDb.get(app).expenses()
    private val store = PlanStore(app)

    // Re-checks the date so the day rolls over even if the app stays open.
    private val todayFlow = flow {
        while (true) {
            emit(LocalDate.now().toEpochDay())
            delay(30_000)
        }
    }.distinctUntilChanged()

    val state: StateFlow<UiState> = combine(store.plan, dao.observeAll(), todayFlow) { plan, expenses, today ->
        if (plan == null) UiState.NoPlan
        else UiState.Ready(plan, computePacing(plan, expenses, today), expenses, today)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    fun addExpense(cents: Long, note: String) {
        viewModelScope.launch {
            dao.insert(
                Expense(
                    amountCents = cents,
                    note = note,
                    epochDay = LocalDate.now().toEpochDay(),
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteExpense(e: Expense) {
        viewModelScope.launch { dao.delete(e) }
    }

    /** Starts a fresh plan today and clears previously recorded expenses. */
    fun startPlan(cents: Long, days: Int, currency: String) {
        viewModelScope.launch {
            val start = LocalDate.now().toEpochDay()
            dao.clear()
            store.save(Plan(cents, start, start + days - 1, currency))
        }
    }
}
