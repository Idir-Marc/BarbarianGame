package arias.devnomadenatif.barbariangame.ui.screens.home

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import arias.devnomadenatif.barbariangame.R
import arias.devnomadenatif.barbariangame.ui.screens.misc.AvatarGridSelector

@Composable
fun CreateBarbarianDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, avatarId: Int) -> Unit,
    context: Context
) {
    var name by remember { mutableStateOf("") }
    var selectedAvatarId by remember { mutableStateOf<Int?>(null) }
    var error by remember { mutableStateOf<Int?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.create_barbarian)) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        error = null
                    },
                    label = { Text(stringResource(R.string.barbarian_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(stringResource(R.string.choose_avatar))

                Spacer(modifier = Modifier.height(8.dp))

                 AvatarGridSelector(
                    context = context,
                    selectedAvatarId = selectedAvatarId,
                    onAvatarSelected = { selectedAvatarId = it; error = null }
                 )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    stringResource(R.string.create_avatar_warning),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )

                error?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(stringResource(it), color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                when {
                    name.isBlank() ->
                        error = R.string.error_blank_name

                    selectedAvatarId == null ->
                        error = R.string.error_choose_avatar

                    else ->
                        onConfirm(name, selectedAvatarId!!)
                }
            }) {
                Text(stringResource(R.string.button_create))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.button_cancel))
            }
        }
    )
}
