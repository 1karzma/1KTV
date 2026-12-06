package com.onek.tv

import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.onek.tv.ui.TvScreen
import com.onek.tv.ui.TvViewModel
import com.onek.tv.ui.theme.OneKTVTheme

class MainActivity : ComponentActivity() {

    private val tvViewModel: TvViewModel by viewModels()

    // Swallow the matching KEY_UP of the OK press that just opened the drawer,
    // so releasing the button never clicks the newly focused channel and closes it.
    private var suppressNextOkKeyUp = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableFullScreenTvMode()

        setContent {
            OneKTVTheme {
                TvScreen(viewModel = tvViewModel)
            }
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val keyCode = event.keyCode
        val isDrawerOpen = tvViewModel.uiState.value.isDrawerVisible

        // Number shortcuts (0-9 on standard remote or numpad) work anytime
        val digit = keyCodeToDigit(keyCode)
        if (digit != null) {
            if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                tvViewModel.onDigitPressed(digit)
            }
            return true
        }

        if (suppressNextOkKeyUp && event.action == KeyEvent.ACTION_UP && isDrawerOpenKey(keyCode)) {
            suppressNextOkKeyUp = false
            return true
        }

        // Pressing OK while typing a channel number tunes immediately
        if (event.action == KeyEvent.ACTION_DOWN &&
            isDrawerOpenKey(keyCode) &&
            tvViewModel.uiState.value.numberBuffer.isNotEmpty()
        ) {
            if (event.repeatCount == 0) {
                tvViewModel.confirmNumberBuffer()
                suppressNextOkKeyUp = true
            }
            return true
        }

        if (!isDrawerOpen) {
            if (event.action == KeyEvent.ACTION_DOWN) {
                when {
                    isDrawerOpenKey(keyCode) -> {
                        if (event.repeatCount == 0) {
                            tvViewModel.openDrawer()
                            suppressNextOkKeyUp = true
                        }
                        return true
                    }

                    keyCode == KeyEvent.KEYCODE_CHANNEL_UP ||
                        keyCode == KeyEvent.KEYCODE_DPAD_UP ||
                        keyCode == KeyEvent.KEYCODE_PAGE_UP -> {
                        tvViewModel.zapChannel(delta = +1)
                        return true
                    }

                    keyCode == KeyEvent.KEYCODE_CHANNEL_DOWN ||
                        keyCode == KeyEvent.KEYCODE_DPAD_DOWN ||
                        keyCode == KeyEvent.KEYCODE_PAGE_DOWN -> {
                        tvViewModel.zapChannel(delta = -1)
                        return true
                    }
                }
            }
        } else {
            // Translate alternate Bluetooth remote OK keys into DPAD_CENTER so Compose TV items click reliably
            if (isAlternateOkKey(keyCode)) {
                val translated = KeyEvent(
                    event.downTime,
                    event.eventTime,
                    event.action,
                    KeyEvent.KEYCODE_DPAD_CENTER,
                    event.repeatCount,
                    event.metaState,
                    event.deviceId,
                    event.scanCode,
                    event.flags,
                    event.source
                )
                return super.dispatchKeyEvent(translated)
            }
        }

        return super.dispatchKeyEvent(event)
    }

    private fun isDrawerOpenKey(keyCode: Int): Boolean =
        keyCode == KeyEvent.KEYCODE_DPAD_CENTER ||
            keyCode == KeyEvent.KEYCODE_ENTER ||
            keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER ||
            keyCode == KeyEvent.KEYCODE_DPAD_LEFT ||
            keyCode == KeyEvent.KEYCODE_MENU ||
            keyCode == KeyEvent.KEYCODE_GUIDE ||
            keyCode == KeyEvent.KEYCODE_INFO ||
            isAlternateOkKey(keyCode)

    private fun isAlternateOkKey(keyCode: Int): Boolean =
        keyCode == KeyEvent.KEYCODE_BUTTON_SELECT ||
            keyCode == KeyEvent.KEYCODE_BUTTON_A ||
            keyCode == KeyEvent.KEYCODE_SPACE

    private fun keyCodeToDigit(keyCode: Int): Int? = when (keyCode) {
        in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 -> keyCode - KeyEvent.KEYCODE_0
        in KeyEvent.KEYCODE_NUMPAD_0..KeyEvent.KEYCODE_NUMPAD_9 -> keyCode - KeyEvent.KEYCODE_NUMPAD_0
        else -> null
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemBars()
        }
    }

    private fun enableFullScreenTvMode() {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        hideSystemBars()
    }

    private fun hideSystemBars() {
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}
