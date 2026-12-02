package com.kmtech.spacetidy.swiper.core.db

import androidx.room.TypeConverter
import com.kmtech.spacetidy.swiper.core.SortOrder

class SortOrderConverter {
    @TypeConverter
    fun fromValue(value: String): SortOrder = SortOrder.valueOf(value)

    @TypeConverter
    fun toValue(value: SortOrder): String = value.name
}
