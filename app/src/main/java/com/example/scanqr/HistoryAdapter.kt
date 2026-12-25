package com.example.scanqr

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.scanqr.data.QrHistory
import com.example.scanqr.databinding.ItemHistoryBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryAdapter(
    private val onItemClick: (QrHistory) -> Unit,
    private val onItemLongClick: (QrHistory) -> Unit
) : ListAdapter<QrHistory, HistoryAdapter.VH>(DIFF) {

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    class VH(val binding: ItemHistoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemHistoryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        with(holder.binding) {
            tvContent.text = item.content
            tvSource.text = when (item.source) {
                "gallery" -> "🖼️ Từ ảnh"
                else -> "📷 Camera"
            }
            tvTime.text = dateFormat.format(Date(item.timestamp))

            root.setOnClickListener { onItemClick(item) }
            root.setOnLongClickListener {
                onItemLongClick(item)
                true
            }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<QrHistory>() {
            override fun areItemsTheSame(oldItem: QrHistory, newItem: QrHistory) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: QrHistory, newItem: QrHistory) =
                oldItem == newItem
        }
    }
}
