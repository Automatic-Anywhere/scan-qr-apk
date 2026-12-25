package com.example.scanqr

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.scanqr.data.QrHistory
import com.example.scanqr.data.QrHistoryDatabase
import com.example.scanqr.databinding.ActivityHistoryBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private lateinit var adapter: HistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        adapter = HistoryAdapter(
            onItemClick = { item ->
                val intent = Intent(this, ResultActivity::class.java).apply {
                    putExtra("QR_CONTENT", item.content)
                }
                startActivity(intent)
            },
            onItemLongClick = { item ->
                confirmDelete(item)
            }
        )

        binding.rvHistory.layoutManager = LinearLayoutManager(this)
        binding.rvHistory.adapter = adapter

        val dao = QrHistoryDatabase.getInstance(this).qrHistoryDao()

        lifecycleScope.launch {
            dao.getAll().collect { list ->
                adapter.submitList(list)
                binding.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                binding.rvHistory.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
            }
        }

        binding.btnClearAll.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Xoá tất cả")
                .setMessage("Bạn có chắc muốn xoá toàn bộ lịch sử?")
                .setPositiveButton("Xoá") { _, _ ->
                    lifecycleScope.launch(Dispatchers.IO) {
                        dao.clearAll()
                    }
                }
                .setNegativeButton("Huỷ", null)
                .show()
        }
    }

    private fun confirmDelete(item: QrHistory) {
        AlertDialog.Builder(this)
            .setTitle("Xoá mục này?")
            .setMessage(item.content.take(80))
            .setPositiveButton("Xoá") { _, _ ->
                lifecycleScope.launch(Dispatchers.IO) {
                    QrHistoryDatabase.getInstance(this@HistoryActivity)
                        .qrHistoryDao().delete(item)
                }
            }
            .setNegativeButton("Huỷ", null)
            .show()
    }
}
