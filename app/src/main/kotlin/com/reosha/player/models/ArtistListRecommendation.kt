// ArtistListRecommendation.kt

package com.reosha.player.models

import com.reosha.player.module.catalog.CatalogItem

data class ArtistGroup(
    val artistName: String,
    val artistId: String?,
    val artistThumbnailUrl: String?,
    val items: List<CatalogItem>,
)
