package com.example.bloom.domain.model


data class Video(
    val id: String = "",
    val title: String = "",
    val category: String = "",
    val thumbnail: String = "",
    val videoUrl: String = "",
    val date: String = ""
) {
    val youtubeId: String
        get() = videoUrl.substringAfter("v=")
}












