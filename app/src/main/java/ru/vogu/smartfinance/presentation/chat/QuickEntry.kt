package ru.vogu.smartfinance.presentation.chat

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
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
    send: (String) -> Unit,
    camera: () -> Unit,
    voice: () -> Unit,
    write: () -> Unit
) {
    var digits by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("Продукты") }
    var income by rememberSaveable { mutableStateOf(false) }
    val labels = if (income) listOf("Зарплата", "Аванс", "Премия", "Кэшбэк")
        else listOf("Продукты", "Такси", "Кофе", "Аптека")
    val valid = digits.parseAmountInput()?.signum() == 1
    val colors = MaterialTheme.colorScheme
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
            name = if (income) "Зарплата" else "Продукты"
        }
        Spacer(Modifier.height(14.dp))
        Text(account, color = colors.onSurfaceVariant)
        Text(digits.ifEmpty { "0" } + " " + if (currency == "RUB") "₽" else currency,
            fontSize = if (digits.length > 8) 32.sp else 48.sp,
            fontWeight = FontWeight.Medium, lineHeight = 62.sp, letterSpacing = (-1).sp)
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            labels.forEach { label ->
                val selected = name == label
                Column(Modifier.clickable { name = label }) {
                    Text(label, color = if (selected) colors.primary else colors.onSurfaceVariant,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(vertical = 12.dp))
                    if (selected) Box(Modifier.width(26.dp).height(3.dp).background(colors.primary))
                }
            }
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
        Button(onClick = { send("$name $digits") }, enabled = valid,
            modifier = Modifier.fillMaxWidth().height(54.dp), shape = MaterialTheme.shapes.small) {
            Text("Записать · $name", fontSize = 16.sp)
        }
        Spacer(Modifier.height(16.dp))
    }
}
