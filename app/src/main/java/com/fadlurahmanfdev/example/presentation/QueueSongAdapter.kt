package com.fadlurahmanfdev.example.presentation

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.media3.common.MediaItem
import androidx.recyclerview.widget.RecyclerView
import com.fadlurahmanfdev.example.R

class QueueSongAdapter(
    private val onItemClicked: (index: Int) -> Unit,
) : RecyclerView.Adapter<QueueSongAdapter.ViewHolder>() {
    private val items = arrayListOf<MediaItem>()
    private var currentPlayingIndex: Int = -1

    fun setQueue(mediaItems: List<MediaItem>, currentIndex: Int) {
        items.clear()
        items.addAll(mediaItems)
        currentPlayingIndex = currentIndex
        notifyDataSetChanged()
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val container: LinearLayout = view.findViewById(R.id.ll_queue_item)
        val title: TextView = view.findViewById(R.id.tv_queue_title)
        val subtitle: TextView = view.findViewById(R.id.tv_queue_subtitle)

        init {
            container.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClicked(position)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.item_queue_song, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val mediaItem = items[position]
        val metadata = mediaItem.mediaMetadata
        holder.title.text = metadata.title?.toString().orEmpty().ifBlank { "Unknown Title" }
        holder.subtitle.text =
            "${metadata.artist?.toString().orEmpty().ifBlank { "Unknown Artist" }} - " +
                metadata.albumTitle?.toString().orEmpty().ifBlank { "Unknown Collection" }

        if (position == currentPlayingIndex) {
            holder.container.setBackgroundColor(Color.parseColor("#DDE9FF"))
        } else {
            holder.container.setBackgroundColor(Color.TRANSPARENT)
        }
    }
}
