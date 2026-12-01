package com.iwe.agentic.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.iwe.agentic.domain.model.Deposit
import com.iwe.agentic.domain.model.DepositStatus

/** Entity deposit manual #23 (tanpa payment gateway). Lihat [Deposit]. */
@Entity(tableName = "deposits")
data class DepositEntity(
    @PrimaryKey
    val id: String,
    val amount: Long = 0L,
    val status: String = DepositStatus.PENDING.name,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val confirmedAt: Long? = null
) {
    fun toDomain(): Deposit = Deposit(
        id = id,
        amount = amount,
        status = runCatching { DepositStatus.valueOf(status) }
            .getOrDefault(DepositStatus.PENDING),
        note = note,
        createdAt = createdAt,
        confirmedAt = confirmedAt
    )

    companion object {
        fun fromDomain(deposit: Deposit): DepositEntity = DepositEntity(
            id = deposit.id,
            amount = deposit.amount,
            status = deposit.status.name,
            note = deposit.note,
            createdAt = deposit.createdAt,
            confirmedAt = deposit.confirmedAt
        )
    }
}
