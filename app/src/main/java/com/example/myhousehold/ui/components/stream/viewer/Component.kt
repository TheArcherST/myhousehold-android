package com.example.myhousehold.ui.components.stream.viewer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myhousehold.api.StreamRepository
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.json.JSONObject

@Serializable
data class StreamPropositionsItemUIState(
    var id: Number,
    var jsonObject: JSONObject,
    var comment: String?,
)

class StreamViewModel(
    val streamId: Int,
    private val repository: StreamRepository = StreamRepository()
) : ViewModel() {

    private val _propositions = mutableStateListOf<StreamPropositionsItemUIState>()
    val propositions: List<StreamPropositionsItemUIState> get() = _propositions

    init {
        loadStreamPropositions()
    }

    private fun loadStreamPropositions() {
        viewModelScope.launch {
            val result = repository.getStreamPropositions(streamId = streamId)
            result.fold(
                onSuccess = { list ->
                    _propositions.clear()
                    _propositions.addAll(list.map {
                        StreamPropositionsItemUIState(
                            id = it.id,
                            jsonObject = it.jsonObject,
                            comment = it.comment,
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


class StreamViewModelFactory(
    private val streamId: Int,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StreamViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StreamViewModel(streamId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}


@Composable
fun StreamViewerUI(
    modifier: Modifier = Modifier,
    viewModel: StreamViewModel,
) {
    StreamPropositionsListUI(
        modifier = modifier,
        state = viewModel.propositions,
    )
}


@Composable
internal fun StreamPropositionsListUI(
    modifier: Modifier = Modifier,
    state: List<StreamPropositionsItemUIState>,
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.Bottom,
    ) {
        items(state) {
            StreamPropositionsItemUI(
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
internal fun StreamPropositionsItemUI(
    modifier: Modifier = Modifier,
    state: StreamPropositionsItemUIState,
) {
    Surface(
        onClick = {}
    ) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = state.jsonObject.toString(),
            )
            Text(
                text = state.comment.toString(),
            )
            Icon(
                Icons.AutoMirrored.Filled.ArrowForward,
                "Jump into",
            )
        }
    }
}
