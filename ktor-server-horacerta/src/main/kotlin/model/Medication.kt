package model

import kotlinx.serialization.Serializable
import org.bson.codecs.pojo.annotations.BsonId
import org.bson.types.ObjectId

@Serializable
data class Medication(
    @BsonId val id: String = ObjectId().toHexString(),
    val elderId: String,
    val name: String,
    val dosageText: String,
    val notes: String? = null
)

@Serializable
data class MedicationCreateReq(
    val name: String,
    val dosageText: String,
    val notes: String? = null
)