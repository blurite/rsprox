package net.rsprox.protocol.v237.game.incoming.decoder.prot

import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.Prot

public enum class GameClientProt(
    override val opcode: Int,
    override val size: Int,
) : ClientProt {
    // If buttons
    IF_BUTTON(GameClientProtId.IF_BUTTON, 4),
    IF_BUTTONX(GameClientProtId.IF_BUTTONX, 9),
    IF_SUBOP(GameClientProtId.IF_SUBOP, 10),
    IF_BUTTOND(GameClientProtId.IF_BUTTOND, 16),
    IF_BUTTONT(GameClientProtId.IF_BUTTONT, 16),
    IF_SCRIPT_TRIGGER(GameClientProtId.IF_SCRIPT_TRIGGER, Prot.VAR_SHORT),

    // Op npc
    OPNPC1_V1(GameClientProtId.OPNPC1_V1, 3),
    OPNPC2_V1(GameClientProtId.OPNPC2_V1, 3),
    OPNPC3_V1(GameClientProtId.OPNPC3_V1, 3),
    OPNPC4_V1(GameClientProtId.OPNPC4_V1, 3),
    OPNPC5_V1(GameClientProtId.OPNPC5_V1, 3),
    OPNPC1_V2(GameClientProtId.OPNPC1_V2, 4),
    OPNPC2_V2(GameClientProtId.OPNPC2_V2, 4),
    OPNPC3_V2(GameClientProtId.OPNPC3_V2, 4),
    OPNPC4_V2(GameClientProtId.OPNPC4_V2, 4),
    OPNPC5_V2(GameClientProtId.OPNPC5_V2, 4),
    OPNPC6(GameClientProtId.OPNPC6, 2),
    OPNPCT_V2(GameClientProtId.OPNPCT_V2, 11),

    @Deprecated(
        "Deprecated since inventory rework in revision 204, " +
            "all usagesgo through OPNPCT_V2 now.",
        replaceWith = ReplaceWith("OPNPCT_V2"),
    )
    OPNPCU(GameClientProtId.OPNPCU, 11),

    // Op loc
    OPLOC1(GameClientProtId.OPLOC1, 7),
    OPLOC2(GameClientProtId.OPLOC2, 7),
    OPLOC3(GameClientProtId.OPLOC3, 7),
    OPLOC4(GameClientProtId.OPLOC4, 7),
    OPLOC5(GameClientProtId.OPLOC5, 7),
    OPLOC1_V2(GameClientProtId.OPLOC1_V2, 8),
    OPLOC2_V2(GameClientProtId.OPLOC2_V2, 8),
    OPLOC3_V2(GameClientProtId.OPLOC3_V2, 8),
    OPLOC4_V2(GameClientProtId.OPLOC4_V2, 8),
    OPLOC5_V2(GameClientProtId.OPLOC5_V2, 8),
    EXAMINE_LOC(GameClientProtId.EXAMINE_LOC, 2),
    OPLOCT_V2(GameClientProtId.OPLOCT_V2, 15),

    @Deprecated(
        "Deprecated since inventory rework in revision 204, " +
            "all usages go through OPLOCT_V2 now.",
        replaceWith = ReplaceWith("OPLOCT_V2"),
    )
    OPLOCU(GameClientProtId.OPLOCU, 15),

    // Op obj
    OPOBJ1_V1(GameClientProtId.OPOBJ1_V1, 7),
    OPOBJ2_V1(GameClientProtId.OPOBJ2_V1, 7),
    OPOBJ3_V1(GameClientProtId.OPOBJ3_V1, 7),
    OPOBJ4_V1(GameClientProtId.OPOBJ4_V1, 7),
    OPOBJ5_V1(GameClientProtId.OPOBJ5_V1, 7),
    OPOBJ1_V2(GameClientProtId.OPOBJ1_V2, 8),
    OPOBJ2_V2(GameClientProtId.OPOBJ2_V2, 8),
    OPOBJ3_V2(GameClientProtId.OPOBJ3_V2, 8),
    OPOBJ4_V2(GameClientProtId.OPOBJ4_V2, 8),
    OPOBJ5_V2(GameClientProtId.OPOBJ5_V2, 8),
    EXAMINE_OBJ_V2(GameClientProtId.EXAMINE_OBJ_V2, 6),
    OPOBJT_V2(GameClientProtId.OPOBJT_V2, 15),

    @Deprecated(
        "Deprecated since inventory rework in revision 204, " +
            "all usagesgo through OPOBJT_V2 now.",
        replaceWith = ReplaceWith("OPOBJT_V2"),
    )
    OPOBJU(GameClientProtId.OPOBJU, 15),

    // Op player
    OPPLAYER1(GameClientProtId.OPPLAYER1, 3),
    OPPLAYER2(GameClientProtId.OPPLAYER2, 3),
    OPPLAYER3(GameClientProtId.OPPLAYER3, 3),
    OPPLAYER4(GameClientProtId.OPPLAYER4, 3),
    OPPLAYER5(GameClientProtId.OPPLAYER5, 3),
    OPPLAYER6(GameClientProtId.OPPLAYER6, 3),
    OPPLAYER7(GameClientProtId.OPPLAYER7, 3),
    OPPLAYER8(GameClientProtId.OPPLAYER8, 3),
    OPPLAYERT_V2(GameClientProtId.OPPLAYERT_V2, 11),

    @Deprecated(
        "Deprecated since inventory rework in revision 204, " +
            "all usagesgo through OPPLAYERT_V2 now.",
        replaceWith = ReplaceWith("OPPLAYERT_V2"),
    )
    OPPLAYERU(GameClientProtId.OPPLAYERU, 11),

    OPWORLDENTITY1(GameClientProtId.OPWORLDENTITY1, 3),
    OPWORLDENTITY2(GameClientProtId.OPWORLDENTITY2, 3),
    OPWORLDENTITY3(GameClientProtId.OPWORLDENTITY3, 3),
    OPWORLDENTITY4(GameClientProtId.OPWORLDENTITY4, 3),
    OPWORLDENTITY5(GameClientProtId.OPWORLDENTITY5, 3),
    OPWORLDENTITY6(GameClientProtId.OPWORLDENTITY6, 2),
    OPWORLDENTITYT(GameClientProtId.OPWORLDENTITYT, 11),

    @Deprecated(
        "Deprecated since inventory rework in revision 204, " +
            "all usages go through OPWORLDENTITYT now.",
        replaceWith = ReplaceWith("OPWORLDENTITYT"),
    )
    OPWORLDENTITYU(GameClientProtId.OPWORLDENTITYU, 11),

    // Events
    EVENT_APPLET_FOCUS(GameClientProtId.EVENT_APPLET_FOCUS, 1),
    EVENT_CAMERA_POSITION(GameClientProtId.EVENT_CAMERA_POSITION, 4),
    EVENT_KEYBOARD(GameClientProtId.EVENT_KEYBOARD, Prot.VAR_SHORT),
    EVENT_MOUSE_SCROLL(GameClientProtId.EVENT_MOUSE_SCROLL, 2),
    EVENT_MOUSE_MOVE(GameClientProtId.EVENT_MOUSE_MOVE, Prot.VAR_BYTE),
    EVENT_NATIVE_MOUSE_MOVE(GameClientProtId.EVENT_NATIVE_MOUSE_MOVE, Prot.VAR_BYTE),
    EVENT_MOUSE_CLICK_V1(GameClientProtId.EVENT_MOUSE_CLICK_V1, 6),
    EVENT_MOUSE_CLICK_V2(GameClientProtId.EVENT_NATIVE_MOUSE_CLICK_V2, 7),

    @Deprecated(
        "Deprecated since rework in revision 232, " +
            "where the platforms were joined into a single packet.",
        replaceWith = ReplaceWith("EVENT_MOUSE_CLICK_V2"),
    )
    EVENT_NATIVE_MOUSE_CLICK(GameClientProtId.EVENT_NATIVE_MOUSE_CLICK_V1, 7),

    // Resume events
    RESUME_PAUSEBUTTON(GameClientProtId.RESUME_PAUSEBUTTON, 6),
    RESUME_P_NAMEDIALOG(GameClientProtId.RESUME_P_NAMEDIALOG, Prot.VAR_BYTE),
    RESUME_P_STRINGDIALOG(GameClientProtId.RESUME_P_STRINGDIALOG, Prot.VAR_BYTE),
    RESUME_P_COUNTDIALOG(GameClientProtId.RESUME_P_COUNTDIALOG, 4),
    RESUME_P_LONGDIALOG(GameClientProtId.RESUME_P_LONGDIALOG, 8),
    RESUME_P_OBJDIALOG(GameClientProtId.RESUME_P_OBJDIALOG, 2),

    // Friend chat packets
    FRIENDCHAT_KICK(GameClientProtId.FRIENDCHAT_KICK, Prot.VAR_BYTE),
    FRIENDCHAT_SETRANK(GameClientProtId.FRIENDCHAT_SETRANK, Prot.VAR_BYTE),
    FRIENDCHAT_JOIN_LEAVE(GameClientProtId.FRIENDCHAT_JOIN_LEAVE, Prot.VAR_BYTE),

    // Clan packets
    CLANCHANNEL_FULL_REQUEST(GameClientProtId.CLANCHANNEL_FULL_REQUEST, 1),
    CLANSETTINGS_FULL_REQUEST(GameClientProtId.CLANSETTINGS_FULL_REQUEST, 1),
    CLANCHANNEL_KICKUSER(GameClientProtId.CLANCHANNEL_KICKUSER, Prot.VAR_BYTE),
    AFFINEDCLANSETTINGS_ADDBANNED_FROMCHANNEL(
        GameClientProtId.AFFINEDCLANSETTINGS_ADDBANNED_FROMCHANNEL,
        Prot.VAR_BYTE,
    ),
    AFFINEDCLANSETTINGS_SETMUTED_FROMCHANNEL(GameClientProtId.AFFINEDCLANSETTINGS_SETMUTED_FROMCHANNEL, Prot.VAR_BYTE),

    // Socials
    FRIENDLIST_ADD(GameClientProtId.FRIENDLIST_ADD, Prot.VAR_BYTE),
    FRIENDLIST_DEL(GameClientProtId.FRIENDLIST_DEL, Prot.VAR_BYTE),
    IGNORELIST_ADD(GameClientProtId.IGNORELIST_ADD, Prot.VAR_BYTE),
    IGNORELIST_DEL(GameClientProtId.IGNORELIST_DEL, Prot.VAR_BYTE),

    // Messaging
    MESSAGE_PUBLIC(GameClientProtId.MESSAGE_PUBLIC, Prot.VAR_BYTE),
    MESSAGE_PRIVATE(GameClientProtId.MESSAGE_PRIVATE, Prot.VAR_SHORT),

    // Misc. user packets
    MOVE_GAMECLICK(GameClientProtId.MOVE_GAMECLICK, Prot.VAR_BYTE),
    MOVE_MINIMAPCLICK(GameClientProtId.MOVE_MINIMAPCLICK, Prot.VAR_BYTE),
    CLIENT_CHEAT(GameClientProtId.CLIENT_CHEAT, Prot.VAR_BYTE),
    SET_CHATFILTERSETTINGS(GameClientProtId.SET_CHATFILTERSETTINGS, 3),
    CLICKWORLDMAP(GameClientProtId.CLICKWORLDMAP, 4),
    EXIT_FREECAM(GameClientProtId.EXIT_FREECAM, 0),
    CLOSE_MODAL(GameClientProtId.CLOSE_MODAL, 0),
    TELEPORT(GameClientProtId.TELEPORT, 9),
    BUG_REPORT(GameClientProtId.BUG_REPORT, Prot.VAR_SHORT),
    SEND_SNAPSHOT(GameClientProtId.SEND_SNAPSHOT, Prot.VAR_BYTE),
    HISCORE_REQUEST(GameClientProtId.HISCORE_REQUEST, Prot.VAR_BYTE),
    IF_CRMVIEW_OP(GameClientProtId.IF_CRMVIEW_OP, 22),
    UPDATE_PLAYER_MODEL_V2(GameClientProtId.UPDATE_PLAYER_MODEL_V2, 26),

    // Misc. client packets
    CONNECTION_TELEMETRY(GameClientProtId.CONNECTION_TELEMETRY, Prot.VAR_BYTE),
    SEND_PING_REPLY(GameClientProtId.SEND_PING_REPLY, 10),
    DETECT_MODIFIED_CLIENT(GameClientProtId.DETECT_MODIFIED_CLIENT, 4),
    REFLECTION_CHECK_REPLY(GameClientProtId.REFLECTION_CHECK_REPLY, Prot.VAR_BYTE),
    NO_TIMEOUT(GameClientProtId.NO_TIMEOUT, 0),
    IDLE(GameClientProtId.IDLE, 0),
    MAP_BUILD_COMPLETE(GameClientProtId.MAP_BUILD_COMPLETE, 0),
    MEMBERSHIP_PROMOTION_ELIGIBILITY(GameClientProtId.MEMBERSHIP_PROMOTION_ELIGIBILITY, 2),
    SOUND_JINGLEEND(GameClientProtId.SOUND_JINGLEEND, 4),
    WINDOW_STATUS(GameClientProtId.WINDOW_STATUS, 5),
    SET_HEADING(GameClientProtId.SET_HEADING, 1),
    RSEVEN_STATUS(GameClientProtId.RSEVEN_STATUS, 1),
}
