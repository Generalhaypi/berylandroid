package com.beryl.sentinel.payment

import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.insertIgnore
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.util.UUID

class BerylPayService {
    fun seed(vararg seeds: AccountSeed) {
        transaction {
            seeds.forEach { seed ->
                val existing = Accounts.select { Accounts.id eq seed.id }.singleOrNull()
                if (existing == null) {
                    Accounts.insert {
                        it[id] = seed.id
                        it[balance] = seed.balance.setScale(2, RoundingMode.HALF_EVEN)
                        it[currency] = seed.currency
                    }
                }
            }
        }
    }

    fun transfer(request: TransferRequest): TransferResponse {
        return transaction {
            require(request.fromAccount != request.toAccount) { "Cannot transfer to the same account" }
            val amount = request.amount.setScale(2, RoundingMode.HALF_EVEN)
            require(amount > BigDecimal.ZERO) { "Transfer amount must be positive" }

            val fromRow = Accounts.select { Accounts.id eq request.fromAccount }.singleOrNull()
                ?: throw IllegalArgumentException("Source account not found: ${request.fromAccount}")
            val fromBalance = fromRow[Accounts.balance]
            require(fromBalance >= amount) { "Insufficient funds for ${request.fromAccount}" }

            val toRow = Accounts.select { Accounts.id eq request.toAccount }.singleOrNull()
            val toBalance = toRow?.get(Accounts.balance) ?: BigDecimal.ZERO

            Accounts.update({ Accounts.id eq request.fromAccount }) {
                it[balance] = fromBalance - amount
                it[Accounts.updatedAt] = Instant.now()
            }

            if (toRow == null) {
                Accounts.insert {
                    it[id] = request.toAccount
                    it[balance] = amount
                    it[currency] = request.currency
                }
            } else {
                Accounts.update({ Accounts.id eq request.toAccount }) {
                    it[balance] = toBalance + amount
                    it[Accounts.updatedAt] = Instant.now()
                }
            }

            val updatedFrom = Accounts.select { Accounts.id eq request.fromAccount }.single()
            val updatedTo = Accounts.select { Accounts.id eq request.toAccount }.single()

            TransferResponse(
                traceId = UUID.randomUUID().toString(),
                fromAccount = request.fromAccount,
                toAccount = request.toAccount,
                amount = amount,
                status = "completed",
                fromBalance = updatedFrom[Accounts.balance],
                toBalance = updatedTo[Accounts.balance]
            )
        }
    }

    fun topup(request: TopUpRequest): TopUpResponse {
        return transaction {
            require(request.amount > BigDecimal.ZERO) { "Top-up amount must be positive" }
            val amount = request.amount.setScale(2, RoundingMode.HALF_EVEN)
            val existing = Accounts.select { Accounts.id eq request.accountId }.singleOrNull()

            if (existing == null) {
                Accounts.insert {
                    it[id] = request.accountId
                    it[balance] = amount
                    it[currency] = request.currency
                }
            } else {
                val currentBalance = existing[Accounts.balance]
                Accounts.update({ Accounts.id eq request.accountId }) {
                    it[balance] = currentBalance + amount
                    it[Accounts.updatedAt] = Instant.now()
                }
            }

            val refreshed = Accounts.select { Accounts.id eq request.accountId }.single()
            TopUpResponse(
                traceId = UUID.randomUUID().toString(),
                accountId = request.accountId,
                currency = refreshed[Accounts.currency],
                balance = refreshed[Accounts.balance]
            )
        }
    }

    fun balance(accountId: String): BalanceResponse {
        return transaction {
            val row = Accounts.select { Accounts.id eq accountId }.singleOrNull()
                ?: throw IllegalArgumentException("Account not found: $accountId")
            BalanceResponse(
                accountId = accountId,
                balance = row[Accounts.balance],
                currency = row[Accounts.currency]
            )
        }
    }
}

@Serializable
data class TransferRequest(
    val fromAccount: String,
    val toAccount: String,
    @Serializable(with = DecimalSerializer::class)
    val amount: BigDecimal,
    val currency: String = "EUR"
)

@Serializable
data class TransferResponse(
    val traceId: String,
    val fromAccount: String,
    val toAccount: String,
    @Serializable(with = DecimalSerializer::class)
    val amount: BigDecimal,
    val status: String,
    @Serializable(with = DecimalSerializer::class)
    val fromBalance: BigDecimal,
    @Serializable(with = DecimalSerializer::class)
    val toBalance: BigDecimal
)

@Serializable
data class TopUpRequest(
    val accountId: String,
    @Serializable(with = DecimalSerializer::class)
    val amount: BigDecimal,
    val currency: String = "EUR"
)

@Serializable
data class TopUpResponse(
    val traceId: String,
    val accountId: String,
    val currency: String,
    @Serializable(with = DecimalSerializer::class)
    val balance: BigDecimal
)

@Serializable
data class BalanceResponse(
    val accountId: String,
    val currency: String,
    @Serializable(with = DecimalSerializer::class)
    val balance: BigDecimal
)
