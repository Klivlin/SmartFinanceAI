package ru.vogu.smartfinance.core

import org.junit.Assert.assertEquals
import org.junit.Test
import ru.vogu.smartfinance.domain.model.revisedCredit

class TransferAmountsTest {
    @Test fun preservesHistoricalRatio() {
        val result = revisedCredit("250".toBigDecimal(), "2.50".toBigDecimal(), "375".toBigDecimal())
        assertEquals("3.75", result.toPlainString())
    }

    @Test fun preservesSmallCredits() {
        val result = revisedCredit("2".toBigDecimal(), "0.00000004".toBigDecimal(), "1".toBigDecimal())
        assertEquals("0.00000002", result.toPlainString())
    }

    @Test fun noChangeWhenOnlyPrecisionChanges() {
        assertEquals("2.50", revisedCredit("250".toBigDecimal(), "2.50".toBigDecimal(), "250.0".toBigDecimal()).toPlainString())
    }
}
