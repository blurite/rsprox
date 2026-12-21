package net.rsprox.transcriber.text

import net.rsprox.cache.api.Cache
import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.game.incoming.model.buttons.If1Button
import net.rsprox.protocol.game.incoming.model.buttons.If3Button
import net.rsprox.protocol.game.incoming.model.buttons.IfButtonD
import net.rsprox.protocol.game.incoming.model.buttons.IfButtonT
import net.rsprox.protocol.game.incoming.model.buttons.IfScriptTrigger
import net.rsprox.protocol.game.incoming.model.buttons.IfSubOp
import net.rsprox.protocol.game.incoming.model.clan.AffinedClanSettingsAddBannedFromChannel
import net.rsprox.protocol.game.incoming.model.clan.AffinedClanSettingsSetMutedFromChannel
import net.rsprox.protocol.game.incoming.model.clan.ClanChannelFullRequest
import net.rsprox.protocol.game.incoming.model.clan.ClanChannelKickUser
import net.rsprox.protocol.game.incoming.model.clan.ClanSettingsFullRequest
import net.rsprox.protocol.game.incoming.model.events.EventAppletFocus
import net.rsprox.protocol.game.incoming.model.events.EventCameraPosition
import net.rsprox.protocol.game.incoming.model.events.EventKeyboard
import net.rsprox.protocol.game.incoming.model.events.EventMouseClick
import net.rsprox.protocol.game.incoming.model.events.EventMouseMove
import net.rsprox.protocol.game.incoming.model.events.EventMouseScroll
import net.rsprox.protocol.game.incoming.model.events.EventNativeMouseClick
import net.rsprox.protocol.game.incoming.model.events.EventNativeMouseClickV2
import net.rsprox.protocol.game.incoming.model.events.EventNativeMouseMove
import net.rsprox.protocol.game.incoming.model.friendchat.FriendChatJoinLeave
import net.rsprox.protocol.game.incoming.model.friendchat.FriendChatKick
import net.rsprox.protocol.game.incoming.model.friendchat.FriendChatSetRank
import net.rsprox.protocol.game.incoming.model.locs.ExamineLoc
import net.rsprox.protocol.game.incoming.model.locs.ExamineLocV2
import net.rsprox.protocol.game.incoming.model.locs.OpLoc
import net.rsprox.protocol.game.incoming.model.locs.OpLocTV2
import net.rsprox.protocol.game.incoming.model.locs.OpLocTV3
import net.rsprox.protocol.game.incoming.model.locs.OpLocV2
import net.rsprox.protocol.game.incoming.model.locs.OpLocV3
import net.rsprox.protocol.game.incoming.model.messaging.MessagePrivate
import net.rsprox.protocol.game.incoming.model.messaging.MessagePublic
import net.rsprox.protocol.game.incoming.model.misc.client.ConnectionTelemetry
import net.rsprox.protocol.game.incoming.model.misc.client.DetectModifiedClient
import net.rsprox.protocol.game.incoming.model.misc.client.Idle
import net.rsprox.protocol.game.incoming.model.misc.client.MapBuildComplete
import net.rsprox.protocol.game.incoming.model.misc.client.MembershipPromotionEligibility
import net.rsprox.protocol.game.incoming.model.misc.client.NoTimeout
import net.rsprox.protocol.game.incoming.model.misc.client.RSevenStatus
import net.rsprox.protocol.game.incoming.model.misc.client.ReflectionCheckReply
import net.rsprox.protocol.game.incoming.model.misc.client.SendPingReply
import net.rsprox.protocol.game.incoming.model.misc.client.SoundJingleEnd
import net.rsprox.protocol.game.incoming.model.misc.client.WindowStatus
import net.rsprox.protocol.game.incoming.model.misc.user.BugReport
import net.rsprox.protocol.game.incoming.model.misc.user.ClickWorldMap
import net.rsprox.protocol.game.incoming.model.misc.user.ClientCheat
import net.rsprox.protocol.game.incoming.model.misc.user.CloseModal
import net.rsprox.protocol.game.incoming.model.misc.user.ExitFreecam
import net.rsprox.protocol.game.incoming.model.misc.user.HiscoreRequest
import net.rsprox.protocol.game.incoming.model.misc.user.IfCrmViewOp
import net.rsprox.protocol.game.incoming.model.misc.user.MoveGameClick
import net.rsprox.protocol.game.incoming.model.misc.user.MoveMinimapClick
import net.rsprox.protocol.game.incoming.model.misc.user.SendSnapshot
import net.rsprox.protocol.game.incoming.model.misc.user.SetChatFilterSettings
import net.rsprox.protocol.game.incoming.model.misc.user.SetHeading
import net.rsprox.protocol.game.incoming.model.misc.user.Teleport
import net.rsprox.protocol.game.incoming.model.misc.user.UpdatePlayerModel
import net.rsprox.protocol.game.incoming.model.npcs.ExamineNpc
import net.rsprox.protocol.game.incoming.model.npcs.OpNpc
import net.rsprox.protocol.game.incoming.model.npcs.OpNpcTV2
import net.rsprox.protocol.game.incoming.model.npcs.OpNpcV2
import net.rsprox.protocol.game.incoming.model.objs.ExamineObjV2
import net.rsprox.protocol.game.incoming.model.objs.OpObj
import net.rsprox.protocol.game.incoming.model.objs.OpObjTV2
import net.rsprox.protocol.game.incoming.model.objs.OpObjV2
import net.rsprox.protocol.game.incoming.model.players.OpPlayer
import net.rsprox.protocol.game.incoming.model.players.OpPlayerTV2
import net.rsprox.protocol.game.incoming.model.resumed.ResumePCountDialog
import net.rsprox.protocol.game.incoming.model.resumed.ResumePLongDialog
import net.rsprox.protocol.game.incoming.model.resumed.ResumePNameDialog
import net.rsprox.protocol.game.incoming.model.resumed.ResumePObjDialog
import net.rsprox.protocol.game.incoming.model.resumed.ResumePStringDialog
import net.rsprox.protocol.game.incoming.model.resumed.ResumePauseButton
import net.rsprox.protocol.game.incoming.model.social.FriendListAdd
import net.rsprox.protocol.game.incoming.model.social.FriendListDel
import net.rsprox.protocol.game.incoming.model.social.IgnoreListAdd
import net.rsprox.protocol.game.incoming.model.social.IgnoreListDel
import net.rsprox.protocol.game.incoming.model.worldentities.OpWorldEntity
import net.rsprox.protocol.game.incoming.model.worldentities.OpWorldEntity6
import net.rsprox.protocol.game.incoming.model.worldentities.OpWorldEntityT
import net.rsprox.protocol.reflection.ReflectionCheck
import net.rsprox.shared.ScriptVarType
import net.rsprox.shared.filters.PropertyFilter
import net.rsprox.shared.filters.PropertyFilterSet
import net.rsprox.shared.filters.PropertyFilterSetStore
import net.rsprox.shared.property.ChildProperty
import net.rsprox.shared.property.NamedEnum
import net.rsprox.shared.property.Property
import net.rsprox.shared.property.RootProperty
import net.rsprox.shared.property.any
import net.rsprox.shared.property.boolean
import net.rsprox.shared.property.com
import net.rsprox.shared.property.filteredBoolean
import net.rsprox.shared.property.filteredInt
import net.rsprox.shared.property.filteredNamedEnum
import net.rsprox.shared.property.filteredScriptVarType
import net.rsprox.shared.property.filteredString
import net.rsprox.shared.property.formattedInt
import net.rsprox.shared.property.formattedLong
import net.rsprox.shared.property.group
import net.rsprox.shared.property.identifiedMultinpc
import net.rsprox.shared.property.identifiedNpc
import net.rsprox.shared.property.identifiedPlayer
import net.rsprox.shared.property.identifiedWorldEntity
import net.rsprox.shared.property.int
import net.rsprox.shared.property.long
import net.rsprox.shared.property.namedEnum
import net.rsprox.shared.property.scriptVarType
import net.rsprox.shared.property.string
import net.rsprox.shared.property.unidentifiedNpc
import net.rsprox.shared.property.unidentifiedPlayer
import net.rsprox.shared.property.unidentifiedWorldEntity
import net.rsprox.shared.settings.Setting
import net.rsprox.shared.settings.SettingSet
import net.rsprox.shared.settings.SettingSetStore
import net.rsprox.transcriber.interfaces.ClientPacketTranscriber
import net.rsprox.transcriber.state.SessionState
import java.awt.event.KeyEvent
import java.text.DecimalFormat
import java.text.NumberFormat

@Suppress("SpellCheckingInspection", "DuplicatedCode")
public open class TextClientPacketTranscriber(
    private val sessionState: SessionState,
    private val cache: Cache,
    private val filterSetStore: PropertyFilterSetStore,
    private val settingSetStore: SettingSetStore,
) : ClientPacketTranscriber {
    private val root: RootProperty
        get() = checkNotNull(sessionState.root.last())
    private val filters: PropertyFilterSet
        get() = filterSetStore.getActive()

    private fun includePacket(filter: PropertyFilter): Boolean {
        return sessionState.retainedTranscript.include(filter, filters)
    }

    private val settings: SettingSet
        get() = settingSetStore.getActive()

    private fun omit() {
        sessionState.deleteRoot()
    }

    private fun Property.npc(index: Int): ChildProperty<*> {
        val world = sessionState.getActiveWorld()
        val npc = world.getNpcOrNull(index) ?: return unidentifiedNpc(index)
        val finalIndex = sessionState.retainedTranscript.actorIndex(index, settings, Setting.HIDE_NPC_INDICES)
        val multinpc = sessionState.resolveMultinpc(npc.id, cache)
        val coordinate = world.captureInstanceCoord(npc.coord)
        val angle = npc.angle
        return appendInstanceCoordinate(coordinate, settings, sessionState.retainedTranscript.enabled) { coord ->
            if (multinpc != null) {
                identifiedMultinpc(
                    finalIndex,
                    npc.id,
                    multinpc.id,
                    multinpc.name,
                    coord.level,
                    coord.x,
                    coord.z,
                    angle,
                )
            } else {
                identifiedNpc(
                    finalIndex,
                    npc.id,
                    npc.name ?: "null",
                    coord.level,
                    coord.x,
                    coord.z,
                    angle,
                )
            }
        }
    }

    private fun Property.player(
        index: Int,
        name: String = "player",
    ): ChildProperty<*> {
        val player = sessionState.getPlayerOrNull(index)
        val finalIndex = sessionState.retainedTranscript.actorIndex(index, settings, Setting.PLAYER_HIDE_INDEX)
        return if (player != null) {
            val coordinate = sessionState.getActiveWorld().captureInstanceCoord(player.coord)
            appendInstanceCoordinate(coordinate, settings, sessionState.retainedTranscript.enabled) { coord ->
                identifiedPlayer(
                    finalIndex,
                    player.name,
                    coord.level,
                    coord.x,
                    coord.z,
                    name,
                )
            }
        } else {
            unidentifiedPlayer(index, name)
        }
    }

    private fun Property.worldEntity(
        index: Int,
        name: String = "worldentity",
    ): ChildProperty<*> {
        val world = sessionState.getWorldOrNull(index)
        return if (world != null) {
            val coordinate = sessionState.getWorld(-1).captureInstanceCoord(world.coord)
            appendInstanceCoordinate(coordinate, settings, sessionState.retainedTranscript.enabled) { coord ->
                identifiedWorldEntity(
                    index,
                    world.id,
                    coord.level,
                    coord.x,
                    coord.z,
                    world.sizeX,
                    world.sizeZ,
                    world.coordFine.x,
                    world.coordFine.z,
                    world.centerFineOffsetX,
                    world.centerFineOffsetZ,
                    name,
                )
            }
        } else {
            unidentifiedWorldEntity(index, name)
        }
    }

    private fun Property.coordGrid(
        level: Int,
        x: Int,
        z: Int,
        name: String = "coord",
    ): ChildProperty<*> {
        val coordinate = sessionState.getActiveWorld().captureInstanceCoord(CoordGrid(level, x, z))
        return appendInstanceCoordGrid(coordinate, settings, sessionState.retainedTranscript.enabled, name)
    }

    override fun if1Button(message: If1Button) {
        if (!includePacket(PropertyFilter.IF_BUTTON)) return omit()
        root.com(message.interfaceId, message.componentId)
    }

    override fun if3Button(message: If3Button) {
        if (!includePacket(PropertyFilter.IF_BUTTON)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.filteredInt("sub", message.sub, -1)
        root.filteredScriptVarType("obj", ScriptVarType.OBJ, message.obj, -1)
    }

    override fun ifButtonX(message: If3Button) {
        if (!includePacket(PropertyFilter.IF_BUTTON)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.filteredInt("sub", message.sub, -1)
        root.filteredScriptVarType("obj", ScriptVarType.OBJ, message.obj, -1)
        root.int("op", message.op)
    }

    override fun ifSubOp(message: IfSubOp) {
        if (!includePacket(PropertyFilter.IF_BUTTON)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.int("op", message.op)
        root.int("subop", message.subop)
        root.filteredInt("sub", message.sub, -1)
        root.filteredScriptVarType("obj", ScriptVarType.OBJ, message.obj, -1)
    }

    override fun ifButtonD(message: IfButtonD) {
        if (!includePacket(PropertyFilter.IF_BUTTOND)) return omit()
        root.com("selectcom", message.selectedInterfaceId, message.selectedComponentId)
        root.filteredInt("selectedsub", message.selectedSub, -1)
        root.filteredScriptVarType("selectedobj", ScriptVarType.OBJ, message.selectedObj, -1)
        root.com("targetcom", message.targetInterfaceId, message.targetComponentId)
        root.filteredInt("targetsub", message.targetSub, -1)
        root.filteredScriptVarType("targetobj", ScriptVarType.OBJ, message.targetObj, -1)
    }

    override fun ifButtonT(message: IfButtonT) {
        if (!includePacket(PropertyFilter.IF_BUTTONT)) return omit()
        root.com("selectcom", message.selectedInterfaceId, message.selectedComponentId)
        root.filteredInt("selectedsub", message.selectedSub, -1)
        root.filteredScriptVarType("selectedobj", ScriptVarType.OBJ, message.selectedObj, -1)
        root.com("targetcom", message.targetInterfaceId, message.targetComponentId)
        root.filteredInt("targetsub", message.targetSub, -1)
        root.filteredScriptVarType("targetobj", ScriptVarType.OBJ, message.targetObj, -1)
    }

    override fun ifScriptTrigger(message: IfScriptTrigger) {
        if (!includePacket(PropertyFilter.IF_RUNSCRIPT)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.filteredInt("sub", message.sub, -1)
        root.filteredScriptVarType("obj", ScriptVarType.OBJ, message.obj, -1)
        root.int("crc", message.crc)
        root.any("payload", message.bytes.contentToString())
    }

    override fun affinedClanSettingsAddBannedFromChannel(message: AffinedClanSettingsAddBannedFromChannel) {
        if (!includePacket(PropertyFilter.AFFINEDCLANSETTINGS_ADDBANNED_FROMCHANNEL)) return omit()
        root.string("name", message.name)
        root.int("clanid", message.clanId)
        root.int("memberindex", message.memberIndex)
    }

    override fun affinedClanSettingsSetMutedFromChannel(message: AffinedClanSettingsSetMutedFromChannel) {
        if (!includePacket(PropertyFilter.AFFINEDCLANSETTINGS_SETMUTED_FROMCHANNEL)) return omit()
        root.string("name", message.name)
        root.int("clanid", message.clanId)
        root.int("memberindex", message.memberIndex)
        root.boolean("muted", message.muted)
    }

    override fun clanChannelFullRequest(message: ClanChannelFullRequest) {
        if (!includePacket(PropertyFilter.CLANCHANNEL_FULL_REQUEST)) return omit()
        root.int("clanid", message.clanId)
    }

    override fun clanChannelKickUser(message: ClanChannelKickUser) {
        if (!includePacket(PropertyFilter.CLANCHANNEL_KICKUSER)) return omit()
        root.string("name", message.name)
        root.int("clanid", message.clanId)
        root.int("memberindex", message.memberIndex)
    }

    override fun clanSettingsFullRequest(message: ClanSettingsFullRequest) {
        if (!includePacket(PropertyFilter.CLANSETTINGS_FULL_REQUEST)) return omit()
        root.int("clanid", message.clanId)
    }

    override fun eventAppletFocus(message: EventAppletFocus) {
        if (!includePacket(PropertyFilter.EVENT_APPLET_FOCUS)) return omit()
        root.boolean("infocus", message.inFocus)
    }

    override fun eventCameraPosition(message: EventCameraPosition) {
        if (!includePacket(PropertyFilter.EVENT_CAMERA_POSITION)) return omit()
        root.int("anglex", message.angleX)
        root.int("angley", message.angleY)
    }

    override fun eventKeyboard(message: EventKeyboard) {
        if (!includePacket(PropertyFilter.EVENT_KEYBOARD)) return omit()
        root.formattedInt("lasttransmitted", message.lastTransmittedKeyPress, MS_NUMBER_FORMAT)
        root.string(
            "keys",
            message
                .keysPressed
                .toAwtKeyCodeIntArray()
                .joinToString(prefix = "[", postfix = "]") { KeyEvent.getKeyText(it) },
        )
    }

    override fun eventMouseClick(message: EventMouseClick) {
        if (!includePacket(PropertyFilter.EVENT_MOUSE_CLICK)) return omit()
        root.formattedInt("lasttransmitted", message.lastTransmittedMouseClick, MS_NUMBER_FORMAT)
        root.int("x", message.x)
        root.int("y", message.y)
        root.boolean("rightclick", message.rightClick)
    }

    override fun eventNativeMouseClickV2(message: EventNativeMouseClickV2) {
        if (!includePacket(PropertyFilter.EVENT_MOUSE_CLICK)) return omit()
        root.formattedInt("lasttransmitted", message.lastTransmittedMouseClick, MS_NUMBER_FORMAT)
        root.int("x", message.x)
        root.int("y", message.y)
        root.boolean("rightclick", message.rightClick)
        root.int("code", message.code)
    }

    override fun eventMouseMove(message: EventMouseMove) {
        val recordings =
            sessionState.mouseTracker.capture(
                message.stepExcess,
                message.endExcess,
                message.movements,
            )
        if (!includePacket(PropertyFilter.EVENT_MOUSE_MOVE)) return omit()
        root.group("MOVEMENTS") {
            for (recording in recordings) {
                group("MOVEMENT") {
                    formattedInt("time", recording.time, MS_NUMBER_FORMAT)
                    formattedInt("x", recording.x)
                    formattedInt("y", recording.y)
                }
            }
        }
    }

    override fun eventMouseScroll(message: EventMouseScroll) {
        if (!includePacket(PropertyFilter.EVENT_MOUSE_SCROLL)) return omit()
        root.int("rotation", message.mouseWheelRotation)
    }

    override fun eventNativeMouseClick(message: EventNativeMouseClick) {
        if (!includePacket(PropertyFilter.EVENT_NATIVE_MOUSE_CLICK)) return omit()
        root.formattedInt("lasttransmitted", message.lastTransmittedMouseClick, MS_NUMBER_FORMAT)
        root.int("x", message.x)
        root.int("y", message.y)
        root.int("code", message.code)
    }

    override fun eventNativeMouseMove(message: EventNativeMouseMove) {
        val recordings =
            sessionState.nativeMouseTracker.capture(
                message.stepExcess,
                message.endExcess,
                message.movements,
            )
        if (!includePacket(PropertyFilter.EVENT_NATIVE_MOUSE_MOVE)) return omit()
        root.group("MOVEMENTS") {
            for (recording in recordings) {
                group("MOVEMENT") {
                    formattedInt("time", recording.time, MS_NUMBER_FORMAT)
                    formattedInt("x", recording.x)
                    formattedInt("y", recording.y)
                    int("lastmousebutton", recording.lastMouseButton)
                }
            }
        }
    }

    override fun friendChatJoinLeave(message: FriendChatJoinLeave) {
        if (!includePacket(PropertyFilter.FRIENDCHAT_JOIN_LEAVE)) return omit()
        root.string("name", message.name)
    }

    override fun friendChatKick(message: FriendChatKick) {
        if (!includePacket(PropertyFilter.FRIENDCHAT_KICK)) return omit()
        root.string("name", message.name)
    }

    override fun friendChatSetRank(message: FriendChatSetRank) {
        if (!includePacket(PropertyFilter.FRIENDCHAT_SETRANK)) return omit()
        root.string("name", message.name)
        root.int("rank", message.rank)
    }

    override fun opLoc(message: OpLoc) {
        if (!includePacket(PropertyFilter.OPLOC)) return omit()
        root.scriptVarType("id", ScriptVarType.LOC, message.id)
        root.coordGrid(sessionState.level(), message.x, message.z)
        root.filteredBoolean("ctrl", message.controlKey)
    }

    override fun opLocV2(message: OpLocV2) {
        if (!includePacket(PropertyFilter.OPLOC)) return omit()
        root.scriptVarType("id", ScriptVarType.LOC, message.id)
        root.coordGrid(sessionState.level(), message.x, message.z)
        root.filteredBoolean("ctrl", message.controlKey)
        root.filteredInt("subop", message.subop, 0)
    }

    override fun opLocV3(message: OpLocV3) {
        if (!includePacket(PropertyFilter.OPLOC)) return omit()
        root.scriptVarType("id", ScriptVarType.LOC, message.id)
        root.coordGrid(sessionState.level(), message.x, message.z)
        root.filteredBoolean("ctrl", message.controlKey)
        root.filteredInt("subop", message.subop, 0)
    }

    override fun examineLoc(message: ExamineLoc) {
        if (!includePacket(PropertyFilter.OPLOC)) return omit()
        root.scriptVarType("id", ScriptVarType.LOC, message.id)
    }

    override fun examineLocV2(message: ExamineLocV2) {
        if (!includePacket(PropertyFilter.OPLOC)) return omit()
        root.scriptVarType("id", ScriptVarType.LOC, message.id)
    }

    override fun opLocTV2(message: OpLocTV2) {
        if (!includePacket(PropertyFilter.OPLOCT)) return omit()
        root.scriptVarType("id", ScriptVarType.LOC, message.id)
        root.coordGrid(sessionState.level(), message.x, message.z)
        root.filteredBoolean("ctrl", message.controlKey)
        root.com(message.selectedInterfaceId, message.selectedComponentId)
        root.filteredInt("sub", message.selectedSub, -1)
        root.filteredScriptVarType("obj", ScriptVarType.OBJ, message.selectedObj, -1)
    }

    override fun opLocTV3(message: OpLocTV3) {
        if (!includePacket(PropertyFilter.OPLOCT)) return omit()
        root.scriptVarType("id", ScriptVarType.LOC, message.id)
        root.coordGrid(sessionState.level(), message.x, message.z)
        root.filteredBoolean("ctrl", message.controlKey)
        root.com(message.selectedInterfaceId, message.selectedComponentId)
        root.filteredInt("sub", message.selectedSub, -1)
        root.filteredScriptVarType("obj", ScriptVarType.OBJ, message.selectedObj, -1)
    }

    override fun messagePrivateClient(message: MessagePrivate) {
        if (!includePacket(PropertyFilter.MESSAGE_PRIVATE_CLIENT)) return omit()
        root.string("name", message.name)
        root.string("message", message.message)
    }

    override fun messagePublic(message: MessagePublic) {
        if (!includePacket(PropertyFilter.MESSAGE_PUBLIC)) return omit()
        root.int("type", message.type)
        root.filteredInt("colour", message.colour, 0)
        root.filteredInt("effect", message.effect, 0)
        root.filteredInt("clantype", message.clanType, -1)
        root.string("message", message.message)
        root.filteredString("pattern", message.pattern?.asByteArray()?.contentToString(), null)
    }

    override fun detectModifiedClient(message: DetectModifiedClient) {
        if (!includePacket(PropertyFilter.DETECT_MODIFIED_CLIENT)) return omit()
        root.formattedInt("code", message.code)
    }

    override fun idle(message: Idle) {
        if (!includePacket(PropertyFilter.IDLE)) return omit()
    }

    override fun mapBuildComplete(message: MapBuildComplete) {
        if (!includePacket(PropertyFilter.MAP_BUILD_COMPLETE)) return omit()
    }

    override fun membershipPromotionEligibility(message: MembershipPromotionEligibility) {
        if (!includePacket(PropertyFilter.MEMBERSHIP_PROMOTION_ELIGIBILITY)) return omit()
        root.int("introductoryprice", message.eligibleForIntroductoryPrice)
        root.int("trialpurchase", message.eligibleForTrialPurchase)
    }

    override fun noTimeout(message: NoTimeout) {
        if (!includePacket(PropertyFilter.NO_TIMEOUT)) return omit()
    }

    override fun reflectionCheckReply(message: ReflectionCheckReply) {
        if (!includePacket(PropertyFilter.REFLECTION_CHECK_REPLY)) return omit()
        root.formattedInt("id", message.id)
        for (result in message.result) {
            when (result) {
                is ReflectionCheckReply.ErrorResult<*, *> -> {
                    root.group("Error") {
                        when (val res = result.check) {
                            is ReflectionCheck.GetFieldModifiers -> {
                                group("GET_FIELD_MODIFIERS") {
                                    string("classname", res.className)
                                    string("fieldname", res.fieldName)
                                }
                            }
                            is ReflectionCheck.GetFieldValue -> {
                                group("GET_FIELD_VALUE") {
                                    string("classname", res.className)
                                    string("fieldname", res.fieldName)
                                }
                            }
                            is ReflectionCheck.GetMethodModifiers -> {
                                group("GET_METHOD_MODIFIERS") {
                                    string("classname", res.className)
                                    string("methodname", res.methodName)
                                    string("returnclass", res.returnClass)
                                    any("parameterclasses", res.parameterClasses.toString())
                                }
                            }
                            is ReflectionCheck.InvokeMethod -> {
                                group("INVOKE_METHOD") {
                                    string("classname", res.className)
                                    string("methodname", res.methodName)
                                    string("returnclass", res.returnClass)
                                    any("parameterclasses", res.parameterClasses.toString())
                                    any(
                                        "parametervalues",
                                        res.parameterValues
                                            .map { it.contentToString() }
                                            .toString(),
                                    )
                                }
                            }
                            is ReflectionCheck.SetFieldValue -> {
                                group("SET_FIELD_VALUE") {
                                    string("classname", res.className)
                                    string("fieldname", res.fieldName)
                                    int("value", res.value)
                                }
                            }
                        }
                        when (val throwable = result.throwable) {
                            is ReflectionCheckReply.ErrorResult.ThrowableResultType.ConstructionThrowable<*> -> {
                                string("constructionThrowable", throwable.throwableClass.toString())
                            }
                            is ReflectionCheckReply.ErrorResult.ThrowableResultType.ExecutionThrowable<*> -> {
                                string("executionThrowable", throwable.throwableClass.toString())
                            }
                        }
                    }
                }

                is ReflectionCheckReply.GetFieldModifiersResult -> {
                    root.group("GetFieldModifiers") {
                        string("classname", result.check.className)
                        string("fieldname", result.check.fieldName)
                        int("modifiers", result.modifiers)
                    }
                }
                is ReflectionCheckReply.GetFieldValueResult -> {
                    root.group("GetFieldValue") {
                        string("classname", result.check.className)
                        string("fieldname", result.check.fieldName)
                        int("value", result.value)
                    }
                }
                is ReflectionCheckReply.GetMethodModifiersResult -> {
                    root.group("GetMethodModifiers") {
                        string("classname", result.check.className)
                        string("methodname", result.check.methodName)
                        string("returnclass", result.check.returnClass)
                        any("parameterclasses", result.check.parameterClasses.toString())
                        int("modifiers", result.modifiers)
                    }
                }
                is ReflectionCheckReply.InvokeMethodResult<*> -> {
                    root.group("InvokeMethod") {
                        string("classname", result.check.className)
                        string("methodname", result.check.methodName)
                        string("returnclass", result.check.returnClass)
                        any("parameterclasses", result.check.parameterClasses.toString())
                        any(
                            "parametervalues",
                            result.check.parameterValues
                                .map { it.contentToString() }
                                .toString(),
                        )
                        when (val res = result.result) {
                            ReflectionCheckReply.NullReturnValue -> {
                                string("result", null)
                            }
                            is ReflectionCheckReply.NumberReturnValue -> {
                                long("result", res.longValue)
                            }
                            is ReflectionCheckReply.StringReturnValue -> {
                                string("result", res.stringValue)
                            }
                            ReflectionCheckReply.UnknownReturnValue -> {
                                string("result", "unknown")
                            }
                        }
                    }
                }
                is ReflectionCheckReply.SetFieldValueResult -> {
                    root.group("SetFieldValue") {
                        string("classname", result.check.className)
                        string("fieldname", result.check.fieldName)
                        int("value", result.check.value)
                    }
                }
            }
        }
    }

    override fun sendPingReply(message: SendPingReply) {
        if (!includePacket(PropertyFilter.SEND_PING_REPLY)) return omit()
        root.int("fps", message.fps)
        root.int("gcpercenttime", message.gcPercentTime)
        root.int("value1", message.value1)
        root.int("value2", message.value2)
    }

    override fun soundJingleEnd(message: SoundJingleEnd) {
        if (!includePacket(PropertyFilter.SOUND_JINGLEEND)) return omit()
        root.scriptVarType("id", ScriptVarType.JINGLE, message.jingleId)
    }

    override fun connectionTelemetry(message: ConnectionTelemetry) {
        if (!includePacket(PropertyFilter.CONNECTION_TELEMETRY)) return omit()
        root.formattedInt("connectionlostduration", message.connectionLostDuration * 10, MS_NUMBER_FORMAT)
        root.formattedInt("loginduration", message.loginDuration * 10, MS_NUMBER_FORMAT)
        root.int("clientstate", message.clientState)
        root.int("logincount", message.loginCount)
    }

    override fun windowStatus(message: WindowStatus) {
        if (!includePacket(PropertyFilter.WINDOW_STATUS)) return omit()
        root.int("windowmode", message.windowMode)
        root.int("framewidth", message.frameWidth)
        root.int("frameheight", message.frameHeight)
    }

    override fun bugReport(message: BugReport) {
        if (!includePacket(PropertyFilter.BUG_REPORT)) return omit()
        root.int("type", message.type)
        root.string("description", message.description)
        root.string("instructions", message.instructions)
    }

    override fun clickWorldMap(message: ClickWorldMap) {
        if (!includePacket(PropertyFilter.CLICKWORLDMAP)) return omit()
        val coord = message.coordGrid
        if (coord.level < 4) {
            root.coordGrid(coord.level, coord.x, coord.z)
        } else {
            // The client can send a packed coord with level bits outside 0..3 (e.g. -1), which
            // CoordGrid(level, x, z) rejects; print it as-is, as the RS3 transcriber does.
            root.scriptVarType("coord", ScriptVarType.COORDGRID, coord.packed)
        }
    }

    override fun clientCheat(message: ClientCheat) {
        if (!includePacket(PropertyFilter.CLIENT_CHEAT)) return omit()
        root.string("cheat", message.command)
        val autocomplete = message.autocomplete
        if (autocomplete != null) {
            root.boolean("autocomplete", autocomplete)
        }
    }

    override fun closeModal(message: CloseModal) {
        if (!includePacket(PropertyFilter.CLOSE_MODAL)) return omit()
    }

    override fun hiscoreRequest(message: HiscoreRequest) {
        if (!includePacket(PropertyFilter.HISCORE_REQUEST)) return omit()
        root.int("type", message.type)
        root.int("requestid", message.requestId)
        root.string("name", message.name)
    }

    override fun ifCrmViewOp(message: IfCrmViewOp) {
        if (!includePacket(PropertyFilter.IF_CRMVIEW_OP)) return omit()
        root.int("crmservertarget", message.crmServerTarget)
        root.com(message.interfaceId, message.componentId)
        root.filteredInt("sub", message.sub, -1)
        root.int("payload1", message.behaviour1)
        root.int("payload2", message.behaviour2)
        root.int("payload3", message.behaviour3)
    }

    private enum class MovementKeyCombination(
        override val prettyName: String,
    ) : NamedEnum {
        NONE("none"),
        CTRL("ctrl"),
        CTRLPLUSSHIFT("ctrl+shift"),
    }

    private fun getMovementKeyCombination(id: Int): MovementKeyCombination {
        return when (id) {
            1 -> MovementKeyCombination.CTRL
            2 -> MovementKeyCombination.CTRLPLUSSHIFT
            else -> MovementKeyCombination.NONE
        }
    }

    override fun moveGameClick(message: MoveGameClick) {
        if (!includePacket(PropertyFilter.MOVE_GAMECLICK)) return omit()
        root.coordGrid(sessionState.level(), message.x, message.z)
        root.filteredNamedEnum(
            "keycombination",
            getMovementKeyCombination(message.keyCombination),
            MovementKeyCombination.NONE,
        )
    }

    override fun moveMinimapClick(message: MoveMinimapClick) {
        if (!includePacket(PropertyFilter.MOVE_MINIMAPCLICK)) return omit()
        root.coordGrid(sessionState.level(), message.x, message.z)
        root.filteredNamedEnum(
            "keycombination",
            getMovementKeyCombination(message.keyCombination),
            MovementKeyCombination.NONE,
        )
        root.int("minimapwidth", message.minimapWidth)
        root.int("minimapheight", message.minimapHeight)
        root.int("camerangley", message.cameraAngleY)
        root.int("finex", message.fineX)
        root.int("finez", message.fineZ)
    }

    override fun exitFreecam(message: ExitFreecam) {
        if (!includePacket(PropertyFilter.EXIT_FREECAM)) return omit()
    }

    private fun getRule(id: Int): String {
        return when (id) {
            3 -> "Exploiting a bug"
            4 -> "Staff impersonation"
            5 -> "Buying/selling accounts and services"
            6 -> "Macroing or use of bots"
            7 -> "Boxing in the Deadman Tournament"
            8 -> "Encouraging rule breaking"
            10 -> "Advertising websites"
            11 -> "Muling in the Deadman Tournament"
            12 -> "Asking for or providing contact information"
            14 -> "Scamming"
            15 -> "Seriously offensive language"
            16 -> "Solicitation"
            17 -> "Disruptive behaviour"
            18 -> "Offensive account name"
            19 -> "Real-life threats"
            20 -> "Breaking real-world laws"
            21 -> "Player-run Games of chance"
            else -> id.toString()
        }
    }

    override fun sendSnapshot(message: SendSnapshot) {
        if (!includePacket(PropertyFilter.SEND_SNAPSHOT)) return omit()
        root.string("name", message.name)
        root.string("rule", getRule(message.ruleId))
        root.filteredBoolean("mute", message.mute)
    }

    private enum class ChatFilter(
        override val prettyName: String,
    ) : NamedEnum {
        ON("on"),
        FRIENDS("friends"),
        OFF("off"),
        HIDE("hide"),
        AUTOCHAT("autochat"),
    }

    private fun getChatFilter(id: Int): ChatFilter {
        return when (id) {
            0 -> ChatFilter.ON
            1 -> ChatFilter.FRIENDS
            2 -> ChatFilter.OFF
            3 -> ChatFilter.HIDE
            4 -> ChatFilter.AUTOCHAT
            else -> error("Unknown chatfilter id: $id")
        }
    }

    override fun setChatFilterSettings(message: SetChatFilterSettings) {
        if (!includePacket(PropertyFilter.CHAT_FILTER_SETTINGS)) return omit()
        root.namedEnum("public", getChatFilter(message.publicChatFilter))
        root.namedEnum("private", getChatFilter(message.privateChatFilter))
        root.namedEnum("trade", getChatFilter(message.tradeChatFilter))
    }

    override fun teleport(message: Teleport) {
        if (!includePacket(PropertyFilter.TELEPORT)) return omit()
        root.coordGrid(message.level, message.x, message.z)
        root.filteredInt("oculussyncvalue", message.oculusSyncValue, 0)
    }

    override fun updatePlayerModel(message: UpdatePlayerModel) {
        if (!includePacket(PropertyFilter.DEPRECATED_CLIENT)) return omit()
        // Never used any more so not too worried about the formatting
        root.int("bodytype", message.bodyType)
        root.string("identkit", message.getIdentKitsByteArray().contentToString())
        root.string("colours", message.getColoursByteArray().contentToString())
    }

    override fun opNpc(message: OpNpc) {
        if (!includePacket(PropertyFilter.OPNPC)) return omit()
        root.npc(message.index)
        root.filteredBoolean("ctrl", message.controlKey)
    }

    override fun opNpcV2(message: OpNpcV2) {
        if (!includePacket(PropertyFilter.OPNPC)) return omit()
        root.npc(message.index)
        root.filteredBoolean("ctrl", message.controlKey)
        root.filteredInt("subop", message.subop, 0)
    }

    override fun examineNpc(message: ExamineNpc) {
        if (!includePacket(PropertyFilter.OPNPC)) return omit()
        root.scriptVarType("id", ScriptVarType.NPC, message.id)
    }

    override fun opNpcTV2(message: OpNpcTV2) {
        if (!includePacket(PropertyFilter.OPNPCT)) return omit()
        root.npc(message.index)
        root.filteredBoolean("ctrl", message.controlKey)
        root.com(message.selectedInterfaceId, message.selectedComponentId)
        root.filteredInt("sub", message.selectedSub, -1)
        root.filteredScriptVarType("obj", ScriptVarType.OBJ, message.selectedObj, -1)
    }

    override fun opObj(message: OpObj) {
        if (!includePacket(PropertyFilter.OPOBJ)) return omit()
        root.scriptVarType("id", ScriptVarType.OBJ, message.id)
        root.coordGrid(sessionState.level(), message.x, message.z)
        root.filteredBoolean("ctrl", message.controlKey)
    }

    override fun opObjV2(message: OpObjV2) {
        if (!includePacket(PropertyFilter.OPOBJ)) return omit()
        root.scriptVarType("id", ScriptVarType.OBJ, message.id)
        root.coordGrid(sessionState.level(), message.x, message.z)
        root.filteredBoolean("ctrl", message.controlKey)
        root.filteredInt("subop", message.subop, 0)
    }

    override fun examineObjV2(message: ExamineObjV2) {
        if (!includePacket(PropertyFilter.OPOBJ)) return omit()
        root.scriptVarType("id", ScriptVarType.OBJ, message.id)
        root.coordGrid(sessionState.level(), message.x, message.z)
    }

    override fun opObjTV2(message: OpObjTV2) {
        if (!includePacket(PropertyFilter.OPOBJT)) return omit()
        root.scriptVarType("id", ScriptVarType.OBJ, message.id)
        root.coordGrid(sessionState.level(), message.x, message.z)
        root.filteredBoolean("ctrl", message.controlKey)
        root.com("selectedcom", message.selectedInterfaceId, message.selectedComponentId)
        root.filteredInt("selectedsub", message.selectedSub, -1)
        root.filteredScriptVarType("selectedobj", ScriptVarType.OBJ, message.selectedObj, -1)
    }

    override fun opPlayer(message: OpPlayer) {
        if (!includePacket(PropertyFilter.OPPLAYER)) return omit()
        root.player(message.index)
        root.filteredBoolean("ctrl", message.controlKey)
    }

    override fun opPlayerTV2(message: OpPlayerTV2) {
        if (!includePacket(PropertyFilter.OPPLAYERT)) return omit()
        root.player(message.index)
        root.filteredBoolean("ctrl", message.controlKey)
        root.com(message.selectedInterfaceId, message.selectedComponentId)
        root.filteredInt("sub", message.selectedSub, -1)
        root.filteredScriptVarType("obj", ScriptVarType.OBJ, message.selectedObj, -1)
    }

    override fun opWorldEntity(message: OpWorldEntity) {
        if (!includePacket(PropertyFilter.OPWORLDENTITY)) return omit()
        root.worldEntity(message.index)
        root.filteredBoolean("ctrl", message.controlKey)
    }

    override fun opWorldEntity6(message: OpWorldEntity6) {
        if (!includePacket(PropertyFilter.OPWORLDENTITY)) return omit()
        root.int("worldentity", message.id)
    }

    override fun opWorldEntityT(message: OpWorldEntityT) {
        if (!includePacket(PropertyFilter.OPWORLDENTITYT)) return omit()
        root.worldEntity(message.index)
        root.filteredBoolean("ctrl", message.controlKey)
        root.com(message.selectedInterfaceId, message.selectedComponentId)
        root.filteredInt("sub", message.selectedSub, -1)
        root.filteredScriptVarType("obj", ScriptVarType.OBJ, message.selectedObj, -1)
    }

    override fun resumePauseButton(message: ResumePauseButton) {
        if (!includePacket(PropertyFilter.RESUME_PAUSEBUTTON)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.filteredInt("sub", message.sub, -1)
    }

    override fun resumePCountDialog(message: ResumePCountDialog) {
        if (!includePacket(PropertyFilter.RESUME_P_COUNTDIALOG)) return omit()
        root.formattedInt("count", message.count)
    }

    override fun resumePLongDialog(message: ResumePLongDialog) {
        if (!includePacket(PropertyFilter.RESUME_P_COUNTDIALOG)) return omit()
        root.formattedLong("count", message.count)
    }

    override fun resumePNameDialog(message: ResumePNameDialog) {
        if (!includePacket(PropertyFilter.RESUME_P_NAMEDIALOG)) return omit()
        root.string("name", message.name)
    }

    override fun resumePObjDialog(message: ResumePObjDialog) {
        if (!includePacket(PropertyFilter.RESUME_P_OBJDIALOG)) return omit()
        root.scriptVarType("id", ScriptVarType.OBJ, message.obj)
    }

    override fun resumePStringDialog(message: ResumePStringDialog) {
        if (!includePacket(PropertyFilter.RESUME_P_STRINGDIALOG)) return omit()
        root.string("string", message.string)
    }

    override fun friendListAdd(message: FriendListAdd) {
        if (!includePacket(PropertyFilter.FRIENDLIST_ADD)) return omit()
        root.string("name", message.name)
    }

    override fun friendListDel(message: FriendListDel) {
        if (!includePacket(PropertyFilter.FRIENDLIST_DEL)) return omit()
        root.string("name", message.name)
    }

    override fun ignoreListAdd(message: IgnoreListAdd) {
        if (!includePacket(PropertyFilter.IGNORELIST_ADD)) return omit()
        root.string("name", message.name)
    }

    override fun ignoreListDel(message: IgnoreListDel) {
        if (!includePacket(PropertyFilter.IGNORELIST_DEL)) return omit()
        root.string("name", message.name)
    }

    override fun setHeading(message: SetHeading) {
        if (!includePacket(PropertyFilter.SET_HEADING)) return omit()
        root.int("heading", message.heading)
    }

    override fun rsevenStatus(message: RSevenStatus) {
        if (!includePacket(PropertyFilter.RSEVEN_STATUS)) return omit()
        val forceDisableRSeven = message.packedValue and 0x1 != 0
        root.boolean("forcedisablert7", forceDisableRSeven)
        for (i in 1..<8) {
            val bit = (message.packedValue and (1 shl i)) != 0
            if (bit) {
                root.boolean("bitindex$i", true)
            }
        }
    }

    private companion object {
        private val MS_NUMBER_FORMAT: NumberFormat = DecimalFormat("###,###,###ms")
    }
}
