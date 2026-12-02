package com.kmtech.spacetidy.exclusion.ui

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.kmtech.spacetidy.common.navigation.NavigationEntry
import com.kmtech.spacetidy.exclusion.ui.editor.path.PathExclusionEditorScreenHost
import com.kmtech.spacetidy.exclusion.ui.editor.pkg.PkgExclusionEditorScreenHost
import com.kmtech.spacetidy.exclusion.ui.editor.segment.SegmentExclusionEditorScreenHost
import com.kmtech.spacetidy.exclusion.ui.list.ExclusionListScreenHost
import javax.inject.Inject

class ExclusionNavigation @Inject constructor() : NavigationEntry {

    override fun EntryProviderScope<NavKey>.setup() {
        entry<ExclusionsListRoute> { ExclusionListScreenHost() }
        entry<PathExclusionEditorRoute> { route -> PathExclusionEditorScreenHost(route = route) }
        entry<PkgExclusionEditorRoute> { route -> PkgExclusionEditorScreenHost(route = route) }
        entry<SegmentExclusionEditorRoute> { route -> SegmentExclusionEditorScreenHost(route = route) }
    }
}
