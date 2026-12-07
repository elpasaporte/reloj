package me.parham1995.reloj.ui

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.dynamicColorScheme
import kotlinx.coroutines.launch
import me.parham1995.reloj.RelojApplication
import me.parham1995.reloj.sync.askPhone

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Codes stay out of screenshots and the recents preview.
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        val store = (application as RelojApplication).accounts

        setContent {
            val context = LocalContext.current
            MaterialTheme(colorScheme = dynamicColorScheme(context) ?: MaterialTheme.colorScheme) {
                AppScaffold {
                    val accounts by store.accounts.collectAsStateWithLifecycle()
                    var asked by remember { mutableStateOf<Boolean?>(null) }
                    val scope = rememberCoroutineScope()
                    CodesScreen(
                        accounts = accounts,
                        asked = asked,
                        onAskPhone = { scope.launch { asked = askPhone(context) } },
                    )
                }
            }
        }
    }
}
