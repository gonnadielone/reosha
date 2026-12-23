// people on mochy for the search page, only once you're signed in to socials, a moment after typing stops

package com.reosha.player.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import com.reosha.player.social.Socials
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class PeopleSearchState(
    val people: List<com.reosha.player.social.SocialPerson> = emptyList(),
    val loading: Boolean = false,
    val signedOut: Boolean = true,
    val unofficial: Boolean = false,
    val offline: Boolean = false,
    val tooShort: Boolean = false,
    val myId: String? = null,
)

@HiltViewModel
class PeopleSearchViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val socials: Socials,
) : ViewModel() {
    val query = MutableStateFlow("")
    val limit = MutableStateFlow(5)
    val includeSelf = MutableStateFlow(false)
    val people: StateFlow<PeopleSearchState> = MutableStateFlow(PeopleSearchState()).asStateFlow()
    val retryTick = MutableStateFlow(0)
    fun retry() {}
}
