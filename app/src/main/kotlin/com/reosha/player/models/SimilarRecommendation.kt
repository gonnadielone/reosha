// SimilarRecommendation.kt

package com.reosha.player.models

import com.music.innertube.models.YTItem
import com.reosha.player.db.entities.LocalItem

data class SimilarRecommendation(
    val title: LocalItem,
    val items: List<YTItem>,
)
