package ru.vogu.smartfinance.presentation.chat

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import ru.vogu.smartfinance.domain.model.Category
import ru.vogu.smartfinance.core.ui.components.categoryIconFor
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.vogu.smartfinance.core.parseAmountInput
import ru.vogu.smartfinance.core.ui.icons.AppIcons

@Composable
internal fun QuickEntry(
    currency: String,
    account: String,
    categories: List<Category>,
    enabled: Boolean,
    send: (Category, java.math.BigDecimal) -> Unit,
    camera: () -> Unit,
    voice: () -> Unit,
    write: () -> Unit
) {
    var digits by rememberSaveable { mutableStateOf("") }
    var income by rememberSaveable { mutableStateOf(false) }
    var selectedId by rememberSaveable { mutableStateOf<Long?>(null) }
    var choosing by rememberSaveable { mutableStateOf(false) }
    val options = remember(categories, income) {
        categories.filter { it.isIncomeCategory == income }.sortedBy { it.sortOrder }
    }
    val selected = if (selectedId == null) options.firstOrNull() else options.find { it.id == selectedId }
    val amount = digits.parseAmountInput()
    val colors = MaterialTheme.colorScheme
    if (choosing) {
        var query by rememberSaveable { mutableStateOf("") }
        val matches = options.filter { it.name.contains(query.trim(), ignoreCase = true) }
        AlertDialog(
            onDismissRequest = { choosing = false },
            title = { Text(if (income) "Категории доходов" else "Категории расходов") },
            text = {
                Column {
                    OutlinedTextField(value = query, onValueChange = { query = it },
                        placeholder = { Text("Поиск категории") }, singleLine = true)
                    if (matches.isEmpty()) Text("Ничего не найдено", Modifier.padding(vertical = 12.dp))
                    LazyColumn(Modifier.heightIn(max = 350.dp)) {
                        items(matches, key = { it.id }) { category ->
                            Row(Modifier.fillMaxWidth().clickable {
                                selectedId = category.id
                                choosing = false
                            }.padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(categoryIconFor(category.iconName), null, Modifier.size(22.dp))
                                Text(category.name, Modifier.weight(1f).padding(horizontal = 12.dp))
                                if (category.id == selected?.id) Icon(AppIcons.Check, "Выбрано", tint = colors.primary)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { choosing = false }) { Text("Закрыть") } }
        )
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = camera) {
                Icon(AppIcons.Camera, null, Modifier.size(19.dp))
                Text("  Чек")
            }
            TextButton(onClick = voice) { Text("Голосом") }
            TextButton(onClick = write) { Text("Чат") }
        }
        ru.vogu.smartfinance.core.ui.components.LedgerTabs(listOf("Расход", "Доход"), if (income) 1 else 0) {
            income = it == 1
            selectedId = null
        }
        Spacer(Modifier.height(14.dp))
        Text(account, color = colors.onSurfaceVariant)
        Text(digits.ifEmpty { "0" } + " " + if (currency == "RUB") "₽" else currency,
            fontSize = if (digits.length > 8) 32.sp else 48.sp,
            fontWeight = FontWeight.Medium, lineHeight = 62.sp, letterSpacing = (-1).sp)
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth().clickable(enabled = options.isNotEmpty()) { choosing = true }
            .padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            selected?.let { Icon(categoryIconFor(it.iconName), null, tint = colors.primary) }
            Text(selected?.name ?: if (options.isEmpty()) "Нет категорий" else "Выберите категорию",
                Modifier.weight(1f).padding(horizontal = 10.dp), fontWeight = FontWeight.Bold)
            Text("Все · ${options.size}", color = colors.primary)
            Icon(AppIcons.ChevronDown, "Выбрать категорию", tint = colors.primary)
        }
        Spacer(Modifier.height(12.dp))
        listOf("123","456","789",",0⌫").forEach { line ->
            HorizontalDivider(color = colors.outlineVariant)
            Row(Modifier.fillMaxWidth()) {
                line.forEach { key ->
                    Box(Modifier.weight(1f).height(62.dp).clickable(
                        onClickLabel = if (key == '⌫') "Стереть цифру" else key.toString()
                    ) {
                        digits = when {
                            key == '⌫' -> digits.dropLast(1)
                            key == ',' && ',' !in digits -> digits.ifEmpty { "0" } + ","
                            key == ',' || digits.substringAfter(',', "").length >= 2 -> digits
                            ',' !in digits && digits.length >= 9 -> digits
                            digits == "0" -> key.toString()
                            else -> digits + key
                        }
                    }, contentAlignment = Alignment.Center) {
                        Text(key.toString(), fontSize = 26.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Button(onClick = { if (selected != null && amount != null) send(selected, amount) },
            enabled = enabled && selected != null && amount?.signum() == 1,
            modifier = Modifier.fillMaxWidth().height(54.dp), shape = MaterialTheme.shapes.small) {
            Text(if (income) "Записать доход" else "Записать расход", fontSize = 16.sp)
        }
        Spacer(Modifier.height(16.dp))
    }
}
