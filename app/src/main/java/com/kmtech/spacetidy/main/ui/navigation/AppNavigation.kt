package com.kmtech.spacetidy.main.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.kmtech.spacetidy.common.navigation.NavigationEntry
import com.kmtech.spacetidy.common.navigation.modalBottomSheetMetadata
import com.kmtech.spacetidy.common.navigation.routes.DashboardRoute
import com.kmtech.spacetidy.main.ui.dashboard.DashboardScreenHost
import com.kmtech.spacetidy.common.navigation.routes.DataAreasRoute
import com.kmtech.spacetidy.common.navigation.routes.UpgradeRoute
import com.kmtech.spacetidy.common.upgrade.ui.UpgradeScreenHost
import com.kmtech.spacetidy.main.ui.areas.DataAreasScreenHost
import com.kmtech.spacetidy.main.ui.backup.BackupRestoreScreenHost
import com.kmtech.spacetidy.main.ui.onboarding.privacy.OnboardingPrivacyScreenHost
import com.kmtech.spacetidy.main.ui.onboarding.setup.OnboardingSetupScreenHost
import com.kmtech.spacetidy.main.ui.onboarding.versus.VersusSetupScreenHost
import com.kmtech.spacetidy.main.ui.onboarding.welcome.OnboardingWelcomeScreenHost
import com.kmtech.spacetidy.main.ui.settings.SettingsScreenHost
import com.kmtech.spacetidy.main.ui.settings.acks.AcknowledgementsScreenHost
import com.kmtech.spacetidy.main.ui.settings.cards.DashboardCardConfigScreenHost
import com.kmtech.spacetidy.main.ui.settings.general.GeneralSettingsScreenHost
import com.kmtech.spacetidy.main.ui.settings.support.SupportScreenHost
import com.kmtech.spacetidy.main.ui.settings.support.contactform.SupportContactFormScreenHost
import com.kmtech.spacetidy.main.ui.settings.support.sessions.DebugLogSessionsScreenHost
import com.kmtech.spacetidy.setup.SetupRoute
import com.kmtech.spacetidy.setup.SetupScreenHost
import javax.inject.Inject

class AppNavigation @Inject constructor() : NavigationEntry {

    override fun EntryProviderScope<NavKey>.setup() {
        entry<DashboardRoute> { DashboardScreenHost() }

        entry<OnboardingWelcomeRoute> { OnboardingWelcomeScreenHost() }
        entry<VersusSetupRoute> { VersusSetupScreenHost() }
        entry<OnboardingPrivacyRoute> { OnboardingPrivacyScreenHost() }
        entry<OnboardingSetupRoute> { OnboardingSetupScreenHost() }

        entry<DataAreasRoute> { DataAreasScreenHost() }
        entry<UpgradeRoute> { route -> UpgradeScreenHost(route = route) }
        entry<SetupRoute> { route -> SetupScreenHost(route = route) }

        entry<SettingsRoute> { SettingsScreenHost() }
        entry<BackupRestoreRoute> { BackupRestoreScreenHost() }
        entry<GeneralSettingsRoute> { GeneralSettingsScreenHost() }
        entry<AcknowledgementsRoute> { AcknowledgementsScreenHost() }
        entry<SupportRoute> { SupportScreenHost() }
        entry<DashboardCardConfigRoute> { DashboardCardConfigScreenHost() }
        entry<SupportFormRoute> { SupportContactFormScreenHost() }
        entry<DebugLogSessionsRoute>(metadata = modalBottomSheetMetadata()) {
            DebugLogSessionsScreenHost()
        }
    }
}
