package com.kmtech.spacetidy.setup.tour

import com.kmtech.spacetidy.R
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.compose.tour.GuidedTour
import com.kmtech.spacetidy.common.compose.tour.TourDefinition
import com.kmtech.spacetidy.common.compose.tour.TourId
import com.kmtech.spacetidy.common.compose.tour.TourStep

object SetupTour : GuidedTour {

    override val id: TourId = TourId("tour.setup")

    fun definition(): TourDefinition = TourDefinition(
        id = id,
        clickProtection = true,
        steps = listOf(
            TourStep(
                stepId = "intro",
                targetId = null,
                body = R.string.tour_setup_intro_body.toCaString(),
            ),
        ),
    )
}
