package ru.vogu.smartfinance.presentation.chat

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import ru.vogu.smartfinance.core.common.formatAsCurrency
import ru.vogu.smartfinance.core.database.entity.TransactionType
import ru.vogu.smartfinance.core.ui.icons.AppIcons
import ru.vogu.smartfinance.core.ui.components.categoryIconFor
import ru.vogu.smartfinance.presentation.history.HistoryViewModel
import java.math.BigDecimal
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun Overview(
    settings: () -> Unit, history: () -> Unit, enter: () -> Unit,
    accounts: () -> Unit, chat: ChatViewModel = hiltViewModel(),
    ledger: HistoryViewModel = hiltViewModel()
) {
    val state by chat.state.collectAsState()
    val book by ledger.state.collectAsState()
    val colors = MaterialTheme.colorScheme
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)
    val ru = Locale.forLanguageTag("ru")
    val days = (6 downTo 0).map { today.minusDays(it.toLong()) }
    var selected by remember(today) { mutableStateOf<LocalDate?>(null) }
    val expenses = remember(book.rows, today) {
        book.rows.filter { it.transaction.transactionType == TransactionType.EXPENSE }
            .groupBy { it.transaction.timestamp.atZone(zone).toLocalDate() }
            .mapValues { (_, rows) -> rows.sumOf { it.transaction.amountBase } }
    }
    val values = days.map { expenses[it] ?: BigDecimal.ZERO }
    val peak = values.maxOrNull() ?: BigDecimal.ZERO
    val currency = state.dashboard?.baseCurrency ?: "RUB"
    val account = state.primaryAccount
    val amount = account?.balance?.formatAsCurrency(account.currency) ?: "—"
    if (state.showInitialBalanceDialog) {
        InitialBalanceDialog(
            onConfirm = { chat.onIntent(ChatIntent.InitialBalanceConfirmed(it)) },
            onSkip = { chat.onIntent(ChatIntent.InitialBalanceSkipped) }
        )
    }
    Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
        .padding(horizontal = 22.dp).padding(bottom = 26.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("SmartFinance", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                fontSize = 23.sp, letterSpacing = (-1).sp, modifier = Modifier.weight(1f))
            IconButton(onClick = settings) { Icon(AppIcons.Settings, "Настройки") }
        }
        HorizontalDivider(color = colors.onBackground, thickness = 1.5.dp)
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(today.format(DateTimeFormatter.ofPattern("EEEE", ru)).replaceFirstChar { it.uppercase() }, fontSize = 13.sp)
            Text(today.format(DateTimeFormatter.ofPattern("d MMMM yyyy", ru)), fontSize = 13.sp)
        }
        Column(Modifier.fillMaxWidth().clickable(onClick = accounts).padding(vertical = 24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(account?.name ?: "Счета", color = colors.onSurfaceVariant, fontSize = 15.sp)
                Icon(AppIcons.Forward, null, Modifier.padding(start = 4.dp).size(15.dp), tint = colors.onSurfaceVariant)
            }
            Text(amount, fontSize = when { amount.length > 15 -> 27.sp; amount.length > 10 -> 38.sp; else -> 52.sp },
                lineHeight = 56.sp, letterSpacing = (-1.6).sp, fontWeight = FontWeight.Medium)
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(selected?.format(DateTimeFormatter.ofPattern("d MMMM", ru)) ?: "Расходы за 7 дней",
                color = colors.onSurfaceVariant, modifier = Modifier.weight(1f), fontSize = 14.sp)
            Text((selected?.let { expenses[it] ?: BigDecimal.ZERO } ?: values.sumOf { it })
                .formatAsCurrency(currency), fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
        }
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            days.forEachIndexed { index, day ->
                val height = if (peak.signum() == 0) 0f else values[index].divide(peak, 4, java.math.RoundingMode.HALF_UP).toFloat()
                val active = day == selected
                Column(Modifier.weight(1f).clickable(onClickLabel = values[index].formatAsCurrency(currency)) {
                    selected = if (active) null else day
                }, horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.BottomCenter) {
                        val rule = colors.outline.copy(alpha = 0.32f)
                        Canvas(Modifier.fillMaxSize()) {
                            for (i in 0..3) {
                                val y = i * size.height / 3f
                                drawLine(rule, androidx.compose.ui.geometry.Offset(0f,y),
                                    androidx.compose.ui.geometry.Offset(size.width,y), 1.dp.toPx())
                            }
                        }
                        Box(Modifier.fillMaxWidth(.65f).height((2 + 78 * height).dp)
                            .background(if (active || selected == null && height > 0) colors.primary else colors.outline))
                    }
                    Text(day.format(DateTimeFormatter.ofPattern("EE", ru)).take(2),
                        modifier = Modifier.padding(vertical = 8.dp), fontSize = 13.sp,
                        color = if (active || day == today) colors.primary else colors.onSurfaceVariant)
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Операции", fontFamily = FontFamily.Serif, fontSize = 25.sp, modifier = Modifier.weight(1f))
            TextButton(onClick = history) { Text("Вся история") }
        }
        HorizontalDivider(color = colors.onBackground)
        val recent = book.rows.asSequence().filter { selected == null ||
            it.transaction.timestamp.atZone(zone).toLocalDate() == selected }.take(6).toList()
        if (recent.isEmpty() && !book.isLoading) {
            Text(if (selected == null) "Пока нет записей" else "В этот день операций не было",
                modifier = Modifier.padding(top = 20.dp), color = colors.onSurfaceVariant)
            TextButton(onClick = enter) { Text("Записать операцию") }
        }
        recent.forEach { row ->
            val t = row.transaction
            Row(Modifier.fillMaxWidth().clickable { chat.onIntent(ChatIntent.EditTransactionRequested(t.id)); enter() }
                .padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(row.category?.iconName?.let { categoryIconFor(it) } ?: AppIcons.Wallet,
                    null, Modifier.size(24.dp), tint = colors.onSurface)
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Text(t.title, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(t.timestamp.atZone(zone).format(DateTimeFormatter.ofPattern("d MMM · HH:mm", ru)),
                        fontSize = 12.sp, color = colors.onSurfaceVariant)
                }
                val sign = when (t.transactionType) { TransactionType.INCOME -> "+"
                    TransactionType.EXPENSE -> "−"; else -> "" }
                Text(sign + t.amount.formatAsCurrency(t.originalCurrency), fontWeight = FontWeight.SemiBold,
                    color = if (sign == "+") colors.primary else colors.onSurface)
            }
            HorizontalDivider(color = colors.outlineVariant)
        }
    }
}
