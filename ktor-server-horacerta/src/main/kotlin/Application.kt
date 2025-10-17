package com.horacerta

import com.example.configureRouting
import db.Mongo
import io.ktor.serialization.kotlinx.json.json

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.routing.routing

import kotlinx.coroutines.runBlocking

import ws.Hub
import ws.medicationWebSocketRoutes


/**
 * 🔹 Servidor Ktor completo em um único arquivo
 * - Aceita múltiplos clientes WebSocket
 * - Mantém rodando até digitar “desativar”
 */
fun main() {
    // Inicia o servidor embutido
    val server = embeddedServer(
        factory = Netty,
        port = System.getenv("PORT")?.toInt() ?: 8080,
        host = "0.0.0.0",
        module = Application::module
    )

    server.start(wait = false)

    println("Servidor Ktor ON → http://localhost:8080")
    println("WebSocket → ws://localhost:8080/conexao")
    println("Digite 'desativar' e pressione ENTER para encerrar.")

    // Loop do terminal (for(;;))
    while (true) {
        val line = readlnOrNull() ?: break
        if (line.equals("desativar", ignoreCase = true)) {
            println("Encerrando… avisando clientes e parando o servidor.")
            runBlocking { Hub.closeAll() }
            server.stop()
            println("Servidor desligado.")
            break
        }
    }
}


// 🔹 Configuração do servidor
fun Application.module() {
    install(ContentNegotiation) {json()}

    Mongo.init()

    routing {
        medicationWebSocketRoutes()
    }

}