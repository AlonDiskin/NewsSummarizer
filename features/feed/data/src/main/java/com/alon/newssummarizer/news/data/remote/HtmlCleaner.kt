package com.alon.newssummarizer.news.data.remote

import org.jsoup.Jsoup
import org.jsoup.safety.Safelist

object HtmlCleaner {
    fun clean(html: String?): String {
        if (html.isNullOrEmpty()) return ""

        // This removes ALL tags, leaving only the text content
        return Jsoup.clean(html, Safelist.none())
    }
}