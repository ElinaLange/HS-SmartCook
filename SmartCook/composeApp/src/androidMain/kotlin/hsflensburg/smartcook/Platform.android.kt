package hsflensburg.smartcook

import android.os.Build

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
}

actual fun getPlatform(): Platform = AndroidPlatform()
//actual val baseUrl: String = "http://10.0.2.2:8080/api"
//actual val baseUrl: String = "http://192.168.178.29:8080/api"
actual val baseUrl: String = "https://smartcook.fb3pool.hs-flensburg.de/api"