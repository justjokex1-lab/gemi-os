package com.example.engine

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class GemiState {
    NORMAL,
    WARRIOR,
    CALM
}

class PredictiveCortex : ViewModel() {
    private val _systemState = MutableStateFlow(GemiState.NORMAL)
    val systemState: StateFlow<GemiState> = _systemState

    fun obtainBreathingDuration(state: GemiState): Int {
        return when (state) {
            GemiState.WARRIOR -> 2000
            GemiState.NORMAL -> 4000
            GemiState.CALM -> 8000
        }
    }

    fun mutateState(newState: GemiState) {
        _systemState.value = newState
    }
}
