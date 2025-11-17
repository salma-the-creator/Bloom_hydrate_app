package com.example.bloom.fragments

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.bloom.R
import com.example.bloom.data.remote.FirebaseBlogDataSource
import com.example.bloom.domain.model.Article
import com.example.bloom.domain.model.Video
import com.example.bloom.presentation.adapter.ArticleAdapter
import com.example.bloom.presentation.adapter.VideoAdapter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BlogFragment : Fragment() {

    private lateinit var mainArticleCard: View
    private lateinit var mainArticleCategory: TextView
    private lateinit var mainArticleTitle: TextView
    private lateinit var mainArticlePreview: TextView
    private lateinit var mainArticleReadTime: TextView
    private lateinit var mainArticleDate: TextView
    private lateinit var articlesRecyclerView: RecyclerView
    private lateinit var videosRecyclerView: RecyclerView
    private lateinit var articleAdapter: ArticleAdapter
    private lateinit var videoAdapter: VideoAdapter
    
    private val dataSource = FirebaseBlogDataSource()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_blog, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initializeViews(view)
        setupRecyclerViews()
        setupClickListeners()
        loadData()
    }

    private fun initializeViews(view: View) {
        mainArticleCard = view.findViewById(R.id.main_article_card)
        mainArticleCategory = view.findViewById(R.id.main_article_category)
        mainArticleTitle = view.findViewById(R.id.main_article_title)
        mainArticlePreview = view.findViewById(R.id.main_article_preview)
        mainArticleReadTime = view.findViewById(R.id.main_article_read_time)
        mainArticleDate = view.findViewById(R.id.main_article_date)
        articlesRecyclerView = view.findViewById(R.id.articles_recycler_view)
        videosRecyclerView = view.findViewById(R.id.videos_recycler_view)

        Log.d(TAG, "Views initialized successfully")
    }

    private fun setupRecyclerViews() {
        // Articles RecyclerView (vertical)
        articleAdapter = ArticleAdapter { article ->
            handleArticleClick(article)
        }
        val articlesLayoutManager = LinearLayoutManager(requireContext())
        articlesLayoutManager.isAutoMeasureEnabled = true
        articlesRecyclerView.layoutManager = articlesLayoutManager
        articlesRecyclerView.adapter = articleAdapter
        articlesRecyclerView.setHasFixedSize(false)
        Log.d(TAG, "Articles RecyclerView setup complete")

        // Videos RecyclerView (horizontal)
        videoAdapter = VideoAdapter { video ->
            handleVideoClick(video)
        }
        val videosLayoutManager = LinearLayoutManager(
            requireContext(),
            LinearLayoutManager.HORIZONTAL,
            false
        )
        videosLayoutManager.isAutoMeasureEnabled = true
        videosRecyclerView.layoutManager = videosLayoutManager
        videosRecyclerView.adapter = videoAdapter
        videosRecyclerView.setHasFixedSize(false)
        Log.d(TAG, "Videos RecyclerView setup complete")
    }

    private fun setupClickListeners() {
        // Main article card click
        mainArticleCard.setOnClickListener {
            // Will be set when main article is loaded
        }
    }

    private fun loadData() {
        Log.d(TAG, "Starting to load data from Firestore")
        
        // Add test data temporarily to verify RecyclerView works
        val testArticles = listOf(
            Article(
                id = "test1",
                title = "Test Article 1",
                category = "Health",
                preview = "This is a test article preview to verify the RecyclerView is working correctly.",
                contentUrl = "",
                readTime = "5 min read",
                date = "2025-01-01"
            ),
            Article(
                id = "test2",
                title = "Test Article 2",
                category = "Hydration",
                preview = "Another test article to check if multiple items display properly.",
                contentUrl = "",
                readTime = "3 min read",
                date = "2025-01-02"
            )
        )
        
        val testVideos = listOf(
            Video(
                id = "test1",
                title = "Test Video 1",
                category = "Education",
                thumbnail = "",
                videoUrl = "",
                date = "2025-01-01"
            ),
            Video(
                id = "test2",
                title = "Test Video 2",
                category = "Fitness",
                thumbnail = "",
                videoUrl = "",
                date = "2025-01-02"
            )
        )
        
        // First, test with sample data to verify RecyclerView works
        Log.d(TAG, "Testing with sample data first")
        if (testArticles.isNotEmpty()) {
            val mainArticle = testArticles[0]
            mainArticleCategory.text = mainArticle.category
            mainArticleTitle.text = mainArticle.title
            mainArticlePreview.text = mainArticle.preview
            mainArticleReadTime.text = mainArticle.readTime
            mainArticleDate.text = mainArticle.date
            
            mainArticleCard.setOnClickListener {
                handleArticleClick(mainArticle)
            }
            
            val remainingArticles = testArticles.drop(1)
            Log.d(TAG, "Submitting ${remainingArticles.size} test articles to adapter")
            articleAdapter.submit(remainingArticles)
            articleAdapter.notifyDataSetChanged()
            Log.d(TAG, "Articles RecyclerView item count: ${articleAdapter.itemCount}")
        }
        
        if (testVideos.isNotEmpty()) {
            Log.d(TAG, "Submitting ${testVideos.size} test videos to adapter")
            videoAdapter.submit(testVideos)
            videoAdapter.notifyDataSetChanged()
            Log.d(TAG, "Videos RecyclerView item count: ${videoAdapter.itemCount}")
        }
        
        // Then try to load from Firestore
        CoroutineScope(Dispatchers.Main).launch {
            try {
                // Load articles
                Log.d(TAG, "Fetching articles from Firestore...")
                val articles = dataSource.fetchArticles()
                Log.d(TAG, "Loaded ${articles.size} articles from Firestore")
                
                if (articles.isNotEmpty()) {
                    // Set main article (first one)
                    val mainArticle = articles[0]
                    Log.d(TAG, "Setting main article: ${mainArticle.title}")
                    mainArticleCategory.text = mainArticle.category.ifEmpty { "Article" }
                    mainArticleTitle.text = mainArticle.title
                    mainArticlePreview.text = mainArticle.preview
                    mainArticleReadTime.text = mainArticle.readTime.ifEmpty { "5 min read" }
                    mainArticleDate.text = mainArticle.date
                    
                    mainArticleCard.setOnClickListener {
                        handleArticleClick(mainArticle)
                    }
                    
                    // Set remaining articles in RecyclerView
                    val remainingArticles = articles.drop(1)
                    Log.d(TAG, "Submitting ${remainingArticles.size} articles to adapter")
                    articleAdapter.submit(remainingArticles)
                    articleAdapter.notifyDataSetChanged()
                } else {
                    Log.w(TAG, "No articles found in Firestore, keeping test data")
                }
                
                // Load videos
                Log.d(TAG, "Fetching videos from Firestore...")
                val videos = dataSource.fetchVideos()
                Log.d(TAG, "Loaded ${videos.size} videos from Firestore")
                
                if (videos.isNotEmpty()) {
                    Log.d(TAG, "Submitting ${videos.size} videos to adapter")
                    videoAdapter.submit(videos)
                    videoAdapter.notifyDataSetChanged()
                } else {
                    Log.w(TAG, "No videos found in Firestore, keeping test data")
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "Error loading blog data: ${e.message}", e)
                e.printStackTrace()
                // Don't show toast if using test data
                // Toast.makeText(requireContext(), "Error loading content: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun handleArticleClick(article: Article) {
        Log.d(TAG, "Article clicked: ${article.title}")
        try {
            val intent = Intent(requireContext(), com.example.bloom.ArticleDetailActivity::class.java)
            // Pass the article URL and title to the detail activity
            if (article.contentUrl.isNotEmpty()) {
                intent.putExtra("url", article.contentUrl)
                intent.putExtra("title", article.title)
                startActivity(intent)
            } else {
                // If no URL, show a message
                Log.w(TAG, "Article has no contentUrl: ${article.title}")
                Log.e(TAG, "Article content not available")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error opening article: ${e.message}", e)
            Log.e(TAG, "Cannot open article")
        }
    }

    private fun handleVideoClick(video: Video) {
        Log.d(TAG, "Video clicked: ${video.title}")
        if (video.videoUrl.isNotEmpty()) {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(video.videoUrl))
                startActivity(intent)
            } catch (e: Exception) {
                Log.e(TAG, "Error opening video: ${e.message}", e)
            }
        } else {
            Log.d(TAG, "Video has no URL: ${video.title}")
        }
    }

    companion object {
        private const val TAG = "BlogFragment"
    }
}

