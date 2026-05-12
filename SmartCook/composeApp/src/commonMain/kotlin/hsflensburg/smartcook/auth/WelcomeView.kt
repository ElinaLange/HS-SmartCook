package hsflensburg.smartcook.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WelcomeView(
    onSignIn: () -> Unit,
    onCreateAccount: () -> Unit,
    backgroundPainter: Painter
) {
    // --- Dialog States ---
    var showConsentDialog by rememberSaveable { mutableStateOf(true) }   // shows at start
    var showPrivacyDialog by rememberSaveable { mutableStateOf(false) }  // opened by button
    var showTermsDialog by rememberSaveable { mutableStateOf(false) }    // opened by button

    Box(Modifier.fillMaxSize()) {
        Image(
            painter = backgroundPainter,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = .12f),
                        0.55f to Color.Transparent,
                        1f to Color.Black.copy(alpha = .38f)
                    )
                )
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            color = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            tonalElevation = 2.dp,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "WELCOME TO",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        "SMARTCOOK",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = onSignIn,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = MaterialTheme.shapes.large,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) { Text("SIGN IN") }

                    Spacer(Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = onCreateAccount,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = MaterialTheme.shapes.large,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) { Text("CREATE ACCOUNT") }

                    Spacer(Modifier.height(20.dp))

                    // Info text at the bottom of the card
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val firstLine = buildAnnotatedString {
                            append("This app uses ")
                            withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                                append("Artificial Intelligence")
                            }
                            append(".")
                        }
                        Text(
                            text = firstLine,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center
                        )

                        val uriHandler = LocalUriHandler.current
                        val secondLine = buildAnnotatedString {
                            append("You can find more information ")
                            pushStringAnnotation(
                                tag = "URL",
                                annotation = "https://openai.com/policies/privacy-policy/"
                            )
                            withStyle(
                                style = SpanStyle(
                                    color = MaterialTheme.colorScheme.primary,
                                    textDecoration = TextDecoration.Underline,
                                    fontWeight = FontWeight.Bold
                                )
                            ) { append("here") }
                            pop()
                            append(".")
                        }

                        ClickableText(
                            text = secondLine,
                            style = MaterialTheme.typography.bodySmall,
                            onClick = { offset ->
                                secondLine.getStringAnnotations("URL", offset, offset)
                                    .firstOrNull()?.let { stringAnnotation ->
                                        uriHandler.openUri(stringAnnotation.item)
                                    }
                            }
                        )
                    }
                }
            }
        }

        // ---------- Dialog 1: Consent (Start-Popup) ----------
        if (showConsentDialog) {
            AlertDialog(
                onDismissRequest = { /* close only via buttons */ },
                title = { Text("AI Usage Notice") },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "This app uses AI (OpenAI) to generate recipes. " +
                                    "By using the app, you agree to the privacy policy and terms of use."
                        )
                        Spacer(Modifier.height(16.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            TextButton(onClick = { showConsentDialog = false }) {
                                Text("OK")
                            }
                            TextButton(onClick = {
                                showConsentDialog = false
                                showPrivacyDialog = true
                            }) { Text("Read Privacy Policy") }
                            TextButton(onClick = {
                                showConsentDialog = false
                                showTermsDialog = true
                            }) { Text("Read Terms of Use") }
                        }
                    }
                },
                confirmButton = {}, // leer, da wir die Actions selbst im text-Block bauen
                dismissButton = {}
            )
        }

        // ---------- Dialog 2: Privacy Policy ----------
        if (showPrivacyDialog) {
            AlertDialog(
                onDismissRequest = { /* close only via OK */ },
                title = { Text("Privacy Policy") },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 420.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                """
**Privacy Policy according to Art. 13 GDPR**

The protection of your personal data is important to us. Below we inform you about the collection and processing of personal data in the context of using our mobile application ("App").

---

**1. Controller**

Max Gordon Günsel  
max.guensel@stud.hs-flensburg.de

---

**2. Purpose of data processing**

This app is used to create recipes based on your input. In order to provide the functionality, we process personal data in particular for the following purposes:

- Generating individual recipe suggestions
- Displaying the content in the app
- Error analysis and app improvement

---

**3. Types of data processed**

The following data may be processed:

- Text input by users (e.g. ingredients, recipe requests)
- Usage data (e.g. date and time of use)

These data may potentially be personally identifiable.

---

**4. Use of OpenAI**

For generating recipe suggestions, we use the API of **OpenAI Inc., 3180 18th St, San Francisco, CA 94110, USA**.

The content you provide will be transmitted to and processed by OpenAI. This involves data transfer to a third country (USA). Processing is based on your consent in accordance with Art. 6 (1) (a) GDPR in conjunction with Art. 49 (1) (a) GDPR.

Further information about OpenAI’s data processing can be found at:  
https://openai.com/privacy

---

**5. Legal basis**

The processing of your data is based on:

- Art. 6 (1) (a) GDPR – Consent
- Art. 6 (1) (f) GDPR – Legitimate interest (e.g. improving the app, where consent is not required)

---

**6. Data sharing**

Data will only be shared with third parties in the context of using OpenAI. No further sharing or commercial use takes place.

---

**7. Storage period**

We store your personal data only as long as necessary for the purposes for which they are processed, or as long as a legal retention period exists.

---

**8. Your rights**

You have the right to:

- Access (Art. 15 GDPR)
- Rectification (Art. 16 GDPR)
- Erasure (Art. 17 GDPR)
- Restriction of processing (Art. 18 GDPR)
- Data portability (Art. 20 GDPR)
- Object to processing (Art. 21 GDPR)
- Withdraw consent (Art. 7 (3) GDPR)
- Lodge a complaint with a supervisory authority (Art. 77 GDPR)

Supervisory authority in Germany:  
https://www.bfdi.bund.de/

---

**9. Contact**

If you have questions regarding the processing of your personal data, please contact us at:  
max.guensel@stud.hs-flensburg.de

---

*Last updated: 01.09.2025*
                                """.trimIndent()
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        TextButton(onClick = {
                            showPrivacyDialog = false
                            showConsentDialog = true
                        }) { Text("OK") }
                    }
                },
                confirmButton = {},
                dismissButton = {}
            )
        }

        // ---------- Dialog 3: Terms of Use ----------
        if (showTermsDialog) {
            AlertDialog(
                onDismissRequest = { /* close only via OK */ },
                title = { Text("Terms of Use") },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 420.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                """
**Terms of Use**

**1. Scope**  
These terms of use apply to the use of the mobile application (“App”) [App-Name], which is operated by [Name/Company].  
By using the app, you accept these terms as binding.

---

**2. Service description**  
The app provides recipe suggestions based on user input. The content is automatically generated using artificial intelligence (OpenAI).  
There is no claim to availability, completeness, or accuracy of the content.

---

**3. Conditions of use**  
The app may only be used for private, non-commercial purposes. Any reuse or publication of the generated content requires the prior consent of the provider.  
Entering inappropriate, offensive, or illegal content is prohibited.

---

**4. Disclaimer of liability**

a) **App content**  
The content of the app (in particular the generated recipes) is for informational purposes only. It does not constitute professional advice – especially not medical, nutritional, or food law advice.  
The provider assumes no liability for the accuracy, completeness, or health safety of the generated recipe suggestions.

b) **App availability**  
The provider strives for uninterrupted availability but does not guarantee or accept liability for technical malfunctions, data loss, or temporary unavailability.

c) **External services (OpenAI)**  
The provider is not responsible for content generated or provided by third-party providers such as OpenAI. Use is at your own risk.

---

**5. Changes**  
The provider reserves the right to change these terms of use at any time. The current version available in the app applies.

---

**6. Final provisions**  
The law of the Federal Republic of Germany applies. Place of jurisdiction is – as far as legally permissible – the registered office of the provider.  
If individual provisions are invalid, the validity of the remaining provisions remains unaffected.

---

*Last updated: 01.09.2025*
                                """.trimIndent()
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        TextButton(onClick = {
                            showTermsDialog = false
                            showConsentDialog = true
                        }) { Text("OK") }
                    }
                },
                confirmButton = {},
                dismissButton = {}
            )
        }
    }
}
