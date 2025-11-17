package com.example.bloom.data.remote

import com.example.bloom.domain.model.Article
import com.example.bloom.domain.model.Video
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseBlogDataSource(
    private val firestore: FirebaseFirestore? = null
) {
    /**
     * Get Firestore instance, handling errors gracefully
     */
    private fun getFirestore(): FirebaseFirestore? {
        return try {
            firestore ?: FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            android.util.Log.e("FirebaseBlogDataSource", "Firebase not initialized: ${e.message}")
            null
        }
    }
    
    /**
     * Fetch all articles from the "articles" collection.
     * Each document should have: title, preview, category, date, readTime, contentUrl
     */
    suspend fun fetchArticles(): List<Article> {
        return try {
            android.util.Log.d("FirebaseBlogDataSource", "Starting to fetch articles")
            // Try to get Firebase instance - if it fails, return empty list
            val db = getFirestore()
            if (db == null) {
                android.util.Log.e("FirebaseBlogDataSource", "Firestore instance is null")
                return emptyList()
            }
            android.util.Log.d("FirebaseBlogDataSource", "Firestore instance obtained, fetching articles collection")
            
            // Fetch without orderBy first to avoid index issues
            val snapshot = try {
                db.collection("articles").get().await()
            } catch (e: Exception) {
                android.util.Log.e("FirebaseBlogDataSource", "Error fetching articles: ${e.message}", e)
                e.printStackTrace()
                return emptyList()
            }
            
            android.util.Log.d("FirebaseBlogDataSource", "Received ${snapshot.documents.size} documents from Firestore")
            
            snapshot.documents.mapNotNull { doc ->
                try {
                    val data = doc.data ?: return@mapNotNull null
                    Article(
                        id = doc.id,
                        title = data["title"] as? String ?: "",
                        category = data["category"] as? String ?: "",
                        preview = data["preview"] as? String ?: "",
                        contentUrl = data["contentUrl"] as? String ?: "",
                        readTime = data["readTime"] as? String ?: "",
                        date = data["date"] as? String ?: ""
                    )
                } catch (e: Exception) {
                    android.util.Log.e("FirebaseBlogDataSource", "Error parsing article ${doc.id}: ${e.message}")
                    null
                }
            }.sortedByDescending { it.date } // Sort in memory instead
        } catch (e: Exception) {
            android.util.Log.e("FirebaseBlogDataSource", "Unexpected error fetching articles: ${e.message}", e)
            emptyList()
        }
    }

    /**
     * Fetch all videos from the "videos" collection.
     * Each document should have: title, category, thumbnail, videoUrl (or youtubeId), date
     * If youtubeId is provided instead of videoUrl, it will be converted to a full URL.
     */
    suspend fun fetchVideos(): List<Video> {
        return try {
            android.util.Log.d("FirebaseBlogDataSource", "Starting to fetch videos")
            // Try to get Firebase instance - if it fails, return empty list
            val db = getFirestore()
            if (db == null) {
                android.util.Log.e("FirebaseBlogDataSource", "Firestore instance is null")
                return emptyList()
            }
            android.util.Log.d("FirebaseBlogDataSource", "Firestore instance obtained, fetching videos collection")
            
            // Fetch without orderBy first to avoid index issues
            val snapshot = try {
                db.collection("videos").get().await()
            } catch (e: Exception) {
                android.util.Log.e("FirebaseBlogDataSource", "Error fetching videos: ${e.message}", e)
                e.printStackTrace()
                return emptyList()
            }
            
            android.util.Log.d("FirebaseBlogDataSource", "Received ${snapshot.documents.size} documents from Firestore")
            
            snapshot.documents.mapNotNull { doc ->
                try {
                    val data = doc.data ?: return@mapNotNull null
                    val videoUrl = data["videoUrl"] as? String
                    val youtubeId = data["youtubeId"] as? String
                    
                    // Handle both videoUrl (full URL) and youtubeId (just the ID)
                    val finalVideoUrl = when {
                        !videoUrl.isNullOrBlank() -> videoUrl
                        !youtubeId.isNullOrBlank() -> "https://www.youtube.com/watch?v=$youtubeId"
                        else -> ""
                    }
                    
                    Video(
                        id = doc.id,
                        title = data["title"] as? String ?: "",
                        category = data["category"] as? String ?: "",
                        thumbnail = data["thumbnail"] as? String ?: "",
                        videoUrl = finalVideoUrl,
                        date = data["date"] as? String ?: ""
                    )
                } catch (e: Exception) {
                    android.util.Log.e("FirebaseBlogDataSource", "Error parsing video ${doc.id}: ${e.message}")
                    null
                }
            }.sortedByDescending { it.date } // Sort in memory instead
        } catch (e: Exception) {
            android.util.Log.e("FirebaseBlogDataSource", "Unexpected error fetching videos: ${e.message}", e)
            emptyList()
        }
    }
}

