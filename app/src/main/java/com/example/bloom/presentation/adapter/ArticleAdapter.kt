package com.example.bloom.presentation.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.bloom.R
import com.example.bloom.domain.model.Article

class ArticleAdapter(
    private val onClick: (Article) -> Unit
) : RecyclerView.Adapter<ArticleAdapter.ArticleViewHolder>() {

    private var items: List<Article> = emptyList()

    fun submit(list: List<Article>) {
        items = list
        android.util.Log.d("ArticleAdapter", "Submitting ${list.size} articles")
        notifyDataSetChanged()
    }

    inner class ArticleViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val category: TextView = itemView.findViewById(R.id.category_chip)
        private val title: TextView = itemView.findViewById(R.id.article_title)
        private val preview: TextView = itemView.findViewById(R.id.article_preview)
        private val readTime: TextView = itemView.findViewById(R.id.article_read_time)
        private val date: TextView = itemView.findViewById(R.id.article_date)
        private val articleGif: ImageView = itemView.findViewById(R.id.articleGif)

        fun bind(item: Article) {
            category.text = item.category.ifEmpty { "Article" }
            title.text = item.title
            preview.text = item.preview
            readTime.text = item.readTime.ifEmpty { "5 min read" }
            date.text = item.date.ifEmpty { "" }
            
            // Load GIF animation
            Glide.with(itemView.context)
                .asGif()
                .load(R.drawable.water_anim)
                .into(articleGif)
            
            // Animate the GIF
            articleGif.animate()
                .alpha(1f)
                .scaleX(1.3f)
                .scaleY(1.3f)
                .setDuration(600)
                .start()
            
            itemView.setOnClickListener { onClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArticleViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_article, parent, false)
        return ArticleViewHolder(view)
    }

    override fun onBindViewHolder(holder: ArticleViewHolder, position: Int) {
        android.util.Log.d("ArticleAdapter", "Binding article at position $position: ${items[position].title}")
        holder.bind(items[position])
    }

    override fun getItemCount(): Int {
        val count = items.size
        android.util.Log.d("ArticleAdapter", "getItemCount: $count")
        return count
    }
}
