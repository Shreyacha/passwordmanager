package com.example.passwordmanager.viewmodel
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.passwordmanager.data.AppDatabase
import com.example.passwordmanager.model.PasswordEntry
import com.example.passwordmanager.repository.PasswordRepository
import com.example.passwordmanager.security.CryptoManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UiPasswordItem(
    val id: Long,
    val accountType: String,
    val username: String,
    val encryptedPassword: String,
    val createdAt: Long
)

class PasswordViewModel(application: Application) : AndroidViewModel(application) {
    private val repo: PasswordRepository

    init {
        val db = AppDatabase.getInstance(application)
        repo = PasswordRepository(db.passwordDao())
        CryptoManager.ensureKey()
    }

    val allPasswords = repo.getAll()
        .map { list -> list.map { UiPasswordItem(it.id, it.accountType, it.username, it.encryptedPassword, it.createdAt) } }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun addPassword(accountType: String, username: String, plainPassword: String, notes: String?, onDone: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val encrypted = CryptoManager.encrypt(plainPassword)
            val entry = PasswordEntry(accountType = accountType, username = username, encryptedPassword = encrypted, notes = notes)
            val id = repo.insert(entry)
            onDone(id)
        }
    }

    fun updatePassword(id: Long, accountType: String, username: String, plainPassword: String, notes: String? = null, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val encrypted = CryptoManager.encrypt(plainPassword)
            val entry = PasswordEntry(id = id, accountType = accountType, username = username, encryptedPassword = encrypted, notes = notes)
            repo.update(entry)
            onDone()
        }
    }

    fun deletePassword(id: Long, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val item = repo.getById(id)
            if (item != null) repo.delete(item)
            onDone()
        }
    }

    suspend fun decryptPassword(encrypted: String): String = CryptoManager.decrypt(encrypted)
}
