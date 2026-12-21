package com.zacksimpson.nourish

import com.thelightphone.sdk.LightJob
import com.thelightphone.sdk.LightJobHandler
import com.thelightphone.sdk.LightJobResult
import com.zacksimpson.nourish.data.AppDataStore
import com.zacksimpson.nourish.data.DataCorruptionException
import com.zacksimpson.nourish.data.buildCsv
import com.zacksimpson.nourish.data.todayDateString
import kotlinx.coroutines.flow.first

// the job key and the folder name have to match
const val EXPORT_JOB_KEY = "export"

private const val FILE_PREFIX = "nourish-log-"
private const val FILE_SUFFIX = ".csv"

@LightJob(EXPORT_JOB_KEY)
val exportJob: LightJobHandler = { ctx, _ ->
    try {
        val data = AppDataStore.nourishRepository(ctx.dataStore).appData.first()
        val name = "$FILE_PREFIX${todayDateString()}$FILE_SUFFIX"
        ctx.fileShare.writeBytes("$EXPORT_JOB_KEY/$name", buildCsv(data).toByteArray(Charsets.UTF_8))

        ctx.fileShare.list(EXPORT_JOB_KEY)
            .filter { it.isFile && it.name != name && it.name.startsWith(FILE_PREFIX) && it.name.endsWith(FILE_SUFFIX) }
            .forEach { ctx.fileShare.delete("$EXPORT_JOB_KEY/${it.name}") }

        LightJobResult.Success(outputFilePath = name, message = "Exported $name")
    } catch (e: DataCorruptionException) {
        LightJobResult.Error("Your saved log could not be read, so nothing was exported. Your data was not changed.")
    }
}
