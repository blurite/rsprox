package net.rsprox.protocol.game.incoming.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.misc.client.ReflectionCheckReply
import net.rsprox.protocol.game.incoming.model.misc.client.ReflectionCheckReply.ErrorResult.ThrowableResultType
import java.io.IOException
import java.io.InvalidClassException
import java.io.OptionalDataException
import java.io.StreamCorruptedException
import java.lang.reflect.InvocationTargetException
import java.util.zip.CRC32

@Consistent
public class ReflectionCheckReplyEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, ReflectionCheckReply> {
    override fun encode(
        buffer: JagByteBuf,
        message: ReflectionCheckReply,
    ) {
        val start = buffer.writerIndex()
        buffer.p4(message.id)
        for (result in message.result) {
            when (result) {
                is ReflectionCheckReply.ErrorResult<*, *> -> buffer.p1(result.throwable.toWireCode())
                is ReflectionCheckReply.GetFieldValueResult -> {
                    buffer.p1(0)
                    buffer.p4(result.value)
                }
                is ReflectionCheckReply.SetFieldValueResult -> buffer.p1(0)
                is ReflectionCheckReply.GetFieldModifiersResult -> {
                    buffer.p1(0)
                    buffer.p4(result.modifiers)
                }
                is ReflectionCheckReply.GetMethodModifiersResult -> {
                    buffer.p1(0)
                    buffer.p4(result.modifiers)
                }
                is ReflectionCheckReply.InvokeMethodResult<*> -> {
                    when (val value = result.result) {
                        ReflectionCheckReply.NullReturnValue -> buffer.p1(0)
                        is ReflectionCheckReply.NumberReturnValue -> {
                            buffer.p1(1)
                            buffer.p8(value.longValue)
                        }
                        is ReflectionCheckReply.StringReturnValue -> {
                            buffer.p1(2)
                            buffer.pjstr(value.stringValue)
                        }
                        ReflectionCheckReply.UnknownReturnValue -> buffer.p1(4)
                    }
                }
            }
        }
        val crc = CRC32().apply { update(buffer.buffer.nioBuffer(start, buffer.writerIndex() - start)) }
        buffer.p4(crc.value.toInt())
    }
}

private fun ThrowableResultType<*>.toWireCode(): Int {
    val codes =
        when (this) {
            is ThrowableResultType.ConstructionThrowable<*> -> constructionErrorCodes
            is ThrowableResultType.ExecutionThrowable<*> -> executionErrorCodes
        }
    return requireNotNull(codes[throwableClass]) { "Unsupported reflection result ${throwableClass.simpleName}" }
}

private val constructionErrorCodes =
    mapOf(
        ClassNotFoundException::class.java to -1,
        SecurityException::class.java to -2,
        NullPointerException::class.java to -3,
        Exception::class.java to -4,
        Throwable::class.java to -5,
    )

private val executionErrorCodes =
    mapOf(
        ClassNotFoundException::class.java to -10,
        InvalidClassException::class.java to -11,
        StreamCorruptedException::class.java to -12,
        OptionalDataException::class.java to -13,
        IllegalAccessException::class.java to -14,
        IllegalArgumentException::class.java to -15,
        InvocationTargetException::class.java to -16,
        SecurityException::class.java to -17,
        IOException::class.java to -18,
        NullPointerException::class.java to -19,
        Exception::class.java to -20,
        Throwable::class.java to -21,
    )
