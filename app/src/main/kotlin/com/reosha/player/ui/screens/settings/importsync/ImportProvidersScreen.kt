package com.reosha.player.ui.screens.settings.importsync

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.reosha.player.R
import com.reosha.player.importer.LinkSource
import com.reosha.player.importer.account.AccountService
import com.reosha.player.ui.component.DefaultDialog
import com.reosha.player.ui.component.SettingsGroup
import com.reosha.player.ui.component.SettingsGroupStyle
import com.reosha.player.ui.component.SettingsItem
import com.reosha.player.ui.component.SubSettingsScaffold
import com.reosha.player.viewmodels.ImportSyncViewModel
import com.reosha.player.viewmodels.TransferStep
import com.reosha.player.viewmodels.TransferViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

val CsvTypes = arrayOf("text/*", "application/csv", "application/vnd.ms-excel", "application/octet-stream")
val ZipTypes = arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")
val AllTypes = CsvTypes + ZipTypes

@Composable
fun ImportProvidersScreen(
    navController: NavController,
    viewModel: ImportSyncViewModel = hiltViewModel(),
    transferViewModel: TransferViewModel = hiltViewModel(),
) {
    var linkSource by rememberSaveable { mutableStateOf<LinkSource?>(null) }
    var importError by rememberSaveable { mutableStateOf<String?>(null) }
    var showLocalBackups by remember { mutableStateOf(false) }
    var localBackupUris by remember { mutableStateOf<List<Uri>>(emptyList()) }

    val coroutineScope = rememberCoroutineScope()

    val importStep by transferViewModel.import.collectAsState()
    val transferManifest by transferViewModel.manifest.collectAsState()

    val backupPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        importError = null
        coroutineScope.launch(Dispatchers.IO) {
            val isCsv = transferViewModel.isCsv(uri)
            if (isCsv) {
                viewModel.loadFile(uri, sourceLabel = "Reosha backup")
            } else {
                transferViewModel.check(uri)
                    .onSuccess { manifest ->
                        if (transferViewModel.wantsAudioPermission(manifest)) {
                            // Request audio permission then start restore
                            // The permission request is handled by the activity result launcher
                            // For settings screen, we just show a message
                            importError = "This backup contains local songs. Grant audio permission in system settings to restore them, then try again."
                        } else {
                            transferViewModel.importFrom(uri)
                        }
                    }
                    .onFailure { importError = it.message ?: "Couldn't import that file. Try again." }
            }
        }
    }

    // Handle import step changes
    LaunchedEffect(importStep) {
        when (val now = importStep) {
            TransferStep.Done -> {
                transferViewModel.clearImport()
                // App will restart automatically
            }
            is TransferStep.Failed -> {
                importError = now.message
                transferViewModel.clearImport()
            }
            else -> Unit
        }
    }

    // Scan internal files directory for backup ZIPs
    fun scanLocalBackups() {
        coroutineScope.launch(Dispatchers.IO) {
            val filesDir = transferViewModel.filesDir
            val zipFiles = filesDir.listFiles()?.filter { it.name.endsWith(".zip", ignoreCase = true) }
                ?.map { Uri.fromFile(it) } ?: emptyList()
            localBackupUris = zipFiles
            showLocalBackups = zipFiles.isNotEmpty()
        }
    }

    SubSettingsScaffold(
        title = stringResource(R.string.import_sync_import_title),
        onBack = { navController.navigateUp() },
    ) {
        val loginIcon = painterResource(R.drawable.login)
        val linkIcon = painterResource(R.drawable.link)
        val restoreIcon = painterResource(R.drawable.restore)

        SettingsGroup(
            title = stringResource(R.string.import_providers_signin_header),
            style = SettingsGroupStyle.Grouped,
            items =
                listOf(
                    AccountService.SPOTIFY to stringResource(R.string.import_provider_spotify_desc),
                    AccountService.APPLE_MUSIC to stringResource(R.string.import_provider_apple_music_desc),
                    AccountService.YOUTUBE_MUSIC to stringResource(R.string.import_provider_ytm_desc),
                    AccountService.TIDAL to stringResource(R.string.import_provider_tidal_desc),
                ).map { (service, description) ->
                    SettingsItem(
                        title = { Text(service.label) },
                        highlightKey = "${service.label} account",
                        descriptionText = description,
                        icon = loginIcon,
                        iconShape = CircleShape,
                        onClick = { navController.navigate(accountImportRoute(service)) },
                    )
                },
        )

        Spacer(Modifier.height(16.dp))

        SettingsGroup(
            title = stringResource(R.string.import_providers_link_header),
            style = SettingsGroupStyle.Grouped,
            items =
                LinkSource.entries.map { source ->
                    SettingsItem(
                        title = { Text(source.label) },
                        highlightKey = source.label,
                        descriptionText =
                            when (source) {
                                LinkSource.SPOTIFY -> stringResource(R.string.import_link_spotify_desc)
                                LinkSource.APPLE_MUSIC -> stringResource(R.string.import_link_apple_music_desc)
                                LinkSource.DEEZER -> stringResource(R.string.import_link_deezer_desc)
                                LinkSource.YOUTUBE -> stringResource(R.string.import_link_youtube_desc)
                                LinkSource.SOUNDCLOUD -> stringResource(R.string.import_link_soundcloud_desc)
                            },
                        icon = linkIcon,
                        iconShape = CircleShape,
                        onClick = { linkSource = source },
                    )
                },
        )

        Spacer(Modifier.height(16.dp))

        SettingsGroup(
            title = stringResource(R.string.import_providers_file_header),
            style = SettingsGroupStyle.Grouped,
            items =
                listOf(
                    SettingsItem(
                        title = { Text(stringResource(R.string.import_reosha_backup_title)) },
                        highlightKey = "Reosha backup",
                        descriptionText = stringResource(R.string.import_reosha_backup_desc),
                        icon = painterResource(R.drawable.backup),
                        iconShape = CircleShape,
                        onClick = {
                            importError = null
                            backupPicker.launch(AllTypes)
                        },
                    ),
                    SettingsItem(
                        title = { Text(stringResource(R.string.import_sync_tunemymusic_title)) },
                        highlightKey = "TuneMyMusic CSV",
                        descriptionText = stringResource(R.string.import_tunemymusic_csv_desc),
                        icon = painterResource(R.drawable.web_link),
                        iconShape = CircleShape,
                        onClick = { navController.navigate(ImportTuneMyMusicRoute) },
                    ),
                ),
        )

        // Show local backup files found in app's internal storage
        if (showLocalBackups && localBackupUris.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            SettingsGroup(
                title = stringResource(R.string.import_providers_found_backups_title),
                style = SettingsGroupStyle.Grouped,
                items = localBackupUris.mapIndexed { index: Int, uri: Uri ->
                    SettingsItem(
                        title = { Text("Backup ${index + 1}: ${uri.lastPathSegment}") },
                        highlightKey = "Local backup ${index + 1}",
                        descriptionText = "Found in app's internal storage",
                        icon = restoreIcon,
                        iconShape = CircleShape,
                        onClick = {
                            importError = null
                            coroutineScope.launch(Dispatchers.IO) {
                                transferViewModel.check(uri)
                                    .onSuccess { manifest ->
                                        if (transferViewModel.wantsAudioPermission(manifest)) {
                                            importError = "This backup contains local songs. Grant audio permission in system settings to restore them, then try again."
                                        } else {
                                            transferViewModel.importFrom(uri)
                                        }
                                    }
                                    .onFailure { importError = it.message ?: "Couldn't import that file. Try again." }
                            }
                        },
                    )
                },
            )
        }

        // Button to scan for local backups
        SettingsItem(
            title = { Text(stringResource(R.string.import_providers_scan_local_backups)) },
            highlightKey = "Scan for local backups",
            descriptionText = stringResource(R.string.import_providers_scan_local_backups_desc),
            icon = painterResource(R.drawable.refresh),
            iconShape = CircleShape,
            onClick = { scanLocalBackups() },
        )

        Spacer(Modifier.height(16.dp))

        SettingsGroup(
            title = stringResource(R.string.import_providers_other_header),
            style = SettingsGroupStyle.Grouped,
            items =
                listOf(
                    SettingsItem(
                        title = { Text(stringResource(R.string.import_other_services_title)) },
                        descriptionText = stringResource(R.string.import_other_services_desc),
                        detail = stringResource(R.string.import_other_services_detail),
                        icon = painterResource(R.drawable.library_music),
                        iconShape = CircleShape,
                        onClick = { navController.navigate(ImportTuneMyMusicRoute) },
                    ),
                ),
        )
    }

    linkSource?.let { source ->
        LinkInputDialog(
            source = source,
            onDismiss = { linkSource = null },
            onSubmit = { link ->
                linkSource = null
                viewModel.loadLink(link)
            },
        )
    }

    importError?.let { error ->
        DefaultDialog(
            onDismiss = { importError = null },
            horizontalAlignment = androidx.compose.ui.Alignment.Start,
            title = { Text(stringResource(R.string.import_component_failed_title)) },
            buttons = { androidx.compose.material3.TextButton(onClick = { importError = null }) { Text(stringResource(R.string.import_sync_btn_ok)) } },
        ) {
            Text(error, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
        }
    }

    PendingImportHost(viewModel = viewModel, navController = navController)
}
