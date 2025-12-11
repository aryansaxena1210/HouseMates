package com.example.androidexample.features.user.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SettingsScreen(
    onDeleted: () -> Unit = {}
) {
    val vm: SettingsViewModel = viewModel()
    val state by vm.state.collectAsState()
    LaunchedEffect(Unit) { vm.loadUser() }

    var showAccount by remember { mutableStateOf(false) }
    var showAppearance by remember { mutableStateOf(false) }
    var showSecurity by remember { mutableStateOf(false) }

    var isDarkMode by remember { mutableStateOf(false) }

    val purple = MaterialTheme.colorScheme.primary
    val bg = if (isDarkMode) Color(0xFF0E0E14) else Color(0xFFF6F6FA)
    val card = if (isDarkMode) Color(0xFF171727) else Color.White
    val textColor = if (isDarkMode) Color(0xFFF3F2FF) else Color(0xFF0E0E14)
    val subText = if (isDarkMode) Color(0xFFBDBBDE) else Color(0xFF5C5C70)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 18.dp)
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineLarge,
            color = textColor
        )
        Text(
            text = "Manage your account, appearance, and security.",
            style = MaterialTheme.typography.bodyMedium,
            color = subText,
            modifier = Modifier.padding(top = 6.dp)
        )

        Spacer(Modifier.height(14.dp))
        Divider(color = if (isDarkMode) Color(0xFF2A2A45) else Color(0xFFE5E5F3), thickness = 1.dp)
        Spacer(Modifier.height(14.dp))

        SettingsCard(title = "Account", expanded = showAccount, onToggle = { showAccount = !showAccount }, textColor = textColor, bgCard = card) {
            SettingsField("User ID", state.userId?.toString() ?: "", vm::onUserIdChange, isDarkMode)
            SettingsField("Name", state.name, vm::onNameChange, isDarkMode)
            SettingsField("Email", state.email, vm::onEmailChange, isDarkMode)
        }

        Divider(color = if (isDarkMode) Color(0xFF2A2A45) else Color(0xFFE5E5F3), thickness = 1.dp, modifier = Modifier.padding(vertical = 10.dp))

        SettingsCard(title = "Appearance", expanded = showAppearance, onToggle = { showAppearance = !showAppearance }, textColor = textColor, bgCard = card) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Dark mode", style = MaterialTheme.typography.titleMedium, color = textColor)
                    }
                Switch(
                    checked = isDarkMode,
                    onCheckedChange = { isDarkMode = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = purple,
                        checkedTrackColor = purple.copy(alpha = 0.35f)
                    )
                )
            }
        }

        Divider(color = if (isDarkMode) Color(0xFF2A2A45) else Color(0xFFE5E5F3), thickness = 1.dp, modifier = Modifier.padding(vertical = 10.dp))

        SettingsCard(title = "Security", expanded = showSecurity, onToggle = { showSecurity = !showSecurity }, textColor = textColor, bgCard = card) {
            OutlinedTextField(
                value = state.password,
                onValueChange = vm::onPasswordChange,
                label = { Text("New Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors(purple, isDarkMode)
            )
        }

        Spacer(Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ModernButton(
                text = "Save",
                color = purple,
                modifier = Modifier.weight(1f)
            ) { vm.updateUser() }

            ModernButton(
                text = "Cancel",
                color = purple,
                modifier = Modifier.weight(1f)
            ) { vm.loadUser() }
        }

        Spacer(Modifier.height(16.dp))

        ModernOutlineDangerButton(
            text = "Delete Account",
            modifier = Modifier.fillMaxWidth()
        ) { vm.deleteUser(onDeleted) }

        Spacer(Modifier.height(16.dp))

    }
}

@Composable
fun SettingsCard(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    textColor: Color,
    bgCard: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgCard, RoundedCornerShape(18.dp))
            .clickable { onToggle() }
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = textColor, modifier = Modifier.weight(1f))
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = textColor
            )
        }

        AnimatedVisibility(expanded) {
            Column(Modifier.padding(top = 12.dp), content = content)
        }
    }

    Spacer(Modifier.height(12.dp))
}

@Composable
fun SettingsField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    isDarkMode: Boolean
) {
    val purple = MaterialTheme.colorScheme.primary
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        colors = fieldColors(purple, isDarkMode)
    )
    Spacer(Modifier.height(12.dp))
}

@Composable
fun fieldColors(primary: Color, dark: Boolean) =
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = primary,
        unfocusedBorderColor = if (dark) Color(0xFF3A3A5A) else Color(0xFFE0E0F0),
        cursorColor = primary,
        focusedLabelColor = primary,
        unfocusedLabelColor = if (dark) Color(0xFFBDBBDE) else Color(0xFF6A6A82),
        focusedTextColor = if (dark) Color(0xFFF3F2FF) else Color(0xFF0E0E14),
        unfocusedTextColor = if (dark) Color(0xFFF3F2FF) else Color(0xFF0E0E14)
    )

@Composable
fun ModernButton(text: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(46.dp),
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color)
    ) {
        Text(text, color = if (color == Color.White || color == Color(0xFFF0F0F7)) Color(0xFF0E0E14) else Color.White)
    }
}

@Composable
fun ModernOutlineDangerButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(46.dp),
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Red, contentColor = Color.White)
    ) {
        Text(text, color = Color.White)
    }
}
