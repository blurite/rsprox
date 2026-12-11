package net.rsprox.protocol.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.client.ReflectionChecker
import net.rsprox.protocol.reflection.ReflectionCheck

@Consistent
public class ReflectionCheckerEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, ReflectionChecker> {
    override fun encode(
        buffer: JagByteBuf,
        message: ReflectionChecker,
    ) {
        require(message.checks.size <= UByte.MAX_VALUE.toInt()) { "Too many reflection checks" }
        buffer.p1(message.checks.size)
        buffer.p4(message.id)
        for (check in message.checks) {
            when (check) {
                is ReflectionCheck.GetFieldValue -> {
                    buffer.p1(0)
                    buffer.pjstr(check.className)
                    buffer.pjstr(check.fieldName)
                }
                is ReflectionCheck.SetFieldValue -> {
                    buffer.p1(1)
                    buffer.pjstr(check.className)
                    buffer.pjstr(check.fieldName)
                    buffer.p4(check.value)
                }
                is ReflectionCheck.GetFieldModifiers -> {
                    buffer.p1(2)
                    buffer.pjstr(check.className)
                    buffer.pjstr(check.fieldName)
                }
                is ReflectionCheck.InvokeMethod -> {
                    buffer.p1(3)
                    buffer.writeMethod(check.className, check.methodName, check.parameterClasses, check.returnClass)
                    require(
                        check.parameterValues.size == check.parameterClasses.size,
                    ) { "Expected one value for each method parameter" }
                    for (value in check.parameterValues) {
                        buffer.p4(value.size)
                        buffer.pdata(value)
                    }
                }
                is ReflectionCheck.GetMethodModifiers -> {
                    buffer.p1(4)
                    buffer.writeMethod(check.className, check.methodName, check.parameterClasses, check.returnClass)
                }
            }
        }
    }
}

private fun JagByteBuf.writeMethod(
    className: String,
    methodName: String,
    parameterClasses: List<String>,
    returnClass: String,
) {
    require(parameterClasses.size <= UByte.MAX_VALUE.toInt()) { "Too many method parameters" }
    pjstr(className)
    pjstr(methodName)
    p1(parameterClasses.size)
    for (parameter in parameterClasses) pjstr(parameter)
    pjstr(returnClass)
}
