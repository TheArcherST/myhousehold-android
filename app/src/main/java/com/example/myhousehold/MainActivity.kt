package com.example.myhousehold

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myhousehold.ui.components.stream.viewer.StreamViewModel
import com.example.myhousehold.ui.components.stream.viewer.StreamViewModelFactory
import com.example.myhousehold.ui.components.stream.viewer.StreamViewerUI
import com.example.myhousehold.ui.theme.Microphone
import com.example.myhousehold.ui.theme.MyHouseholdTheme
import kotlinx.serialization.Serializable
import org.json.JSONObject


class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var showAddBottomSheet by remember { mutableStateOf(false) }

            MyHouseholdTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    floatingActionButton = {
                        Column {
                            FloatingActionButton(
                                modifier = Modifier.padding(bottom = 10.dp),
                                onClick = { },
                            ) {
                                Icon(
                                    Microphone,
                                    "Voice input",
                                )
                            }
                            FloatingActionButton(
                                onClick = {
                                    showAddBottomSheet = true
                                },
                            ) {
                                Icon(
                                    Icons.Filled.Add,
                                    "Add stream",
                                )
                            }
                        }

                    },
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    text = "Home",
                                )
                            },
                        )
                    }
                ) { innerPadding ->
                    Column (
                        Modifier.padding(innerPadding),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        // Top elements (major, but does not require fast accessibility)
                        VitalsUI(
                        )
                        // Bottom elements (major, require fast accessibility)
                        FastRecordingUI(
                            Modifier
                                .fillMaxHeight()
                                .padding(bottom = 250.dp),
                            onAddBottomSheetDismissRequest = { showAddBottomSheet = false },
                            showAddBottomSheet = showAddBottomSheet,
                        )
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FastRecordingUI(
    modifier: Modifier = Modifier,
    onAddBottomSheetDismissRequest: () -> Unit,
    showAddBottomSheet: Boolean,
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "streamPicker",
    ) {
        composable("streamPicker") {
            StreamPikerUI(
                modifier = modifier,
                navController = navController,
            )
            if (showAddBottomSheet) {
                ModalBottomSheet(
                    onDismissRequest =  onAddBottomSheetDismissRequest,
                ) {
                    Text(
                        text = "Add new stream",
                    )

                    Spacer(Modifier.padding(100.dp))
                }
            }
        }
        composable(
            route = "streams/{streamId}",
            arguments = listOf(navArgument("streamId") { type = NavType.IntType })
        ) { backStackEntry ->
            val streamId = backStackEntry.arguments?.getInt("streamId") ?: -1
            val viewModel: StreamViewModel = viewModel(
                factory = StreamViewModelFactory(streamId),
            )
            StreamViewerUI(
                modifier = modifier,
                viewModel = viewModel,
            )

            if (showAddBottomSheet) {
                ModalBottomSheet(
                    onDismissRequest =  onAddBottomSheetDismissRequest,
                ) {
                    Text(
                        text = "Record proposition to stream $streamId"
                    )

                    Spacer(Modifier.padding(100.dp))
                }
            }
        }
    }

}


@Serializable
data class StreamItemUIState(
    val id: Int,
    var name: String,
    var jsonSchema: JSONObject,
)


@Composable
fun StreamRecordListUI(
    streamName: String,
    state: StreamRecordUIState,
) {

}

@Composable
fun StreamRecordItemUI() {

}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MyHouseholdTheme {
        Greeting("Android")
    }
}