// ItemsPage.kt

package com.reosha.player.models

import com.reosha.player.module.catalog.CatalogItem

data class ItemsPage(
    val items: List<CatalogItem>,
    val continuation: String?,
)
