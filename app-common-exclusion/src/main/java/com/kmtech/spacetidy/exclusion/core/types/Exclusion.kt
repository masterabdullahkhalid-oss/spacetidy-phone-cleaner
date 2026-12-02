package com.kmtech.spacetidy.exclusion.core.types

import com.kmtech.spacetidy.common.ca.CaString
import com.kmtech.spacetidy.common.files.APath
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable(with = ExclusionSerializer::class)
sealed interface Exclusion {
    val id: ExclusionId

    val tags: Set<Tag>

    val label: CaString

    @Serializable
    enum class Tag {
        @SerialName("GENERAL") GENERAL,
        @SerialName("CORPSEFINDER") CORPSEFINDER,
        @SerialName("SYSTEMCLEANER") SYSTEMCLEANER,
        @SerialName("APPCLEANER") APPCLEANER,
        @SerialName("DEDUPLICATOR") DEDUPLICATOR,
        @SerialName("SQUEEZER") SQUEEZER,
        @SerialName("SWIPER") SWIPER,
    }

    interface Pkg : Exclusion {
        suspend fun match(candidate: com.kmtech.spacetidy.common.pkgs.Pkg.Id): Boolean
    }

    interface Path : Exclusion {
        suspend fun match(candidate: APath): Boolean
    }

}
