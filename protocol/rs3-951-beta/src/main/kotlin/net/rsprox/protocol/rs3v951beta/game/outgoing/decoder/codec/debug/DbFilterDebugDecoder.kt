package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.debug

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.debug.DbFilterDebug
import net.rsprox.protocol.rs3.game.outgoing.model.debug.DbFilterDebug.Filter
import net.rsprox.protocol.rs3.game.outgoing.model.debug.DbFilterDebug.RowSet
import net.rsprox.protocol.rs3.game.outgoing.model.debug.DbFilterDebug.Value
import net.rsprox.protocol.rs3v951beta.buffer.readNativeString
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class DbFilterDebugDecoder : ProxyMessageDecoder<DbFilterDebug> {
    override val prot: ClientProt = GameServerProt.DBFILTER_DEBUG

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): DbFilterDebug {
        val version = buffer.g1()
        val titleMarker = buffer.g1()
        val title = if (titleMarker == PRESENT_STRING_MARKER) buffer.readNativeString() else null
        return DbFilterDebug(version, titleMarker, title, readFilter(buffer, 0))
    }

    private fun readFilter(
        buffer: JagByteBuf,
        depth: Int,
    ): Filter {
        require(depth < MAX_NESTING_DEPTH) { "DB filter nesting exceeds the proxy safety limit ($MAX_NESTING_DEPTH)" }
        return when (val type = buffer.gSmart1or2()) {
            COMPARE_ROWS -> {
                val rows = readRows(buffer)
                val version = buffer.g1()
                val valueType = buffer.gSmart1or2()
                val value = readValue(buffer, valueType)
                Filter.CompareRows(rows, version, valueType, value, buffer.gSmart1or2())
            }
            UNARY -> Filter.Unary(buffer.g1(), readFilter(buffer, depth + 1))
            COMPOUND_FIRST, COMPOUND_SECOND -> {
                val version = buffer.g1()
                val first = readChildren(buffer, depth)
                val second = readChildren(buffer, depth)
                Filter.Compound(type, version, first, second)
            }
            COMPARE_FIELD, COMPARE_FIELD_INTEGER -> {
                val version = buffer.g1()
                val valueType = buffer.gSmart1or2()
                val fieldId = buffer.g4()
                val operator = buffer.gSmart1or2()
                val operandVersion = buffer.g1()
                if (type == COMPARE_FIELD) {
                    Filter.CompareField(
                        version,
                        valueType,
                        fieldId,
                        operator,
                        operandVersion,
                        readValue(buffer, valueType),
                    )
                } else {
                    Filter.CompareFieldInteger(version, valueType, fieldId, operator, operandVersion, buffer.g4())
                }
            }
            VALUE_SET -> {
                val rows = readRows(buffer)
                val version = buffer.g1()
                val valueType = buffer.gSmart1or2()
                val count = buffer.gSmart1or2()
                require(count <= buffer.readableBytes()) { "Truncated DB value set" }
                Filter.ValueSet(rows, version, valueType, List(count) { readValue(buffer, valueType) })
            }
            TEXT -> {
                val version = buffer.g1()
                val flags = buffer.g1()
                val value = buffer.g4()
                val marker = buffer.g1()
                Filter.Text(
                    version,
                    flags,
                    value,
                    marker,
                    if (marker ==
                        PRESENT_STRING_MARKER
                    ) {
                        buffer.readNativeString()
                    } else {
                        null
                    },
                )
            }
            else -> error("Unsupported DB filter wire type $type")
        }
    }

    private fun readChildren(
        buffer: JagByteBuf,
        depth: Int,
    ): List<Filter> {
        val count = buffer.gSmart1or2()
        require(count <= buffer.readableBytes() / MINIMUM_CHILD_SIZE) { "Truncated DB child list" }
        return List(count) { readFilter(buffer, depth + 1) }
    }

    private fun readRows(buffer: JagByteBuf): RowSet {
        val version = buffer.g1()
        val tableId = buffer.g4()
        val count = buffer.g4()
        require(
            count == ALL_ROWS || count in 0..buffer.readableBytes() / Int.SIZE_BYTES,
        ) { "Invalid DB row count $count" }
        // Preserve transmitted duplicates; native set insertion is a consumer effect, not a wire transformation.
        return RowSet(version, tableId, if (count == ALL_ROWS) null else List(count) { buffer.g4() })
    }

    private fun readValue(
        buffer: JagByteBuf,
        type: Int,
    ): Value {
        return when (type) {
            INTEGER_VALUE -> Value.IntegerValue(buffer.g4())
            LONG_VALUE -> Value.LongValue(buffer.g8())
            STRING_VALUE -> Value.StringValue(buffer.readNativeString())
            COORDINATE_VALUE -> Value.Coordinate(buffer.g1(), buffer.g4(), buffer.g4(), buffer.g4())
            else -> error("Unsupported DB value type $type")
        }
    }

    private companion object {
        const val COMPARE_ROWS = 1
        const val UNARY = 2
        const val COMPOUND_FIRST = 3
        const val COMPOUND_SECOND = 4
        const val COMPARE_FIELD = 5
        const val COMPARE_FIELD_INTEGER = 6
        const val VALUE_SET = 7
        const val TEXT = 8
        const val INTEGER_VALUE = 0
        const val LONG_VALUE = 1
        const val STRING_VALUE = 2
        const val COORDINATE_VALUE = 3
        const val PRESENT_STRING_MARKER = 0
        const val ALL_ROWS = -1
        const val MINIMUM_CHILD_SIZE = 2
        const val MAX_NESTING_DEPTH = 128
    }
}
