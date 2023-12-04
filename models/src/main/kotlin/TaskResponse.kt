import kotlinx.serialization.Serializable
import org.bson.BsonType
import org.bson.codecs.pojo.annotations.BsonId
import org.bson.codecs.pojo.annotations.BsonRepresentation

@Serializable
data class TaskResponse(
    @BsonId
    @BsonRepresentation(BsonType.OBJECT_ID)
    val taskId: String? = null,
    val success: Boolean,
    val error: String? = null
)