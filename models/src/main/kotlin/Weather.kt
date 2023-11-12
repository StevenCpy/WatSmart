import kotlinx.serialization.Serializable

@Serializable
data class Condition(
    val text: String,
)

@Serializable
data class CurrentWeather(
    val temp_c: Float,
    val condition: Condition,
)

@Serializable
data class Weather(
    val current: CurrentWeather,
)
