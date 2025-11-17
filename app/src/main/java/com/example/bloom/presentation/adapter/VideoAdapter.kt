package com.example.bloom.presentation.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.bloom.R
import com.example.bloom.domain.model.Video

class VideoAdapter(
    private val onClick: (Video) -> Unit
) : RecyclerView.Adapter<VideoAdapter.VideoViewHolder>() {

    private var items: List<Video> = emptyList()

    fun submit(list: List<Video>) {
        items = list
        android.util.Log.d("VideoAdapter", "Submitting ${list.size} videos")
        notifyDataSetChanged()
    }

    inner class VideoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val title: TextView = itemView.findViewById(R.id.video_title)
        private val category: TextView = itemView.findViewById(R.id.video_category)
        private val thumbnail: FrameLayout = itemView.findViewById(R.id.video_thumbnail)

        fun bind(item: Video) {
            title.text = item.title
            category.text = item.category.ifEmpty { "Video" }
            
            // Show category if available
            if (item.category.isNotEmpty()) {
                category.visibility = View.VISIBLE
            } else {
                category.visibility = View.GONE
            }
            
            // Note: Thumbnail is a FrameLayout, so we can't use Glide directly
            // For now, we'll keep the default background
            // You can add an ImageView inside the FrameLayout if needed
            
            itemView.setOnClickListener { onClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_video, parent, false)
        return VideoViewHolder(view)
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        android.util.Log.d("VideoAdapter", "Binding video at position $position: ${items[position].title}")
        holder.bind(items[position])
    }

    override fun getItemCount(): Int {
        val count = items.size
        android.util.Log.d("VideoAdapter", "getItemCount: $count")
        return count
    }
}
