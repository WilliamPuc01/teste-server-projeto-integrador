import data.mongo.MongoModule
import data.repositories.EventRepository
import features.hora.horaRoutesWithMongo
import plugins.configureWebSockets
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.routing.*
import java.io.BufferedReader
import java.io.InputStreamReader

fun main() {
    // 1) Inicia Mongo
    MongoModule.init()
    val eventsRepo = EventRepository()

    // 2) Sobe o WS
    val engine = embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        configureWebSockets()
        routing {
            horaRoutesWithMongo(eventsRepo)
        }
    }.start(wait = false)

    println("WS ON (Mongo): ws://localhost:8080/horacerta")
    println("Digite 'desativar' para encerrar.")

    // 3) Desligar
    val reader = BufferedReader(InputStreamReader(System.`in`))
    while (true) {
        val line = reader.readLine() ?: break
        if (line.trim().equals("desativar", ignoreCase = true)) {
            engine.stop(gracePeriodMillis = 1200, timeoutMillis = 4000)
            println("Servidor desligado.")
            break
        }
    }
}