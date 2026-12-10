package com.faiz.kidtube.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.faiz.kidtube.ui.theme.KidBlue
import com.faiz.kidtube.ui.theme.KidPink
import com.faiz.kidtube.ui.theme.KidPurple
import com.faiz.kidtube.ui.theme.KidYellow

/**
 * Layar ramah anak saat folder kosong — petunjuk untuk ORANG TUA.
 * Tidak ada video = tidak ada error menakutkan, hanya langkah jelas.
 */
@Composable
fun EmptyStateScreen(
    defaultFolderPath: String,
    safChosen: Boolean,
    onPickFolder: () -> Unit,
    onRescan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(KidPurple)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "🎬", fontSize = 72.sp)
            Text(
                text = "Belum Ada Video!",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Minta tolong Ayah / Bunda ya, untuk isi video dulu! 💛",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(20.dp))

            // Kartu petunjuk orang tua
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(20.dp))
                    .padding(18.dp)
            ) {
                Text(
                    text = "👨‍👩‍👧 Untuk Orang Tua",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = KidPurple
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Cara 1 — Paling mudah:\n" +
                        "Tap tombol kuning di bawah, pilih folder video di HP, lalu tap \"Izinkan\".",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Cara 2 — Copy manual:\n" +
                        "Copy file .mp4 / .mkv / .webm / .3gp ke folder ini, lalu tap \"Cek Lagi\":",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = defaultFolderPath,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = KidBlue
                )
                if (safChosen) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Folder pilihan sudah tersimpan — tapi di dalamnya belum ada video yang didukung.",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onPickFolder,
                colors = ButtonDefaults.buttonColors(containerColor = KidYellow),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            ) {
                // Ikon tombol pakai vector (aturan ui-ux-pro-max: jangan
                // pakai emoji sebagai ikon struktural); emoji tetap ada
                // di teks konten yang sifatnya dekorasi anak-anak.
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.FolderOpen,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = "Pilih Folder Video",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.Black
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onRescan,
                colors = ButtonDefaults.buttonColors(containerColor = KidPink),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Cek Lagi",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
