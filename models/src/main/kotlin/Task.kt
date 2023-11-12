import kotlinx.serialization.Serializable
import org.bson.BsonType
import org.bson.codecs.pojo.annotations.BsonId
import org.bson.codecs.pojo.annotations.BsonRepresentation

@Serializable
data class Task(
    @BsonId
    @BsonRepresentation(BsonType.OBJECT_ID)
    val id: String,
    val username: String,
    val title: String,
    val description: String,
    val deadline: Long,
    val isFinished: Boolean,
)