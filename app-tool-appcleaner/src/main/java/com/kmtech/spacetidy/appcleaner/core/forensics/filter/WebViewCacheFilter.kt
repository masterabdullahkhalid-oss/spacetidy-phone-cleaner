package com.kmtech.spacetidy.appcleaner.core.forensics.filter

import dagger.Binds
import dagger.Module
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.kmtech.spacetidy.appcleaner.core.AppCleanerSettings
import com.kmtech.spacetidy.appcleaner.core.forensics.BaseExpendablesFilter
import com.kmtech.spacetidy.appcleaner.core.forensics.ExpendablesFilter
import com.kmtech.spacetidy.appcleaner.core.forensics.sieves.JsonAppSieve
import com.kmtech.spacetidy.common.areas.DataArea
import com.kmtech.spacetidy.common.datastore.value
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.files.APath
import com.kmtech.spacetidy.common.files.APathLookup
import com.kmtech.spacetidy.common.files.GatewaySwitch
import com.kmtech.spacetidy.common.files.Segments
import com.kmtech.spacetidy.common.files.isAncestorOf
import com.kmtech.spacetidy.common.files.prepend
import com.kmtech.spacetidy.common.files.toSegs
import com.kmtech.spacetidy.common.pkgs.Pkg
import javax.inject.Inject
import javax.inject.Provider


@Reusable
class WebViewCacheFilter @Inject constructor(
    private val jsonBasedSieveFactory: JsonAppSieve.Factory,
    private val gatewaySwitch: GatewaySwitch,
) : BaseExpendablesFilter() {

    private lateinit var sieve: JsonAppSieve

    override suspend fun initialize() {
        log(TAG) { "initialize()" }
        sieve = jsonBasedSieveFactory.create("expendables/db_webcaches.json")
    }

    override suspend fun match(
        pkgId: Pkg.Id,
        target: APathLookup<APath>,
        areaType: DataArea.Type,
        pfpSegs: Segments
    ): ExpendablesFilter.Match? {
        if (pfpSegs.isNotEmpty() && IGNORED_FILES.contains(pfpSegs[pfpSegs.size - 1])) {
            return null
        }

        if (WEBVIEW_CACHES.any { it.prepend(pkgId.name).isAncestorOf(pfpSegs) }) {
            return target.toDeletionMatch()
        }

        return if (pfpSegs.isNotEmpty() && sieve.matches(pkgId, areaType, pfpSegs)) {
            target.toDeletionMatch()
        } else {
            null
        }
    }

    override suspend fun process(
        targets: Collection<ExpendablesFilter.Match>,
        allMatches: Collection<ExpendablesFilter.Match>
    ): ExpendablesFilter.ProcessResult {
        return deleteAll(
            targets.map { it as ExpendablesFilter.Match.Deletion },
            gatewaySwitch,
            allMatches
        )
    }

    @Reusable
    class Factory @Inject constructor(
        private val settings: AppCleanerSettings,
        private val filterProvider: Provider<WebViewCacheFilter>
    ) : ExpendablesFilter.Factory {
        override suspend fun isEnabled(): Boolean = settings.filterWebviewEnabled.value()
        override suspend fun create(): ExpendablesFilter = filterProvider.get()
    }

    @InstallIn(SingletonComponent::class)
    @Module
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: Factory): ExpendablesFilter.Factory
    }

    companion object {
        private val WEBVIEW_CACHES = listOf(
            "app_webview/Cache",
            "app_webview/Application Cache",
            "app_webview/Service Worker/CacheStorage",
            "app_webview/Service Worker/ScriptCache",
            "app_webview/GPUCache",
            "app_chrome/ShaderCache",
            "app_chrome/GrShaderCache",
            "app_chrome/Default/Application Cache",
            "app_chrome/Default/Service Worker/CacheStorage",
            "app_chrome/Default/Service Worker/ScriptCache",
            "app_chrome/Default/GPUCache"
        ).map { it.toSegs() }
        private val IGNORED_FILES: Collection<String> = listOf(
            ".nomedia"
        )
        private val TAG = logTag("AppCleaner", "Scanner", "Filter", "Webview")
    }
}