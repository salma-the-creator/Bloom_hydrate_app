package com.example.bloom.presentation.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bloom.data.repository.BlogRepository
import com.example.bloom.domain.model.Article
import com.example.bloom.domain.model.Video
import kotlinx.coroutines.launch

class BlogViewModel(
    private val repository: BlogRepository = BlogRepository()
) : ViewModel() {

    private val _articles = MutableLiveData<List<Article>>(emptyList())
    val articles: LiveData<List<Article>> = _articles

    private val _videos = MutableLiveData<List<Video>>(emptyList())
    val videos: LiveData<List<Video>> = _videos

    private val _loading = MutableLiveData<Boolean>(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun loadArticles() {
        _loading.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                val items = repository.getArticles()
                _articles.value = items
            } catch (e: Exception) {
                _error.value = e.message ?: "Unknown error"
            } finally {
                _loading.value = false
            }
        }
    }

    fun loadVideos() {
        _loading.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                val items = repository.getVideos()
                _videos.value = items
            } catch (e: Exception) {
                _error.value = e.message ?: "Unknown error"
            } finally {
                _loading.value = false
            }
        }
    }
}


