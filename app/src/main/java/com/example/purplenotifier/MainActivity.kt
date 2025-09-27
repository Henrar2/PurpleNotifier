package com.example.purplenotifier

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import com.example.purplenotifier.data.CharacterConfig
import com.example.purplenotifier.data.UserConfig
import com.example.purplenotifier.data.UserConfigRepository
import com.example.purplenotifier.ui.theme.PurpleNotifierTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    companion object {
        private const val MOCK_CHANNEL_ID = "mock_purple_channel"
    }

    private val repository by lazy { UserConfigRepository(context = this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Request notification permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
            }
        }

        // Create notification channel
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                MOCK_CHANNEL_ID,
                "Mock Purple Notifications",
                NotificationManager.IMPORTANCE_HIGH
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        setContent {
            PurpleNotifierTheme {
                MainScreen(
                    repository = repository,
                    onOpenSettings = {
                        startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                    },
                    onSendMockNotification = { sendMockPurpleNotification() }
                )
            }
        }
    }

    private fun sendMockPurpleNotification() {
        val notification = NotificationCompat.Builder(this, MOCK_CHANNEL_ID)
            .setContentTitle("Purple")
            .setContentText("Your character has died")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setAutoCancel(true)
            .build()

        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(12345, notification)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    repository: UserConfigRepository,
    onOpenSettings: () -> Unit,
    onSendMockNotification: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var userConfig by remember { mutableStateOf<UserConfig?>(null) }
    var showAddCharacterDialog by remember { mutableStateOf(false) }
    var characterToEdit by remember { mutableStateOf<CharacterConfig?>(null) }

    // Load user config once
    LaunchedEffect(Unit) {
        userConfig = repository.loadUserConfig()
    }

    fun saveConfig(updated: UserConfig) {
        userConfig = updated
        scope.launch { repository.saveUserConfig(updated) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Top row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Boss Notifier", style = MaterialTheme.typography.titleLarge)
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Default.Settings, contentDescription = "Settings")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = "Characters", style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(8.dp))

        // Character list
        userConfig?.characters?.forEachIndexed { index, character ->
            var showDeleteDialog by remember { mutableStateOf(false) }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .background(
                        Color(0xFFE0E0E0),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable {
                        characterToEdit = character
                        showAddCharacterDialog = true
                    }
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = character.active,
                        onCheckedChange = { checked ->
                            val updatedChars = userConfig?.characters?.toMutableList() ?: mutableListOf()
                            updatedChars[index] = updatedChars[index].copy(active = checked)
                            saveConfig(UserConfig(updatedChars))
                        },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Color(0x996335D8), // custom purple when active
                            uncheckedColor = Color.Gray,      // gray when inactive
                            checkmarkColor = Color.White      // white checkmark
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.Person, contentDescription = "Character Icon")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = character.name)
                }

                IconButton(onClick = { showDeleteDialog = true }) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete Character",
                        tint = Color.Red
                    )
                }
            }

            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text("Delete Character") },
                    text = { Text("Are you sure you want to delete ${character.name}?") },
                    confirmButton = {
                        TextButton(onClick = {
                            val updatedChars = userConfig?.characters
                                ?.toMutableList()
                                ?.apply { removeAt(index) }
                                ?: emptyList()
                            saveConfig(UserConfig(updatedChars))
                            showDeleteDialog = false
                        }) { Text("Yes") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = false }) { Text("No") }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Add Character Box
        Box(
            modifier = Modifier
                .height(100.dp)
                .padding(horizontal = 8.dp, vertical = 8.dp)
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = Color(0xFF6335D8),
                    shape = RoundedCornerShape(16.dp)
                )
                .background(Color(0xFF6335D8), shape = RoundedCornerShape(16.dp))
                .clickable { showAddCharacterDialog = true },
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(25.dp)
                        .background(Color(0x996335D8), shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Character",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Add Character",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White
                )
            }
        }
    }

    // Add/Edit Character Dialog
    if (showAddCharacterDialog) {
        var charName by remember { mutableStateOf(characterToEdit?.name ?: "") }
        var isActive by remember { mutableStateOf(characterToEdit?.active ?: true) }

        AlertDialog(
            onDismissRequest = { showAddCharacterDialog = false },
            title = { Text(if (characterToEdit != null) "Edit Character" else "Add Character") },
            text = {
                Column {
                    TextField(
                        value = charName,
                        onValueChange = { charName = it },
                        label = { Text("Character Name") }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isActive, onCheckedChange = { isActive = it })
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Active")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val updatedChars = userConfig?.characters?.toMutableList() ?: mutableListOf()
                    val newChar = CharacterConfig(charName, isActive)

                    if (characterToEdit != null) {
                        val index = updatedChars.indexOfFirst { it.name == characterToEdit!!.name }
                        if (index != -1) updatedChars[index] = newChar
                    } else {
                        updatedChars.add(newChar)
                    }

                    saveConfig(UserConfig(updatedChars))
                    characterToEdit = null
                    showAddCharacterDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddCharacterDialog = false }) { Text("Cancel") }
            }
        )
    }
}
