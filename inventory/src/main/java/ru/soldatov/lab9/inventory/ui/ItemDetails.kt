package ru.soldatov.lab9.inventory.ui

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale
import ru.soldatov.lab9.inventory.data.Item

private val amount = Regex("""[0-9]+([.,][0-9]{1,2})?""")
private val whole = Regex("[0-9]+")

data class ItemDetails(
    val id: Int = 0,
    val name: String = "",
    val price: String = "",
    val quantity: String = "",
) {
    // Поле Room имеет тип Double. Не допускаем молчаливого округления копеек.
    fun priceValue(): Double? {
        val text = price.trim()
        if (!amount.matches(text)) return null
        val entered = text.replace(',', '.').toBigDecimalOrNull() ?: return null
        val value = entered.toDouble()
        return value.takeIf { it.isFinite() && BigDecimal.valueOf(it).compareTo(entered) == 0 }
    }

    fun quantityValue(): Int? = quantity.trim().takeIf { whole.matches(it) }?.toIntOrNull()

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
    BigDecimal.valueOf(price).stripTrailingZeros().toPlainString().replace('.', ','),
    quantity.toString(),
)

fun Number.rubles(): String = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("ru-RU"))
    .apply { minimumFractionDigits = 0 }
    .format(this)
