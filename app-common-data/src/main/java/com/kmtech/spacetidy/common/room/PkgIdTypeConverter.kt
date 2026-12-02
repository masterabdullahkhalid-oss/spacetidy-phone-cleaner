package com.kmtech.spacetidy.common.room

import androidx.room.TypeConverter
import com.kmtech.spacetidy.common.pkgs.Pkg
import com.kmtech.spacetidy.common.pkgs.toPkgId

class PkgIdTypeConverter {
    @TypeConverter
    fun from(value: Pkg.Id): String = value.name

    @TypeConverter
    fun to(value: String): Pkg.Id = value.toPkgId()
}