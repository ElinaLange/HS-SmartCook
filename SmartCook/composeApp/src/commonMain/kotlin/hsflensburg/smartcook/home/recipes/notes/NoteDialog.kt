package hsflensburg.smartcook.home.recipes.notes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import hsflensburg.smartcook.ui.theme.*


@Composable
fun NoteDialog(
    text: String,
    onTextChange: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    errorText: String? = null,
    saving: Boolean = false,
    notebookBg: Color = SandBeigeBg,
    sheetColor: Color = SandBeigeSurf,
    tapeColor: Color = MossGreen,
    lineColor: Color = CardBeige
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .background(notebookBg, RoundedCornerShape(24.dp))
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = NoteSheetShape,
                color = sheetColor,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
                    .clip(NoteSheetShape)
                    .drawBehind {
                        val leftPad = 20.dp.toPx()
                        val rightPad = 20.dp.toPx()
                        val topPad = 32.dp.toPx()
                        val bottomPad = 24.dp.toPx()
                        val spacing = 22.dp.toPx()
                        var y = topPad
                        while (y < size.height - bottomPad) {
                            drawLine(
                                color = lineColor,
                                start = Offset(leftPad, y),
                                end = Offset(size.width - rightPad, y),
                                strokeWidth = 1.dp.toPx()
                            )
                            y += spacing
                        }
                    }
            ) {
                val titleColor = if (sheetColor.luminance() < 0.5f) Color.White else Color.Black

                Column(Modifier.padding(20.dp)) {
                    Text(
                        "Note",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = text,
                        onValueChange = onTextChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 140.dp),
                        isError = errorText != null,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ForestGreen,
                            unfocusedBorderColor = ForestGreen.copy(alpha = 0.8f),
                            cursorColor = ForestGreen,
                            focusedLabelColor = ForestGreen,
                            unfocusedLabelColor = ForestGreen.copy(alpha = 0.8f),
                            focusedTextColor = ForestGreen,
                            unfocusedTextColor = ForestGreen,
                        )
                    )

                    if (errorText != null) {
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                            shape = RoundedCornerShape(12.dp),
                            tonalElevation = 0.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Outlined.ErrorOutline, contentDescription = null)
                                Text(errorText, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Column(
                        Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                onClick = onSave,
                                enabled = !saving,
                                shape = MaterialTheme.shapes.large,
                                modifier = Modifier.widthIn(min = 120.dp)
                            ) {
                                if (saving) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                    Spacer(Modifier.width(8.dp))
                                }
                                Text(if (saving) "Saving…" else "Save")
                            }
                        }

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = if (onDelete != null) Arrangement.SpaceBetween else Arrangement.End
                        ) {
                            onDelete?.let {
                                OutlinedButton(
                                    onClick = it,
                                    enabled = !saving,
                                    shape = MaterialTheme.shapes.large,
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error
                                    )
                                ) { Text("Delete") }
                            }

                            TextButton(
                                onClick = onDismiss,
                                enabled = !saving,
                                shape = MaterialTheme.shapes.large
                            ) { Text("Cancel") }
                        }
                    }

//                    Row(
//                        Modifier.fillMaxWidth(),
//                        horizontalArrangement = Arrangement.End
//                    ) {
//                        onDelete?.let {
//                            OutlinedButton(
//                                enabled = !saving,
//                                onClick = it,
//                                colors = ButtonDefaults.outlinedButtonColors(
//                                    contentColor = MaterialTheme.colorScheme.error
//                                )
//                            ) { Text("Delete") }
//                            Spacer(Modifier.width(6.dp))
//                        }
//
//                        TextButton(enabled = !saving, onClick = onDismiss) { Text("Cancel") }
//
//                        Spacer(Modifier.width(6.dp))
//
//                        Button(
//                            onClick = onSave,
//                            enabled = !saving
//                        ) {
//                            if (saving) {
//                                CircularProgressIndicator(
//                                    modifier = Modifier.size(18.dp),
//                                    strokeWidth = 2.dp,
//                                    color = MaterialTheme.colorScheme.onPrimary
//                                )
//                                Spacer(Modifier.width(6.dp))
//                            }
//                            Text(if (saving) "Saving…" else "Save")
//                        }
//                    }
                }
            }

            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-14).dp)
                    .size(width = 84.dp, height = 18.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(tapeColor)
            )
        }
    }
}


private val NoteSheetShape = object : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val w = size.width
        val h = size.height
        val r = 18f
        val wave = w * 0.02f

        val p = Path().apply {
            moveTo(r, 0f)
            lineTo(w - r, 0f)
            quadraticTo(w, 0f, w, r)

            // rechte Seite leicht gewellt
            quadraticTo(w - wave, h * 0.33f, w, h * 0.5f)
            quadraticTo(w - wave, h * 0.66f, w, h - r)

            quadraticTo(w, h, w - r, h)
            lineTo(r, h)
            quadraticTo(0f, h, 0f, h - r)

            // linke Seite leicht gewellt
            quadraticTo(wave, h * 0.66f, 0f, h * 0.5f)
            quadraticTo(wave, h * 0.33f, 0f, r)

            quadraticTo(0f, 0f, r, 0f)
            close()
        }
        return Outline.Generic(p)
    }
}