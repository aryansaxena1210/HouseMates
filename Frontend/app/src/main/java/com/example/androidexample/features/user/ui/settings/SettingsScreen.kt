package com.example.androidexample.features.user.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.graphics.SolidColor

@Composable
fun SettingsScreen(
    // isDarkMode: MutableState<Boolean>,
    onDeleted: () -> Unit = {}
) {
    val vm: SettingsViewModel = viewModel()
    val state by vm.state.collectAsState()

    LaunchedEffect(Unit) { vm.loadUser() }

    var showAccount by remember { mutableStateOf(false) }
    var showAppearance by remember { mutableStateOf(false) }
    var showSecurity by remember { mutableStateOf(false) }

    val purple = MaterialTheme.colorScheme.primary
    val bgCard = Color(0xFFF3F3F3)
    val textColor = Color.Black

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineLarge,
            color = textColor
        )

        Spacer(Modifier.height(24.dp))

        SettingsCard(title = "Account", expanded = showAccount, onToggle = {
            showAccount = !showAccount
        }, textColor = textColor, bgCard = bgCard) {

            SettingsField("User ID", state.userId?.toString() ?: "", vm::onUserIdChange)
            SettingsField("Name", state.name, vm::onNameChange)
            SettingsField("Email", state.email, vm::onEmailChange)
        }

        SettingsCard(title = "Appearance", expanded = showAppearance, onToggle = {
            showAppearance = !showAppearance
        }, textColor = textColor, bgCard = bgCard) {


            Text("light/dark mode to be imple", color = textColor)
        }

        SettingsCard(title = "Security", expanded = showSecurity, onToggle = {
            showSecurity = !showSecurity
        }, textColor = textColor, bgCard = bgCard) {

        OutlinedTextField(
            value = state.password,
            onValueChange = vm::onPasswordChange,
            label = { Text("New Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors(purple)
            )
        }

        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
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

        Spacer(Modifier.height(36.dp))

        ModernOutlineDangerButton(
            text = "Delete Account",
            modifier = Modifier.fillMaxWidth()
        ) { vm.deleteUser(onDeleted) }

        Spacer(Modifier.height(20.dp))

        state.message?.let {
            Text(it, color = purple)
        }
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
            .padding(18.dp)
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            color = textColor
        )

        AnimatedVisibility(expanded) {
            Column(Modifier.padding(top = 16.dp), content = content)
            }
            }

    Spacer(Modifier.height(18.dp))
}

@Composable
fun SettingsField(
    label: String,
    value: String,
    onChange: (String) -> Unit
) {
    val purple = MaterialTheme.colorScheme.primary
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        colors = fieldColors(purple)
    )
    Spacer(Modifier.height(14.dp))
}

@Composable
fun fieldColors(primary: Color) =
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = primary,
        unfocusedBorderColor = Color.Black.copy(alpha = 0.4f),
        cursorColor = primary,
        focusedLabelColor = primary,
        unfocusedLabelColor = Color.DarkGray,
        focusedTextColor = Color.Black,
        unfocusedTextColor = Color.Black
    )

@Composable
fun ModernButton(text: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color)
    ) {
        Text(text, color = Color.White)
    }
}

@Composable
fun ModernOutlineDangerButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
            OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
        border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp, brush = SolidColor(Color.Red))
            ) {
        Text(text)
            }
        }
