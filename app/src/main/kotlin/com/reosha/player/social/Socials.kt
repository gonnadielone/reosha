// socials shell: discord removed, no login backend remains
package com.reosha.player.social

import android.content.Context
import androidx.core.content.edit
import com.reosha.player.constants.ProfilePicUriKey
import com.reosha.player.db.MusicDatabase
import com.reosha.player.modules.security.SecretGuard
import com.reosha.player.ui.screens.profile.ProfileStore
import com.reosha.player.utils.SecretVault
import com.reosha.player.utils.dataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject
import javax.inject.Singleton

sealed interface SocialAccount {
    data object SignedOut : SocialAccount
    data class Failed(val problem: SocialProblem) : SocialAccount
}

enum class SocialProblem { Offline, Server, Unofficial }

@Singleton
class Socials @Inject constructor(
    @ApplicationContext private val context: Context,
    private val api: SocialApi,
    private val database: MusicDatabase,
) {
    private val prefs = context.getSharedPreferences(PrefsName, Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val pushing = Mutex()
    private val _session = MutableStateFlow<String?>(null)
    private val _account = MutableStateFlow(SocialAccount.SignedOut)

    val account: StateFlow<SocialAccount> = _account.asStateFlow()
    val session: String? get() = _session.value

    init {
        scope.launch {
            context.dataStore.data
                .map { it[com.reosha.player.constants.SimulateForkKey] ?: false }
                .distinctUntilChanged()
                .collect { simulating ->
                    if (simulating || !OfficialApp.isAllowed(context)) {
                        _account.value = SocialAccount.Failed(SocialProblem.Unofficial)
                    } else {
                        _account.value = SocialAccount.SignedOut
                    }
                }
        }
    }

    suspend fun connect(): Boolean = false

    suspend fun edit(changes: JsonObject): SocialReply<SocialProfile> = SignedOutReply

    suspend fun signOut() {
        forgetSession()
    }

    suspend fun deleteProfile(): Boolean = false

    suspend fun profile(handle: String): SocialReply<SocialProfile> = SignedOutReply

    suspend fun follow(handle: String, on: Boolean): SocialReply<Unit> = SignedOutReply

    suspend fun search(query: String): SocialReply<List<SocialPerson>> = SignedOutReply

    suspend fun follows(handle: String, list: PeopleKind, before: Long?): SocialReply<PeoplePage> =
        SocialReply.Refused(401, "signed_out")

    fun setSharedSoon(item: SocialShare, on: Boolean, done: (Boolean) -> Unit) {
        done(false)
    }

    suspend fun setShared(item: SocialShare, on: Boolean): Boolean = false

    private fun updateLocalShares(me: SocialProfile, item: SocialShare, on: Boolean): SocialProfile = me

    fun pushListeningTimeSoon() {}

    private suspend fun pushListeningTime(force: Boolean) = pushing.withLock { return@withLock }

    suspend fun syncAvatarChoice() {}

    private fun remember(me: SocialProfile, member: Boolean, memberScope: Boolean) {
        _account.value = SocialAccount.SignedOut
    }

    private fun saveSession(value: String) {
        prefs.edit { putString(SessionKey, SecretVault.seal(value, SecretVault.SocialDomain)) }
        SecretGuard.register(GuardSlot, value)
        _session.value = value
    }

    private fun forgetSession() {
        prefs.edit {
            remove(SessionKey)
        }
        SecretGuard.clear(GuardSlot)
        _session.value = null
        _account.value = SocialAccount.SignedOut
        scope.launch { ProfileStore.clearRemotePhoto(context) }
    }

    private fun readSession(): String? {
        val sealed = prefs.getString(SessionKey, null) ?: return null
        val opened = SecretVault.open(sealed, SecretVault.SocialDomain) ?: return null.also { prefs.edit { remove(SessionKey) } }
        SecretGuard.register(GuardSlot, opened)
        return opened
    }

    private companion object {
        const val PrefsName = "socials"
        const val SessionKey = "session"
        const val GuardSlot = "socials"
        val SignedOutReply = SocialReply.Refused(401, "signed_out")
    }
}
