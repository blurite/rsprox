package net.rsprox.protocol.rs3v950beta.game.incoming.decoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.incoming.model.events.ClientDetailOptionsStatus
import net.rsprox.protocol.session.Session

@Consistent
internal class ClientDetailOptionsStatusDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<ClientDetailOptionsStatus> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ClientDetailOptionsStatus {
        val version = buffer.g1()
        require(version == SERVER_OPTIONS_VERSION) { "Unsupported RS3 preference version $version" }
        val compatibility1 = buffer.g1()
        val compatibility2 = buffer.g1()
        val antialiasingQuality = buffer.g1()
        val bloom = buffer.g1()
        val brightness = buffer.g1()
        val compatibility6 = buffer.g1()
        val drawDistance = buffer.g1()
        val flickeringEffects = buffer.g1()
        val compatibility9 = buffer.g1()
        val groundBlending = buffer.g1()
        val groundDecor = buffer.g1()
        val compatibility12 = buffer.g1()
        val compatibility13 = buffer.g1()
        val compatibility14 = buffer.g1()
        val shadowQuality = buffer.g1()
        val compatibility16 = buffer.g1()
        val compatibility17 = buffer.g1()
        val compatibility18 = buffer.g1()
        val removeRoof = buffer.g1()
        val compatibility20 = buffer.g1()
        val compatibility21 = buffer.g1()
        val compatibility22 = buffer.g1()
        val textures = buffer.g1()
        val compatibility24 = buffer.g1()
        val compatibility25 = buffer.g1()
        val compatibility26 = buffer.g1()
        val windowMode = buffer.g1()
        val shadows = buffer.g1()
        val lightingQuality = buffer.g1()
        val antialiasingMode = buffer.g1()
        val ambientOcclusion = buffer.g1()
        val reflections = buffer.g1()
        val vsync = buffer.g1()
        val anisotropicFiltering = buffer.g1()
        val volumetricLighting = buffer.g1()
        val maxForegroundFps = buffer.g2()
        val maxBackgroundFps = buffer.g2()
        val gameRenderScale = buffer.g2()
        val interfaceScale = buffer.g2()
        val customCursors = buffer.g1()
        val autoSetup = buffer.g1()
        val compatibility46 = buffer.g1()
        val compatibility47 = buffer.g1()
        val compatibility48 = buffer.g1()
        val compatibility49 = buffer.g1()
        val compatibility50 = buffer.g1()
        val compatibility51 = buffer.g1()
        val mainEffectsVolume = buffer.g1()
        val backgroundEffectsVolume = buffer.g1()
        val speechVolume = buffer.g1()
        val mainMusicVolume = buffer.g1()
        val loginMusicVolume = buffer.g1()
        val compatibility57 = buffer.g1()
        return ClientDetailOptionsStatus(
            version = version,
            compatibility1 = compatibility1,
            compatibility2 = compatibility2,
            setting0 = antialiasingQuality,
            setting1 = bloom,
            setting2 = brightness,
            compatibility6 = compatibility6,
            setting3 = drawDistance,
            setting4 = flickeringEffects,
            compatibility9 = compatibility9,
            setting5 = groundBlending,
            setting6 = groundDecor,
            compatibility12 = compatibility12,
            compatibility13 = compatibility13,
            compatibility14 = compatibility14,
            setting7 = shadowQuality,
            compatibility16 = compatibility16,
            compatibility17 = compatibility17,
            compatibility18 = compatibility18,
            setting8 = removeRoof,
            compatibility20 = compatibility20,
            compatibility21 = compatibility21,
            compatibility22 = compatibility22,
            setting9 = textures,
            compatibility24 = compatibility24,
            compatibility25 = compatibility25,
            compatibility26 = compatibility26,
            setting10 = windowMode,
            setting11 = shadows,
            setting12 = lightingQuality,
            setting13 = antialiasingMode,
            setting14 = ambientOcclusion,
            setting15 = reflections,
            setting16 = vsync,
            setting17 = anisotropicFiltering,
            setting18 = volumetricLighting,
            setting19 = maxForegroundFps,
            setting20 = maxBackgroundFps,
            setting21 = gameRenderScale,
            setting22 = interfaceScale,
            setting23 = customCursors,
            setting24 = autoSetup,
            compatibility46 = compatibility46,
            compatibility47 = compatibility47,
            compatibility48 = compatibility48,
            compatibility49 = compatibility49,
            compatibility50 = compatibility50,
            compatibility51 = compatibility51,
            setting25 = mainEffectsVolume,
            setting26 = backgroundEffectsVolume,
            setting27 = speechVolume,
            setting28 = mainMusicVolume,
            setting29 = loginMusicVolume,
            compatibility57 = compatibility57,
        )
    }

    private companion object {
        const val SERVER_OPTIONS_VERSION = 38
    }
}
