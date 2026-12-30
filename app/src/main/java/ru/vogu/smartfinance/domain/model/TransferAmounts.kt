package ru.vogu.smartfinance.domain.model

import java.math.BigDecimal
import java.math.RoundingMode

/** Preserve the booked conversion ratio when correcting the debit. */
internal fun revisedCredit(debit: BigDecimal, credit: BigDecimal, newDebit: BigDecimal): BigDecimal {
    require(debit.signum() > 0 && newDebit.signum() > 0)
    if (newDebit.compareTo(debit) == 0) return credit
    return credit.multiply(newDebit).divide(debit, maxOf(8, credit.scale()), RoundingMode.HALF_UP)
        .stripTrailingZeros()
}
