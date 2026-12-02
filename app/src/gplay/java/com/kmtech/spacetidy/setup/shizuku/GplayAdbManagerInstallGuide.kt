package com.kmtech.spacetidy.setup.shizuku

import com.kmtech.spacetidy.R
import javax.inject.Inject

class GplayAdbManagerInstallGuide @Inject constructor() : AdbManagerInstallGuide {
    override val labelRes: Int = R.string.setup_shizuku_install_manager_label
    override val url: String = "https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api"
    override val porterHelpUrl: String = "https://sdmse.darken.eu/setup#porter"
}
