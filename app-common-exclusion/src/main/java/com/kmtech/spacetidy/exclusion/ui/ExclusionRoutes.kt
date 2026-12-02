package com.kmtech.spacetidy.exclusion.ui

import com.kmtech.spacetidy.common.navigation.NavigationDestination
import com.kmtech.spacetidy.exclusion.ui.editor.path.PathExclusionEditorOptions
import com.kmtech.spacetidy.exclusion.ui.editor.pkg.PkgExclusionEditorOptions
import com.kmtech.spacetidy.exclusion.ui.editor.segment.SegmentExclusionEditorOptions
import kotlinx.serialization.Serializable

@Serializable
data object ExclusionsListRoute : NavigationDestination

@Serializable
data class PathExclusionEditorRoute(
    val exclusionId: String? = null,
    val initial: PathExclusionEditorOptions? = null,
) : NavigationDestination

@Serializable
data class PkgExclusionEditorRoute(
    val exclusionId: String? = null,
    val initial: PkgExclusionEditorOptions? = null,
) : NavigationDestination

@Serializable
data class SegmentExclusionEditorRoute(
    val exclusionId: String? = null,
    val initial: SegmentExclusionEditorOptions? = null,
) : NavigationDestination
