package com.onek.tv.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.onek.tv.data.Channel
import com.onek.tv.data.ChannelPreferencesRepository
import com.onek.tv.data.SampleChannels
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TvUiState(
    val channels: List<Channel> = SampleChannels.defaultList,
    val activeChannel: Channel? = null,
    val isDrawerVisible: Boolean = true,
    val isInfoPillVisible: Boolean = true,
    val isInitialized: Boolean = false,
    val focusRequestTick: Int = 0,
    val numberBuffer: String = ""
) {
    val activeChannelIndex: Int
        get() = channels.indexOfFirst { it.number == activeChannel?.number }.coerceAtLeast(0)
}

class TvViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ChannelPreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(TvUiState())
    val uiState: StateFlow<TvUiState> = _uiState.asStateFlow()

    private var drawerAutoHideJob: Job? = null
    private var infoPillAutoHideJob: Job? = null
    private var numberShortcutJob: Job? = null

    init {
        restoreLastWatchedChannel()
    }

    private fun restoreLastWatchedChannel() {
        viewModelScope.launch {
            val savedNumber = repository.getLastChannelNumber()
            val channels = _uiState.value.channels
            val resolved = channels.firstOrNull { it.number == savedNumber }
                ?: channels.first()

            _uiState.update {
                it.copy(
                    activeChannel = resolved,
                    isDrawerVisible = true,
                    isInfoPillVisible = true,
                    isInitialized = true,
                    focusRequestTick = it.focusRequestTick + 1
                )
            }
            scheduleDrawerAutoHide()
        }
    }

    fun openDrawer() {
        infoPillAutoHideJob?.cancel()
        _uiState.update {
            it.copy(
                isDrawerVisible = true,
                isInfoPillVisible = true,
                focusRequestTick = it.focusRequestTick + 1
            )
        }
        scheduleDrawerAutoHide()
    }

    fun hideDrawer() {
        drawerAutoHideJob?.cancel()
        infoPillAutoHideJob?.cancel()
        _uiState.update {
            it.copy(
                isDrawerVisible = false,
                isInfoPillVisible = false
            )
        }
    }

    /** Called on every D-pad movement inside the open channel drawer to reset the 5s auto-hide timer. */
    fun onDrawerInteraction() {
        if (_uiState.value.isDrawerVisible) {
            scheduleDrawerAutoHide()
        }
    }

    fun selectChannel(channel: Channel) {
        val changed = _uiState.value.activeChannel?.number != channel.number
        drawerAutoHideJob?.cancel()

        _uiState.update {
            it.copy(
                activeChannel = channel,
                isDrawerVisible = false,
                isInfoPillVisible = true
            )
        }

        if (changed) {
            persistChannel(channel.number)
        }
        scheduleInfoPillAutoHide()
    }

    /**
     * Zaps directly to the next (+1) or previous (-1) channel with clean wrap-around.
     * When the drawer is hidden, briefly shows the bottom-right info pill for 3 seconds.
     */
    fun zapChannel(delta: Int) {
        val state = _uiState.value
        val channels = state.channels
        if (channels.isEmpty()) return

        val nextIndex = (state.activeChannelIndex + delta).mod(channels.size)
        val nextChannel = channels[nextIndex]

        _uiState.update {
            it.copy(
                activeChannel = nextChannel,
                isInfoPillVisible = true
            )
        }
        persistChannel(nextChannel.number)

        if (state.isDrawerVisible) {
            scheduleDrawerAutoHide()
        } else {
            scheduleInfoPillAutoHide()
        }
    }

    /**
     * Handles 0-9 remote number keys for direct channel tuning.
     * Typing 2 digits tunes right away; typing 1 digit tunes after a short pause (or immediately on OK).
     */
    fun onDigitPressed(digit: Int) {
        if (digit !in 0..9) return
        val current = _uiState.value.numberBuffer
        val nextBuffer = if (current.length >= 2) digit.toString() else current + digit.toString()

        _uiState.update { it.copy(numberBuffer = nextBuffer) }

        numberShortcutJob?.cancel()
        val waitMs = if (nextBuffer.length >= 2) 250L else NUMBER_INPUT_TIMEOUT_MS
        numberShortcutJob = viewModelScope.launch {
            delay(waitMs)
            commitNumberBuffer()
        }
    }

    /** Immediately tunes to the typed channel number if a shortcut is in progress. */
    fun confirmNumberBuffer(): Boolean {
        if (_uiState.value.numberBuffer.isEmpty()) return false
        numberShortcutJob?.cancel()
        commitNumberBuffer()
        return true
    }

    private fun commitNumberBuffer() {
        val typed = _uiState.value.numberBuffer
        _uiState.update { it.copy(numberBuffer = "") }
        val targetNumber = typed.toIntOrNull() ?: return
        val match = _uiState.value.channels.firstOrNull { it.number == targetNumber } ?: return
        selectChannel(match)
    }

    private fun persistChannel(channelNumber: Int) {
        viewModelScope.launch {
            repository.saveLastChannelNumber(channelNumber)
        }
    }

    private fun scheduleDrawerAutoHide() {
        drawerAutoHideJob?.cancel()
        drawerAutoHideJob = viewModelScope.launch {
            delay(DRAWER_AUTO_HIDE_MS)
            _uiState.update {
                it.copy(
                    isDrawerVisible = false,
                    isInfoPillVisible = false
                )
            }
        }
    }

    private fun scheduleInfoPillAutoHide() {
        infoPillAutoHideJob?.cancel()
        infoPillAutoHideJob = viewModelScope.launch {
            delay(INFO_PILL_AUTO_HIDE_MS)
            _uiState.update { state ->
                if (!state.isDrawerVisible) {
                    state.copy(isInfoPillVisible = false)
                } else {
                    state
                }
            }
        }
    }

    companion object {
        const val DRAWER_AUTO_HIDE_MS = 5_000L
        const val INFO_PILL_AUTO_HIDE_MS = 3_000L
        const val NUMBER_INPUT_TIMEOUT_MS = 1_300L
    }
}
