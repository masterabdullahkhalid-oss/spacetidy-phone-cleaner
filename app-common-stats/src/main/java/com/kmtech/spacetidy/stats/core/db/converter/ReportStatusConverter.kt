package com.kmtech.spacetidy.stats.core.db.converter

import androidx.room.TypeConverter
import com.kmtech.spacetidy.stats.core.Report

class ReportStatusConverter {
    @TypeConverter
    fun from(value: Report.Status): String = value.name

    @TypeConverter
    fun to(value: String): Report.Status = Report.Status.valueOf(value)
}