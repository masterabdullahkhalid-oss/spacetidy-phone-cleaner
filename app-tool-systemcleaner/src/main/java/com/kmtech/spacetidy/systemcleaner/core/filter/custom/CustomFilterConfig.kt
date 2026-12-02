package com.kmtech.spacetidy.systemcleaner.core.filter.custom

import android.os.Parcelable
import com.kmtech.spacetidy.common.areas.DataArea
import com.kmtech.spacetidy.common.files.FileType
import com.kmtech.spacetidy.common.serialization.DurationSerializer
import com.kmtech.spacetidy.common.serialization.InstantSerializer
import com.kmtech.spacetidy.common.serialization.RegexSerializer
import com.kmtech.spacetidy.common.sieve.NameCriterium
import com.kmtech.spacetidy.common.sieve.SegmentCriterium
import com.kmtech.spacetidy.systemcleaner.core.filter.FilterIdentifier
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Duration
import java.time.Instant

@Serializable
@Parcelize
data class CustomFilterConfig(
    @SerialName("configVersion") val configVersion: Long = 6L,
    @SerialName("id") val identifier: FilterIdentifier,
    @SerialName("createdAt") @Serializable(with = InstantSerializer::class) val createdAt: Instant = Instant.now(),
    @SerialName("modifiedAt") @Serializable(with = InstantSerializer::class) val modifiedAt: Instant = Instant.now(),
    @SerialName("label") val label: String,
    @SerialName("areas") val areas: Set<DataArea.Type>? = null,
    @SerialName("fileTypes") val fileTypes: Set<FileType>? = null,
    @SerialName("pathCriteria") val pathCriteria: Set<SegmentCriterium>? = null,
    @SerialName("pathExclusionCriteria") val exclusionCriteria: Set<SegmentCriterium>? = null,
    @SerialName("nameCriteria") val nameCriteria: Set<NameCriterium>? = null,
    @SerialName("sizeMin") val sizeMinimum: Long? = null,
    @SerialName("sizeMax") val sizeMaximum: Long? = null,
    @SerialName("ageMin") @Serializable(with = DurationSerializer::class) val ageMinimum: Duration? = null,
    @SerialName("ageMax") @Serializable(with = DurationSerializer::class) val ageMaximum: Duration? = null,
    @SerialName("pathRegexes") val pathRegexes: Set<@Serializable(with = RegexSerializer::class) Regex>? = null,
) : Parcelable {
    val isUnderdefined: Boolean
        get() = pathCriteria.isNullOrEmpty() && nameCriteria.isNullOrEmpty()

    val isDefault: Boolean
        get() = this == CustomFilterConfig(
            identifier = identifier,
            createdAt = createdAt,
            modifiedAt = modifiedAt,
            label = "",
        )
}
