package ru.vogu.smartfinance.presentation.chat

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.alpha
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
    openAccount: (Long) -> Unit, accounts: () -> Unit, transfer: (Long) -> Unit, chat: ChatViewModel = hiltViewModel(),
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
    val dark = colors.background.luminance() < 0.5f
    var needsAccount by remember { mutableStateOf(false) }
    if (needsAccount) AlertDialog(
        onDismissRequest = { needsAccount = false },
        title = { Text("Перевод между счетами") },
        text = { Text("Для перевода нужны два открытых счёта. Добавьте счёт получателя в разделе «Счета».") },
        confirmButton = { TextButton(onClick = { needsAccount = false; accounts() }) { Text("К счетам") } },
        dismissButton = { TextButton(onClick = { needsAccount = false }) { Text("Отмена") } }
    )
    Column(Modifier.fillMaxSize().drawBehind {
        drawRect(Brush.radialGradient(
            if (dark) listOf(Color(0xFF136698), Color(0xFF0D3451), colors.background)
            else listOf(Color(0xFFA8DEFF), Color(0xFFD8EFFF), colors.background),
            center = Offset(size.width * .86f, -size.height * .08f), radius = size.height * .72f))
    }.statusBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("SmartFinance", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp,
                letterSpacing = (-.6).sp, modifier = Modifier.weight(1f))
            IconButton(onClick = settings) { Icon(AppIcons.Settings, "Настройки") }
        }
        Column(Modifier.fillMaxWidth().clickable(onClickLabel = if (state.isHeaderExpanded) "Свернуть счета" else "Показать все счета") {
            chat.onIntent(ChatIntent.HeaderExpandToggled)
        }.padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (account?.name == "Основной") "Основной счёт" else account?.name ?: "Счета",
                    color = colors.onBackground.copy(alpha = .8f), fontSize = 14.sp)
                Icon(if (state.isHeaderExpanded) AppIcons.ChevronUp else AppIcons.ChevronDown, null, Modifier.padding(start = 4.dp).size(18.dp))
            }
            Text(amount, fontSize = when { amount.length > 15 -> 26.sp; amount.length > 11 -> 35.sp; else -> 45.sp },
                lineHeight = 62.sp, letterSpacing = (-1.8).sp, fontWeight = FontWeight.SemiBold)
        }
        androidx.compose.animation.AnimatedVisibility(visible = state.isHeaderExpanded) {
            Column(Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                state.editingAccounts.filterNot { it.isArchived }.sortedBy { it.sortOrder }.forEach { item ->
                    Row(Modifier.fillMaxWidth().clickable { openAccount(item.id) }.padding(vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(AppIcons.Wallet, null, Modifier.size(19.dp))
                        Text(item.name, Modifier.weight(1f).padding(horizontal = 10.dp))
                        Text(item.balance.formatAsCurrency(item.currency), fontWeight = FontWeight.Bold)
                        Icon(AppIcons.Forward, null, Modifier.size(17.dp))
                    }
                }
                TextButton(onClick = accounts) { Text("Управление счетами") }
            }
        }
        Row(Modifier.fillMaxWidth().padding(bottom = 21.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = enter, modifier = Modifier.weight(1f).height(48.dp),
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.onBackground, contentColor = colors.background)) {
                Icon(AppIcons.Plus, null, Modifier.size(18.dp))
                Text(" Записать", fontWeight = FontWeight.Bold)
            }
            Button(onClick = {
                if (account == null || state.editingAccounts.count { !it.isArchived } < 2) needsAccount = true
                else transfer(account.id)
            }, modifier = Modifier.weight(1f).height(48.dp), contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.onBackground.copy(alpha = .12f),
                    contentColor = colors.onBackground)) {
                Text("Перевести", fontWeight = FontWeight.Bold)
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(selected?.format(DateTimeFormatter.ofPattern("d MMMM", ru)) ?: "Расходы за 7 дней",
                color = colors.onSurfaceVariant, modifier = Modifier.weight(1f), fontSize = 14.sp)
            Text((selected?.let { expenses[it] ?: BigDecimal.ZERO } ?: values.sumOf { it })
                .formatAsCurrency(currency), fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
        }
        Box(Modifier.fillMaxWidth().padding(top = 12.dp)) {
            Canvas(Modifier.fillMaxWidth().height(76.dp)) {
                val line = Path()
                val points = values.mapIndexed { i, v ->
                    val fraction = if (peak.signum() == 0) 0f else v.divide(peak, 5, java.math.RoundingMode.HALF_UP).toFloat()
                    Offset((i + .5f) * size.width / 7f, size.height - 6.dp.toPx() - fraction * (size.height - 14.dp.toPx()))
                }
                line.moveTo(points.first().x, points.first().y)
                points.drop(1).forEach { line.lineTo(it.x, it.y) }
                val area = Path().apply {
                    addPath(line)
                    lineTo(points.last().x, size.height)
                    lineTo(points.first().x, size.height)
                    close()
                }
                drawPath(area, Brush.verticalGradient(listOf(colors.primary.copy(alpha = .42f), Color.Transparent)))
                drawPath(line, colors.primary, style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = 2.5.dp.toPx(), join = StrokeJoin.Round))
                val index = selected?.let { days.indexOf(it) } ?: 6
                if (index in points.indices) drawCircle(colors.primary, 4.dp.toPx(), points[index])
            }
            Row(Modifier.fillMaxWidth()) {
                days.forEachIndexed { index, day ->
                    Box(Modifier.weight(1f).height(103.dp).clickable(
                        onClickLabel = values[index].formatAsCurrency(currency)
                    ) { selected = if (selected == day) null else day }, contentAlignment = Alignment.BottomCenter) {
                        Text(day.format(DateTimeFormatter.ofPattern("EE", ru)).take(2),
                            fontSize = 12.sp, color = if (day == (selected ?: today)) colors.primary else colors.onSurfaceVariant)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Операции", fontWeight = FontWeight.ExtraBold, fontSize = 21.sp, modifier = Modifier.weight(1f))
            TextButton(onClick = history) { Text("Вся история") }
        }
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
                .padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(row.category?.iconName?.let { categoryIconFor(it) } ?: AppIcons.Wallet,
                    null, Modifier.size(40.dp).background(colors.onBackground.copy(alpha = .09f), CircleShape).padding(10.dp), tint = colors.onSurface)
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
        }
    }
}
