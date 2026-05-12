package hsflensburg.smartcook.utils

expect object Uri {
    fun decode(encoded: String): String
    fun encode(decoded: String): String
}