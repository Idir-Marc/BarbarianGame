package arias.devnomadenatif.barbariangame.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CreateBarbarianDialog(
    availableAvatarIds: List<Int>,
    onDismiss: () -> Unit,
    onConfirm: (name: String, avatarId: Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedAvatarId by remember { mutableStateOf<Int?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Créer un barbare") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        error = null
                    },
                    label = { Text("Nom du barbare") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text("Choisir un avatar")

                Spacer(modifier = Modifier.height(8.dp))

                // Avatar selector (simple version)
                Row {
                    availableAvatarIds.forEach { id ->
                        FilterChip(
                            selected = selectedAvatarId == id,
                            onClick = {
                                selectedAvatarId = id
                                error = null
                            },
                            label = { Text("Avatar $id") },
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    " ATTENTION : Créer un nouveau barbare supprimera l'ancien !",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )

                error?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                when {
                    name.isBlank() ->
                        error = "Le nom est requis"

                    selectedAvatarId == null ->
                        error = "Veuillez choisir un avatar"

                    else ->
                        onConfirm(name, selectedAvatarId!!)
                }
            }) {
                Text("Créer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}
