package id.cyranote.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import id.cyranote.app.data.NoteColor

@Composable
fun ColorPickerDialog(
    current: NoteColor,
    onDismiss: () -> Unit,
    onConfirm: (NoteColor) -> Unit
) {
    var pending by remember(current) { mutableStateOf(current) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                NoteColor.entries.chunked(2).forEach { rowColors ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        rowColors.forEach { color ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .padding(5.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(color.swatch)
                                    .border(
                                        width = if (pending == color) 3.dp else 1.dp,
                                        color = if (pending == color) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outline
                                        },
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { pending = color }
                            ) {
                                if (color == NoteColor.BLANK) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        drawLine(
                                            color = Color(0xFFB8B8B8),
                                            start = Offset(0f, size.height),
                                            end = Offset(size.width, 0f),
                                            strokeWidth = 2f
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onConfirm(pending) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Konfirmasi")
                }
            }
        }
    }
}
