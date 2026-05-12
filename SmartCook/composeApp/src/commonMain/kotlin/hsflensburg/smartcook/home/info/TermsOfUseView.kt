package hsflensburg.smartcook.home.info

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermsOfUseView(navController: NavController) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Terms of Use") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            Section(
                title = "1. Scope",
                body = {
                    BodyText(
                        "These Terms of Use apply to the use of the mobile application Smartcook, operated by [Name/Company]. " +
                                "By using the App, you accept these terms as binding."
                    )
                }
            )

            Divider()

            Section(
                title = "2. Service description",
                body = {
                    BodyText(
                        "The App provides recipe suggestions based on user input. Content is automatically generated using artificial intelligence (OpenAI). " +
                                "No claim is made regarding availability, completeness, or accuracy of the content."
                    )
                }
            )

            Divider()

            Section(
                title = "3. Conditions of use",
                body = {
                    Bullet("Use of the App is permitted for private, non-commercial purposes only.")
                    Bullet("Any reuse or publication of generated content requires prior consent of the provider.")
                    Bullet("Entering inappropriate, offensive, or illegal content is prohibited.")
                }
            )

            Divider()

            Section(
                title = "4. Disclaimer of liability",
                body = {
                    SubTitle("a) App content")
                    BodyText(
                        "The App’s content (in particular generated recipes) is for informational purposes only. " +
                                "It does not constitute professional advice – especially not medical, nutritional, or food-law advice. " +
                                "The provider assumes no liability for the accuracy, completeness, or health safety of any generated suggestions."
                    )
                    Spacer(Modifier.height(12.dp))
                    SubTitle("b) App availability")
                    BodyText(
                        "The provider strives for uninterrupted availability but does not guarantee and is not liable for technical malfunctions, data loss, or temporary unavailability."
                    )
                    Spacer(Modifier.height(12.dp))
                    SubTitle("c) External services (OpenAI)")
                    BodyText(
                        "The provider is not responsible for content generated or provided by third-party providers such as OpenAI. Use is at your own risk."
                    )
                }
            )

            Divider()

            Section(
                title = "5. Changes",
                body = {
                    BodyText(
                        "The provider reserves the right to change these Terms of Use at any time. The version available in the App at the time of use applies."
                    )
                }
            )

            Divider()

            Section(
                title = "6. Final provisions",
                body = {
                    BodyText(
                        "The law of the Federal Republic of Germany applies. Place of jurisdiction is – as far as legally permissible – the registered office of the provider. " +
                                "If individual provisions are invalid, the validity of the remaining provisions remains unaffected."
                    )
                }
            )

            // Last updated
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    "Last updated: 01.09.2025",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/* ---- Building blocks --------------------------------------------------- */

@Composable
private fun Section(
    title: String,
    body: @Composable ColumnScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), content = body)
    }
}

@Composable
private fun SubTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun BodyText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun Bullet(text: String) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("•", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.width(8.dp))
        BodyText(text)
    }
}
