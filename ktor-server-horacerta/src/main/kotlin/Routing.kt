package com.example

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm

import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.plugins.calllogging.*
import io.ktor.server.plugins.compression.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.plugins.defaultheaders.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import kotlinx.coroutines.channels.consumeEach

import ws.Hub
import java.util.UUID

fun Application.configureRouting() {
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.respondText(text = "500: $cause" , status = HttpStatusCode.InternalServerError)
        }
    }
    install(WebSockets)

    routing {
        get("/") {
            call.respondText("Hello World!")
        }
    }


    routing {
        webSocket("/conexao") {
            val id = UUID.randomUUID().toString().substring(0, 8)
            println("[$id] Cliente conectado")
            Hub.register(this)

            try {
                // Mantém a conexão viva, sem tratar mensagens
                incoming.consumeEach { /* ignora mensagens */ }
            } catch (_: Throwable) {
            } finally {
                Hub.unregister(this)
                println("[$id] Cliente desconectado")
            }
        }
    }
}
