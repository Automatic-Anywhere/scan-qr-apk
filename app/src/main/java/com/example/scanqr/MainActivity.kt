package com.example.scanqr

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.scanqr.data.QrHistory
import com.example.scanqr.data.QrHistoryDatabase
import com.example.scanqr.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                handlePickedImage(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.cardScan.setOnClickListener {
            startActivity(Intent(this, QrScannerActivity::class.java))
        }

        binding.cardGallery.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.cardHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
    }

    private fun handlePickedImage(uri: Uri) {
        binding.root.isEnabled = false
        Toast.makeText(this, "Đang quét ảnh...", Toast.LENGTH_SHORT).show()

        lifecycleScope.launch {
            val content = withContext(Dispatchers.IO) {
                ImagePickerHelper.scanQrFromUri(this@MainActivity, uri)
            }
            binding.root.isEnabled = true

            if (content.isNullOrEmpty()) {
                Toast.makeText(
                    this@MainActivity,
                    "Không tìm thấy mã QR trong ảnh",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                // Lưu lịch sử
                val db = QrHistoryDatabase.getInstance(this@MainActivity)
                withContext(Dispatchers.IO) {
                    db.qrHistoryDao().insert(QrHistory(content = content, source = "gallery"))
                }
                // Mở màn kết quả
                val intent = Intent(this@MainActivity, ResultActivity::class.java).apply {
                    putExtra("QR_CONTENT", content)
                }
                startActivity(intent)
            }
        }
    }
}
