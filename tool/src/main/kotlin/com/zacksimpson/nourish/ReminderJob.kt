package com.zacksimpson.nourish

import android.util.Log
import com.thelightphone.sdk.LightAlert
import com.thelightphone.sdk.LightJob
import com.thelightphone.sdk.LightJobHandler
import com.thelightphone.sdk.LightJobResult
import com.thelightphone.sdk.LightWork
import com.thelightphone.sdk.SealedLightContext
import com.zacksimpson.nourish.data.AppDataStore
import com.zacksimpson.nourish.data.ReminderPlanner
import com.zacksimpson.nourish.data.ReminderPrefs
import java.lang.ref.WeakReference
import java.time.ZoneId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first

private const val TAG = "ReminderJob"

const val REMINDER_JOB_KEY = "daily-reminder"

/** schedules or cancels the reminder to match the settings and the log, safe to run any time */
suspend fun syncReminder(ctx: SealedLightContext) {
    val notifications = ctx.notifications
    val settings = ReminderPrefs(ctx.dataStore).settings.first()
    // an unreadable log still gets its reminder
    val logged = runCatching {
        AppDataStore.nourishRepository(ctx.dataStore).appData.first().entries.keys
    }.getOrDefault(emptySet())

    val at = if (notifications.canPostNotifications()) {
        ReminderPlanner.nextAt(settings, logged, System.currentTimeMillis(), ZoneId.systemDefault())
    } else {
        null
    }

    if (at == null) {
        notifications.cancel(ReminderPlanner.ALERT_ID)
    } else {
        notifications.schedule(ReminderPlanner.ALERT_ID, at, ReminderPlanner.TITLE, ReminderPlanner.TEXT)
    }
}

@LightJob(REMINDER_JOB_KEY)
val reminderJob: LightJobHandler = { ctx, _ ->
    try {
        syncReminder(ctx)
        LightJobResult.Success(outputFilePath = null, message = null)
    } catch (e: Exception) {
        Log.e(TAG, "couldn't update the reminder, will retry", e)
        LightJobResult.Retry
    }
}

/** asks for the job above to run. the main screen hands over its context on every visit. */
object ReminderSync {
    private var ctxRef = WeakReference<SealedLightContext>(null)

    fun attach(ctx: SealedLightContext) {
        ctxRef = WeakReference(ctx)
        requestNow()
    }

    fun requestNow() {
        ctxRef.get()?.let { LightWork.enqueue(it, REMINDER_JOB_KEY) }
    }
}

/** the reminder that just went off, held until the main screen is showing */
object ReminderInbox {
    val pending = MutableStateFlow<LightAlert?>(null)
}
