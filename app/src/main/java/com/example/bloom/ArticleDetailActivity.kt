package com.example.bloom

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class ArticleDetailActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var progress: ProgressBar
    private lateinit var titleView: TextView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_article_detail)

        webView = findViewById(R.id.webView)
        progress = findViewById(R.id.progressBar)
        titleView = findViewById(R.id.toolbar_title)

        val url = intent.getStringExtra("url") ?: ""
        val articleTitle = intent.getStringExtra("title") ?: ""
        
        // Set title if available, otherwise use default
        titleView.text = if (articleTitle.isNotEmpty()) {
            articleTitle
        } else {
            getString(R.string.blog_advice)
        }

        val settings: WebSettings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                progress.visibility = View.GONE
                Log.d(TAG, "Page loaded: $url")
            }
            
            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                super.onPageStarted(view, url, favicon)
                progress.visibility = View.VISIBLE
            }
        }
        webView.webChromeClient = WebChromeClient()

        // Handle back button
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (::webView.isInitialized && webView.canGoBack()) {
                    webView.goBack()
                } else {
                    finish()
                }
            }
        })

        findViewById<View>(R.id.toolbar_back).setOnClickListener {
            finish()
        }

        progress.visibility = View.VISIBLE
        if (url.isNotBlank()) {
            Log.d(TAG, "Loading URL: $url")
            webView.loadUrl(url)
        } else {
            Log.w(TAG, "No URL provided")
            progress.visibility = View.GONE
        }
    }

    companion object {
        private const val TAG = "ArticleDetailActivity"
    }
}





