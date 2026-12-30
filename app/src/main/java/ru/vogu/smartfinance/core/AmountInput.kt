package ru.vogu.smartfinance.core

import java.math.BigDecimal

private val groupedDecimal = Regex("""[+-]?(?:[0-9]+|[0-9]{1,3}(?: [0-9]{3})+)(?:[.,][0-9]+)?""")

fun String.parseAmountInput(): BigDecimal? {
    val value = trim().replace('\u00a0', ' ').replace('\u202f', ' ')
    if (!groupedDecimal.matches(value)) return null
    return value.replace(" ", "").replace(',', '.').toBigDecimalOrNull()
}
