package com.example.passwordmanager.ui.components
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PasswordStrengthMeter(password: String) {
    val score = passwordStrengthScore(password)
    Column(modifier = Modifier.fillMaxWidth()) {
        LinearProgressIndicator(progress = score, modifier = Modifier.fillMaxWidth().height(6.dp))
        Spacer(Modifier.height(6.dp))
        Text(passwordStrengthLabel(score))
    }
}

private fun passwordStrengthScore(pwd: String): Float {
    if (pwd.isEmpty()) return 0f
    var score = 0
    if (pwd.length >= 8) score += 2
    if (pwd.length >= 12) score += 1
    if (pwd.any { it.isUpperCase() }) score += 1
    if (pwd.any { it.isLowerCase() }) score += 1
    if (pwd.any { it.isDigit() }) score += 1
    if (pwd.any { "!@#\$%^&*()-_=+[]{};:'\",.<>?/\\|`~".contains(it) }) score += 2
    val max = 8f
    return (score / max).coerceIn(0f, 1f)
}

private fun passwordStrengthLabel(score: Float) = when {
    score < 0.25f -> "Very weak"
    score < 0.5f -> "Weak"
    score < 0.75f -> "Good"
    else -> "Strong"
}
