package ws


import db.Mongo
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import kotlinx.coroutines.channels.consumeEach
import kotlinx.serialization.json.Json
import model.Medication
import org.bson.types.ObjectId
import org.litote.kmongo.eq

fun Route.medicationWebSocketRoutes() {
    val json = Json {
        ignoreUnknownKeys = true
        classDiscriminator = "type" // importante para mensagens polimórficas
    }

    webSocket("/conexao") {
        println("Cliente conectado via WS")
        try {
            incoming.consumeEach { frame ->
                if (frame is Frame.Text) {
                    val text = frame.readText()
                    try {
                        val msg = json.decodeFromString<ClientMessage>(text)
                        val response = when (msg) {
                            is CreateMedication -> {
                                val med = Medication(
                                    id = ObjectId().toHexString(),
                                    elderId = msg.elderId,
                                    name = msg.name,
                                    dosageText = msg.dosageText,
                                    notes = msg.notes
                                )
                                Mongo.medications.insertOne(med)
                                Ack("Medication created successfully")
                            }
                            is ListMedications -> {
                                val meds = Mongo.medications
                                    .find(Medication::elderId eq msg.elderId)
                                    .toList()
                                MedicationList(meds)
                            }
                        }
                        send(json.encodeToString(response))
                    } catch (e: Exception) {
                        send(json.encodeToString(ErrorMessage("Invalid request: ${e.message}")))
                    }
                }
            }
        } catch (e: Exception) {
            println("Erro na conexão WS: ${e.message}")
        } finally {
            println("Cliente desconectado.")
        }
    }
}