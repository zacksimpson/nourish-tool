package com.zacksimpson.nourish

import com.thelightphone.sdk.EntryPoint
import com.thelightphone.sdk.LightAlert
import com.thelightphone.sdk.LightEntryPoint
import com.thelightphone.sdk.shared.LightServerData
import com.thelightphone.toolmanager.ClientLeafNode
import com.thelightphone.toolmanager.ClientToolManifest
import com.thelightphone.toolmanager.JobSpec
import kotlinx.coroutines.flow.StateFlow

/** no server features, so push handling stays the default. */
@EntryPoint
object ToolEntryPoint : LightEntryPoint {
    override suspend fun onToolCreate(serverData: StateFlow<LightServerData?>) {
        // nothing to do, the tool works offline
    }

    override suspend fun onAlert(alert: LightAlert): Boolean {
        // LightOS opens the tool for it, and the main screen clears it once it shows
        ReminderInbox.pending.value = alert
        return true
    }

    override fun getToolManagerManifest(): ClientToolManifest = ClientToolManifest(
        title = "Nourish",
        roots = listOf(
            ClientLeafNode(
                JobSpec(
                    "Export nutrition logs",
                    EXPORT_JOB_KEY,
                    headerText = "Export every daily entry as a CSV file.",
                    buttonText = "Export",
                ),
            ),
        ),
    )
}
