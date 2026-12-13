package net.rsprox.scrubber

import net.rsprot.protocol.message.IncomingGameMessage
import net.rsprox.protocol.rs3.game.incoming.model.account.AddNewEmailAddress
import net.rsprox.protocol.rs3.game.incoming.model.account.ChangeEmailAddress
import net.rsprox.protocol.rs3.game.incoming.model.account.SendEmailValidationCode
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfPlayer
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfTextChange
import net.rsprox.protocol.rs3.game.incoming.model.chat.MessagePrivate
import net.rsprox.protocol.rs3.game.incoming.model.chat.MessagePublic
import net.rsprox.protocol.rs3.game.incoming.model.chat.MessageQuickchatPrivate
import net.rsprox.protocol.rs3.game.incoming.model.dialog.ResumePClanForumQfcDialog
import net.rsprox.protocol.rs3.game.incoming.model.dialog.ResumePNameDialog
import net.rsprox.protocol.rs3.game.incoming.model.dialog.ResumePStringDialog
import net.rsprox.protocol.rs3.game.incoming.model.events.GameLogEvent
import net.rsprox.protocol.rs3.game.incoming.model.misc.client.StoreServerPermVarcs
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.BugReport
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.ClientCheat
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.SendSnapshot
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.UrlRequest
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

internal fun RecordingAliases.scrubRuneScapeClient(message: IncomingGameMessage): IncomingGameMessage {
    return when (message) {
        is AddNewEmailAddress ->
            message.copy(
                email = redact(message.email),
            )
        is ChangeEmailAddress ->
            message.copy(
                newEmail = redact(message.newEmail),
                oldEmail = redact(message.oldEmail),
            )
        is SendEmailValidationCode ->
            message.copy(
                code = redact(message.code),
            )
        is IfPlayer ->
            message.copy(
                playerName = player(message.playerName),
            )
        is IfTextChange ->
            message.copy(
                text = redact(message.text),
            )
        is MessagePrivate ->
            message.copy(
                recipient = player(message.recipient),
                message = redact(message.message),
            )
        is MessagePublic ->
            message.copy(
                message = redact(message.message),
            )
        is MessageQuickchatPrivate ->
            message.copy(
                recipient = player(message.recipient),
            )
        is ResumePNameDialog ->
            message.copy(
                value = player(message.value),
            )
        is ResumePStringDialog ->
            message.copy(
                value = redact(message.value),
            )
        is ResumePClanForumQfcDialog ->
            message.copy(
                value = redact(message.value),
            )
        is BugReport ->
            message.copy(
                summary = redact(message.summary),
                details = redact(message.details),
            )
        is ClientCheat ->
            message.copy(
                command = redact(message.command),
            )
        is SendSnapshot ->
            message.copy(
                name = player(message.name),
                description = redact(message.description),
            )
        is UrlRequest ->
            message.copy(
                url = scrubUrl(message.url),
                target = playerMentions(message.target),
                tracking = redact(message.tracking),
            )
        is StoreServerPermVarcs ->
            message.copy(
                variables = message.variables.map(::runeScapeVariable),
            )
        is GameLogEvent ->
            message.copy(
                arguments = message.arguments.map { it.copy(value = runeScapeValue(it.value)) },
            )
        is AffinedClanSettingsAddBannedFromChannel ->
            message.copy(
                name = player(message.name),
            )
        is AffinedClanSettingsSetMutedFromChannel ->
            message.copy(
                name = player(message.name),
            )
        is ClanChannelKickUser ->
            message.copy(
                name = player(message.name),
            )
        is ClanKickUser ->
            message.copy(
                name = player(message.name),
            )
        is FriendListAdd ->
            message.copy(
                name = player(message.name),
            )
        is FriendListDel ->
            message.copy(
                name = player(message.name),
            )
        is FriendSetRank ->
            message.copy(
                name = player(message.name),
            )
        is IgnoreListAdd ->
            message.copy(
                name = player(message.name),
            )
        is IgnoreListDel ->
            message.copy(
                name = player(message.name),
            )
        is ClanJoinChatLeaveChat ->
            message.copy(
                name = message.name?.let(::player),
            )
        is FriendSetNotes ->
            message.copy(
                name = player(message.name),
                note = "",
            )
        is IgnoreSetNotes ->
            message.copy(
                name = player(message.name),
                note = "",
            )
        else -> message
    }
}
