import kotlinx.serialization.Serializable

@Serializable
data class Note(
    val userId: String,
    val title: String,
    val content: String?,
)