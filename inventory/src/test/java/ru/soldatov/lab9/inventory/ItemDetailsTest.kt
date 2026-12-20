package ru.soldatov.lab9.inventory

import java.util.Locale
import org.junit.Assert.*
import org.junit.Test
import ru.soldatov.lab9.inventory.data.Item
import ru.soldatov.lab9.inventory.ui.ItemDetails
import ru.soldatov.lab9.inventory.ui.ItemDetailsUiState
import ru.soldatov.lab9.inventory.ui.toItemDetails

class ItemDetailsTest {
    private val draft = ItemDetails(4, " Книга ", "304,99", "2")

    @Test
    fun acceptsCommaAndDotAndPreservesIdentifier() {
        val expected = Item(4, "Книга", 304.99, 2)
        assertEquals(expected, draft.toItem())
        assertEquals(expected, draft.copy(price = "304.99").toItem())
        assertEquals(expected, expected.toItemDetails().toItem())
    }

    @Test
    fun editsFractionalPriceWithArabicSeparatorAndDigits() {
        val previous = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("ar-EG-u-nu-arab"))
            val item = Item(4, "Книга", 12.35, 2)
            assertEquals(item, item.toItemDetails().toItem())
            assertEquals(item, draft.copy(price = "١٢٫٣٥", quantity = "٢").toItem())
            assertNull(draft.copy(price = "١٢٫٣٥٦").toItem())
        } finally {
            Locale.setDefault(previous)
        }
    }

    @Test
    fun rejectsMissingNamesAndInvalidPrices() {
        assertNull(draft.copy(name = " ").toItem())
        for (price in listOf("", "-5", "1.001", "NaN", "1,23.4", "1e2")) {
            assertNull(price, draft.copy(price = price).toItem())
        }
    }

    @Test
    fun acceptsOnlyNonNegativeWholeQuantitiesInRange() {
        for (quantity in listOf("", "-1", "3,5", "2147483648")) {
            assertNull(quantity, draft.copy(quantity = quantity).toItem())
        }
        assertEquals(0, draft.copy(quantity = "0").toItem()!!.quantity)
    }

    @Test
    fun rejectsPricesThatWouldLosePrecisionInRoom() {
        assertNull(draft.copy(price = "9007199254740993.01").toItem())
        assertEquals(Item(4, "Книга", 0.01, 2), draft.copy(price = "0,01").toItem())
    }

    @Test
    fun cannotSellAnAbsentItemOrEmptyStock() {
        val item = draft.toItem()!!
        assertFalse(ItemDetailsUiState(item, loading = false).outOfStock)
        assertTrue(ItemDetailsUiState(item.copy(quantity = 0), loading = false).outOfStock)
        assertTrue(ItemDetailsUiState().outOfStock)
    }
}
