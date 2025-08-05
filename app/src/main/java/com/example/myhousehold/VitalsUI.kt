package com.example.myhousehold

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.serialization.Serializable


internal enum class Status {
    ONLINE,
    OFFLINE,
}


@Serializable
internal data class StatusUIState(
    val status: Status,
)


@Composable
internal fun StatusUI(
    modifier: Modifier = Modifier,
    state: StatusUIState,
) {
    Box(
        modifier = modifier,
    ) {
        when (state.status) {
            Status.ONLINE -> {
                Text(
                    text = "Online",
                )
            }
            Status.OFFLINE -> {
                Text(
                    text = "Offline",
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }

}


@Composable
fun VitalsUI() {
    Column (
        Modifier.padding(10.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Card {
            StatusUI(
                modifier = Modifier.padding(10.dp),
                StatusUIState(status = Status.ONLINE),
            )
        }
    }
}
