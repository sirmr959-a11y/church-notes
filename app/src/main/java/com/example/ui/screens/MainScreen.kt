package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.VoiceViewModel
import com.example.ui.components.ChurchNotesHeader
import com.example.ui.components.SacredCrossIcon
import com.example.ui.theme.BibleBlackBackground
import com.example.ui.theme.BibleLeatherBorder
import com.example.ui.theme.BibleLeatherCard
import com.example.ui.theme.BibleLeatherSurface
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldFoil
import com.example.ui.theme.GoldFoilBright
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.WarmBibleTextMuted
import com.example.ui.theme.WarmBibleTextSecondary
import com.example.ui.theme.WarmBibleWhite

@Composable
fun MainScreen(
    viewModel: VoiceViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var showPermissionRationale by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasAudioPermission = isGranted
        if (!isGranted) {
            showPermissionRationale = true
        }
    }

    LaunchedEffect(Unit) {
        if (!hasAudioPermission) {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val selectedTab = viewModel.selectedTab.value
    val vaultCount = viewModel.vaultRecordings.value.size
    val isOnline = viewModel.isOnline.value

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = BibleBlackBackground,
        topBar = {
            // Style 1 (Modern Sacred Minimalist) Top Header Bar
            ChurchNotesHeader(isOnline = isOnline)
        },
        bottomBar = {
            // Notta AI Navigation Bar with Black Leather & Gold Foil
            NavigationBar(
                containerColor = BibleLeatherSurface,
                contentColor = WarmBibleWhite,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { viewModel.setTab(0) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Sermon Studio"
                        )
                    },
                    label = { Text("Sermon Studio", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GoldFoil,
                        selectedTextColor = GoldFoil,
                        unselectedIconColor = WarmBibleTextMuted,
                        unselectedTextColor = WarmBibleTextMuted,
                        indicatorColor = GoldGlow
                    ),
                    modifier = Modifier.testTag("nav_record_tab")
                )

                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { viewModel.setTab(1) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = "Sermon Vault"
                        )
                    },
                    label = {
                        Text(
                            text = if (vaultCount > 0) "Sermon Vault ($vaultCount)" else "Sermon Vault",
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GoldFoil,
                        selectedTextColor = GoldFoil,
                        unselectedIconColor = WarmBibleTextMuted,
                        unselectedTextColor = WarmBibleTextMuted,
                        indicatorColor = GoldGlow
                    ),
                    modifier = Modifier.testTag("nav_vault_tab")
                )
            }
        }
    ) { innerPadding ->
        if (!hasAudioPermission) {
            ChurchNotesPermissionCard(
                onRequestPermission = {
                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        } else {
            when (selectedTab) {
                0 -> StudioScreen(
                    viewModel = viewModel,
                    modifier = Modifier.padding(innerPadding)
                )
                1 -> VaultHistoryScreen(
                    viewModel = viewModel,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }

    if (showPermissionRationale) {
        AlertDialog(
            onDismissRequest = { showPermissionRationale = false },
            containerColor = BibleLeatherCard,
            icon = {
                Icon(
                    imageVector = Icons.Default.MicOff,
                    contentDescription = null,
                    tint = GoldFoil,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text("Microphone Permission", color = WarmBibleWhite, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "Church Notes requires microphone permission to capture sermon audio and provide verbatim multilingual transcription and reflections with Gemini AI.",
                    color = WarmBibleTextSecondary,
                    fontSize = 13.5.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPermissionRationale = false
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldFoil,
                        contentColor = BibleLeatherSurface
                    )
                ) {
                    Text("Grant Permission", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionRationale = false }) {
                    Text("Dismiss", color = WarmBibleTextSecondary)
                }
            }
        )
    }
}

@Composable
fun ChurchNotesPermissionCard(
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(BibleBlackBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(BibleLeatherSurface)
                .border(1.5.dp, GoldBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            SacredCrossIcon(size = 36.dp)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Microphone Access Required",
            color = WarmBibleWhite,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "To record sermons and generate multilingual transcripts and biblical reflections, Church Notes requires access to your microphone. All recordings are securely preserved on your device.",
            color = WarmBibleTextSecondary,
            fontSize = 13.5.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onRequestPermission,
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GoldFoil,
                contentColor = BibleLeatherSurface
            ),
            modifier = Modifier.height(50.dp)
        ) {
            Icon(imageVector = Icons.Default.Mic, contentDescription = null, tint = BibleLeatherSurface)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Enable Microphone", fontWeight = FontWeight.Bold, color = BibleLeatherSurface)
        }
    }
}
