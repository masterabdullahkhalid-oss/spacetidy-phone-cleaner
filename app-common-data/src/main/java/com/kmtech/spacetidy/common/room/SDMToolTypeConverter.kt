package com.kmtech.spacetidy.common.room

import androidx.room.TypeConverter
import com.kmtech.spacetidy.main.core.SDMTool

class SDMToolTypeConverter {
    @TypeConverter
    fun from(value: SDMTool.Type): String = value.name

    @TypeConverter
    fun to(value: String): SDMTool.Type = SDMTool.Type.valueOf(value)
}