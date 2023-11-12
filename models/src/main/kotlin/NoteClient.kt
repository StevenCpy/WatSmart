import kotlinx.serialization.Serializable
@Serializable
data class NoteClient(
    val username: String,
    val title: String,
    val content: String,
)