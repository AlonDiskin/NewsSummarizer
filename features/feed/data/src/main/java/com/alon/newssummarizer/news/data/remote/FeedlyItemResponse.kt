package com.alon.newssummarizer.news.data.remote

data class FeedlyItemResponse(val id: String,
                              val title: String,
                              val visual: Visual?,
                              val published: Long,
                              val origin: Origin) {
    data class Visual(val url: String)

    data class Origin(val title: String)
}
