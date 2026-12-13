package net.rsprox.protocol.rs3.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.events.ClientDetailOptionsStatus

@Consistent
public class ClientDetailOptionsStatusEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, ClientDetailOptionsStatus> {
    override fun encode(
        buffer: JagByteBuf,
        message: ClientDetailOptionsStatus,
    ) {
        require(message.version == SERVER_OPTIONS_VERSION) { "Unsupported RS3 preference version ${message.version}" }
        buffer.p1(message.version)
        buffer.p1(message.compatibility1)
        buffer.p1(message.compatibility2)
        buffer.p1(message.antialiasingQuality)
        buffer.p1(message.bloom)
        buffer.p1(message.brightness)
        buffer.p1(message.compatibility6)
        buffer.p1(message.drawDistance)
        buffer.p1(message.flickeringEffects)
        buffer.p1(message.compatibility9)
        buffer.p1(message.groundBlending)
        buffer.p1(message.groundDecor)
        buffer.p1(message.compatibility12)
        buffer.p1(message.compatibility13)
        buffer.p1(message.compatibility14)
        buffer.p1(message.shadowQuality)
        buffer.p1(message.compatibility16)
        buffer.p1(message.compatibility17)
        buffer.p1(message.compatibility18)
        buffer.p1(message.removeRoof)
        buffer.p1(message.compatibility20)
        buffer.p1(message.compatibility21)
        buffer.p1(message.compatibility22)
        buffer.p1(message.textures)
        buffer.p1(message.compatibility24)
        buffer.p1(message.compatibility25)
        buffer.p1(message.compatibility26)
        buffer.p1(message.windowMode)
        buffer.p1(message.shadows)
        buffer.p1(message.lightingQuality)
        buffer.p1(message.antialiasingMode)
        buffer.p1(message.ambientOcclusion)
        buffer.p1(message.reflections)
        buffer.p1(message.vsync)
        buffer.p1(message.anisotropicFiltering)
        buffer.p1(message.volumetricLighting)
        buffer.p2(message.maxForegroundFps)
        buffer.p2(message.maxBackgroundFps)
        buffer.p2(message.gameRenderScale)
        buffer.p2(message.interfaceScale)
        buffer.p1(message.customCursors)
        buffer.p1(message.autoSetup)
        buffer.p1(message.compatibility46)
        buffer.p1(message.compatibility47)
        buffer.p1(message.compatibility48)
        buffer.p1(message.compatibility49)
        buffer.p1(message.compatibility50)
        buffer.p1(message.compatibility51)
        buffer.p1(message.mainEffectsVolume)
        buffer.p1(message.backgroundEffectsVolume)
        buffer.p1(message.speechVolume)
        buffer.p1(message.mainMusicVolume)
        buffer.p1(message.loginMusicVolume)
        buffer.p1(message.compatibility57)
    }

    private companion object {
        const val SERVER_OPTIONS_VERSION = 38
    }
}
