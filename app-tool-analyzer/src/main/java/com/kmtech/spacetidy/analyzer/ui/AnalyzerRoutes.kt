package com.kmtech.spacetidy.analyzer.ui

import com.kmtech.spacetidy.analyzer.core.content.ContentGroup
import com.kmtech.spacetidy.common.navigation.NavigationDestination
import com.kmtech.spacetidy.common.pkgs.features.InstallId
import com.kmtech.spacetidy.common.storage.StorageId
import kotlinx.serialization.Serializable

@Serializable
data object AnalyzerSettingsRoute : NavigationDestination

@Serializable
data class StorageContentRoute(
    val storageId: StorageId,
) : NavigationDestination

@Serializable
data class AppsRoute(
    val storageId: StorageId,
) : NavigationDestination

@Serializable
data class AppDetailsRoute(
    val storageId: StorageId,
    val installId: InstallId,
) : NavigationDestination

@Serializable
data class ContentRoute(
    val storageId: StorageId,
    val groupId: ContentGroup.Id,
    val installId: InstallId? = null,
) : NavigationDestination
