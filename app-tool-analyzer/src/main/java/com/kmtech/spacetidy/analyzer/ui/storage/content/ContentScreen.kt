package com.kmtech.spacetidy.analyzer.ui.storage.content

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.twotone.ArrowBack
import androidx.compose.material.icons.automirrored.twotone.OpenInNew
import androidx.compose.material.icons.automirrored.twotone.ViewList
import androidx.compose.material.icons.twotone.AudioFile
import androidx.compose.material.icons.twotone.Close
import androidx.compose.material.icons.twotone.Delete
import androidx.compose.material.icons.twotone.Description
import androidx.compose.material.icons.twotone.Filter
import androidx.compose.material.icons.twotone.GridView
import androidx.compose.material.icons.twotone.Image
import androidx.compose.material.icons.twotone.MoreHoriz
import androidx.compose.material.icons.twotone.SelectAll
import androidx.compose.material.icons.twotone.SwipeRight
import androidx.compose.material.icons.twotone.Videocam
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.kmtech.spacetidy.common.compose.layout.SdmScaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kmtech.spacetidy.analyzer.R
import com.kmtech.spacetidy.analyzer.core.content.ContentItem
import com.kmtech.spacetidy.analyzer.core.storage.SystemStorageScanner
import com.kmtech.spacetidy.analyzer.core.storage.categories.MediaCategory
import com.kmtech.spacetidy.analyzer.ui.ContentRoute
import com.kmtech.spacetidy.analyzer.ui.storage.preview.previewContentItem
import com.kmtech.spacetidy.analyzer.ui.storage.preview.previewDeviceStorage
import com.kmtech.spacetidy.common.ByteFormatter
import com.kmtech.spacetidy.common.R as CommonR
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.coil.AppIconExtraSlot
import com.kmtech.spacetidy.common.compose.dialog.SdmConfirmDialog
import com.kmtech.spacetidy.common.compose.dialog.SdmDialogAction
import com.kmtech.spacetidy.common.compose.icons.SdmIcons
import com.kmtech.spacetidy.common.compose.icons.ShieldAdd
import com.kmtech.spacetidy.common.compose.layout.SdmListDefaults
import com.kmtech.spacetidy.common.compose.layout.plusBottom
import com.kmtech.spacetidy.common.compose.layout.SdmTooltipIconButton
import com.kmtech.spacetidy.common.compose.preview.Preview2
import com.kmtech.spacetidy.common.compose.preview.PreviewWrapper
import com.kmtech.spacetidy.common.compose.progress.ProgressOverlay
import com.kmtech.spacetidy.common.compose.selection.SelectionState
import com.kmtech.spacetidy.common.compose.selection.rememberSelectionState
import com.kmtech.spacetidy.common.error.ErrorEventHandler
import com.kmtech.spacetidy.common.files.APath
import com.kmtech.spacetidy.common.getSpanCount
import com.kmtech.spacetidy.common.navigation.NavigationEventHandler
import com.kmtech.spacetidy.common.navigation.routes.SwiperSessionsRoute
import com.kmtech.spacetidy.common.ui.LayoutMode
import com.kmtech.spacetidy.exclusion.ui.ExclusionsListRoute
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlin.math.max

@Composable
fun ContentScreenHost(
    route: ContentRoute,
    vm: ContentViewModel = hiltViewModel(),
) {
    ErrorEventHandler(vm)
    NavigationEventHandler(vm)

    LaunchedEffect(route) { vm.bindRoute(route) }

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val snackScope = rememberCoroutineScope()

    var showOtherDialog by remember { mutableStateOf(false) }

    LaunchedEffect(vm) {
        vm.events.collect { event ->
            when (event) {
                is ContentViewModel.Event.ShowNoAccessHint -> {
                    if (event.item.path == SystemStorageScanner.OTHER_PATH) {
                        showOtherDialog = true
                    } else {
                        snackScope.launch {
                            snackbarHostState.showSnackbar(
                                message = context.getString(R.string.analyzer_content_access_opaque),
                            )
                        }
                    }
                }
                is ContentViewModel.Event.ExclusionsCreated -> snackScope.launch {
                    val message = context.resources.getQuantityString(
                        CommonR.plurals.exclusion_x_new_exclusions,
                        event.items.size,
                        event.items.size,
                    )
                    val result = snackbarHostState.showSnackbar(
                        message = message,
                        actionLabel = context.getString(CommonR.string.general_view_action),
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        if (event.items.size == 1) {
                            vm.onOpenExclusion(event.items.single())
                        } else {
                            vm.navTo(ExclusionsListRoute)
                        }
                    }
                }
                is ContentViewModel.Event.ContentDeleted -> snackScope.launch {
                    val itemText = context.resources.getQuantityString(
                        CommonR.plurals.general_delete_success_deleted_x,
                        event.count,
                        event.count,
                    )
                    val (spaceFormatted, spaceQuantity) = ByteFormatter.formatSize(context, event.freedSpace)
                    val spaceText = context.resources.getQuantityString(
                        CommonR.plurals.general_result_x_space_freed,
                        spaceQuantity,
                        spaceFormatted,
                    )
                    snackbarHostState.showSnackbar(message = "$itemText $spaceText")
                }
                is ContentViewModel.Event.OpenContent -> {
                    runCatching { context.startActivity(event.intent) }
                        .onFailure {
                            snackScope.launch {
                                snackbarHostState.showSnackbar(
                                    message = context.getString(CommonR.string.general_error_no_compatible_app_found_msg),
                                )
                            }
                        }
                }
                is ContentViewModel.Event.NoExternalAppFound -> snackScope.launch {
                    snackbarHostState.showSnackbar(
                        message = context.getString(CommonR.string.general_error_no_compatible_app_found_msg),
                    )
                }
                is ContentViewModel.Event.SwiperSessionCreated -> snackScope.launch {
                    val msg = context.resources.getQuantityString(
                        R.plurals.analyzer_content_swiper_session_created_x_items,
                        event.itemCount,
                        event.itemCount,
                    )
                    val result = snackbarHostState.showSnackbar(
                        message = msg,
                        actionLabel = context.getString(CommonR.string.general_view_action),
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        vm.navTo(SwiperSessionsRoute)
                    }
                }
            }
        }
    }

    ContentScreen(
        stateSource = vm.state,
        snackbarHostState = snackbarHostState,
        onItemClick = vm::onItemClick,
        onDeleteSelected = vm::onDeleteSelected,
        onExcludeSelected = vm::onExcludeSelected,
        onCreateFilter = vm::onCreateFilter,
        onCreateSwiperSession = vm::onCreateSwiperSession,
        onLayoutModeToggle = vm::onLayoutModeToggle,
        onOpenExternally = vm::onOpenExternally,
        onNavigateBack = vm::onNavigateBack,
    )

    if (showOtherDialog) {
        SdmConfirmDialog(
            title = stringResource(R.string.analyzer_storage_content_type_system_other_label),
            message = stringResource(R.string.analyzer_storage_content_type_system_other_desc),
            onDismissRequest = { showOtherDialog = false },
            positive = SdmDialogAction(
                label = stringResource(CommonR.string.general_dismiss_action),
                onClick = { showOtherDialog = false },
            ),
        )
    }
}

@Composable
internal fun ContentScreen(
    stateSource: Flow<ContentViewModel.State> = MutableStateFlow(ContentViewModel.State.Loading),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onItemClick: (ContentViewModel.Item) -> Unit = {},
    onDeleteSelected: (Set<ContentItem>) -> Unit = {},
    onExcludeSelected: (Set<ContentItem>) -> Unit = {},
    onCreateFilter: (Set<ContentItem>) -> Unit = {},
    onCreateSwiperSession: (Set<ContentItem>) -> Unit = {},
    onLayoutModeToggle: () -> Unit = {},
    onOpenExternally: (APath) -> Unit = {},
    onNavigateBack: () -> Unit = {},
) {
    val state by stateSource.collectAsStateWithLifecycle(initialValue = ContentViewModel.State.Loading)
    val context = LocalContext.current

    val selection = rememberSelectionState<APath>()
    var pendingDelete by remember { mutableStateOf<Set<ContentItem>?>(null) }

    BackHandler(enabled = true) {
        if (selection.isActive) {
            selection.clear()
        } else {
            onNavigateBack()
        }
    }

    when (val s = state) {
        ContentViewModel.State.NotFound -> {
            LaunchedEffect(Unit) { onNavigateBack() }
            SdmScaffold(
                topBar = {
                    TopAppBar(
                        title = { },
                        navigationIcon = {
                            SdmTooltipIconButton(
                                icon = Icons.AutoMirrored.TwoTone.ArrowBack,
                                label = stringResource(CommonR.string.general_navigate_up_action),
                                onClick = onNavigateBack,
                            )
                        },
                    )
                },
            ) { _ -> }
        }

        ContentViewModel.State.Loading -> {
            SdmScaffold(
                topBar = {
                    TopAppBar(
                        title = { },
                        navigationIcon = {
                            SdmTooltipIconButton(
                                icon = Icons.AutoMirrored.TwoTone.ArrowBack,
                                label = stringResource(CommonR.string.general_navigate_up_action),
                                onClick = onNavigateBack,
                            )
                        },
                    )
                },
                snackbarHost = { SnackbarHost(snackbarHostState) },
            ) { paddingValues ->
                ProgressOverlay(
                    data = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                ) { }
            }
        }

        is ContentViewModel.State.Ready -> {
            // Drop stale selection paths after upstream reshuffle.
            val livePaths = remember(s.items) { s.items.orEmpty().map { it.content.path }.toSet() }
            LaunchedEffect(livePaths) {
                selection.retainAll(livePaths)
            }

            val isSelectionMode = selection.isActive

            val spanCount = if (s.layoutMode == LayoutMode.GRID) {
                max(context.getSpanCount(widthDp = 144), 3)
            } else 1

            SdmScaffold(
                topBar = {
                    if (isSelectionMode) {
                        // Scoped aggregate reads (Rule 3b): only the top bar recomposes on toggle.
                        val selectedPaths = selection.selected
                        val selectedItems: Set<ContentItem> = remember(selectedPaths, s.items) {
                            s.items.orEmpty()
                                .filter { it.content.path in selectedPaths }
                                .map { it.content }
                                .toSet()
                        }
                        val noneInaccessible = selectedItems.none { it.inaccessible }
                        TopAppBar(
                            title = {
                                Text(
                                    pluralStringResource(
                                        CommonR.plurals.result_x_items,
                                        selection.count,
                                        selection.count,
                                    ),
                                )
                            },
                            navigationIcon = {
                                SdmTooltipIconButton(
                                    icon = Icons.TwoTone.Close,
                                    label = stringResource(CommonR.string.general_close_action),
                                    onClick = { selection.clear() },
                                )
                            },
                            actions = {
                                val all = remember(s.items) {
                                    s.items.orEmpty().map { it.content.path }.toSet()
                                }
                                if (selection.count < all.size) {
                                    SdmTooltipIconButton(
                                        icon = Icons.TwoTone.SelectAll,
                                        label = stringResource(CommonR.string.general_list_select_all_action),
                                        onClick = { selection.setSelection(all) },
                                    )
                                }
                                if (!s.isReadOnly && noneInaccessible) {
                                    SdmTooltipIconButton(
                                        icon = Icons.TwoTone.Delete,
                                        label = stringResource(CommonR.string.general_delete_action),
                                        onClick = { pendingDelete = selectedItems },
                                    )
                                }
                                if (!s.isReadOnly) {
                                    SdmTooltipIconButton(
                                        icon = SdmIcons.ShieldAdd,
                                        label = stringResource(CommonR.string.general_exclude_action),
                                        onClick = {
                                            onExcludeSelected(selectedItems)
                                            selection.clear()
                                        },
                                    )
                                }
                                if (!s.isReadOnly && noneInaccessible) {
                                    SdmTooltipIconButton(
                                        icon = Icons.TwoTone.Filter,
                                        label = stringResource(CommonR.string.general_filter_action),
                                        onClick = {
                                            onCreateFilter(selectedItems)
                                            selection.clear()
                                        },
                                    )
                                    SdmTooltipIconButton(
                                        icon = Icons.TwoTone.SwipeRight,
                                        label = stringResource(R.string.analyzer_content_create_swiper_session_action),
                                        onClick = {
                                            onCreateSwiperSession(selectedItems)
                                            selection.clear()
                                        },
                                    )
                                }
                            },
                        )
                    } else {
                        TopAppBar(
                            title = {
                                Column {
                                    s.title?.let {
                                        Text(it.get(context))
                                    }
                                    s.subtitle?.let {
                                        Text(
                                            text = it.get(context),
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                    }
                                }
                            },
                            navigationIcon = {
                                SdmTooltipIconButton(
                                    icon = Icons.AutoMirrored.TwoTone.ArrowBack,
                                    label = stringResource(CommonR.string.general_navigate_up_action),
                                    onClick = onNavigateBack,
                                )
                            },
                            actions = {
                                s.externalFolder?.let { target ->
                                    SdmTooltipIconButton(
                                        icon = Icons.AutoMirrored.TwoTone.OpenInNew,
                                        label = stringResource(R.string.analyzer_content_open_externally_action),
                                        onClick = { onOpenExternally(target) },
                                    )
                                }
                                SdmTooltipIconButton(
                                    icon = when (s.layoutMode) {
                                        LayoutMode.LINEAR -> Icons.TwoTone.GridView
                                        LayoutMode.GRID -> Icons.AutoMirrored.TwoTone.ViewList
                                    },
                                    label = stringResource(CommonR.string.general_toggle_layout_mode),
                                    onClick = onLayoutModeToggle,
                                )
                            },
                        )
                    }
                },
                snackbarHost = { SnackbarHost(snackbarHostState) },
            ) { paddingValues ->
                ProgressOverlay(
                    data = s.progress,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    extraSlot = AppIconExtraSlot,
                ) {
                    if (s.progress == null && s.items != null) {
                        when (s.layoutMode) {
                            LayoutMode.LINEAR -> LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = SdmListDefaults.FullWidthContentPadding
                                    .plusBottom(SdmListDefaults.ContentBottomSpacing),
                            ) {
                                s.mediaBreakdown?.let { breakdown ->
                                    item(key = "media-breakdown") {
                                        MediaBreakdownRow(breakdown = breakdown)
                                    }
                                }
                                s.infoBanner?.let { banner ->
                                    item(key = "info-banner") {
                                        ContentInfoBanner(
                                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                                            text = banner,
                                        )
                                    }
                                }
                                contentRows(s.items, selection, isSelectionMode, onItemClick)
                            }

                            LayoutMode.GRID -> LazyVerticalGrid(
                                columns = GridCells.Fixed(spanCount),
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                                    .plusBottom(SdmListDefaults.ContentBottomSpacing),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                s.mediaBreakdown?.let { breakdown ->
                                    item(
                                        key = "media-breakdown",
                                        span = { GridItemSpan(maxLineSpan) },
                                    ) {
                                        MediaBreakdownRow(breakdown = breakdown)
                                    }
                                }
                                s.infoBanner?.let { banner ->
                                    item(
                                        key = "info-banner",
                                        span = { GridItemSpan(maxLineSpan) },
                                    ) {
                                        ContentInfoBanner(text = banner)
                                    }
                                }
                                contentTiles(s.items, selection, isSelectionMode, onItemClick)
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { items ->
        SdmConfirmDialog(
            title = stringResource(CommonR.string.general_delete_confirmation_title),
            message = pluralStringResource(
                CommonR.plurals.general_delete_confirmation_message_selected_x_items,
                items.size,
                items.size,
            ),
            onDismissRequest = { pendingDelete = null },
            positive = SdmDialogAction(
                label = stringResource(CommonR.string.general_delete_action),
                onClick = {
                    onDeleteSelected(items)
                    pendingDelete = null
                    selection.clear()
                },
            ),
            negative = SdmDialogAction(
                label = stringResource(CommonR.string.general_cancel_action),
                onClick = { pendingDelete = null },
            ),
        )
    }
}

@Composable
private fun MediaBreakdownRow(
    modifier: Modifier = Modifier,
    breakdown: Map<MediaCategory.MediaType, Long>,
) {
    val context = LocalContext.current
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MediaCategory.MediaType.entries.forEach { type ->
            val bytes = breakdown[type] ?: return@forEach
            val (sizeLabel) = ByteFormatter.formatSize(context, bytes)
            val (icon, labelRes) = when (type) {
                MediaCategory.MediaType.PHOTOS -> Icons.TwoTone.Image to R.string.analyzer_media_breakdown_photos_label
                MediaCategory.MediaType.VIDEOS -> Icons.TwoTone.Videocam to R.string.analyzer_media_breakdown_videos_label
                MediaCategory.MediaType.AUDIO -> Icons.TwoTone.AudioFile to R.string.analyzer_media_breakdown_audio_label
                MediaCategory.MediaType.DOCUMENTS -> Icons.TwoTone.Description to R.string.analyzer_media_breakdown_documents_label
                MediaCategory.MediaType.OTHER -> Icons.TwoTone.MoreHoriz to R.string.analyzer_media_breakdown_other_label
            }
            AssistChip(
                onClick = {},
                label = { Text("${stringResource(labelRes)} · $sizeLabel") },
                leadingIcon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(AssistChipDefaults.IconSize),
                    )
                },
            )
        }
    }
}

@Preview2
@Composable
private fun MediaBreakdownRowPreview() {
    PreviewWrapper {
        MediaBreakdownRow(
            breakdown = mapOf(
                MediaCategory.MediaType.PHOTOS to 2_400_000_000L,
                MediaCategory.MediaType.VIDEOS to 15_800_000_000L,
                MediaCategory.MediaType.AUDIO to 320_000_000L,
                MediaCategory.MediaType.DOCUMENTS to 85_000_000L,
            ),
        )
    }
}

private fun LazyListScope.contentRows(
    items: List<ContentViewModel.Item>,
    selection: SelectionState<APath>,
    isSelectionMode: Boolean,
    onItemClick: (ContentViewModel.Item) -> Unit,
) {
    items(
        count = items.size,
        key = { idx -> items[idx].content.path.path },
    ) { idx ->
        val item = items[idx]
        ContentItemRow(
            item = item,
            isSelected = selection.isSelected(item.content.path),
            isSelectionMode = isSelectionMode,
            onTap = {
                if (selection.isActive) selection.toggle(item.content.path) else onItemClick(item)
            },
            onLongPress = { selection.toggle(item.content.path) },
        )
    }
}

private fun LazyGridScope.contentTiles(
    items: List<ContentViewModel.Item>,
    selection: SelectionState<APath>,
    isSelectionMode: Boolean,
    onItemClick: (ContentViewModel.Item) -> Unit,
) {
    items(
        count = items.size,
        key = { idx -> items[idx].content.path.path },
    ) { idx ->
        val item = items[idx]
        ContentItemTile(
            item = item,
            isSelected = selection.isSelected(item.content.path),
            isSelectionMode = isSelectionMode,
            onTap = {
                if (selection.isActive) selection.toggle(item.content.path) else onItemClick(item)
            },
            onLongPress = { selection.toggle(item.content.path) },
        )
    }
}

@Preview2
@Composable
private fun ContentScreenLoadingPreview() {
    PreviewWrapper {
        ContentScreen()
    }
}

@Preview2
@Composable
private fun ContentScreenInfoBannerListPreview() {
    val items = listOf(
        previewContentItem(segments = arrayOf("data", "media", "10", "DCIM", "vacation.mp4"), size = 3L * 1024 * 1024 * 1024),
        previewContentItem(segments = arrayOf("data", "media", "10", "Music", "playlist.mp3"), size = 8L * 1024 * 1024),
    )
    PreviewWrapper {
        ContentScreen(
            stateSource = MutableStateFlow(
                ContentViewModel.State.Ready(
                    title = "Second user".toCaString(),
                    subtitle = "/data/media/10".toCaString(),
                    storage = previewDeviceStorage(),
                    items = items.map { ContentViewModel.Item(parent = null, content = it, sizeRatio = null) },
                    layoutMode = LayoutMode.LINEAR,
                    progress = null,
                    isReadOnly = true,
                    infoBanner = R.string.analyzer_storage_content_type_otherusers_info.toCaString(),
                    externalFolder = null,
                ),
            ),
        )
    }
}
