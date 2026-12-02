package com.kmtech.spacetidy.deduplicator.ui

import com.kmtech.spacetidy.common.navigation.NavigationDestination
import com.kmtech.spacetidy.deduplicator.core.Duplicate
import kotlinx.serialization.Serializable

@Serializable
data object DeduplicatorSettingsRoute : NavigationDestination

@Serializable
data object DeduplicatorListRoute : NavigationDestination

@Serializable
data class DeduplicatorDetailsRoute(
    val identifier: Duplicate.Cluster.Id? = null,
) : NavigationDestination

@Serializable
data object ArbiterConfigRoute : NavigationDestination
