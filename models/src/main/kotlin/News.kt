import kotlinx.serialization.Serializable

@Serializable
data class NewsArticle (
    var title: String,
    var description: String?,
    var url: String,
)

@Serializable
data class NewsResponse(
    val articles: List<NewsArticle>
)