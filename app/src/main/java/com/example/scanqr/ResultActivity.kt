package com.example.scanqr

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.scanqr.databinding.ActivityResultBinding

class ResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultBinding
    private var qrContent: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        qrContent = intent.getStringExtra("QR_CONTENT") ?: ""

        binding.tvResult.text = qrContent

        binding.btnCopy.setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("QR", qrContent))
            Toast.makeText(this, "Đã copy nội dung", Toast.LENGTH_SHORT).show()
        }

        binding.btnOpen.setOnClickListener {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(qrContent))
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Không thể mở liên kết", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnScanAgain.setOnClickListener {
            val intent = Intent(this, QrScannerActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding.btnBack.setOnClickListener { finish() }
    }
}
