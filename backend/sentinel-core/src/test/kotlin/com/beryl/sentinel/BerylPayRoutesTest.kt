package com.beryl.sentinel

import com.beryl.sentinel.payment.BalanceResponse
import com.beryl.sentinel.payment.TopUpRequest
import com.beryl.sentinel.payment.TransferRequest
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.testApplication
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import java.math.BigDecimal

class BerylPayRoutesTest {
    private val json = Json { encodeDefaults = true }

    @Test
    fun `topup and balance endpoints succeed`() = testApplication {
        System.setProperty("SENTINEL_DATABASE_URL", "jdbc:h2:mem:payroutes-balance;DB_CLOSE_DELAY=-1")
        application { module() }

        val topUpRequest = TopUpRequest("payer-account", BigDecimal("300.00"))
        val topUpResponse = client.post("/pay/topup") {
            contentType(ContentType.Application.Json)
            setBody(json.encodeToString(topUpRequest))
        }

        assertEquals(HttpStatusCode.OK, topUpResponse.status)
        val balanceResponse = client.get("/pay/balance?accountId=payer-account")
        assertEquals(HttpStatusCode.OK, balanceResponse.status)
        val balance = Json.decodeFromString<BalanceResponse>(balanceResponse.bodyAsText())
        assertEquals("payer-account", balance.accountId)
        assertEquals(BigDecimal("300.00"), balance.balance)
    }

    @Test
    fun `transfer endpoint debits payer and credits recipient`() = testApplication {
        System.setProperty("SENTINEL_DATABASE_URL", "jdbc:h2:mem:payroutes-transfer;DB_CLOSE_DELAY=-1")
        application { module() }

        val payerTopup = TopUpRequest("payer-account", BigDecimal("500.00"))
        client.post("/pay/topup") {
            contentType(ContentType.Application.Json)
            setBody(json.encodeToString(payerTopup))
        }

        val recipientTopup = TopUpRequest("recipient-account", BigDecimal("50.00"))
        client.post("/pay/topup") {
            contentType(ContentType.Application.Json)
            setBody(json.encodeToString(recipientTopup))
        }

        val transferRequest = TransferRequest("payer-account", "recipient-account", BigDecimal("120.00"))
        val transferResponse = client.post("/pay/transfer") {
            contentType(ContentType.Application.Json)
            setBody(json.encodeToString(transferRequest))
        }

        assertEquals(HttpStatusCode.OK, transferResponse.status)
        val payerBalance = Json.decodeFromString<BalanceResponse>(
            client.get("/pay/balance?accountId=payer-account").bodyAsText()
        )
        val recipientBalance = Json.decodeFromString<BalanceResponse>(
            client.get("/pay/balance?accountId=recipient-account").bodyAsText()
        )

        assertEquals(BigDecimal("380.00"), payerBalance.balance)
        assertEquals(BigDecimal("170.00"), recipientBalance.balance)
    }
}
