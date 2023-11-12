import kotlinx.serialization.Serializable

@Serializable
data class TaskClient(
    val username: String,
    val title: String,
    val description: String,
    val deadline: Long,
    val isFinished: Boolean,
)