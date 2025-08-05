package com.example.myhousehold.ui.components.stream.picker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myhousehold.StreamItemUIState
import com.example.myhousehold.api.StreamRepository
import kotlinx.coroutines.launch


class StreamPickerViewModel(
    private val repository: StreamRepository = StreamRepository()
) : ViewModel() {

    private val _streams = mutableStateListOf<StreamItemUIState>()
    val streams: List<StreamItemUIState> get() = _streams

    init {
        loadStreams()
    }

    private fun loadStreams() {
        viewModelScope.launch {
            val result = repository.getStreams()
            result.fold(
                onSuccess = { list ->
                    _streams.clear()
                    _streams.addAll(list.map {
                        StreamItemUIState(
                            id = it.id,
                            name = it.name,
                            jsonSchema = it.jsonSchema,
                        )
                    })
                },
                onFailure = { error ->
                    // обработка ошибки
                }
            )
        }
    }
}


@Composable
fun StreamPikerUI(
    modifier: Modifier = Modifier,
    viewModel: StreamPickerViewModel = viewModel(),
) {
    Column(
        modifier = modifier
            .fillMaxHeight(),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StreamListUI(
            state = viewModel.streams,
        )
        // Search feature does not implemented yet
        // StreamSearchUI(
        // )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StreamSearchUI(modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    var textFieldState by remember { mutableStateOf("") }

    SearchBar(
        modifier = modifier,
        inputField = {
            SearchBarDefaults.InputField(
                query = textFieldState,
                onQueryChange = { textFieldState = it },
                onSearch = { },
                expanded = true,
                onExpandedChange = {},
                placeholder = { Text(text = "Search..." ) }
            )
        },
        expanded = expanded,
        onExpandedChange = { expanded = it },
    ) {
        Text("test")
    }
}


@Composable
internal fun StreamListUI(
    modifier: Modifier = Modifier,
    state: List<StreamItemUIState>,
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.Bottom,
    ) {
        items(state) {
            StreamItemUI(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .padding(
                        horizontal = 20.dp,
                        vertical = 10.dp,
                    ),
                state=it,
            )
        }
    }
}

@Composable
internal fun StreamItemUI(
    modifier: Modifier = Modifier,
    state: StreamItemUIState,
) {
    Surface(onClick = {}) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = state.name.replaceFirstChar { it.uppercase() },
            )
            Icon(
                Icons.AutoMirrored.Filled.ArrowForward,
                "Jump into",
            )
        }
    }
}
