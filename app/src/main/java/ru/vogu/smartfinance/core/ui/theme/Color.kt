package ru.vogu.smartfinance.core.ui.theme

import androidx.compose.ui.graphics.Color

// Тёплая монохромная палитра — по образцу пользователя (кремовый фон, чёрный/графитовый
// текст, приглушённый бежевый акцент вместо яркого системного цвета; Bauhaus-минимализм,
// а не "ещё одно приложение из Material You"). Ровно 6 базовых оттенков переиспользуются
// между светлой и тёмной темой почти без остатка — см. комментарии у каждого блока.
val neutral_900 = Color(0xFF091117)
val neutral_700 = Color(0xFF1D2B36)
val neutral_500 = Color(0xFF506171)
val neutral_300 = Color(0xFF92A6B6)
val neutral_100 = Color(0xFFE3EDF4)
val neutral_050 = Color(0xFFF7FBFF)

val md_theme_primary = Color(0xFF006297)
val md_theme_onPrimary = Color(0xFFFFFFFF)
val md_theme_primaryContainer = Color(0xFFCBEAFF)
val md_theme_onPrimaryContainer = Color(0xFF063654)

val md_theme_secondary = Color(0xFF175378)
val md_theme_onSecondary = Color(0xFFFFFFFF)
val md_theme_secondaryContainer = neutral_100
val md_theme_onSecondaryContainer = neutral_700

val md_theme_error = Color(0xFFB3423A)
val md_theme_onError = Color(0xFFFFFFFF)
val md_theme_errorContainer = Color(0xFFF3DEDB)
val md_theme_onErrorContainer = Color(0xFF5C1F1A)

val md_theme_background = neutral_050
val md_theme_onBackground = neutral_900
val md_theme_surface = Color(0xFFFFFFFF)
val md_theme_onSurface = neutral_900
val md_theme_surfaceVariant = neutral_100
val md_theme_onSurfaceVariant = neutral_500

val md_theme_outline = neutral_300

// "Hero"-карточка баланса — тёмный премиальный градиент (как физическая карта), а не
// цветной, чтобы не спорить с монохромной остальной палитрой.
val hero_gradient_start = Color(0xFF10334B)
val hero_gradient_end = Color(0xFF005C60)

// Семантика финансовых сумм — CLAUDE.md §5.1: доход зелёный, расход нейтральный. Приглушённые
// (не кислотные) оттенки — единственное цветовое пятно в остальном монохромном интерфейсе.
val income_color = Color(0xFF006247)
val expense_color = neutral_900
val warning_color = Color(0xFF905100)

// Тёмная тема: те же 6 оттенков, роли инвертированы (900 становится фоном, 050 — текстом).
val md_theme_dark_primary = Color(0xFF85D5FF)
val md_theme_dark_onPrimary = neutral_900
val md_theme_dark_primaryContainer = Color(0xFF124468)
val md_theme_dark_onPrimaryContainer = Color(0xFFE7F6FF)

val md_theme_dark_secondary = neutral_300
val md_theme_dark_onSecondary = neutral_900
val md_theme_dark_secondaryContainer = neutral_700
val md_theme_dark_onSecondaryContainer = neutral_050

val md_theme_dark_error = Color(0xFFD9776E)
val md_theme_dark_onError = neutral_900
val md_theme_dark_errorContainer = Color(0xFF4A1712)
val md_theme_dark_onErrorContainer = Color(0xFFF3DEDB)

val md_theme_dark_background = neutral_900
val md_theme_dark_onBackground = neutral_050
val md_theme_dark_surface = Color(0xFF101C26)
val md_theme_dark_onSurface = neutral_050
val md_theme_dark_surfaceVariant = Color(0xFF20303C)
val md_theme_dark_onSurfaceVariant = Color(0xFFB4C4D0)

val md_theme_dark_outline = Color(0xFF728692)

// Тёплый бежевый градиент на тёмном фоне — тот же приём "премиальной карты", но инверсия.
val hero_gradient_dark_start = Color(0xFFAAEEDD)
val hero_gradient_dark_end = Color(0xFF9DCFE3)

val income_color_dark = Color(0xFF7CE3BE)
val expense_color_dark = neutral_050
val warning_color_dark = Color(0xFFCB9C5F)
