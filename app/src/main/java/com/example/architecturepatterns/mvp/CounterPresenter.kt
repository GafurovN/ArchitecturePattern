package com.example.architecturepatterns.mvp

import com.example.architecturepatterns.CounterModel

internal class CounterPresenter(
    private val model: CounterModel,
    private val view: View,
) {
    interface View {
        fun showCount(count: Int)
    }

    val count: Int get() = model.count

    fun start() {
        view.showCount(model.count)
    }

    fun onCountChange(amount: Int) {
        model.changeBy(amount)
        view.showCount(model.count)
    }
}
