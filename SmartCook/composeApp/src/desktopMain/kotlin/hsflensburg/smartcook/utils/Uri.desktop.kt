package hsflensburg.smartcook.utils

actual object Uri {
    actual fun decode(encoded: String): String {
        println("Decoding is not implemented on desktop yet, returning input")
        return encoded
    }

    actual fun encode(decoded: String): String {
        println("Encoding is not implemented on desktop yet, returning input")
        return decoded
    }
}