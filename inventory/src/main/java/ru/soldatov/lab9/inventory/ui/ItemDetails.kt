package ru.soldatov.lab9.inventory.ui

import java.math.BigDecimal
import java.text.DecimalFormatSymbols
import ru.soldatov.lab9.inventory.data.Item

private val amount = Regex("""[0-9]+(\.[0-9]{1,2})?""")
private val whole = Regex("[0-9]+")

private fun String.normalizedNumber() = buildString {
    val decimal = DecimalFormatSymbols.getInstance().decimalSeparator
    for (char in this@normalizedNumber.trim()) {
        when {
            char.isDigit() -> append(char.digitToInt())
            char == decimal || char == ',' -> append('.')
            else -> append(char)
        }
    }
}

data class ItemDetails(
    val id: Int = 0,
    val name: String = "",
    val price: String = "",
    val quantity: String = "",
) {
    // Поле Room имеет тип Double. Не допускаем молчаливого округления копеек.
    fun priceValue(): Double? {
        val text = price.normalizedNumber()
        if (!amount.matches(text)) return null
        val entered = text.toBigDecimalOrNull() ?: return null
        val value = entered.toDouble()
        return value.takeIf { it.isFinite() && BigDecimal.valueOf(it).compareTo(entered) == 0 }
    }

    fun quantityValue(): Int? = quantity.normalizedNumber().takeIf { whole.matches(it) }?.toIntOrNull()

    fun toItem(): Item? {
        if (name.isBlank()) return null
        return Item(
            id = id, name = name.trim(),
            price = priceValue() ?: return null,
            quantity = quantityValue() ?: return null,
        )
    }
}

fun Item.toItemDetails() = ItemDetails(
    id, name,
    BigDecimal.valueOf(price).stripTrailingZeros().toPlainString()
        .replace('.', DecimalFormatSymbols.getInstance().decimalSeparator),
    quantity.toString(),
)

data class ItemUiState(val itemDetails: ItemDetails = ItemDetails()) {
    val isEntryValid get() = itemDetails.toItem() != null
}

fun Item.toItemUiState() = ItemUiState(toItemDetails())
