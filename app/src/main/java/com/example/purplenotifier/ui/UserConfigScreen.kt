package com.example.purplenotifier.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.purplenotifier.data.CharacterConfig
import com.example.purplenotifier.data.UserConfig
import com.example.purplenotifier.data.UserConfigRepository
import kotlinx.coroutines.launch

@Composable
fun UserConfigScreen(
    repository: UserConfigRepository,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()

    // UI state
    var characters by remember { mutableStateOf(listOf<CharacterConfig>()) }

    // Load saved config once
    LaunchedEffect(Unit) {
        val savedConfig = repository.loadUserConfig()
        characters = savedConfig.characters
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "Characters",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Character list
        characters.forEachIndexed { index, character ->
            CharacterRow(
                character = character,
                onNameChange = { newName ->
                    characters = characters.toMutableList().also {
                        it[index] = it[index].copy(name = newName)
                    }
                },
                onDelete = {
                    characters = characters.toMutableList().also {
                        it.removeAt(index)
                    }
                }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Add new character
        Button(
            onClick = {
                characters = characters + CharacterConfig("")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Character")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Save button
        Button(
            onClick = {
                val config = UserConfig(characters = characters)
                scope.launch {
                    repository.saveUserConfig(config)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save")
        }
    }
}

@Composable
fun CharacterRow(
    character: CharacterConfig,
    onNameChange: (String) -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextField(
            value = character.name,
            onValueChange = onNameChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text("Character Name") },
            singleLine = true,
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done)
        )
        IconButton(onClick = { onDelete() }) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete Character"
            )
        }
    }
}
