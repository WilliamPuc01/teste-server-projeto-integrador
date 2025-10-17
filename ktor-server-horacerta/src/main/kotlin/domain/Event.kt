package domain

import kotlinx.serialization.Serializable
import org.bson.codecs.pojo.annotations.BsonId
import org.bson.types.ObjectId

@Serializable
data class Event(
    @BsonId val id: String = ObjectId().toHexString(),
    val type: String,           // "connect" | "message" | "disconnect"
    val sessionId: String,
    val payload: String? = null,
    val ts: Long = System.currentTimeMillis()
)