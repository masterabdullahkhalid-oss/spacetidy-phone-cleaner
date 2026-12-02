package com.kmtech.spacetidy.appcleaner.ui

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.twotone.Chat
import androidx.compose.material.icons.automirrored.twotone.FormatListBulleted
import androidx.compose.material.icons.automirrored.twotone.HelpOutline
import androidx.compose.material.icons.twotone.AdsClick
import androidx.compose.material.icons.twotone.Analytics
import androidx.compose.material.icons.twotone.Delete
import androidx.compose.material.icons.twotone.PermMedia
import androidx.compose.material.icons.twotone.PhotoLibrary
import androidx.compose.material.icons.twotone.SignalCellularOff
import androidx.compose.material.icons.twotone.SportsEsports
import androidx.compose.material.icons.twotone.VisibilityOff
import androidx.compose.ui.graphics.vector.ImageVector
import com.kmtech.spacetidy.appcleaner.core.forensics.ExpendablesFilter
import com.kmtech.spacetidy.appcleaner.core.forensics.filter.AdvertisementFilter
import com.kmtech.spacetidy.appcleaner.core.forensics.filter.AnalyticsFilter
import com.kmtech.spacetidy.appcleaner.core.forensics.filter.BugReportingFilter
import com.kmtech.spacetidy.appcleaner.core.forensics.filter.CodeCacheFilter
import com.kmtech.spacetidy.appcleaner.core.forensics.filter.DefaultCachesPrivateFilter
import com.kmtech.spacetidy.appcleaner.core.forensics.filter.DefaultCachesPublicFilter
import com.kmtech.spacetidy.appcleaner.core.forensics.filter.GameFilesFilter
import com.kmtech.spacetidy.appcleaner.core.forensics.filter.HiddenFilter
import com.kmtech.spacetidy.appcleaner.core.forensics.filter.MobileQQFilter
import com.kmtech.spacetidy.appcleaner.core.forensics.filter.OfflineCacheFilter
import com.kmtech.spacetidy.appcleaner.core.forensics.filter.RecycleBinsFilter
import com.kmtech.spacetidy.appcleaner.core.forensics.filter.ShortcutServiceFilter
import com.kmtech.spacetidy.appcleaner.core.forensics.filter.TelegramFilter
import com.kmtech.spacetidy.appcleaner.core.forensics.filter.ThreemaFilter
import com.kmtech.spacetidy.appcleaner.core.forensics.filter.ThumbnailsFilter
import com.kmtech.spacetidy.appcleaner.core.forensics.filter.ViberFilter
import com.kmtech.spacetidy.appcleaner.core.forensics.filter.WeChatFilter
import com.kmtech.spacetidy.appcleaner.core.forensics.filter.WebViewCacheFilter
import com.kmtech.spacetidy.appcleaner.core.forensics.filter.WhatsAppBackupsFilter
import com.kmtech.spacetidy.appcleaner.core.forensics.filter.WhatsAppReceivedFilter
import com.kmtech.spacetidy.appcleaner.core.forensics.filter.WhatsAppSentFilter
import com.kmtech.spacetidy.common.compose.icons.Bug
import com.kmtech.spacetidy.common.compose.icons.Chrome
import com.kmtech.spacetidy.common.compose.icons.Qq
import com.kmtech.spacetidy.common.compose.icons.SdmIcons
import com.kmtech.spacetidy.common.compose.icons.WeChat
import com.kmtech.spacetidy.common.compose.icons.WhatsApp
import kotlin.reflect.KClass

@get:StringRes
val <T : ExpendablesFilter> KClass<T>.labelRes: Int
    get() = when (this) {
        DefaultCachesPublicFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_defaultcachespublic_label
        DefaultCachesPrivateFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_defaultcachesprivate_label
        HiddenFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_hiddencaches_label
        ThumbnailsFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_thumbnails_label
        CodeCacheFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_codecache_label
        AdvertisementFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_advertisement_label
        BugReportingFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_bugreporting_label
        AnalyticsFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_analytics_label
        GameFilesFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_gamefiles_label
        OfflineCacheFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_offlinecache_label
        RecycleBinsFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_recyclebins_label
        WebViewCacheFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_webview_label
        ShortcutServiceFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_shortcutservice_label
        WhatsAppBackupsFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_whatsapp_backups_label
        WhatsAppReceivedFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_whatsapp_received_label
        WhatsAppSentFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_whatsapp_sent_label
        TelegramFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_telegram_label
        ThreemaFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_threema_label
        WeChatFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_wechat_label
        ViberFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_viber_label
        MobileQQFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_qqchat_label
        else -> com.kmtech.spacetidy.common.R.string.general_todo_msg
    }

@get:StringRes
val <T : ExpendablesFilter> KClass<T>.descriptionRes: Int
    get() = when (this) {
        DefaultCachesPublicFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_defaultcachespublic_summary
        DefaultCachesPrivateFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_defaultcachesprivate_summary
        HiddenFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_hiddencaches_summary
        ThumbnailsFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_thumbnails_summary
        CodeCacheFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_codecache_summary
        AdvertisementFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_advertisement_summary
        BugReportingFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_bugreporting_summary
        AnalyticsFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_analytics_summary
        GameFilesFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_gamefiles_summary
        OfflineCacheFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_offlinecache_summary
        RecycleBinsFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_recyclebins_summary
        WebViewCacheFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_webview_summary
        ShortcutServiceFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_shortcutservice_summary
        WhatsAppBackupsFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_whatsapp_backups_summary
        WhatsAppReceivedFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_whatsapp_received_summary
        WhatsAppSentFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_whatsapp_sent_summary
        TelegramFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_telegram_summary
        ThreemaFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_threema_summary
        WeChatFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_wechat_summary
        ViberFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_viber_summary
        MobileQQFilter::class -> com.kmtech.spacetidy.appcleaner.R.string.appcleaner_filter_qqchat_summary
        else -> com.kmtech.spacetidy.common.R.string.general_todo_msg
    }

val <T : ExpendablesFilter> KClass<T>.icon: ImageVector
    get() = when (this) {
        DefaultCachesPublicFilter::class -> Icons.AutoMirrored.TwoTone.FormatListBulleted
        DefaultCachesPrivateFilter::class -> Icons.AutoMirrored.TwoTone.FormatListBulleted
        HiddenFilter::class -> Icons.TwoTone.VisibilityOff
        ThumbnailsFilter::class -> Icons.TwoTone.PermMedia
        CodeCacheFilter::class -> Icons.AutoMirrored.TwoTone.FormatListBulleted
        AdvertisementFilter::class -> Icons.TwoTone.AdsClick
        BugReportingFilter::class -> SdmIcons.Bug
        AnalyticsFilter::class -> Icons.TwoTone.Analytics
        GameFilesFilter::class -> Icons.TwoTone.SportsEsports
        OfflineCacheFilter::class -> Icons.TwoTone.SignalCellularOff
        RecycleBinsFilter::class -> Icons.TwoTone.Delete
        WebViewCacheFilter::class -> SdmIcons.Chrome
        ShortcutServiceFilter::class -> Icons.TwoTone.PhotoLibrary
        WhatsAppBackupsFilter::class -> SdmIcons.WhatsApp
        WhatsAppReceivedFilter::class -> SdmIcons.WhatsApp
        WhatsAppSentFilter::class -> SdmIcons.WhatsApp
        TelegramFilter::class -> Icons.AutoMirrored.TwoTone.Chat
        ThreemaFilter::class -> Icons.AutoMirrored.TwoTone.Chat
        WeChatFilter::class -> SdmIcons.WeChat
        ViberFilter::class -> Icons.AutoMirrored.TwoTone.Chat
        MobileQQFilter::class -> SdmIcons.Qq
        else -> Icons.AutoMirrored.TwoTone.HelpOutline
    }
