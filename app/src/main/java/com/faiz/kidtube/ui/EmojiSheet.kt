package com.faiz.kidtube.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.faiz.kidtube.ui.components.BouncyButton

/**
 * Bottom sheet komentar — TANPA input teks, TANPA koneksi.
 * Anak hanya memilih reaksi emoji lucu. Pilihan tersimpan lokal
 * per video (DataStore) dan tampil sebagai badge di tombol komentar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmojiSheet(
    selectedEmoji: String?,
    onEmojiSelected: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val emojis = listOf(
        "😍", "🥰", "😂", "🤩", "😮", "👍",
        "❤️", "⭐", "🎈", "🦄", "🐶", "🐱",
        "🍕", "🍦", "🚀", "🌈", "🎉", "👏",
    )
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Bagaimana videonya? 😊",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Tap satu emoji lucu!",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(6),
                contentPadding = PaddingValues(bottom = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(emojis) { emoji ->
                    BouncyButton(
                        onClick = {
                            onEmojiSelected(emoji)
                            onDismiss()
                        },
                        contentDescription = "Reaksi $emoji"
                    ) {
                        Text(
                            text = emoji,
                            fontSize = if (emoji == selectedEmoji) 38.sp else 32.sp
                        )
                    }
                }
            }
        }
    }
}
