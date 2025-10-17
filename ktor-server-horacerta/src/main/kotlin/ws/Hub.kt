package ws

import io.ktor.server.websocket.DefaultWebSocketServerSession
import io.ktor.websocket.CloseReason
import io.ktor.websocket.close
import java.util.concurrent.ConcurrentHashMap

object Hub {
    private val clients = ConcurrentHashMap.newKeySet<DefaultWebSocketServerSession>()

    fun register(session: DefaultWebSocketServerSession) {
        clients.add(session)
        println(">> Cliente conectado. Total ativos: ${clients.size}")
    }

    fun unregister(session: DefaultWebSocketServerSession) {
        clients.remove(session)
        println(">> Cliente saiu. Total ativos: ${clients.size}")
    }

    suspend fun closeAll() {
        for (s in clients) {
            try {
                s.close(CloseReason(CloseReason.Codes.GOING_AWAY, "Servidor desligando"))
            } catch (_: Throwable) { }
        }
        clients.clear()
    }
}