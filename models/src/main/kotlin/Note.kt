import kotlinx.serialization.Serializable
import org.bson.BsonType
import org.bson.codecs.pojo.annotations.BsonId
import org.bson.codecs.pojo.annotations.BsonRepresentation

@Serializable
data class Note(
    @BsonId
    @BsonRepresentation(BsonType.OBJECT_ID)
    var id: String,
    val username: String,
    val title: String,
    var content: String,
)