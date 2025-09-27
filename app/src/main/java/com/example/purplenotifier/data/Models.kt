package com.example.purplenotifier.data

import kotlinx.serialization.Serializable

@Serializable
data class CharacterConfig(
    val name: String,
    val active: Boolean = true
)

@Serializable
data class UserConfig(
    val characters: List<CharacterConfig> = emptyList()
)
