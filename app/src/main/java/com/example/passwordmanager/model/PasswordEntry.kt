package com.example.passwordmanager.model
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "passwords")
data class PasswordEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountType: String,
    val username: String,
    val encryptedPassword: String,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
