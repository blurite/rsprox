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
        return ClientDetailOptionsStatus(
            version = version,
            compatibility1 = buffer.g1(),
            compatibility2 = buffer.g1(),
            antialiasingQuality = buffer.g1(),
            bloom = buffer.g1(),
            brightness = buffer.g1(),
            compatibility6 = buffer.g1(),
            drawDistance = buffer.g1(),
            flickeringEffects = buffer.g1(),
            compatibility9 = buffer.g1(),
            groundBlending = buffer.g1(),
            groundDecor = buffer.g1(),
            compatibility12 = buffer.g1(),
            compatibility13 = buffer.g1(),
            compatibility14 = buffer.g1(),
            shadowQuality = buffer.g1(),
            compatibility16 = buffer.g1(),
            compatibility17 = buffer.g1(),
            compatibility18 = buffer.g1(),
            removeRoof = buffer.g1(),
            compatibility20 = buffer.g1(),
            compatibility21 = buffer.g1(),
            compatibility22 = buffer.g1(),
            textures = buffer.g1(),
            compatibility24 = buffer.g1(),
            compatibility25 = buffer.g1(),
            compatibility26 = buffer.g1(),
            windowMode = buffer.g1(),
            shadows = buffer.g1(),
            lightingQuality = buffer.g1(),
            antialiasingMode = buffer.g1(),
            ambientOcclusion = buffer.g1(),
            reflections = buffer.g1(),
            vsync = buffer.g1(),
            anisotropicFiltering = buffer.g1(),
            volumetricLighting = buffer.g1(),
            maxForegroundFps = buffer.g2(),
            maxBackgroundFps = buffer.g2(),
            gameRenderScale = buffer.g2(),
            interfaceScale = buffer.g2(),
            customCursors = buffer.g1(),
            autoSetup = buffer.g1(),
            compatibility46 = buffer.g1(),
            compatibility47 = buffer.g1(),
            compatibility48 = buffer.g1(),
            compatibility49 = buffer.g1(),
            compatibility50 = buffer.g1(),
            compatibility51 = buffer.g1(),
            mainEffectsVolume = buffer.g1(),
            backgroundEffectsVolume = buffer.g1(),
            speechVolume = buffer.g1(),
            mainMusicVolume = buffer.g1(),
            loginMusicVolume = buffer.g1(),
            compatibility57 = buffer.g1(),
        )
    }

    private companion object {
        const val SERVER_OPTIONS_VERSION = 38
    }
}
