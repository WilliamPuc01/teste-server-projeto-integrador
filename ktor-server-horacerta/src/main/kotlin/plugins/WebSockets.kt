package plugins

import io.ktor.server.application.*
import io.ktor.server.websocket.*
import java.time.Duration

fun Application.configureWebSockets() {
    install(WebSockets) {
        // envia "ping" automático a cada 20 segundos
        pingPeriod = Duration.ofSeconds(20) as kotlin.time.Duration?

        // tempo máximo de resposta antes de encerrar sessão
        timeout = Duration.ofSeconds(15) as kotlin.time.Duration

        // tamanho máximo permitido para mensagens
        maxFrameSize = Long.MAX_VALUE

        // não usar máscara (performance melhor em servidor)
        masking = false
    }
}