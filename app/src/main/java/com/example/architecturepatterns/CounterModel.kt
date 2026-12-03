package com.example.architecturepatterns

internal class CounterModel(initialCount: Int) {
    var count: Int = initialCount
        private set

    fun changeBy(amount: Int) {
        count += amount
    }
}
