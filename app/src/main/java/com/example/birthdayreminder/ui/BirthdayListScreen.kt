package com.example.birthdayreminder.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.birthdayreminder.Birthday
import com.example.birthdayreminder.BirthdayViewModel
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BirthdayListScreen(viewModel: BirthdayViewModel = viewModel()) {
    val birthdays by viewModel.allBirthdays.collectAsStateWithLifecycle()
    
    // Sort by upcoming
    val sortedBirthdays = remember(birthdays) {
        birthdays.sortedBy { calculateDaysUntil(it) }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("یادآور تولد", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) }) },
        floatingActionButton = { AddButton(onClick = { /* Open dialog */ }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            LazyColumn {
                items(sortedBirthdays) { birthday ->
                    BirthdayItem(birthday, onDelete = { viewModel.delete(birthday) })
                }
            }
        }
    }
}

@Composable
fun BirthdayItem(birthday: Birthday, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = birthday.name, style = MaterialTheme.typography.titleMedium)
                Text(text = "${birthday.day}/${birthday.month}", style = MaterialTheme.typography.bodyMedium)
                val days = calculateDaysUntil(birthday)
                if (days == 0L) Text("امروز!", color = MaterialTheme.colorScheme.primary)
                else Text("$days روز مانده", style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete")
            }
        }
    }
}

@Composable
fun AddButton(onClick: () -> Unit) {
    FloatingActionButton(onClick = onClick) {
        Text("ADD")
    }
}

fun calculateDaysUntil(birthday: Birthday): Long {
    val today = LocalDate.now()
    val next = LocalDate.of(today.year, birthday.month, birthday.day)
    if (next.isBefore(today)) {
        return LocalDate.of(today.year + 1, birthday.month, birthday.day).until(today, ChronoUnit.DAYS) * -1
    }
    return today.until(next, ChronoUnit.DAYS)
}
