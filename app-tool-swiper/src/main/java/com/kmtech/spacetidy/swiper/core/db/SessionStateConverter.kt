package com.kmtech.spacetidy.swiper.core.db

import androidx.room.TypeConverter
import com.kmtech.spacetidy.swiper.core.SessionState

class SessionStateConverter {
    @TypeConverter
    fun fromValue(value: String): SessionState = SessionState.valueOf(value)

    @TypeConverter
    fun toValue(state: SessionState): String = state.name
}
