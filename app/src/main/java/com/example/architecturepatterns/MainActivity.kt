package com.example.architecturepatterns

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.architecturepatterns.mvc.CounterController
import com.example.architecturepatterns.mvp.CounterPresenter
import com.example.architecturepatterns.mvi.CounterIntent
import com.example.architecturepatterns.mvi.CounterStore
import com.example.architecturepatterns.mvvm.CounterViewModel

class MainActivity : AppCompatActivity() {
    private lateinit var controller: CounterController
    private lateinit var presenter: CounterPresenter
    private lateinit var counterViewModel: CounterViewModel
    private lateinit var store: CounterStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val safeArea = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(safeArea.left, safeArea.top, safeArea.right, safeArea.bottom)
            insets
        }

        val counters = findViewById<ViewGroup>(R.id.counters)
        val mvc = counters.addCounter(R.string.mvc, R.string.mvc_flow)
        controller = CounterController(
            CounterModel(savedInstanceState?.getInt(KEY_MVC) ?: 0),
            render = mvc::showCount,
            bindActions = { changeBy -> mvc.bindActions({ changeBy(-1) }, { changeBy(1) }) },
        )

        val mvp = counters.addCounter(R.string.mvp, R.string.mvp_flow)
        presenter = CounterPresenter(CounterModel(savedInstanceState?.getInt(KEY_MVP) ?: 0), mvp)
        mvp.bindActions({ presenter.onCountChange(-1) }, { presenter.onCountChange(1) })
        presenter.start()

        val mvvm = counters.addCounter(R.string.mvvm, R.string.mvvm_flow)
        val retainedViewModel by viewModels<CounterViewModel> {
            CounterViewModel.factory(savedInstanceState?.getInt(KEY_MVVM) ?: 0)
        }
        counterViewModel = retainedViewModel
        counterViewModel.count.observe(this, mvvm::showCount)
        mvvm.bindActions({ counterViewModel.changeBy(-1) }, { counterViewModel.changeBy(1) })

        val mvi = counters.addCounter(R.string.mvi, R.string.mvi_flow)
        store = CounterStore(savedInstanceState?.getInt(KEY_MVI) ?: 0)
        store.state.observe(this) { state -> mvi.showCount(state.count) }
        mvi.bindActions(
            { store.dispatch(CounterIntent.Decrement) },
            { store.dispatch(CounterIntent.Increment) },
        )
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_MVC, controller.count)
        outState.putInt(KEY_MVP, presenter.count)
        outState.putInt(KEY_MVVM, counterViewModel.count.value ?: 0)
        outState.putInt(KEY_MVI, store.state.value?.count ?: 0)
    }

    private fun ViewGroup.addCounter(title: Int, flow: Int): CounterCard {
        val card = LayoutInflater.from(context).inflate(R.layout.counter_card, this, false)
        addView(card)
        return CounterCard(card, title, flow)
    }

    private companion object {
        const val KEY_MVC = "mvc"
        const val KEY_MVP = "mvp"
        const val KEY_MVVM = "mvvm"
        const val KEY_MVI = "mvi"
    }
}

private class CounterCard(view: View, title: Int, flow: Int) : CounterPresenter.View {
    private val countView = view.findViewById<TextView>(R.id.counter_value)
    private val decrement = view.findViewById<View>(R.id.counter_decrement)
    private val increment = view.findViewById<View>(R.id.counter_increment)

    init {
        val context = view.context
        val name = context.getString(title)
        view.findViewById<TextView>(R.id.counter_title).text = name
        view.findViewById<TextView>(R.id.counter_flow).setText(flow)
        decrement.contentDescription = context.getString(R.string.decrement_description, name)
        increment.contentDescription = context.getString(R.string.increment_description, name)
    }

    fun bindActions(onDecrement: () -> Unit, onIncrement: () -> Unit) {
        decrement.setOnClickListener { onDecrement() }
        increment.setOnClickListener { onIncrement() }
    }

    override fun showCount(count: Int) {
        countView.text = countView.context.getString(R.string.counter_value, count)
    }
}
