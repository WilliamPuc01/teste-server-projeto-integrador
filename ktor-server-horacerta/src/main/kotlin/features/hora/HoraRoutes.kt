package features.hora

import data.repositories.EventRepository
import domain.Event
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.*

fun Route.horaRoutesWithMongo(eventsRepo: EventRepository) {
    webSocket("/horacerta") {
        val sessionId = UUID.randomUUID().toString()
        println("Conectou: $sessionId")
        launch { eventsRepo.insert(Event(type = "connect", sessionId = sessionId)) }

        val ticker = launch {
            while (true) {
                send("""{"type":"tick","epochMs":${System.currentTimeMillis()}}""")
                delay(1000)
            }
        }

        try {
            for (frame in incoming) {
                val text = (frame as? Frame.Text)?.readText() ?: continue
                // persiste mensagem recebida
                launch { eventsRepo.insert(Event(type = "message", sessionId = sessionId, payload = text)) }
                // ecoa
                send("""{"type":"echo","youSent":${text.trim().ifEmpty { "\"\"" }}}""")
            }
        } finally {
            ticker.cancel()
            launch { eventsRepo.insert(Event(type = "disconnect", sessionId = sessionId)) }
            println("Saiu: $sessionId")
        }
    }
}