package arias.devnomadenatif.barbariangame.ui.screens.misc

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import coil3.compose.rememberAsyncImagePainter
import java.io.File
import arias.devnomadenatif.barbariangame.R

@Composable
fun AvatarGridSelector(
    context: Context,
    selectedAvatarId: Int?,
    onAvatarSelected: (Int) -> Unit
) {
    // Conteneur scrollable verticalement
    Column(
        modifier = Modifier
            .heightIn(max = 400.dp) // hauteur max pour dialog
            .verticalScroll(rememberScrollState())
            .padding(8.dp)
    ) {}
    LazyVerticalGrid(
        columns = GridCells.Fixed(4), // 4 avatars par ligne
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {

        val cacheDir = context.cacheDir
        val avatarFiles = cacheDir.listFiles { file ->
            file.name.startsWith("avatar_") && file.name.endsWith(".png")
        } ?: arrayOf()

        val availableAvatarIds = avatarFiles.mapNotNull { file ->
            val name = file.name.removePrefix("avatar_").removeSuffix(".png")
            name.toIntOrNull()
        }.sorted()

        items(availableAvatarIds) { id ->
            val avatarFile = File(context.cacheDir, "avatar_$id.png")
            val painter = if (avatarFile.exists()) {
                rememberAsyncImagePainter(avatarFile)
            } else {
                painterResource(id = R.drawable.avatar_default_background)
            }

            Image(
                painter = painter,
                contentDescription = "Avatar $id",
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .border(
                        width = if (selectedAvatarId == id) 3.dp else 1.dp,
                        color = if (selectedAvatarId == id) MaterialTheme.colorScheme.primary else Color.Gray,
                        shape = CircleShape
                    )
                    .clickable { onAvatarSelected(id) }
            )
        }
    }
}

