package com.app.kameo

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class HistoryActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: HistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        //Show the status bar at the top of the screen
        ViewCompat.setOnApplyWindowInsetsListener(toolbar) { view, insets ->
            val topInset = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            view.setPadding(0, topInset, 0, 0)
            insets
        }

        toolbar.setNavigationOnClickListener { finish() }

        recyclerView = findViewById(R.id.historyRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        loadHistory()
    }

    private fun loadHistory() {
        val db = AppDatabase.getDatabase(this)

        lifecycleScope.launch {
            val historyList = db.historyDao().getAllHistory()

            adapter = HistoryAdapter(historyList,
                onClick = { item ->
                    val intent = Intent()
                    intent.putExtra("url", item.url)
                    setResult(RESULT_OK, intent)
                    finish()
                },
                onDelete = { item ->
                    lifecycleScope.launch {
                        db.historyDao().deleteById(item.id)
                        loadHistory()
                    }
                })

            recyclerView.adapter = adapter
        }
    }
}
