package de.kruemelopment.org.drckmichspiel

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity

class Shortcut1 : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_SHORTCUT_ACTION, MainActivity.SHORTCUT_PLAY_DEFAULT)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        startActivity(launchIntent)
        finish()
    }
}
