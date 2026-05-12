package hsflensburg.smartcook

class JVMPlatform: Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
}

actual fun getPlatform(): Platform = JVMPlatform()
//actual val baseUrl: String = "http://localhost:8080/api"
actual val baseUrl: String = "https://smartcook.fb3pool.hs-flensburg.de/api"