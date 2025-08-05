package com.example.myhousehold

import androidx.compose.runtime.Composable
import kotlinx.serialization.Serializable
import org.json.JSONObject


@Serializable
data class StreamUIState(
    var id: Number,
    var name: String,
)


@Composable
fun StreamUI(
    state: StreamItemUIState,
) {

}


@Composable
fun StreamRecordListUI() {

}


@Serializable
data class StreamRecordUIState(
    var id: Number?,
    var jsonData: JSONObject,
    var comment: String?,
)


@Composable
fun StreamRecordItemUI(
    state: StreamRecordUIState,
) {

}


@Composable
fun StreamRecordInputUI(
    state: StreamRecordUIState,
) {

}

