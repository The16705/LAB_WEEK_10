package com.example.lab_week_10

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.example.lab_week_10.database.Total
import com.example.lab_week_10.database.TotalDatabase
import com.example.lab_week_10.viewmodels.TotalViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val db by lazy { prepareDatabase() }
    private val viewModel by lazy {
        ViewModelProvider(this)[TotalViewModel::class.java]
    }

    companion object {

        const val ID: Long = 1
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        initializeValueFromDatabase()

        prepareViewModel()
    }

    private fun prepareDatabase(): TotalDatabase {
        return Room.databaseBuilder(
            applicationContext,
            TotalDatabase::class.java,
            "total-database"
        ).build()
    }

    private fun initializeValueFromDatabase() {
        lifecycleScope.launch {
            val total = db.totalDao().getTotal(ID)
            if (total == null) {
                db.totalDao().insert(Total(id = ID, total = 0))
            } else {
                viewModel.setTotal(total.total)
            }
        }
    }

    private fun prepareViewModel() {
        val textTotal = findViewById<TextView>(R.id.text_total)
        val buttonIncrement = findViewById<Button>(R.id.button_increment)

        viewModel.total.observe(this) { newTotal ->
            textTotal.text = getString(R.string.text_total, newTotal)
        }

        buttonIncrement.setOnClickListener {
            viewModel.incrementTotal()
        }
    }

    override fun onPause() {
        super.onPause()

        lifecycleScope.launch {
            val currentTotal = viewModel.total.value ?: 0
            db.totalDao().update(Total(ID, currentTotal))
        }
    }
}
