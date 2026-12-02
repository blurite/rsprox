package net.rsprox.proxy.accounts

import com.sun.jna.Library
import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.NativeLibrary
import com.sun.jna.platform.mac.CoreFoundation
import com.sun.jna.platform.mac.CoreFoundation.CFDataRef
import com.sun.jna.platform.mac.CoreFoundation.CFIndex
import com.sun.jna.platform.mac.CoreFoundation.CFMutableDictionaryRef
import com.sun.jna.platform.mac.CoreFoundation.CFStringRef
import com.sun.jna.platform.mac.CoreFoundation.CFTypeRef
import com.sun.jna.ptr.PointerByReference
import java.io.IOException
import java.security.SecureRandom

internal object MacJagexAccountKey {
    private const val KEY_SIZE = 32
    private const val ITEM_NOT_FOUND = -25300
    private const val DUPLICATE_ITEM = -25299

    private val cf = CoreFoundation.INSTANCE
    private val cfLibrary = NativeLibrary.getInstance("CoreFoundation")
    private val securityLibrary = NativeLibrary.getInstance("Security")
    private val security = Native.load("Security", Security::class.java)

    fun read(create: Boolean): ByteArray {
        val result = PointerByReference()
        val status =
            query { dictionary ->
                val trueValue = CFTypeRef(cfLibrary.getGlobalVariableAddress("kCFBooleanTrue").getPointer(0))
                cf.CFDictionarySetValue(dictionary, symbol("kSecReturnData"), trueValue)
                security.SecItemCopyMatching(dictionary, result)
            }
        if (status == 0) {
            val data = CFDataRef(result.value)
            try {
                if (data.length != KEY_SIZE) throw IOException("Invalid Jagex account key in Keychain")
                return data.bytePtr.getByteArray(0, KEY_SIZE)
            } finally {
                data.release()
            }
        }
        if (status != ITEM_NOT_FOUND || !create) {
            throw IOException("Unable to read the Jagex account key from Keychain (status $status)")
        }

        val key = ByteArray(KEY_SIZE).also(SecureRandom()::nextBytes)
        val added =
            try {
                add(key)
            } catch (failure: Exception) {
                key.fill(0)
                throw failure
            }
        if (added == 0) return key
        key.fill(0)
        if (added == DUPLICATE_ITEM) return read(create = false)
        throw IOException("Unable to save the Jagex account key in Keychain (status $added)")
    }

    private fun add(key: ByteArray): Int =
        Memory(KEY_SIZE.toLong()).use { memory ->
            memory.write(0, key, 0, key.size)
            try {
                val data = cf.CFDataCreate(null, memory, CFIndex(KEY_SIZE.toLong()))
                try {
                    query { dictionary ->
                        cf.CFDictionarySetValue(dictionary, symbol("kSecValueData"), data)
                        security.SecItemAdd(dictionary, null)
                    }
                } finally {
                    data.release()
                }
            } finally {
                memory.clear()
            }
        }

    private fun query(action: (CFMutableDictionaryRef) -> Int): Int {
        val dictionary =
            cf.CFDictionaryCreateMutable(
                null,
                CFIndex(0L),
                cfLibrary.getGlobalVariableAddress("kCFTypeDictionaryKeyCallBacks"),
                cfLibrary.getGlobalVariableAddress("kCFTypeDictionaryValueCallBacks"),
            )
        val service = CFStringRef.createCFString("RSProx")
        val account = CFStringRef.createCFString("Jagex account file")
        try {
            cf.CFDictionarySetValue(dictionary, symbol("kSecClass"), symbol("kSecClassGenericPassword"))
            cf.CFDictionarySetValue(dictionary, symbol("kSecAttrService"), service)
            cf.CFDictionarySetValue(dictionary, symbol("kSecAttrAccount"), account)
            return action(dictionary)
        } finally {
            account.release()
            service.release()
            dictionary.release()
        }
    }

    private fun symbol(name: String): CFTypeRef =
        CFTypeRef(securityLibrary.getGlobalVariableAddress(name).getPointer(0))

    private interface Security : Library {
        @Suppress("ktlint:standard:function-naming")
        fun SecItemAdd(
            attributes: CFMutableDictionaryRef,
            result: PointerByReference?,
        ): Int

        @Suppress("ktlint:standard:function-naming")
        fun SecItemCopyMatching(
            query: CFMutableDictionaryRef,
            result: PointerByReference,
        ): Int
    }
}
