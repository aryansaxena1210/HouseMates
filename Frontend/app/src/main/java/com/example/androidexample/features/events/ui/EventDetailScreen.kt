package com.example.androidexample.features.events.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import com.example.androidexample.features.events.data.EventRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailScreen(
    eventId: String,
    onBack: () -> Unit,
    vm: EventDetailViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = EventDetailViewModel.factory(eventId)
    )
) {
    val state by vm.state.collectAsState(initial = EventDetailUiState())

    LaunchedEffect(Unit) { vm.load() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Event Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { padding ->
        if (state.loading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = state.title,
                onValueChange = vm::onTitleChange,
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.description,
                onValueChange = vm::onDescriptionChange,
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.location,
                onValueChange = vm::onLocationChange,
                label = { Text("Location") },
                modifier = Modifier.fillMaxWidth()
            )

            // Simple time inputs (hh:mm) & date (YYYY-MM-DD)
            OutlinedTextField(
                value = state.date,
                onValueChange = vm::onDateChange,
                label = { Text("Date (YYYY-MM-DD)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.startTime,
                onValueChange = vm::onStartTimeChange,
                label = { Text("Start (HH:MM)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.durationMinutes,
                onValueChange = vm::onDurationChange,
                label = { Text("Duration (min)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { vm.save(onBack) }) { Text("Save") }
                OutlinedButton(
                    onClick = { vm.delete(onBack) },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            }

            if (state.message != null) {
                Text(state.message!!, color = MaterialTheme.colorScheme.primary)
            }
            if (state.error != null) {
                Text(state.error!!, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

// ----- ViewModel -----
data class EventDetailUiState(
    val loading: Boolean = false,
    val title: String = "",
    val description: String = "",
    val location: String = "",
    val date: String = "",              // "YYYY-MM-DD"
    val startTime: String = "",         // "HH:MM"
    val durationMinutes: String = "",   // numeric string
    val message: String? = null,
    val error: String? = null
)

class EventDetailViewModel(
    private val eventId: String,
    private val repo: EventRepository = EventRepository()
) : ViewModel() {

    private val _state = kotlinx.coroutines.flow.MutableStateFlow(EventDetailUiState(loading = true))
    val state = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null, message = null)
            runCatching { repo.getById(eventId) }
                .onSuccess { e ->
                    if (e == null) {
                        _state.value = EventDetailUiState(loading = false, error = "Not found")
                    } else {
                        _state.value = EventDetailUiState(
                            loading = false,
                            title = e.title,
                            description = e.description.orEmpty(),
                            location = e.location.orEmpty(),
                            date = e.date.toString(),
                            startTime = e.start?.let { "%02d:%02d".format(it.hour, it.minute) } ?: "",
                            durationMinutes = e.end?.let { end ->
                                e.start?.let { st ->
                                    val mins = java.time.Duration.between(st, end).toMinutes().toInt().coerceAtLeast(0)
                                    mins.toString()
                                }
                            }.orEmpty()
                        )
                    }
                }
                .onFailure { _state.value = EventDetailUiState(loading = false, error = it.message) }
        }
    }

    fun save(onDone: () -> Unit) {
        viewModelScope.launch {
            val s = _state.value
            val date = runCatching { LocalDate.parse(s.date) }.getOrNull()
            val time = runCatching { LocalTime.parse(s.startTime) }.getOrNull()
            val duration = s.durationMinutes.toIntOrNull() ?: 60
            if (date == null || time == null) {
                _state.value = _state.value.copy(error = "Invalid date/time")
                return@launch
            }
            val ldt = LocalDateTime.of(date, time)
            _state.value = _state.value.copy(loading = true, error = null, message = null)
            runCatching {
                repo.update(
                    id = eventId,
                    title = s.title.ifBlank { "(Untitled)" },
                    description = s.description.ifBlank { null },
                    location = s.location.ifBlank { null },
                    dateTime = ldt,
                    durationMinutes = duration
                )
            }.onSuccess {
                _state.value = _state.value.copy(loading = false, message = "Updated")
                onDone()
            }.onFailure {
                _state.value = _state.value.copy(loading = false, error = it.message)
            }
        }
    }

    fun delete(onDone: () -> Unit) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null, message = null)
            runCatching { repo.delete(eventId) }
                .onSuccess {
                    _state.value = _state.value.copy(loading = false, message = "Deleted")
                    onDone()
                }
                .onFailure {
                    _state.value = _state.value.copy(loading = false, error = it.message)
                }
        }
    }

    fun onTitleChange(v: String)        { _state.value = _state.value.copy(title = v) }
    fun onDescriptionChange(v: String)   { _state.value = _state.value.copy(description = v) }
    fun onLocationChange(v: String)      { _state.value = _state.value.copy(location = v) }
    fun onDateChange(v: String)          { _state.value = _state.value.copy(date = v) }
    fun onStartTimeChange(v: String)     { _state.value = _state.value.copy(startTime = v) }
    fun onDurationChange(v: String)      { _state.value = _state.value.copy(durationMinutes = v) }

    companion object {
        fun factory(eventId: String) = viewModelFactory {
            initializer {
                EventDetailViewModel(eventId = eventId)
            }
        }
    }
}