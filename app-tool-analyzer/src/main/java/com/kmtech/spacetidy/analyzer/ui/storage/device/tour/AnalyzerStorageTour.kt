package com.kmtech.spacetidy.analyzer.ui.storage.device.tour

import com.kmtech.spacetidy.analyzer.R
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.compose.tour.GuidedTour
import com.kmtech.spacetidy.common.compose.tour.TourDefinition
import com.kmtech.spacetidy.common.compose.tour.TourId
import com.kmtech.spacetidy.common.compose.tour.TourStep

object AnalyzerStorageTour : GuidedTour {

    override val id: TourId = TourId("tour.analyzer.storage")

    const val STORAGE_CARD_TARGET = "analyzer.storageCard"

    /**
     * The leading "intro" step is centerless — it frames what the Analyzer is (a storage breakdown,
     * not a one-tap cleaner) before the second step anchors the first storage card to teach the
     * drill-down. The storage card is the only anchored target; a first-time scan always produces at
     * least one storage row, so it's a safe always-present step-1-after-intro anchor.
     */
    fun definition(): TourDefinition = TourDefinition(
        id = id,
        clickProtection = true,
        steps = listOf(
            TourStep(
                stepId = "intro",
                targetId = null,
                body = R.string.tour_analyzer_intro_body.toCaString(),
            ),
            TourStep(
                stepId = "storage",
                targetId = STORAGE_CARD_TARGET,
                body = R.string.tour_analyzer_storage_body.toCaString(),
            ),
        ),
    )
}
