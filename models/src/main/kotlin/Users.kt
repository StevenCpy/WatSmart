import org.bson.codecs.pojo.annotations.BsonId
import org.bson.types.ObjectId

data class Users(
    @BsonId
    val id: ObjectId,
    // unique index
    val username: String,
    val name: String,
    val password: String
)
