package com.example.architecturepatterns.mvi

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

internal data class CounterState(val count: Int)

internal enum class CounterIntent {
    Increment,
    Decrement,
}

internal class CounterStore(initialCount: Int) {
    private val mutableState = MutableLiveData(CounterState(initialCount))
    val state: LiveData<CounterState> = mutableState

    fun dispatch(intent: CounterIntent) {
        mutableState.value = reduce(checkNotNull(mutableState.value), intent)
    }

    private fun reduce(state: CounterState, intent: CounterIntent): CounterState =
        when (intent) {
            CounterIntent.Increment -> state.copy(count = state.count + 1)
            CounterIntent.Decrement -> state.copy(count = state.count - 1)
        }
}
