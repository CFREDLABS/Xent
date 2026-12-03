package app.xent.logic

import app.xent.data.Expense
import app.xent.data.Plan

data class DayStat(val epochDay: Long, val limitCents: Long, val spentCents: Long) {
    val leftCents: Long get() = limitCents - spentCents
}

data class Pacing(
    val today: DayStat?,
    val remainingCents: Long,
    val daysLeft: Long,
    val finished: Boolean,
    val history: List<DayStat>,
    val tomorrowCents: Long?
)

/**
 * Each day's limit = money left at the start of that day / days left (including that day).
 * Unspent money rolls forward and overspending lowers later days, so it self-corrects.
 * All amounts are in cents.
 */
fun computePacing(plan: Plan, expenses: List<Expense>, todayEpoch: Long): Pacing {
    val byDay = expenses.groupBy { it.epochDay }
        .mapValues { (_, list) -> list.sumOf { it.amountCents } }

    val effectiveToday = maxOf(todayEpoch, plan.startDay)
    val finished = effectiveToday > plan.endDay
    val lastDay = minOf(effectiveToday, plan.endDay)

    var running = plan.startCents
    val history = ArrayList<DayStat>()
    var day = plan.startDay
    while (day <= lastDay) {
        val daysLeftThatDay = plan.endDay - day + 1
        val limit = maxOf(0L, running) / daysLeftThatDay
        val spent = byDay[day] ?: 0L
        history.add(DayStat(day, limit, spent))
        running -= spent
        day++
    }

    val daysLeft = if (finished) 0L else plan.endDay - effectiveToday + 1
    val daysAfterToday = daysLeft - 1
    val tomorrow = if (!finished && daysAfterToday > 0) maxOf(0L, running) / daysAfterToday else null

    return Pacing(
        today = if (finished) null else history.lastOrNull(),
        remainingCents = running,
        daysLeft = daysLeft,
        finished = finished,
        history = history,
        tomorrowCents = tomorrow
    )
}
