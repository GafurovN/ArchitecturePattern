package com.example.architecturepatterns.mvc

import com.example.architecturepatterns.CounterModel

internal class CounterController(
    private val model: CounterModel,
    render: (Int) -> Unit,
    bindActions: ((Int) -> Unit) -> Unit,
) {
    init {
        bindActions { amount ->
            model.changeBy(amount)
            render(model.count)
        }
        render(model.count)
    }

    val count: Int get() = model.count
}
