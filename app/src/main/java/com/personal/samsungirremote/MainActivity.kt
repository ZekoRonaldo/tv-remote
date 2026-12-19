package com.personal.samsungirremote

import android.os.Bundle
import android.os.SystemClock
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.samsungirremote.data.AppContainer
import com.personal.samsungirremote.ir.Samsung32
import com.personal.samsungirremote.ui.AppRoot
import com.personal.samsungirremote.ui.theme.TvRemoteTheme
import com.personal.samsungirremote.ui.theme.appColorScheme

class MainActivity : ComponentActivity() {

    private lateinit var container: AppContainer

    private var lastVolumeKeySend = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        container = (application as TvRemoteApp).container

        setContent {
            val settings by container.settings.settings.collectAsStateWithLifecycle()
            TvRemoteTheme(mode = settings.themeMode, dynamicColor = settings.dynamicColor) {
                MaterialTheme(colorScheme = appColorScheme(settings.remoteTheme)) {
                    AppRoot(container = container, settings = settings)
                }
            }
        }
    }

    /**
     * Optional: the phone's own volume keys send Vol +/- while this screen is in front.
     * Off by default. The system repeat is thinned out to one frame per 110 ms.
     */
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (!container.settings.settings.value.volumeKeys) return super.dispatchKeyEvent(event)
        val buttonId = when (event.keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP -> "volume_up"
            KeyEvent.KEYCODE_VOLUME_DOWN -> "volume_down"
            else -> return super.dispatchKeyEvent(event)
        }
        val code = resolveCode(buttonId) ?: return super.dispatchKeyEvent(event)
        if (event.action == KeyEvent.ACTION_DOWN) {
            val now = SystemClock.elapsedRealtime()
            if (event.repeatCount == 0 || now - lastVolumeKeySend >= 110L) {
                lastVolumeKeySend = now
                container.repository.transmit(code)
            }
        }
        return true
    }

    private fun resolveCode(buttonId: String): Int? {
        val override = container.userData.current().overrides[buttonId]?.code
        val fromOverride = override?.let { Samsung32.parse(it) }
        return fromOverride ?: container.catalog?.byId(buttonId)?.code
    }
}
