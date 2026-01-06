package com.example.googlehealthconnectcustomapplication.DataScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun ReadDataHealthScreen(
    viewModel: HealthDataViewModel
) {
    val dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")

    var userStart by remember { mutableStateOf<LocalDateTime?>(null) }
    var userEnd by remember { mutableStateOf<LocalDateTime?>(null) }


    var correctTime by remember { mutableStateOf(LocalDateTime.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(10_000)
            correctTime = LocalDateTime.now()
        }
    }

    val startDate = userStart ?: correctTime.minusDays(1)
    val endDate = userEnd ?: correctTime.plusSeconds(10)

    var startTimeText = startDate!!.format(dateTimeFormatter)
    var endTimeText = endDate!!.format(dateTimeFormatter)

    var filter by remember { mutableStateOf("ALL") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var datePickerForStart by remember { mutableStateOf(true) }

    val records by viewModel
        .readHeartRateAndSteps(
            startDate.atZone(ZoneId.systemDefault()).toInstant(),
            endDate.atZone(ZoneId.systemDefault()).toInstant()
        )
        .collectAsStateWithLifecycle(emptyList())

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text("+", style = MaterialTheme.typography.titleLarge)
            }
        },
        floatingActionButtonPosition = androidx.compose.material3.FabPosition.Center
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(1.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Период данных",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = {
                                datePickerForStart = true
                                showDatePicker = true
                            },
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Column(
                                horizontalAlignment = Alignment.Start,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    "От:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    startTimeText,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1
                                )
                            }
                        }

                        Text(
                            "→",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.outline
                        )

                        OutlinedButton(
                            onClick = {
                                datePickerForStart = false
                                showDatePicker = true
                            },
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Column(
                                horizontalAlignment = Alignment.Start,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    "До:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    endTimeText,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(1.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "Тип данных",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SegmentedButton(
                            selected = filter == "ALL",
                            onClick = { filter = "ALL" },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                            modifier = Modifier.weight(1f),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        ) {
                            Text("Все", style = MaterialTheme.typography.labelMedium)
                        }
                        SegmentedButton(
                            selected = filter == "STEPS",
                            onClick = { filter = "STEPS" },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                            modifier = Modifier.weight(1f),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        ) {
                            Text("Шаги", style = MaterialTheme.typography.labelMedium)
                        }
                        SegmentedButton(
                            selected = filter == "HEART",
                            onClick = { filter = "HEART" },
                            shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                            modifier = Modifier.weight(1f),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        ) {
                            Text("Пульс", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            if (records.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Найдено записей:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${records.filterBy(filter).size}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(records.filterBy(filter)) { item ->
                    HealthCard(item, dateTimeFormatter) {
                        when (item) {
                            is HealthItem.HeartRate -> viewModel.deleteHeartRateRecord(listOf(item.id))
                            is HealthItem.Steps -> viewModel.deleteStepsRecord(listOf(item.id))
                        }
                    }
                }

                if (records.filterBy(filter).isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Нет данных за выбранный период",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "Нажмите кнопку ниже чтобы добавить запись",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
        if (showCreateDialog) {
            CreateRecordDialog(
                onDismiss = { showCreateDialog = false },
                onSaveSteps = { count ->
                    viewModel.insertSteps(count)
                    showCreateDialog = false
                },
                onSaveHeart = { bpm ->
                    viewModel.insertHeartRate(bpm)
                    showCreateDialog = false
                }
            )
        }

        if (showDatePicker) {
            SimpleDateTimePickerDialog(
                currentDateTime = if (datePickerForStart) startDate else endDate,
                dateTimeFormatter = dateTimeFormatter,
                onConfirm = { dateTime ->
                    val formatted = dateTime.format(dateTimeFormatter)
                    if (datePickerForStart) {
                        startTimeText = formatted
                        userStart = dateTime
                    } else {
                        endTimeText = formatted
                        userEnd = dateTime
                    }
                    showDatePicker = false
                },
                onDismiss = { showDatePicker = false }
            )
        }
    }
}

@Composable
fun SimpleDateTimePickerDialog(
    currentDateTime: LocalDateTime,
    dateTimeFormatter: DateTimeFormatter,
    onConfirm: (LocalDateTime) -> Unit,
    onDismiss: () -> Unit
) {
    var year by remember { mutableStateOf(currentDateTime.year) }
    var month by remember { mutableStateOf(currentDateTime.monthValue) }
    var day by remember { mutableStateOf(currentDateTime.dayOfMonth) }
    var hour by remember { mutableStateOf(currentDateTime.hour) }
    var minute by remember { mutableStateOf(currentDateTime.minute) }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Выбор даты и времени", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = day.toString().padStart(2, '0'),
                        onValueChange = { day = it.toIntOrNull() ?: day },
                        label = { Text("День") },
                        modifier = Modifier.width(70.dp),
                        textStyle = MaterialTheme.typography.bodyMedium
                    )
                    Text("/", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = month.toString().padStart(2, '0'),
                        onValueChange = { month = it.toIntOrNull() ?: month },
                        label = { Text("Месяц") },
                        modifier = Modifier.width(70.dp),
                        textStyle = MaterialTheme.typography.bodyMedium
                    )
                    Text("/", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = year.toString(),
                        onValueChange = { year = it.toIntOrNull() ?: year },
                        label = { Text("Год") },
                        modifier = Modifier.width(80.dp),
                        textStyle = MaterialTheme.typography.bodyMedium
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = hour.toString().padStart(2, '0'),
                        onValueChange = { hour = it.toIntOrNull() ?: hour },
                        label = { Text("Часы") },
                        modifier = Modifier.width(70.dp),
                        textStyle = MaterialTheme.typography.bodyMedium
                    )
                    Text(":", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = minute.toString().padStart(2, '0'),
                        onValueChange = { minute = it.toIntOrNull() ?: minute },
                        label = { Text("Минуты") },
                        modifier = Modifier.width(70.dp),
                        textStyle = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", style = MaterialTheme.typography.labelMedium)
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    try {
                        val dateTime = LocalDateTime.of(year, month, day, hour, minute)
                        onConfirm(dateTime)
                    } catch (e: Exception) {
                        onConfirm(LocalDateTime.now())
                    }
                }
            ) {
                Text("ОК", style = MaterialTheme.typography.labelMedium)
            }
        }
    )
}

@Composable
fun HealthCard(
    item: HealthItem,
    dateTimeFormatter: DateTimeFormatter,
    onClickToDelete: () -> Unit
) {
    var alreadyDelete by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(1.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        shape = MaterialTheme.shapes.small
    ) {
        Column(Modifier.padding(12.dp)) {
            when (item) {

                is HealthItem.HeartRate -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "❤️",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Пульс",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                item.time.atZone(ZoneId.systemDefault())
                                    .format(dateTimeFormatter),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "${item.bpm} уд/мин",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        IconButton(onClick = {
                            alreadyDelete = true
                            onClickToDelete()
                                             }, enabled =  !alreadyDelete) {
                            Icon(imageVector = Icons.Filled.Clear, contentDescription = "delete")
                        }
                    }
                }

                is HealthItem.Steps -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "👣",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Шаги",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                "${
                                    item.startTime.atZone(ZoneId.systemDefault())
                                        .format(dateTimeFormatter)
                                } - ${
                                    item.endTime.atZone(ZoneId.systemDefault())
                                        .format(dateTimeFormatter)
                                }",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "${item.count} шагов",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        IconButton(onClick = {
                            alreadyDelete = true
                            onClickToDelete()
                                             }, enabled = !alreadyDelete ) {
                            Icon(imageVector = Icons.Filled.Clear, contentDescription = "delete")
                        }
                    }
                }
            }
        }
    }
}

fun List<HealthItem>.filterBy(type: String) =
    when (type) {
        "STEPS" -> filterIsInstance<HealthItem.Steps>()
        "HEART" -> filterIsInstance<HealthItem.HeartRate>()
        else -> this
    }

@Composable
fun CreateRecordDialog(
    onDismiss: () -> Unit,
    onSaveSteps: (Long) -> Unit,
    onSaveHeart: (Long) -> Unit
) {
    var tab by remember { mutableStateOf("HEART") }
    var value by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новая запись", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SegmentedButton(
                        selected = tab == "HEART",
                        onClick = { tab = "HEART" },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Пульс", style = MaterialTheme.typography.labelMedium)
                    }
                    SegmentedButton(
                        selected = tab == "STEPS",
                        onClick = { tab = "STEPS" },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Шаги", style = MaterialTheme.typography.labelMedium)
                    }
                }

                OutlinedTextField(
                    value = value,
                    onValueChange = {
                        value = it
                        error = null
                    },
                    label = {
                        Text(
                            if (tab == "HEART") "Пульс (уд/мин)"
                            else "Количество шагов",
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    isError = error != null,
                    supportingText = {
                        error?.let {
                            Text(
                                it,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = if (tab == "HEART")
                        "Обычный пульс: 60-100 уд/мин"
                    else
                        "Среднее количество шагов в день: 7000-10000",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", style = MaterialTheme.typography.labelMedium)
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val num = value.toLongOrNull()
                    if (num == null) {
                        error = "Введите число"
                        return@TextButton
                    }

                    if (tab == "HEART") {
                        if (num < 30 || num > 250) {
                            error = "Пульс должен быть от 30 до 250 уд/мин"
                            return@TextButton
                        }
                        onSaveHeart(num)
                    } else {
                        if (num < 0 || num > 100000) {
                            error = "Количество шагов должно быть от 0 до 100000"
                            return@TextButton
                        }
                        onSaveSteps(num)
                    }
                }
            ) {
                Text("Сохранить", style = MaterialTheme.typography.labelMedium)
            }
        }
    )
}