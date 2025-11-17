package com.example.bloom.data.repository

import com.example.bloom.data.remote.FirebaseBlogDataSource
import com.example.bloom.domain.model.Article
import com.example.bloom.domain.model.Video

class BlogRepository(
    private val dataSource: FirebaseBlogDataSource = FirebaseBlogDataSource()
) {
    /**
     * Fetch articles from Firestore "articles" collection.
     */
    suspend fun getArticles(): List<Article> {
        return dataSource.fetchArticles()
    }

    /**
     * Fetch videos from Firestore "videos" collection.
     */
    suspend fun getVideos(): List<Video> {
        return dataSource.fetchVideos()
    }
}

