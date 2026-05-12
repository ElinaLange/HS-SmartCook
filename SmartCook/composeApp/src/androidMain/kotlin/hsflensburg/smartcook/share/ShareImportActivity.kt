package hsflensburg.smartcook.share

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.activity.ComponentActivity

class ShareImportActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val url = extractUrlFromShare(intent)
        if (url == null) {
            Toast.makeText(this, "Keine URL im Teilen-Inhalt gefunden", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        val deepLink = Uri.parse("smartcook://share-import?url=" + Uri.encode(url))
        startActivity(
            Intent(Intent.ACTION_VIEW, deepLink).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
        finish()
    }

    private fun extractUrlFromShare(intent: Intent?): String? {
        if (intent == null) return null
        val text = intent.getStringExtra(Intent.EXTRA_TEXT) ?: ""
        Patterns.WEB_URL.matcher(text).let { m -> if (m.find()) return m.group() }
        val streamUri = intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
        return streamUri?.toString()
    }
}
