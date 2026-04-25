package com.alon.newssummarizer.news.data.remote

data class FeedlyEntryResponse(val id: String,
                               val originId: String,
                               val title: String,
                               val content: Content,
                               val visual: Visual?,
                               val published: Long,
                               val origin: Origin) {

    data class Content(val content: String)

    data class Visual(val url: String)

    data class Origin(val title: String)
}