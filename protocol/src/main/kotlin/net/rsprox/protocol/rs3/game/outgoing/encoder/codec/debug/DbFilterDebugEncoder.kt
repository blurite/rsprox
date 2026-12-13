package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.debug

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.debug.DbFilterDebug
import net.rsprox.protocol.rs3.game.outgoing.model.debug.DbFilterDebug.Filter
import net.rsprox.protocol.rs3.game.outgoing.model.debug.DbFilterDebug.RowSet
import net.rsprox.protocol.rs3.game.outgoing.model.debug.DbFilterDebug.Value

@Consistent
public class DbFilterDebugEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, DbFilterDebug> {
    override fun encode(
        buffer: JagByteBuf,
        message: DbFilterDebug,
    ) {
        buffer.p1(message.version)
        buffer.writeOptionalText(message.titleMarker, message.title)
        buffer.writeFilter(message.filter, 0)
    }

    private fun JagByteBuf.writeFilter(
        filter: Filter,
        depth: Int,
    ) {
        require(depth < MAX_NESTING_DEPTH) { "DB filter nesting exceeds $MAX_NESTING_DEPTH levels" }
        when (filter) {
            is Filter.CompareRows -> {
                pSmart1or2(COMPARE_ROWS)
                writeRows(filter.rows)
                p1(filter.version)
                pSmart1or2(filter.valueType)
                writeValue(filter.valueType, filter.value)
                pSmart1or2(filter.operator)
            }
            is Filter.Unary -> {
                pSmart1or2(UNARY)
                p1(filter.version)
                writeFilter(filter.child, depth + 1)
            }
            is Filter.Compound -> {
                require(filter.type == COMPOUND_FIRST || filter.type == COMPOUND_SECOND)
                pSmart1or2(filter.type)
                p1(filter.version)
                writeChildren(filter.first, depth)
                writeChildren(filter.second, depth)
            }
            is Filter.CompareField -> {
                pSmart1or2(COMPARE_FIELD)
                p1(filter.version)
                pSmart1or2(filter.valueType)
                p4(filter.fieldId)
                pSmart1or2(filter.operator)
                p1(filter.operandVersion)
                writeValue(filter.valueType, filter.value)
            }
            is Filter.CompareFieldInteger -> {
                pSmart1or2(COMPARE_FIELD_INTEGER)
                p1(filter.version)
                pSmart1or2(filter.valueType)
                p4(filter.fieldId)
                pSmart1or2(filter.operator)
                p1(filter.operandVersion)
                p4(filter.value)
            }
            is Filter.ValueSet -> {
                pSmart1or2(VALUE_SET)
                writeRows(filter.rows)
                p1(filter.version)
                pSmart1or2(filter.valueType)
                pSmart1or2(filter.values.size)
                for (value in filter.values) {
                    writeValue(filter.valueType, value)
                }
            }
            is Filter.Text -> {
                pSmart1or2(TEXT)
                p1(filter.version)
                p1(filter.flags)
                p4(filter.value)
                writeOptionalText(filter.textMarker, filter.text)
            }
        }
    }

    private fun JagByteBuf.writeChildren(
        filters: List<Filter>,
        depth: Int,
    ) {
        pSmart1or2(filters.size)
        for (child in filters) {
            writeFilter(child, depth + 1)
        }
    }

    private fun JagByteBuf.writeRows(rows: RowSet) {
        p1(rows.version)
        p4(rows.tableId)
        p4(rows.rows?.size ?: ALL_ROWS)
        for (row in rows.rows.orEmpty()) {
            p4(row)
        }
    }

    private fun JagByteBuf.writeOptionalText(
        marker: Int,
        text: String?,
    ) {
        p1(marker)
        if (marker == PRESENT_STRING_MARKER) {
            pStringCp1252(requireNotNull(text))
        }
    }

    private fun JagByteBuf.writeValue(
        type: Int,
        value: Value,
    ) {
        when (type) {
            INTEGER_VALUE -> p4((value as Value.IntegerValue).value)
            LONG_VALUE -> p8((value as Value.LongValue).value)
            STRING_VALUE -> pStringCp1252((value as Value.StringValue).value)
            COORDINATE_VALUE -> {
                require(value is Value.Coordinate)
                p1(value.plane)
                p4(value.x)
                p4(value.y)
                p4(value.z)
            }
            else -> error("Unsupported DB filter value type $type")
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
        const val MAX_NESTING_DEPTH = 128
    }
}
