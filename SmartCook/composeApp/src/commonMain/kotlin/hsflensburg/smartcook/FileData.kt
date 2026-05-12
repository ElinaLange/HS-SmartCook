package hsflensburg.smartcook

data class FileData(val bytes: ByteArray, val name: String)

expect fun readFileData(path: String, context: Any): Pair<ByteArray, String>