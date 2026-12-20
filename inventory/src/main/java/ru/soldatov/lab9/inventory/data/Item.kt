package ru.soldatov.lab9.inventory.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.math.BigDecimal

@Entity(tableName = "items")
data class Item(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val price: Double,
    val quantity: Int,
)

val Item.total: BigDecimal
    get() = BigDecimal.valueOf(price).multiply(BigDecimal.valueOf(quantity.toLong()))
