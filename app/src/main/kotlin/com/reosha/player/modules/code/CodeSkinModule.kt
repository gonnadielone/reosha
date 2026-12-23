// pairs a signed code module with its manifest's look, player, settings and art so a code zip can ship a custom player and live surface

package com.reosha.player.modules.code

import com.reosha.player.module.AccountState
import com.reosha.player.module.DiagnosticStep
import com.reosha.player.module.LookModule
import com.reosha.player.module.LyricsModule
import com.reosha.player.module.MetadataModule
import com.reosha.player.module.MochyModule
import com.reosha.player.module.ModuleArt
import com.reosha.player.module.ModuleIdentity
import com.reosha.player.module.ModuleChoice
import com.reosha.player.module.ModuleFeature
import com.reosha.player.module.ModuleField
import com.reosha.player.module.ModuleFields
import com.reosha.player.module.ModuleHost
import com.reosha.player.module.ModuleInfo
import com.reosha.player.module.ResolveResult
import com.reosha.player.module.SignInSpec
import com.reosha.player.module.SourceModule
import com.reosha.player.module.TrackMetadata
import com.reosha.player.module.TrackQuery
import com.reosha.player.module.bridge.BridgedModule
import com.reosha.player.modules.AudioModule
import com.reosha.player.modules.ModuleAudio
import com.reosha.player.modules.skin.ModuleSkin
import com.reosha.player.modules.skin.SkinGlass
import com.reosha.player.modules.skin.SkinParser
import com.reosha.player.modules.skin.SkinSource
import com.reosha.player.modules.skin.appliedLook
import com.reosha.player.modules.web.FieldRange
import com.reosha.player.modules.web.FieldRanges
import com.reosha.player.modules.web.ManifestSettings
import com.reosha.player.modules.web.WebModuleManifest
import com.reosha.player.modules.web.resolveModuleArt
import com.reosha.player.ui.player.styles.SurfaceSession
import java.io.File

internal class CodeSkinModule private constructor(
    private val inner: BridgedModule,
    private val manifest: WebModuleManifest,
    files: File?,
    nativeDir: File?,
) : SourceModule, LyricsModule, LookModule, MetadataModule, ModuleArt, ModuleFields, ModuleIdentity, SkinSource, FieldRanges, AudioModule, AutoCloseable {

    override val info: ModuleInfo get() = inner.info

    override val skin: ModuleSkin? = SkinParser.parse(
        inner.info.id, inner.info.name, manifest.player, manifest.font, manifest.pages,
        files, base = null, manifest.actions, manifest.glass, manifest.players, manifest.bar, manifest.mini,
        surface = inner.surface, floating = manifest.floating, background = manifest.background,
        appBackground = manifest.appBackground, sheet = manifest.sheet, menu = manifest.menu, sheets = manifest.sheets,
        theme = manifest.theme, lockScreen = manifest.lockScreen, lockScreens = manifest.lockScreens,
    )

    override val adds: Set<ModuleFeature> = buildSet {
        addAll(inner.adds)
        if (skin != null || manifest.lookValues.isNotEmpty()) add(ModuleFeature.Look)
        if (manifest.bringsAudio) add(ModuleFeature.AudioProcessor)
    }

    // its own code may bring a native library of effects as well as scripts
    override val audio: ModuleAudio? = manifest.audio?.let { ModuleAudio(inner.info.id, inner.info.name, it, files, nativeDir) }

    override val signIn: SignInSpec? get() = inner.signIn

    override val choices: List<ModuleChoice> get() = inner.choices

    override val icon: String? = resolveModuleArt(manifest.icon, files, base = null) ?: inner.icon

    override val banner: String? = resolveModuleArt(manifest.banner, files, base = null) ?: inner.banner

    /** its own code draws a live surface, which is what a minigame is */
    val hasSurface: Boolean get() = inner.surface != null

    // the zip's manifest speaks first, then whatever its own code says about itself
    override val category: String? = manifest.categoryName ?: inner.category

    override val subcategory: String? = manifest.subcategoryName ?: inner.subcategory

    override val flairs: List<String> = manifest.flairNames.ifEmpty { inner.flairs }

    private val settings = ManifestSettings(manifest)

    override val fields: List<ModuleField> get() = settings.fields.ifEmpty { inner.fields }

    override val ranges: Map<String, FieldRange> get() = settings.ranges

    override fun onFields(values: Map<String, String>) {
        settings.values = values
        inner.onFields(values)
    }

    override val look: Map<String, String>
        get() = appliedLook(inner.look + settings.look(manifest.lookValues), skin)

    override val glass: SkinGlass? get() = settings.glass(skin?.glass)

    override fun attach(host: ModuleHost) = inner.attach(host)

    override fun accountState(): AccountState = inner.accountState()

    override fun onSignInHeader(name: String, value: String, url: String): Boolean = inner.onSignInHeader(name, value, url)

    override suspend fun verifyAccount(): AccountState = inner.verifyAccount()

    override fun signOut() = inner.signOut()

    override suspend fun resolve(track: TrackQuery, picks: Map<String, String>): ResolveResult = inner.resolve(track, picks)

    override suspend fun diagnose(track: TrackQuery, picks: Map<String, String>, report: (DiagnosticStep) -> Unit): ResolveResult =
        inner.diagnose(track, picks, report)

    override suspend fun lyrics(track: TrackQuery): String? = inner.lyrics(track)

    override suspend fun metadata(track: TrackQuery): TrackMetadata? = inner.metadata(track)

    override fun close() {
        SurfaceSession.release(inner.surface)
        inner.close()
    }

    companion object {
        /** returns [inner] untouched when the manifest has no skin, look or art of its own (so older code zips like js modules stay as-is) */
        fun wrap(inner: BridgedModule, manifest: WebModuleManifest?, files: File?, nativeDir: File? = null): MochyModule {
            if (manifest == null) return inner
            val hasExtras = manifest.changesLook || manifest.icon != null || manifest.banner != null || manifest.settings.isNotEmpty() || manifest.bringsAudio ||
                manifest.categoryName != null || manifest.flairNames.isNotEmpty()
            return if (hasExtras) CodeSkinModule(inner, manifest, files, nativeDir) else inner
        }
    }
}
