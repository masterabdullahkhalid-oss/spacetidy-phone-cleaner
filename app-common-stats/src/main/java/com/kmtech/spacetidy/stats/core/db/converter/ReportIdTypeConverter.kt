package com.kmtech.spacetidy.stats.core.db.converter

import androidx.room.TypeConverter
import com.kmtech.spacetidy.stats.core.ReportId
import java.util.UUID

class ReportIdTypeConverter {
    @TypeConverter
    fun from(value: ReportId): String = value.toString()

    @TypeConverter
    fun to(value: String): ReportId = UUID.fromString(value)
}