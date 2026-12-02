package com.kmtech.spacetidy.common.upgrade.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.kmtech.spacetidy.R
import com.kmtech.spacetidy.common.navigation.LocalNavigationController
import com.kmtech.spacetidy.common.navigation.routes.UpgradeRoute
import com.kmtech.spacetidy.common.R as CommonR

@Suppress("UNUSED_PARAMETER")
@Composable
fun UpgradeScreenHost(route: UpgradeRoute = UpgradeRoute()) {
    val navigationController = LocalNavigationController.current
    UpgradeScreenScaffold(
        titleRes = CommonR.string.app_name,
        onNavigateUp = { navigationController?.up() },
    ) { paddingValues ->
        UpgradeScreenContent(paddingValues = paddingValues) {
            UpgradeSectionBody(text = stringResource(R.string.upgrade_screen_free_message))
        }
    }
}