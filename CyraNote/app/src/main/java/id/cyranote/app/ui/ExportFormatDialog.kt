package id.cyranote.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun ExportFormatDialog(
    onDismiss: () -> Unit,
    onSelect: (Boolean) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Export catatan") },
        text = {
            Column {
                TextButton(
                    onClick = { onSelect(false) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Teks bebas (allfiles*)", modifier = Modifier.fillMaxWidth())
                }
                TextButton(
                    onClick = { onSelect(true) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Markdown (.md)", modifier = Modifier.fillMaxWidth())
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
