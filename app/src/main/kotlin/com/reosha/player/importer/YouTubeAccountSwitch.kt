// YouTubeAccountSwitch.kt

package com.reosha.player.importer

import android.content.Context
import androidx.datastore.preferences.core.edit
import com.reosha.player.App
import com.reosha.player.backend.CatalogBackend
import com.reosha.player.constants.AccountChannelHandleKey
import com.reosha.player.constants.AccountEmailKey
import com.reosha.player.constants.AccountNameKey
import com.reosha.player.constants.AuthUserKey
import com.reosha.player.constants.DataSyncIdKey
import com.reosha.player.constants.PageIdKey
import com.reosha.player.constants.YtAccountIsPremiumKey
import com.reosha.player.module.catalog.CatalogAccount
import com.reosha.player.module.catalog.extractBrandPageId
import com.reosha.player.module.catalog.normalizeDataSyncId
import com.reosha.player.utils.dataStore

// moves the youtube session onto another channel the same login can act as, saved the way sign in saves it
object YouTubeAccountSwitch {
    suspend fun switchTo(context: Context, account: CatalogAccount) {
        val authUser = account.authUser?.trim()?.takeIf { it.isNotEmpty() && it.all(Char::isDigit) }
        val pageId = extractBrandPageId(account.pageId, account.dataSyncId)

        // the backend first, so the account details asked for below already come from the new channel
        authUser?.let { CatalogBackend.authUser = it }
        CatalogBackend.pageId = pageId
        CatalogBackend.dataSyncId = pageId ?: normalizeDataSyncId(account.dataSyncId)
        val info = CatalogBackend.accountInfo().getOrNull()

        context.dataStore.edit { settings ->
            authUser?.let { settings[AuthUserKey] = it }
            if (pageId != null) settings[PageIdKey] = pageId else settings.remove(PageIdKey)
            account.dataSyncId?.let { settings[DataSyncIdKey] = it } ?: settings.remove(DataSyncIdKey)
            settings[AccountNameKey] = info?.name ?: account.name
            settings[AccountEmailKey] = info?.email ?: account.email.orEmpty()
            settings[AccountChannelHandleKey] = info?.channelHandle ?: account.handle.orEmpty()
            info?.isPremium?.let { settings[YtAccountIsPremiumKey] = it } ?: settings.remove(YtAccountIsPremiumKey)
        }
        App.forgetYouTubeSyncState(context)
    }
}
