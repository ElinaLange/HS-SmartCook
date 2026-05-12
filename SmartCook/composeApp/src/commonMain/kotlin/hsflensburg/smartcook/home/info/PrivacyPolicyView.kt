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
fun PrivacyPolicyView(navController: NavController) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Privacy Policy") }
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

            // Intro
            Section(
                title = "Privacy Policy according to Art. 13 GDPR",
                body = {
                    BodyText(
                        "The protection of your personal data is important to us. " +
                                "Below we inform you about the collection and processing of personal data " +
                                "in the context of using our mobile application (“App”)."
                    )
                }
            )

            Divider()

            Section(
                title = "1. Controller",
                body = {
                    BodyText("Max Gordon Günsel")
                    BodyText("max.guensel@stud.hs-flensburg.de")
                }
            )

            Divider()

            Section(
                title = "2. Purpose of data processing",
                body = {
                    BodyText("This app is used to create recipes based on your input. " +
                            "To provide the functionality, we process personal data in particular for the following purposes:")
                    Spacer(Modifier.height(6.dp))
                    Bullet("Generating individual recipe suggestions")
                    Bullet("Displaying the content in the app")
                    Bullet("Error analysis and app improvement")
                }
            )

            Divider()

            Section(
                title = "3. Types of data processed",
                body = {
                    BodyText("The following data may be processed:")
                    Spacer(Modifier.height(6.dp))
                    Bullet("Text input by users (e.g., ingredients, recipe requests)")
                    Bullet("Usage data (e.g., date and time of use)")
                    Bullet("Personal (e.g., name and email)")
                    Spacer(Modifier.height(6.dp))
                    BodyText("These data may potentially be personally identifiable.")
                }
            )

            Divider()

            Section(
                title = "4. Use of OpenAI",
                body = {
                    BodyText(
                        "For generating recipe suggestions, we use the API of OpenAI, Inc., " +
                                "3180 18th St, San Francisco, CA 94110, USA."
                    )
                    Spacer(Modifier.height(6.dp))
                    BodyText(
                        "The content you provide will be transmitted to and processed by OpenAI. " +
                                "This involves data transfer to a third country (USA). " +
                                "Processing is based on your consent in accordance with Art. 6 (1) (a) GDPR " +
                                "in conjunction with Art. 49 (1) (a) GDPR."
                    )
                    Spacer(Modifier.height(6.dp))
                    BodyText("Further information about OpenAI’s data processing:")
                    BodyText("https://openai.com/privacy")
                }
            )

            Divider()

            Section(
                title = "5. Legal basis",
                body = {
                    BodyText("The processing of your data is based on:")
                    Spacer(Modifier.height(6.dp))
                    Bullet("Art. 6 (1) (a) GDPR – Consent")
                    Bullet("Art. 6 (1) (f) GDPR – Legitimate interest (e.g., improving the app, where consent is not required)")
                }
            )

            Divider()

            Section(
                title = "6. Data sharing",
                body = {
                    BodyText(
                        "Data will only be shared with third parties in the context of using OpenAI. " +
                                "No further sharing or commercial use takes place."
                    )
                }
            )

            Divider()

            Section(
                title = "7. Storage period",
                body = {
                    BodyText(
                        "We store your personal data only as long as necessary for the purposes for which they are processed, " +
                                "or as long as a legal retention period exists."
                    )
                }
            )

            Divider()

            Section(
                title = "8. Your rights",
                body = {
                    BodyText("You have the following rights under the GDPR:")
                    Spacer(Modifier.height(6.dp))
                    Bullet("Access (Art. 15 GDPR)")
                    Bullet("Rectification (Art. 16 GDPR)")
                    Bullet("Erasure (Art. 17 GDPR)")
                    Bullet("Restriction of processing (Art. 18 GDPR)")
                    Bullet("Data portability (Art. 20 GDPR)")
                    Bullet("Object to processing (Art. 21 GDPR)")
                    Bullet("Withdraw consent (Art. 7 (3) GDPR)")
                    Bullet("Lodge a complaint with a supervisory authority (Art. 77 GDPR)")
                    Spacer(Modifier.height(6.dp))
                    BodyText("Supervisory authority in Germany:")
                    BodyText("https://www.bfdi.bund.de/")
                }
            )

            Divider()

            Section(
                title = "9. Contact",
                body = {
                    BodyText("If you have questions regarding the processing of your personal data, please contact us at:")
                    BodyText("max.guensel@stud.hs-flensburg.de")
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

/* ---- Reusable building blocks (same as in Terms) ---------------------- */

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
