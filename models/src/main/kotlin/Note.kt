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
    var title: String,
    var content: String,
)