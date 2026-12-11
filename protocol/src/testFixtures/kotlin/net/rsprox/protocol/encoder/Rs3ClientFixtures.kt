package net.rsprox.protocol.encoder

import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.rs3.common.QuickChat
import net.rsprox.protocol.rs3.common.TypedVariable
import net.rsprox.protocol.rs3.game.incoming.model.account.AddNewEmailAddress
import net.rsprox.protocol.rs3.game.incoming.model.account.ChangeEmailAddress
import net.rsprox.protocol.rs3.game.incoming.model.account.CreateLogProgress
import net.rsprox.protocol.rs3.game.incoming.model.account.CreateSuggestNames
import net.rsprox.protocol.rs3.game.incoming.model.account.SendEmailValidationCode
import net.rsprox.protocol.rs3.game.incoming.model.buttons.If3Button
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfButtonD
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfButtonT
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfCrmViewOp
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfPlayer
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfTextChange
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfValueChange32
import net.rsprox.protocol.rs3.game.incoming.model.chat.ChatSetMode
import net.rsprox.protocol.rs3.game.incoming.model.chat.MessagePrivate
import net.rsprox.protocol.rs3.game.incoming.model.chat.MessagePublic
import net.rsprox.protocol.rs3.game.incoming.model.chat.MessageQuickchatPrivate
import net.rsprox.protocol.rs3.game.incoming.model.chat.MessageQuickchatPublic
import net.rsprox.protocol.rs3.game.incoming.model.chat.SetChatFilterSettings
import net.rsprox.protocol.rs3.game.incoming.model.dialog.AbortPDialog
import net.rsprox.protocol.rs3.game.incoming.model.dialog.ResumePClanForumQfcDialog
import net.rsprox.protocol.rs3.game.incoming.model.dialog.ResumePCountDialog
import net.rsprox.protocol.rs3.game.incoming.model.dialog.ResumePHslDialog
import net.rsprox.protocol.rs3.game.incoming.model.dialog.ResumePLongDialog
import net.rsprox.protocol.rs3.game.incoming.model.dialog.ResumePNameDialog
import net.rsprox.protocol.rs3.game.incoming.model.dialog.ResumePObjDialog
import net.rsprox.protocol.rs3.game.incoming.model.dialog.ResumePStringDialog
import net.rsprox.protocol.rs3.game.incoming.model.dialog.ResumePauseButton
import net.rsprox.protocol.rs3.game.incoming.model.events.ClientDetailOptionsStatus
import net.rsprox.protocol.rs3.game.incoming.model.events.Cutscene2DFinished
import net.rsprox.protocol.rs3.game.incoming.model.events.EventAppletFocus
import net.rsprox.protocol.rs3.game.incoming.model.events.EventCameraPosition
import net.rsprox.protocol.rs3.game.incoming.model.events.EventKeyboard
import net.rsprox.protocol.rs3.game.incoming.model.events.EventMouseClick
import net.rsprox.protocol.rs3.game.incoming.model.events.EventMouseMove
import net.rsprox.protocol.rs3.game.incoming.model.events.EventNativeMouseClick
import net.rsprox.protocol.rs3.game.incoming.model.events.EventNativeMouseMove
import net.rsprox.protocol.rs3.game.incoming.model.events.GameLogEvent
import net.rsprox.protocol.rs3.game.incoming.model.events.MouseMovement
import net.rsprox.protocol.rs3.game.incoming.model.events.PingStatistics
import net.rsprox.protocol.rs3.game.incoming.model.events.PluginEvent
import net.rsprox.protocol.rs3.game.incoming.model.events.PluginList
import net.rsprox.protocol.rs3.game.incoming.model.events.SendPingReply
import net.rsprox.protocol.rs3.game.incoming.model.events.SoundSongEnd
import net.rsprox.protocol.rs3.game.incoming.model.events.TransmitVarVerifyId
import net.rsprox.protocol.rs3.game.incoming.model.events.WindowStatus
import net.rsprox.protocol.rs3.game.incoming.model.locs.OpLoc
import net.rsprox.protocol.rs3.game.incoming.model.locs.OpLocT
import net.rsprox.protocol.rs3.game.incoming.model.misc.client.MapBuildComplete
import net.rsprox.protocol.rs3.game.incoming.model.misc.client.NoTimeout
import net.rsprox.protocol.rs3.game.incoming.model.misc.client.StoreServerPermVarcs
import net.rsprox.protocol.rs3.game.incoming.model.misc.client.UidPassportResendRequest
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.ApCoordT
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.BugReport
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.ClickWorldMap
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.ClientCheat
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.CloseModal
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.FaceSquare
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.LocSelectSubmit
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.MoveGameClick
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.MoveMinimapClick
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.MoveScripted
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.SendSnapshot
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.UrlRequest
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.WorldListFetch
import net.rsprox.protocol.rs3.game.incoming.model.npcs.OpNpc
import net.rsprox.protocol.rs3.game.incoming.model.npcs.OpNpcT
import net.rsprox.protocol.rs3.game.incoming.model.objs.OpObj
import net.rsprox.protocol.rs3.game.incoming.model.objs.OpObjT
import net.rsprox.protocol.rs3.game.incoming.model.players.OpPlayer
import net.rsprox.protocol.rs3.game.incoming.model.players.OpPlayerT
import net.rsprox.protocol.rs3.game.incoming.model.social.AffinedClanSettingsAddBannedFromChannel
import net.rsprox.protocol.rs3.game.incoming.model.social.AffinedClanSettingsSetMutedFromChannel
import net.rsprox.protocol.rs3.game.incoming.model.social.ClanChannelKickUser
import net.rsprox.protocol.rs3.game.incoming.model.social.ClanJoinChatLeaveChat
import net.rsprox.protocol.rs3.game.incoming.model.social.ClanKickUser
import net.rsprox.protocol.rs3.game.incoming.model.social.FriendListAdd
import net.rsprox.protocol.rs3.game.incoming.model.social.FriendListDel
import net.rsprox.protocol.rs3.game.incoming.model.social.FriendSetNotes
import net.rsprox.protocol.rs3.game.incoming.model.social.FriendSetRank
import net.rsprox.protocol.rs3.game.incoming.model.social.IgnoreListAdd
import net.rsprox.protocol.rs3.game.incoming.model.social.IgnoreListDel
import net.rsprox.protocol.rs3.game.incoming.model.social.IgnoreSetNotes

internal fun rs3ClientFixtures(
    revision: Int,
    isBeta: Boolean,
): List<PacketFixture> {
    val quickChat =
        QuickChat(
            Rs3EncoderFixtureDefinitions.getQuickChatPhrase(QUICK_CHAT_PHRASE_ID).template,
            listOf(
                QuickChat.Parameter(6, listOf(2), null),
                QuickChat.Parameter(7, emptyList(), 211),
                QuickChat.Parameter(8, listOf(5), 0xAB3421),
                QuickChat.Parameter(9, emptyList(), -0x1234567890ABCDEF),
            ),
        )
    val vars =
        listOf(
            TypedVariable(10, 0, TypedVariable.IntValue(-0x1234567)),
            TypedVariable(20, 1, TypedVariable.LongValue(-0x1234567890ABCDEF)),
            TypedVariable(30, 2, TypedVariable.StringValue("A € client variable")),
        )
    return fixtureCatalog(revision) {
        fixture("ABORT_P_DIALOG", AbortPDialog)
        fixture("ADD_NEW_EMAIL_ADDRESS", AddNewEmailAddress("example@example.test", 23))
        fixture(
            "AFFINEDCLANSETTINGS_ADDBANNED_FROMCHANNEL",
            AffinedClanSettingsAddBannedFromChannel(22, 0x44C, "Example Name"),
        )
        fixture(
            "AFFINEDCLANSETTINGS_SETMUTED_FROMCHANNEL",
            AffinedClanSettingsSetMutedFromChannel(22, 0x44C, 24, "Example Name"),
        )
        fixture(
            "APCOORDT_V2",
            ApCoordT(
                selectedSub = 0x349,
                selectedObj = 0x12565C,
                selectedCombinedId = 0x126759AB,
                x = 0x652,
                z = 0x755,
            ),
        )
        fixture("BUG_REPORT", BugReport(22, "details fixture", "summary fixture"))
        fixture("CHANGE_EMAIL_ADDRESS", ChangeEmailAddress("new@example.test", "old@example.test"))
        fixture("CHAT_SETMODE", ChatSetMode(22, 23))
        fixture("CLANCHANNEL_KICKUSER", ClanChannelKickUser(22, 0x44C, "Example Name"))
        fixture("CLAN_JOINCHAT_LEAVECHAT", ClanJoinChatLeaveChat("Example Name"))
        fixture("CLAN_KICKUSER", ClanKickUser("Example Name"))
        fixture("CLICKWORLDMAP", ClickWorldMap(0x12455789))
        fixture("CLIENT_CHEAT", ClientCheat(22, 23, "example command"))
        fixture(
            "CLIENT_DETAILOPTIONS_STATUS",
            ClientDetailOptionsStatus(
                version = 38,
                compatibility1 = 2,
                compatibility2 = 3,
                antialiasingQuality = 4,
                bloom = 5,
                brightness = 6,
                compatibility6 = 7,
                drawDistance = 8,
                flickeringEffects = 9,
                compatibility9 = 10,
                groundBlending = 11,
                groundDecor = 12,
                compatibility12 = 13,
                compatibility13 = 14,
                compatibility14 = 15,
                shadowQuality = 16,
                compatibility16 = 17,
                compatibility17 = 18,
                compatibility18 = 19,
                removeRoof = 20,
                compatibility20 = 21,
                compatibility21 = 22,
                compatibility22 = 23,
                textures = 24,
                compatibility24 = 25,
                compatibility25 = 26,
                compatibility26 = 27,
                windowMode = 28,
                shadows = 29,
                lightingQuality = 30,
                antialiasingMode = 31,
                ambientOcclusion = 32,
                reflections = 33,
                vsync = 34,
                anisotropicFiltering = 35,
                volumetricLighting = 36,
                maxForegroundFps = 37,
                maxBackgroundFps = 38,
                gameRenderScale = 39,
                interfaceScale = 40,
                customCursors = 41,
                autoSetup = 42,
                compatibility46 = 43,
                compatibility47 = 44,
                compatibility48 = 45,
                compatibility49 = 46,
                compatibility50 = 47,
                compatibility51 = 48,
                mainEffectsVolume = 49,
                backgroundEffectsVolume = 50,
                speechVolume = 51,
                mainMusicVolume = 52,
                loginMusicVolume = 53,
                compatibility57 = 54,
            ),
        )
        fixture("CLOSE_MODAL", CloseModal)
        fixture("CREATE_LOG_PROGRESS", CreateLogProgress(22))
        fixture("CREATE_SUGGEST_NAMES", CreateSuggestNames)
        fixture("CUTSCENE2D_FINISHED", Cutscene2DFinished(22, 0x44C))
        fixture("EVENT_APPLET_FOCUS", EventAppletFocus(true))
        fixture("EVENT_CAMERA_POSITION", EventCameraPosition(0x349, 0x44C))
        fixture("EVENT_KEYBOARD", EventKeyboard(listOf(EventKeyboard.Key(73, 0x123456), EventKeyboard.Key(91, 4))))
        fixture("EVENT_MOUSE_CLICK", EventMouseClick(0x12455789, 0x44C))
        fixture("EVENT_MOUSE_MOVE", EventMouseMove(22, 23, mouseMovements(null)))
        fixture("EVENT_NATIVE_MOUSE_CLICK", EventNativeMouseClick(0x349, 23, 0x54F, 0x652))
        fixture("EVENT_NATIVE_MOUSE_MOVE", EventNativeMouseMove(22, 23, mouseMovements(0x9A)))
        fixture("FACE_SQUARE", FaceSquare(0x349, 0x44C))
        fixture("FRIENDLIST_ADD", FriendListAdd("Example Name"))
        fixture("FRIENDLIST_DEL", FriendListDel("Example Name"))
        fixture("FRIEND_SETNOTES", FriendSetNotes("Example Name", "Fixture note"))
        fixture("FRIEND_SETRANK", FriendSetRank("Example Name", 23))
        fixture(
            "IF_BUTTOND_V2",
            IfButtonD(
                sourceSub = 0x349,
                sourceCombinedId = 0x1256589A,
                sourceObj = 0x12675F,
                targetSub = 0x652,
                targetCombinedId = 0x12895BCD,
                targetObj = 0x129A68,
            ),
        )
        fixture(
            "IF_BUTTONT_V2",
            IfButtonT(
                selectedSub = 0x349,
                selectedObj = 0x12565C,
                targetCombinedId = 0x126759AB,
                targetSub = 0x652,
                selectedCombinedId = 0x12895BCD,
                targetObj = 0x129A68,
            ),
        )
        fixture(
            "IF_CRMVIEW_OP",
            IfCrmViewOp(
                crmServerTarget = 0x12455789,
                combinedId = CombinedId(0x01230345),
                sub = -1,
                behaviour1 = 0x12785ABC,
                behaviour2 = 0x12895BCD,
                behaviour3 = 0x129A5CDE,
            ),
        )
        fixture(
            "IF_PLAYER",
            IfPlayer(
                playerName = "playerName fixture",
                combinedId = CombinedId(0x01230345),
                op = 24,
                sub = 0x652,
                linkType = 26,
            ),
        )
        fixture("IF_TEXT_CHANGE", IfTextChange(0x12455789, 0x44C, "Visible € text"))
        fixture("IF_VALUE_CHANGE_32", IfValueChange32(0x12455789, 0x44C, 0x126759AB, 25))
        fixture("IGNORELIST_ADD", IgnoreListAdd("Example Name", 23))
        fixture("IGNORELIST_DEL", IgnoreListDel("Example Name"))
        fixture("IGNORE_SETNOTES", IgnoreSetNotes("Fixture note", "Example Name"))
        fixture("LOCSELECT_SUBMIT", LocSelectSubmit(22, 0x1256589A))
        fixture("MAP_BUILD_COMPLETE", MapBuildComplete(0x12455789))
        fixture("MESSAGE_PRIVATE", MessagePrivate("Sample Recipient", "A fixture € test"))
        fixture("MESSAGE_PUBLIC", MessagePublic(22, 23, "A fixture € test"))
        fixture(
            "MESSAGE_QUICKCHAT_PRIVATE",
            MessageQuickchatPrivate("Sample Recipient", QUICK_CHAT_PHRASE_ID, quickChat),
        )
        fixture("MESSAGE_QUICKCHAT_PUBLIC", MessageQuickchatPublic(QUICK_CHAT_PHRASE_ID, quickChat))
        fixture("MOVE_GAMECLICK", MoveGameClick(0x349, 0x44C, true))
        fixture(
            "MOVE_MINIMAPCLICK",
            MoveMinimapClick(
                x = 0x349,
                z = 0x44C,
                keyCombination = 24,
                minimapWidth = 82,
                minimapHeight = 85,
                cameraAngleY = 0x858,
                fineX = 0x95B,
                fineZ = 0xA5E,
            ),
        )
        fixture("MOVE_SCRIPTED", MoveScripted(0x349, 0x44C, 24))
        fixture("NO_TIMEOUT", NoTimeout)
        fixture(
            "OPLOCT_V2",
            OpLocT(
                controlKey = 22,
                x = 0x44C,
                selectedSub = 0x54F,
                z = 0x652,
                selectedObj = 0x128965,
                id = 0x129A5CDE,
                selectedCombinedId = 0x12AB5DEF,
            ),
        )
        fixture(
            "OPNPCT_V2",
            OpNpcT(
                index = 0x349,
                selectedObj = 0x12565C,
                controlKey = 24,
                selectedSub = 0x652,
                selectedCombinedId = 0x12895BCD,
            ),
        )
        fixture(
            "OPOBJT_V2",
            OpObjT(
                x = 0x349,
                flags = 23,
                selectedSub = 0x54F,
                selectedObj = 0x127862,
                z = 0x755,
                selectedCombinedId = 0x129A5CDE,
                id = 0x12AB6B,
            ),
        )
        fixture(
            "OPPLAYERT_V2",
            OpPlayerT(
                controlKey = 22,
                index = 0x44C,
                selectedSub = 0x54F,
                selectedObj = 0x127862,
                selectedCombinedId = 0x12895BCD,
            ),
        )
        fixture("PING_STATISTICS", PingStatistics(0x349, 23, 24))
        fixture("RESUME_PAUSEBUTTON", ResumePauseButton(0x12455789, 0x44C))
        fixture("RESUME_P_CLANFORUMQFCDIALOG", ResumePClanForumQfcDialog("value fixture"))
        fixture("RESUME_P_COUNTDIALOG", ResumePCountDialog(0x12455789))
        fixture("RESUME_P_HSLDIALOG", ResumePHslDialog(0x349))
        fixture("RESUME_P_LONGDIALOG", ResumePLongDialog(-0x1234567890ABCDEF))
        fixture("RESUME_P_NAMEDIALOG", ResumePNameDialog("value fixture"))
        fixture("RESUME_P_OBJDIALOG", ResumePObjDialog(0x349))
        fixture("RESUME_P_STRINGDIALOG", ResumePStringDialog("value fixture"))
        fixture("SEND_EMAIL_VALIDATION_CODE", SendEmailValidationCode("123456"))
        fixture("SEND_PING_REPLY", SendPingReply(22, 0x1256589A, 0x126759AB))
        fixture("SEND_SNAPSHOT", SendSnapshot("Example Name", 23, 24, "Example description"))
        fixture("SET_CHATFILTERSETTINGS", SetChatFilterSettings(22, 23, 24))
        fixture("SOUND_SONGEND", SoundSongEnd(0x12455789))
        fixture("STORE_SERVERPERM_VARCS", StoreServerPermVarcs(1, vars))
        fixture("TRANSMITVAR_VERIFYID", TransmitVarVerifyId(0x12455789))
        fixture("UID_PASSPORT_RESEND_REQUEST", UidPassportResendRequest)
        fixture("URL_REQUEST", UrlRequest("https://example.test/", "target fixture", "tracking fixture", 25))
        fixture("WINDOW_STATUS", WindowStatus(22, 0x44C, 0x54F, 25))
        fixture("WORLDLIST_FETCH", WorldListFetch(0x12455789))
        fixture("CLAN_JOINCHAT_LEAVECHAT", ClanJoinChatLeaveChat(null))
        if (revision != 950 || isBeta) {
            fixture(
                "GAMELOGEVENT",
                GameLogEvent(
                    id = GAME_LOG_EVENT_ID,
                    value16 = 0x44C,
                    script = 0x126759AB,
                    arguments =
                        listOf(
                            GameLogEvent.Argument(0, vars[0].value),
                            GameLogEvent.Argument(1, vars[1].value),
                            GameLogEvent.Argument(2, vars[2].value),
                        ),
                ),
            )
            fixture(
                "PLUGIN_EVENT",
                PluginEvent(
                    field0 = 22,
                    field1 = 0x1256589A,
                    field2 = 0x126759AB,
                    field3 = 0x12785ABC,
                    field4 = 26,
                ),
            )
            fixture(
                "PLUGIN_LIST",
                PluginList(
                    true,
                    listOf(PluginList.Entry(0x12345678, 3, 0x7890ABCD, 1), PluginList.Entry(22, 7, 429, 0)),
                ),
            )
        }
        for (op in 1..10) {
            fixture(
                "IF_BUTTON${op}_V2",
                If3Button(
                    combinedId = CombinedId(0x01230345),
                    obj = if (op == 1) 0xFFFFFF else 0x123456,
                    slot = 0x54F,
                    op = op,
                ),
            )
        }
        for (op in 1..6) {
            fixture(
                "OPLOC$op",
                OpLoc(
                    id = 0x12455789,
                    x = 0x44C,
                    z = 0x54F,
                    op = op,
                    controlKey = true,
                ),
            )
        }
        for (op in 1..6) {
            fixture(
                "OPNPC$op",
                OpNpc(
                    index = 0x349,
                    op = op,
                    controlKey = true,
                ),
            )
        }
        for (op in 1..6) {
            fixture(
                "OPOBJ${op}_V2",
                OpObj(
                    id = 0x124559,
                    x = 0x44C,
                    z = 0x54F,
                    op = op,
                    controlKey = true,
                    flags = 0x81,
                ),
            )
        }
        for (op in 1..10) {
            fixture(
                "OPPLAYER$op",
                OpPlayer(
                    index = 0x349,
                    op = op,
                    controlKey = true,
                ),
            )
        }
    }
}

private fun mouseMovements(flags: Int?): List<MouseMovement> {
    return listOf(
        MouseMovement.Delta(4, -18, 30, flags),
        MouseMovement.Delta(19, 113, -82, flags),
        MouseMovement.Absolute(17, 0x1234, 0x1456, flags),
        MouseMovement.Absolute(8191, -1, -1, flags),
    )
}
