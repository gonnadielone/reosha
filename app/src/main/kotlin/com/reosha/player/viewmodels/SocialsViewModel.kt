// the socials page: signing in to mochy's server with discord, and who's signed in

package com.reosha.player.viewmodels

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reosha.player.social.SocialAccount
import com.reosha.player.social.Socials
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SocialsViewModel @Inject constructor(
    private val socials: Socials,
) : ViewModel() {

    val account: StateFlow<SocialAccount> = socials.account

    init {
        viewModelScope.launch { socials.refreshMe() }
    }

    /** Signs straight in when discord already is; otherwise hands back discord's page to open, and finishing there carries on by itself. */
    suspend fun signIn(): Uri? = if (socials.connect()) null else socials.discordLoginUri()

    fun cancelWaiting() = socials.cancelDiscordWait()

    suspend fun pasteCode(code: String): String? = socials.pasteDiscordCode(code)
}
