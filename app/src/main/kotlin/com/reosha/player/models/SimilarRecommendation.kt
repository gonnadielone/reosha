// SimilarRecommendation.kt

package com.reosha.player.models

import com.reosha.player.module.catalog.CatalogItem
import com.reosha.player.db.entities.LocalItem

data class SimilarRecommendation(
    val title: LocalItem,
    val items: List<CatalogItem>,
)
