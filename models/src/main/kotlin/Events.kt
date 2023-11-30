import kotlinx.serialization.Serializable

@Serializable
data class EventDetails (
    var startDate: String,
    var endDate: String?,
)

@Serializable
data class Event(
    val name: String,
    val details: List<EventDetails>,
)
