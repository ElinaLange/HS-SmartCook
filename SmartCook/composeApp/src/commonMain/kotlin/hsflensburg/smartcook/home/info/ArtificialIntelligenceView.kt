package hsflensburg.smartcook.home.info

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtificialIntelligenceView(navController: NavController) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Artificial Intelligence") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "This app uses OpenAI's language processing services, in particular the ChatGPT-4 model (via API), " +
                        "to generate content such as recipe suggestions or to further process user-provided input.\n\n" +
                        "Processing is carried out by an external provider (OpenAI, Inc., 3180 18th Street, San Francisco, CA 94110, USA). " +
                        "The text you enter is transmitted to OpenAI's servers and processed there.\n\n" +
                        "For more information about the models used, how they work, and possible limitations, please refer to the official documentation:\n\n" +
                        "🔗 https://platform.openai.com/docs/models/gpt-4",
                        style = MaterialTheme.typography.bodyLarge,
                fontSize = 16.sp,
                lineHeight = 24.sp
            )
        }
    }
}
