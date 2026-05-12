package hsflensburg.smartcook.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import hsflensburg.smartcook.IS_ANDROID

@Composable
fun RegisterView(
    errorMessage: String?,
    onRegister: (username: String, email: String, password: String, role: String, inviteToken: String) -> Unit,
    onSignIn: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var inviteToken by remember { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }


    Box(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // Lass unten ~160.dp Platz für den AI-Hinweis/Legal-Zeug
            val cardMaxHeight = ((maxHeight - 160.dp).takeIf { it > 360.dp } ?: 360.dp)

            Surface(
                modifier = Modifier
                    .padding(24.dp)
                    .align(Alignment.Center)
                    .widthIn(max = 520.dp)
                    .heightIn(max = cardMaxHeight),
                color = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                shape = MaterialTheme.shapes.large,
                tonalElevation = 1.dp,
                shadowElevation = 1.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp)
                        .imePadding(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "CREATE AN ACCOUNT",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        "Sign up to get started",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(20.dp))

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Username") },
                        label = { Text("Username") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium
                    )

                    Spacer(Modifier.height(12.dp))

                    val emailRegex = remember {
                        Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
                    }
                    val emailInvalid = email.isNotBlank() && !emailRegex.matches(email.trim())

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email") },
                        trailingIcon = {
                            if (email.isNotBlank()) {
                                if (emailInvalid)
                                    Icon(
                                        Icons.Filled.Error,
                                        contentDescription = "Invalid",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                else
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        contentDescription = "Valid",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                            }
                        },
                        label = { Text("Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.None,
                            autoCorrectEnabled = false,
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        isError = emailInvalid,
                        supportingText = {
                            if (emailInvalid) Text("Please enter a valid email address.")
                        }
                    )

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password") },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                if (passwordVisible)
                                    Icon(Icons.Default.VisibilityOff, contentDescription = "Hide password")
                                else
                                    Icon(Icons.Default.Visibility, contentDescription = "Show password")
                            }
                        },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium
                    )

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = inviteToken,
                        onValueChange = { inviteToken = it },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Invite token") },
                        label = { Text("Invite token") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        supportingText = {
                            Text(
                                "No public sign-up. Please request an invite token from us - we will create it and send it to you by email."
                            )
                        }
                    )

                    fun String.encodeForMailto(): String =
                        java.net.URLEncoder.encode(this, "UTF-8")
                            .replace("+", "%20")
                            .replace("%0D%0A", "%0A")

                    val uriHandler = LocalUriHandler.current
                    val inviteEmail = "elina.lange.el@gmail.com"

                    TextButton(onClick = {
                        val subject = "SmartCook – Invite token request".encodeForMailto()

                        val usernameLine =
                            if (username.isBlank()) "Username:  <PLEASE FILL IN>"
                            else "Username: $username"

                        val emailLine =
                            if (email.isBlank()) "Email:    <PLEASE FILL IN>"
                            else "Email:    $email"

                        val bodyRaw = """
                        Hello SmartCook team,
                        
                        I would like to request an invite token.
                        
                        ——— please fill in ———
                        
                        $usernameLine
                        $emailLine
                        
                        ——————————————
                        
                        Thank you very much!
                        """.trimIndent()

                        val body = bodyRaw.encodeForMailto()

                        uriHandler.openUri("mailto:$inviteEmail?subject=$subject&body=$body")
                    }) {
                        Text("Request invite token")
                    }

                    if (!IS_ANDROID) {
                        DesktopMailHint(
                            inviteEmail = inviteEmail,
                            username = username,
                            email = email
                        )
                    }


                    Spacer(Modifier.height(12.dp))

                    var signingUp by remember { mutableStateOf(false) }

                    LaunchedEffect(errorMessage) {
                        if (errorMessage != null) signingUp = false
                    }

                    Button(
                        enabled = !signingUp && !emailInvalid && email.isNotBlank(),
                        onClick = {
                            signingUp = true
                            onRegister(username, email, password, role, inviteToken)
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = MaterialTheme.shapes.large,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        AnimatedContent(targetState = signingUp, label = "signup-loading") { loading: Boolean ->
                            if (loading) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    Text("Signing up…")
                                }
                            } else {
                                Text("SIGN UP")
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    TextButton(
                        onClick = onSignIn,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            modifier = Modifier.fillMaxWidth(),
                            text = buildAnnotatedString {
                                append("Already have an account?\n")
                                withStyle(
                                    SpanStyle(
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                ) { append("SIGN IN") }
                            },
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp)
                .widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val firstLine = buildAnnotatedString {
                append("This App uses ")
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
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
                append("You can find more Infos ")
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
                ) {
                    append("here")
                }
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

@Composable
private fun DesktopMailHint(
    inviteEmail: String,
    username: String,
    email: String
) {
    val uriHandler = LocalUriHandler.current
    val clipboard  = LocalClipboardManager.current
    var copied by remember { mutableStateOf<String?>(null) }

    fun String.urlEnc(): String =
        java.net.URLEncoder.encode(this, "UTF-8")
            .replace("+", "%20")
            .replace("%0D%0A", "%0A")

    val subjectPlain = "SmartCook – Invite token request"

    val usernameLine =
        if (username.isBlank()) "Username:  <PLEASE FILL IN>"
        else "Username:  $username"

    val emailLine =
        if (email.isBlank()) "Email:     <PLEASE FILL IN>"
        else "Email:     $email"

    val bodyPlain = """
Hello SmartCook team,

I would like to request an invite token.

——— please fill in ———

$usernameLine
$emailLine

——————————————

Thank you very much!
""".trimIndent()

    val gmailUrl =
        "https://mail.google.com/mail/?view=cm&fs=1" +
                "&to=${inviteEmail.urlEnc()}" +
                "&su=${subjectPlain.urlEnc()}" +
                "&body=${bodyPlain.urlEnc()}"

    // neutrales Banner, kein "Grün auf Grün"
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        shape = MaterialTheme.shapes.large,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(
                "No email app on desktop?",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Please send a request to $inviteEmail with your desired username and email address. " +
                        "You can also use the quick actions below:",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { uriHandler.openUri(gmailUrl) },
                    shape = MaterialTheme.shapes.medium
                ) { Text("Open Gmail") }

                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(inviteEmail))
                        copied = "Email copied"
                    },
                    shape = MaterialTheme.shapes.medium
                ) { Text("Copy email") }

                OutlinedButton(
                    onClick = {
                        val template = "To: $inviteEmail\nSubject: $subjectPlain\n\n$bodyPlain"
                        clipboard.setText(AnnotatedString(template))
                        copied = "Template copied"
                    },
                    shape = MaterialTheme.shapes.medium
                ) { Text("Copy template") }
            }

            if (copied != null) {
                Spacer(Modifier.height(6.dp))
                Text(copied!!, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

