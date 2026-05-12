package hsflensburg.smartcook.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import hsflensburg.smartcook.*
import hsflensburg.smartcook.home.info.ArtificialIntelligenceView
import hsflensburg.smartcook.home.info.HelpCenterView

@Composable
fun SettingsView(navController: NavController) {

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .navigationBarsPadding(),
    verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            "Settings",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(16.dp))
        SectionHeader("Devices & Integrations")

        // --- ACTION ROW (klar tappable, ListItem, Chevron, Divider) ---
        val isAndroid = IS_ANDROID

        ListItem(
            headlineContent = { Text("Bluetooth devices") },
            supportingContent = {
                if (isAndroid) {
                    Text("Connect and manage compatible Bluetooth scales")
                } else {
                    Text("Bluetooth scales are available on Android only (desktop not yet supported)")
                }
            },
            leadingContent = { Icon(Icons.Filled.Bluetooth, contentDescription = null) },
            trailingContent = {
                if (isAndroid) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                } else {
                    AssistChip(
                        onClick = { /* no-op */ },
                        enabled = false,
                        label = { Text("Android only") }
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .clickable { navController.navigate(BluetoothConnectPage) }
                .semantics { this.role = Role.Button }
                .padding(vertical = 2.dp)
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)

        Spacer(Modifier.height(20.dp))
        SectionHeader("Info")

        // --- ROBOT ARM INFO ---
        InfoCard(
            title = "Robotic arm (coming soon)",
            body = "Robotic arm integration is not available yet."
        )

        Spacer(Modifier.height(12.dp))

        // --- SUPPORTED DEVICES POLICY ---
        InfoCard(
            title = "Supported devices",
            body = "SmartCook can currently connect only to Bluetooth kitchen scales (BLE). " +
                    "Other Bluetooth devices (e.g., headphones, speakers, phones, printers) are not supported."
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)

        Spacer(Modifier.height(20.dp))

        SectionHeader("More")
        ListItem(
            headlineContent = { Text("Help") },
            leadingContent = { Icon(Icons.Filled.Info, contentDescription = null) },
            trailingContent = { Icon(Icons.Filled.KeyboardArrowRight, contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .clickable { navController.navigate(HelpCenterPage) }
                .semantics { this.role = Role.Button }
                .padding(vertical = 2.dp)
                .navigationBarsPadding(),
        )

        Spacer(Modifier.height(12.dp))

        ListItem(
            headlineContent = { Text("Artificial Intelligence") },
            leadingContent = { Icon(Icons.Filled.Api, contentDescription = null) },
            trailingContent = { Icon(Icons.Filled.KeyboardArrowRight, contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .clickable { navController.navigate(ArtificialIntelligencePage) }
                .semantics { this.role = Role.Button }
                .padding(vertical = 2.dp)
                .navigationBarsPadding(),
        )

        Spacer(Modifier.height(12.dp))
        ListItem(
            headlineContent = { Text("Privacy Policy") },
            leadingContent = { Icon(Icons.Filled.Policy, contentDescription = null) }, // sicherer Icon-Import
            trailingContent = { Icon(Icons.Filled.KeyboardArrowRight, contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .clickable { navController.navigate(PrivacyPolicyPage) }
                .semantics { this.role = Role.Button }
                .padding(vertical = 2.dp)
                .navigationBarsPadding(),
        )

// --- NEU: Terms of Use ---
        Spacer(Modifier.height(12.dp))
        ListItem(
            headlineContent = { Text("Terms of Use") },
            leadingContent = { Icon(Icons.Filled.Book, contentDescription = null) },
            trailingContent = { Icon(Icons.Filled.KeyboardArrowRight, contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .clickable { navController.navigate(TermsOfUsePage) }
                .semantics { this.role = Role.Button }
                .padding(vertical = 2.dp)
                .navigationBarsPadding(),
        )
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.9f),
        fontWeight = FontWeight.SemiBold
    )
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun InfoCard(
    title: String,
    body: String
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            InfoBanner(body)
        }
    }
}

@Composable
private fun InfoBanner(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        shape = MaterialTheme.shapes.small,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(18.dp)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Spacer(Modifier.width(10.dp))
            Text(text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
