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

        binding.tvType.text = when {
            qrContent.startsWith("http://") || qrContent.startsWith("https://") -> "🔗 Liên kết"
            qrContent.startsWith("WIFI:") -> "📶 Mạng WiFi"
            qrContent.startsWith("tel:") -> "📞 Số điện thoại"
            qrContent.startsWith("mailto:") -> "✉️ Email"
            qrContent.startsWith("BEGIN:VCARD") -> "👤 Danh bạ"
            else -> "📝 Văn bản"
        }

        // Nút Back trên header
        binding.btnTopBack.setOnClickListener { finish() }  // ✨ THÊM MỚI

        binding.btnCopy.setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("QR", qrContent))
            Toast.makeText(this, "Đã copy nội dung", Toast.LENGTH_SHORT).show()
        }

        binding.btnOpen.setOnClickListener {
            if (qrContent.startsWith("http://") || qrContent.startsWith("https://")) {
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(qrContent)))
                } catch (e: Exception) {
                    Toast.makeText(this, "Không thể mở liên kết", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Nội dung không phải là liên kết", Toast.LENGTH_SHORT).show()
            }
        }

        // Nút "Quay lại" dưới cùng
        binding.btnScanAgain.setOnClickListener {
            finish()
        }
    }
}
