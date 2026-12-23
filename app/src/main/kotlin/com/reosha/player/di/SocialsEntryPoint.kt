package com.reosha.player.di

import com.reosha.player.eq.AudioFxService
import com.reosha.player.eq.AudioLabStore
import com.reosha.player.social.SharedPlaylists
import com.reosha.player.social.Socials
import com.reosha.player.together.Together
import com.reosha.player.together.TogetherServers
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// for menus and sheets that aren't tied to a view model, like show in profile or listen together sheets
@EntryPoint
@InstallIn(SingletonComponent::class)
interface SocialsEntryPoint {
    fun socials(): Socials

    fun sharedPlaylists(): SharedPlaylists

    fun together(): Together

    fun togetherServers(): TogetherServers

    fun audioLab(): AudioLabStore

    fun audioFx(): AudioFxService
}
