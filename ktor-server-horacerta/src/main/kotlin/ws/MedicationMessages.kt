package ws

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import model.Medication

// Todas as mensagens que o cliente pode enviar
@Serializable
sealed interface ClientMessage

@Serializable
@SerialName("CreateMedication")
data class CreateMedication(
    val elderId: String,
    val name: String,
    val dosageText: String,
    val notes: String? = null
) : ClientMessage

@Serializable
@SerialName("ListMedications")
data class ListMedications(val elderId: String) : ClientMessage


// Todas as respostas possíveis do servidor
@Serializable
sealed interface ServerMessage

@Serializable
@SerialName("Ack")
data class Ack(val message: String) : ServerMessage

@Serializable
@SerialName("MedicationList")
data class MedicationList(val items: List<Medication>) : ServerMessage

@Serializable
@SerialName("Error")
data class ErrorMessage(val error: String) : ServerMessage