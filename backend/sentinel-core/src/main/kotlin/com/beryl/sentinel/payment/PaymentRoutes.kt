package com.beryl.sentinel.payment

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.configureBerylPayRoutes(service: BerylPayService) {
    route("/pay") {
        post("/transfer") {
            val request = call.receive<TransferRequest>()
            val result = service.transfer(request)
            call.respond(HttpStatusCode.OK, result)
        }

        post("/topup") {
            val request = call.receive<TopUpRequest>()
            val result = service.topup(request)
            call.respond(HttpStatusCode.OK, result)
        }

        get("/balance") {
            val accountId = call.request.queryParameters["accountId"]
            if (accountId.isNullOrBlank()) {
                return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "accountId query parameter is required")
                )
            }
            val result = service.balance(accountId)
            call.respond(HttpStatusCode.OK, result)
        }
    }
}
