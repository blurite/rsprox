package net.rsprox.proxy.replay

import net.rsprot.protocol.message.IncomingMessage
import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.game.outgoing.model.interfaces.IfClearInv
import net.rsprox.protocol.game.outgoing.model.interfaces.IfCloseSub
import net.rsprox.protocol.game.outgoing.model.interfaces.IfMoveSub
import net.rsprox.protocol.game.outgoing.model.interfaces.IfOpenSub
import net.rsprox.protocol.game.outgoing.model.interfaces.IfOpenTop
import net.rsprox.protocol.game.outgoing.model.interfaces.IfResync
import net.rsprox.protocol.game.outgoing.model.interfaces.IfResyncV2
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetAngle
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetAnim
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetColour
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetEvents
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetEventsV2
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetHide
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetModel
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetModelV2
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetNpcHead
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetNpcHeadActive
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetObject
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPlayerHead
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPlayerModelBaseColour
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPlayerModelBodyType
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPlayerModelObj
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPlayerModelSelf
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPosition
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetRotateSpeed
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetScrollPos
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetText

internal class ReplaySeekInterfaces(
    private val output: MutableList<ReplayFrame?>,
) {
    private var root: Int? = null
    private val children = mutableMapOf<CombinedId, Int>()
    private val componentUpdates = mutableMapOf<Int, MutableList<Int>>()
    private val latest = mutableMapOf<ComponentProperty, Int>()

    fun updateComponent(
        index: Int,
        message: IncomingMessage,
    ): Boolean {
        val component = message.component() ?: return false
        if (component.interfaceId in children.values) {
            componentUpdates.getOrPut(component.interfaceId) { mutableListOf() }.add(index)
        }
        if (message is IfSetText || message is IfSetColour || message is IfSetHide) {
            val property = ComponentProperty(component, message.javaClass)
            latest.put(property, index)?.let { output[it] = null }
        }
        return true
    }

    fun changeLayout(message: IncomingMessage?) {
        when (message) {
            is IfCloseSub -> discardClosed(children.remove(message.combinedId))
            is IfOpenSub -> {
                val previous = children.put(message.destinationCombinedId, message.interfaceId)
                discardClosed(previous)
            }
            is IfMoveSub -> {
                val moved = children.remove(message.sourceCombinedId)
                val previous = children.remove(message.destinationCombinedId)
                if (moved != null) children[message.destinationCombinedId] = moved
                discardClosed(previous)
            }
            is IfOpenTop -> {
                forgetLayout()
                root = message.interfaceId
            }
            is IfResync -> {
                forgetLayout()
                root = message.topLevelInterface
                for (sub in message.subInterfaces) children[sub.destinationCombinedId] = sub.interfaceId
            }
            is IfResyncV2 -> {
                forgetLayout()
                root = message.topLevelInterface
                for (sub in message.subInterfaces) children[sub.destinationCombinedId] = sub.interfaceId
            }
            else -> forgetLayout()
        }
        observe()
    }

    fun observe() {
        componentUpdates.clear()
        latest.clear()
    }

    fun forgetLayout() {
        root = null
        children.clear()
        observe()
    }

    private fun discardClosed(interfaceId: Int?) {
        if (interfaceId == null || interfaceId == root || interfaceId in children.values) return
        componentUpdates[interfaceId]?.forEach { output[it] = null }
        forgetDescendants(interfaceId)
    }

    private fun forgetDescendants(parent: Int) {
        val iterator = children.iterator()
        val nested = mutableListOf<Int>()
        for ((slot, id) in iterator) {
            if (slot.interfaceId != parent) continue
            iterator.remove()
            nested += id
        }
        for (id in nested) {
            if (id != root && id !in children.values) forgetDescendants(id)
        }
    }

    private data class ComponentProperty(
        val component: CombinedId,
        val type: Class<*>,
    )

    private fun IncomingMessage.component(): CombinedId? {
        return when (this) {
            is IfClearInv -> combinedId
            is IfSetAngle -> combinedId
            is IfSetAnim -> combinedId
            is IfSetColour -> combinedId
            is IfSetEvents -> combinedId
            is IfSetEventsV2 -> combinedId
            is IfSetHide -> combinedId
            is IfSetModel -> combinedId
            is IfSetModelV2 -> combinedId
            is IfSetNpcHead -> combinedId
            is IfSetNpcHeadActive -> combinedId
            is IfSetObject -> combinedId
            is IfSetPlayerHead -> combinedId
            is IfSetPlayerModelBaseColour -> combinedId
            is IfSetPlayerModelBodyType -> combinedId
            is IfSetPlayerModelObj -> combinedId
            is IfSetPlayerModelSelf -> combinedId
            is IfSetPosition -> combinedId
            is IfSetRotateSpeed -> combinedId
            is IfSetScrollPos -> combinedId
            is IfSetText -> combinedId
            else -> null
        }
    }
}
