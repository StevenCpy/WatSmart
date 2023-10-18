import kotlinx.serialization.Serializable

@Serializable
data class User(
    // unique index created via MongoDB UI
    val username: String,
    val name: String,
    val password: String
)
