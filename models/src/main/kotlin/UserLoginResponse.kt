import kotlinx.serialization.Serializable

@Serializable
data class UserLoginRegistrationResponse(
    val success: Boolean,
    val error: String? = null
)