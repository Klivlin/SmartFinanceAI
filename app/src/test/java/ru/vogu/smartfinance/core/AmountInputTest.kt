package ru.vogu.smartfinance.core

import org.junit.Assert.*
import org.junit.Test

class AmountInputTest {
    @Test fun groupedAmounts() {
        for (space in listOf(" ", "\u00a0", "\u202f")) {
            assertEquals("1500.50", " 1${space}500,50 ".parseAmountInput()?.toPlainString())
        }
        assertEquals("-12.05", "-12.05".parseAmountInput()?.toPlainString())
    }

    @Test fun ambiguousAmountsAreRejected() {
        listOf("", "1 5", "1.2,3", "1e9", "--2", "1 00 000").forEach {
            assertNull(it, it.parseAmountInput())
        }
    }
}
