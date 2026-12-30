package ru.vogu.smartfinance.data.parser

import javax.inject.Inject

/**
 * Локальная предфильтрация строк OCR кассового чека — CLAUDE.md §4.2. Выполняется ДО
 * отправки в Gemini (Tier 3): отбрасывает служебные строки чека (ИНН, реквизиты ККТ, адрес,
 * способ оплаты, итоговые суммы) и оставляет только строки, похожие на позицию товара с ценой.
 * Как и для текстового ввода (§3), цель — минимизировать объём текста, уходящего во внешний
 * API: из полного OCR-дампа чека (30-60 строк) обычно остаётся только 5-15 строк позиций.
 *
 * Это эвристический фильтр по regex, а не ML-классификатор строк — сознательный компромисс
 * ради простоты и 0 дополнительных токенов на этом шаге (см. аналогичное решение для
 * [ru.vogu.smartfinance.core.security.PiiFilter]).
 */
class ReceiptOcrParser @Inject constructor() {

    fun extractCandidateLines(rawLines: List<String>): List<String> =
        rawLines
            .map { it.trim() }
            .filter { it.length >= MIN_ITEM_LINE_LENGTH }
            .filterNot { line -> NOISE_PATTERNS.any { pattern -> pattern.containsMatchIn(line) } }
            .filter { PRICE_REGEX.containsMatchIn(it) }

    private companion object {
        const val MIN_ITEM_LINE_LENGTH = 4

        /** Любое число вида 123.45 / 123,45 — минимальный сигнал "в строке есть цена". */
        val PRICE_REGEX = Regex("""\d+[.,]\d{2}""")

        /** Служебные строки чека, которые не являются позициями товара/услуги — CLAUDE.md §4.2. */
        val NOISE_PATTERNS = listOf(
            Regex("""(?iu)\bинн\b"""),
            Regex("""(?iu)\bкасси?р"""),
            Regex("""(?iu)\bсно\b"""),
            Regex("""(?iu)\bфн\s*№?\s*\d"""),
            Regex("""(?iu)\bфд\s*№?\s*\d"""),
            Regex("""(?iu)\bфп\s*№?\s*\d"""),
            Regex("""(?iu)рн\s*ккт"""),
            Regex("""(?iu)зн\s*ккт"""),
            Regex("""(?iu)\bофд\b"""),
            Regex("""(?iu)смен[аы]\s*№?\s*\d"""),
            Regex("""(?iu)чек\s*№"""),
            Regex("""(?iu)итог"""),
            Regex("""(?iu)сумма\s*(к\s*оплате|расч[её]та|наличн|безналичн)"""),
            Regex("""(?iu)наличн(ыми|ая)"""),
            Regex("""(?iu)безналичн"""),
            Regex("""(?iu)сдач[аи]"""),
            Regex("""(?iu)получено"""),
            Regex("""(?iu)\bндс\b"""),
            Regex("""(?iu)www\."""),
            Regex("""[\w.+-]+@[\w-]+\.[\w.]+"""), // email
            Regex("""(?:\+7|8)[\s\-]?\(?\d{3}\)?[\s\-]?\d{3}[\s\-]?\d{2}[\s\-]?\d{2}"""), // телефон
            Regex("""(?iu)\bг\.\s?[А-ЯЁ]"""), // "г. Москва" — начало адреса
            Regex("""(?iu)\bул\.\s?[А-ЯЁ]""") // "ул. Ленина" — адрес
        )
    }
}
