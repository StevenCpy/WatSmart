import kotlinx.serialization.Serializable

@Serializable
data class Note(
    val username: String,
    val title: String,
    val content: String?,
)