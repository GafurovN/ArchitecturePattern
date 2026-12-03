package com.example.architecturepatterns.mvvm

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.architecturepatterns.CounterModel

internal class CounterViewModel(private val model: CounterModel) : ViewModel() {
    private val mutableCount = MutableLiveData(model.count)
    val count: LiveData<Int> = mutableCount

    fun changeBy(amount: Int) {
        model.changeBy(amount)
        mutableCount.value = model.count
    }

    companion object {
        fun factory(initialCount: Int) = viewModelFactory {
            initializer { CounterViewModel(CounterModel(initialCount)) }
        }
    }
}
