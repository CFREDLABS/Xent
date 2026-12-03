package app.xent.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.planStore: DataStore<Preferences> by preferencesDataStore(name = "xent_plan")

/** The money plan: how much you start with and the first/last day it must last. */
data class Plan(
    val startCents: Long,
    val startDay: Long,
    val endDay: Long,
    val currency: String
)

class PlanStore(private val context: Context) {
    private val kStart = longPreferencesKey("start_cents")
    private val kStartDay = longPreferencesKey("start_day")
    private val kEndDay = longPreferencesKey("end_day")
    private val kCurrency = stringPreferencesKey("currency")

    val plan: Flow<Plan?> = context.planStore.data.map { p ->
        val start = p[kStart]
        val startDay = p[kStartDay]
        val endDay = p[kEndDay]
        if (start == null || startDay == null || endDay == null) null
        else Plan(start, startDay, endDay, p[kCurrency] ?: "\$")
    }

    suspend fun save(plan: Plan) {
        context.planStore.edit { p ->
            p[kStart] = plan.startCents
            p[kStartDay] = plan.startDay
            p[kEndDay] = plan.endDay
            p[kCurrency] = plan.currency
        }
    }
}
