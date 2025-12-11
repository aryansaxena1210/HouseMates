package com.example.androidexample.features.members.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.androidexample.core.network.RetrofitInstance
import com.example.androidexample.core.ui.theme.HMColors
import com.example.androidexample.features.tasks.data.net.TaskApi
import com.example.androidexample.features.tasks.data.net.TaskDto
import com.example.androidexample.features.user.api.UserApi
import com.example.androidexample.features.user.dto.UserDto
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.TextFieldDefaults
import com.example.androidexample.features.user.dto.UserUpdateRequest
import com.example.androidexample.features.user.UserSession

data class MemberDetailState(
    val loading: Boolean = true,
    val user: UserDto? = null,
    val tasksPreview: List<TaskDto> = emptyList(),
    val error: String? = null
)

@Composable
fun MemberDetailScreen(
    memberId: Long,
    onBack: () -> Unit,
    onOpenTasks: (Long) -> Unit,
    bottomNavPadding: Dp = 0.dp,
    onRoleChanged: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf(MemberDetailState()) }

    // simple data load (no VM for now)
    LaunchedEffect(memberId) {
        val retrofit = RetrofitInstance.getInstance()
        val userApi = retrofit.create(UserApi::class.java)
        val taskApi = retrofit.create(TaskApi::class.java)

        state = state.copy(loading = true, error = null)
        runCatching {
            val users = userApi.getUsers()
            val user = users.firstOrNull { it.id == memberId }

            val tasks = taskApi.getForUser(memberId).take(3) // preview: up to 3

            Pair(user, tasks)
        }.onSuccess { (user, tasks) ->
            state = MemberDetailState(
                loading = false,
                user = user,
                tasksPreview = tasks,
                error = null
            )
        }.onFailure { t ->
            state = MemberDetailState(
                loading = false,
                user = null,
                tasksPreview = emptyList(),
                error = t.message ?: "Failed to load member"
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        // gradient background
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF1B0E37),
                            HMColors.Dark.Background
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(
                    top = 12.dp,
                    bottom = 12.dp + bottomNavPadding + 24.dp
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TopBar(onBack = onBack)

            when {
                state.loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                state.error != null -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(state.error!!, color = HMColors.Dark.Text50)
                    }
                }
                else -> {
                    val user = state.user
                    HeaderSection(user = user)

                    Spacer(Modifier.height(8.dp))

                    TasksWidget(
                        tasks = state.tasksPreview,
                        onOpenTasks = { onOpenTasks(memberId) }
                    )

                    GradesWidgetPlaceholder()
                    PaymentsWidget(
                        user = user,
                        onUpdate = { updatedUser ->
                            scope.launch {
                                val userApi = RetrofitInstance.getInstance().create(UserApi::class.java)
                                try {
                                    val resp = userApi.updateUser(
                                        updatedUser.id ?: return@launch,
                                        UserUpdateRequest(
                                            paymentAmount = updatedUser.paymentAmount,
                                            paymentDueDate = updatedUser.paymentDueDate,
                                            paymentDone = updatedUser.paymentDone
                                        )
                                    )
                                    if (resp.isSuccessful) {
                                        state = state.copy(user = resp.body() ?: updatedUser)
                                    } else {
                                        state = state.copy(error = "Failed to update payment (${resp.code()})")
                                    }
                                } catch (t: Throwable) {
                                    state = state.copy(error = t.message ?: "Failed to update payment")
                                }
                            }
                        }
                    )


                    EditUserSection(
                        user = user,
                        onUpdate = { selectedUiRole ->
                            val memberUser = state.user ?: return@EditUserSection
                            val currentUserId = UserSession.userId
                            val currentBackendRole = (UserSession.role.value ?: "MEMBER").uppercase()

                            // UI → backend mapping
                            val targetBackendRole = when (selectedUiRole) {
                                "PRESIDENT" -> "OWNER"
                                "ADMIN"     -> "ADMIN"
                                else        -> "MEMBER"
                            }

                            val isCurrentOwner =
                                currentBackendRole == "OWNER" || currentBackendRole == "PRESIDENT"
                            val isPromotingToPresident = targetBackendRole == "OWNER"
                            val isDifferentUser =
                                memberUser.id != null && currentUserId != null && memberUser.id != currentUserId

                            // Extra safety: only president can promote someone to president
                            if (!isCurrentOwner && isPromotingToPresident) {
                                state = state.copy(
                                    error = "Only the president can promote another member to president."
                                )
                                return@EditUserSection
                            }

                            // true when OWNER is giving presidency to someone else
                            val shouldTransferPresidency =
                                isCurrentOwner && isPromotingToPresident && isDifferentUser

                            scope.launch {
                                val retrofit = RetrofitInstance.getInstance()
                                val userApi = retrofit.create(UserApi::class.java)

                                state = state.copy(error = null, loading = true)

                                try {
                                    // 1) update target member
                                    val targetResp = userApi.updateUser(
                                        memberUser.id ?: return@launch,
                                        UserUpdateRequest(role = targetBackendRole)
                                    )

                                    if (!targetResp.isSuccessful) {
                                        state = state.copy(
                                            loading = false,
                                            error = "Failed to update role (${targetResp.code()})"
                                        )
                                        return@launch
                                    }

                                    val updatedMember = targetResp.body() ?: memberUser

                                    // 2) presidency transfer → demote current
                                    if (shouldTransferPresidency && currentUserId != null) {
                                        val demoteResp = userApi.updateUser(
                                            currentUserId,
                                            UserUpdateRequest(role = "ADMIN")
                                        )

                                        if (!demoteResp.isSuccessful) {
                                            state = state.copy(
                                                loading = false,
                                                user = updatedMember,
                                                error = "New president set, but failed to demote current president (${demoteResp.code()})"
                                            )
                                            return@launch
                                        }

                                        UserSession.setRoleString("ADMIN")
                                    }

                                    // 3) if editing yourself, update session role
                                    if (currentUserId != null && memberUser.id == currentUserId) {
                                        UserSession.setRoleString(targetBackendRole)
                                    }

                                    // 4) update detail screen + notify list
                                    state = state.copy(
                                        loading = false,
                                        user = updatedMember
                                    )

                                    onRoleChanged()  // <- THIS is what makes MembersScreen refresh

                                } catch (t: Throwable) {
                                    state = state.copy(
                                        loading = false,
                                        error = t.message ?: "Failed to update role"
                                    )
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = HMColors.Dark.Bg100.copy(alpha = 0.9f),
            tonalElevation = 0.dp,
            shadowElevation = 8.dp
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = HMColors.Dark.Text950
                )
            }
        }
    }
}

@Composable
private fun HeaderSection(user: UserDto?) {
    val backendRole = (user?.role ?: "MEMBER").uppercase()
    val uiRole = when (backendRole) {
        "OWNER", "PRESIDENT" -> "PRESIDENT"
        "ADMIN", "MANAGER"   -> "ADMIN"
        else                 -> "MEMBER"
    }
    val isPrivileged = uiRole == "PRESIDENT" || uiRole == "ADMIN"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = HMColors.Dark.Bg100.copy(alpha = 0.9f),
            tonalElevation = 0.dp,
            shadowElevation = 8.dp,
            modifier = Modifier.size(96.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "Avatar",
                    tint = HMColors.Dark.Text900
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = user?.name ?: "Unknown member",
            style = MaterialTheme.typography.headlineSmall.copy(
                color = HMColors.Dark.Text950,
                fontWeight = FontWeight.Bold
            )
        )

//        val backendRole = (user?.role ?: "MEMBER").uppercase()
//        val uiRole = when (backendRole) {
//            "PRESIDENT" -> "PRESIDENT"
//            "MANAGER"   -> "ADMIN"   // backend MANAGER → UI ADMIN
//            else        -> "MEMBER"
//        }
        //val isPrivileged = uiRole == "PRESIDENT" || uiRole == "ADMIN"

        if (isPrivileged) {
            Surface(
                color = HMColors.Dark.Primary500,
                shape = MaterialTheme.shapes.large
            ) {
                Text(
                    text = uiRole,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = HMColors.Dark.Text50,
                        fontWeight = FontWeight.SemiBold
                    ),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    maxLines = 1
                )
            }
        } else {
            Text(
                text = uiRole,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = HMColors.Dark.Text900
                ),
                maxLines = 1
            )
        }

        // Placeholder "member since"
        Text(
            text = "Member since —",
            style = MaterialTheme.typography.bodySmall.copy(
                color = HMColors.Dark.Text950
            ),
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun TasksWidget(
    tasks: List<TaskDto>,
    onOpenTasks: () -> Unit
) {
    Surface(
        color = HMColors.Dark.Bg200.copy(alpha = 0.9f),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Tasks",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = HMColors.Dark.Text950,
                        fontWeight = FontWeight.SemiBold
                    ),
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onOpenTasks) {
                    Text("View all", color = HMColors.Dark.Primary500)
                }
            }

            if (tasks.isEmpty()) {
                Text(
                    "No tasks assigned",
                    color = HMColors.Dark.Text900,
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                val formatter = DateTimeFormatter.ISO_LOCAL_DATE
                tasks.forEach { t ->
                    val due = t.dueDate ?: ""
                    val status = if (t.complete == true) "Completed" else "Open"
                    Text(
                        "• ${t.taskName ?: "(Unnamed)"}  ·  $status${if (due.isNotBlank()) " · $due" else ""}",
                        color = HMColors.Dark.Text900,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                val extra = tasks.size

            }
        }
    }
}

@Composable
private fun GradesWidgetPlaceholder() {
    Surface(
        color = HMColors.Dark.Bg200.copy(alpha = 0.9f),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                "Grades",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = HMColors.Dark.Text950,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Text(
                "Grade tracking coming soon.",
                color = HMColors.Dark.Text900,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaymentsWidget(
    user: UserDto?,
    onUpdate: (UserDto) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    var amount by remember { mutableStateOf(user?.paymentAmount?.toString() ?: "") }
    var dueDate by remember { mutableStateOf(user?.paymentDueDate ?: "") }
    var done by remember { mutableStateOf(user?.paymentDone ?: false) }


    val backendRole = user?.role?.uppercase()
    val isAdmin = backendRole == "PRESIDENT"
            || backendRole == "MANAGER"
            || backendRole == "ADMIN"
            || backendRole == "OWNER"

    val fieldColors = TextFieldDefaults.colors(
        focusedTextColor = HMColors.Dark.Text950,
        unfocusedTextColor = HMColors.Dark.Text950,
        disabledTextColor = HMColors.Dark.Text950,
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        disabledContainerColor = Color.Transparent,
        focusedIndicatorColor = HMColors.Dark.Primary500,
        unfocusedIndicatorColor = HMColors.Dark.Text300,
        cursorColor = HMColors.Dark.Primary500
    )

    Surface(
        color = HMColors.Dark.Bg200.copy(alpha = 0.9f),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Column(
            Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            // ---- Header ----
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Payments",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = HMColors.Dark.Text950,
                        fontWeight = FontWeight.SemiBold
                    ),
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand",
                    tint = HMColors.Dark.Text950
                )
            }

            // ---- Expanded content ----
            if (expanded) {

                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },   // <— FIXED: always allow typing
                    label = { Text("Amount", color = HMColors.Dark.Text950) },
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = !isAdmin,
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },  // <— FIXED: always allow typing
                    label = { Text("Due Date (YYYY-MM-DD)", color = HMColors.Dark.Text950) },
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = !isAdmin,
                    colors = fieldColors
                )


                if (isAdmin) {
                    Button(
                        onClick = {
                            val updatedUser = user?.copy(
                                paymentAmount = amount.toDoubleOrNull(),
                                paymentDueDate = dueDate,
                                paymentDone = done
                            ) ?: return@Button

                            onUpdate(updatedUser)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HMColors.Dark.Primary500
                        ),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Done", color = HMColors.Dark.Text950)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditUserSection(
    user: UserDto?,
    onUpdate: (selectedUiRole: String) -> Unit
) {
    val currentBackendRole = (UserSession.role.value ?: "MEMBER").uppercase()
    val currentUiRole = when (currentBackendRole) {
        "OWNER", "PRESIDENT" -> "PRESIDENT"
        "ADMIN", "MANAGER"   -> "ADMIN"
        else                 -> "MEMBER"
    }

    var role by remember(user?.id) {
        mutableStateOf(
            (user?.role ?: "MEMBER").uppercase().let {
                when (it) {
                    "OWNER", "PRESIDENT" -> "PRESIDENT"
                    "ADMIN", "MANAGER"   -> "ADMIN"
                    else                 -> "MEMBER"
                }
            }
        )
    }
    var expanded by remember { mutableStateOf(false) }

    // Allowed roles depending on who is editing
    val roles = remember(currentUiRole) {
        when (currentUiRole) {
            "PRESIDENT" -> listOf("PRESIDENT", "ADMIN", "MEMBER")
            "ADMIN"     -> listOf("ADMIN", "MEMBER")
            else        -> emptyList() // members cannot edit roles
        }
    }

    Surface(
        color = HMColors.Dark.Bg200.copy(alpha = 0.9f),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "Edit member role",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = HMColors.Dark.Text950,
                    fontWeight = FontWeight.SemiBold
                )
            )

            if (roles.isEmpty()) {
                Text(
                    "You don't have permission to edit roles.",
                    color = HMColors.Dark.Text900,
                    style = MaterialTheme.typography.bodySmall
                )
                return@Surface
            }

            // Role dropdown
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = role,
                    onValueChange = { },
                    readOnly = true,
                    label = { Text("Role", color = HMColors.Dark.Text950) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = HMColors.Dark.Text950,
                        unfocusedTextColor = HMColors.Dark.Text950,
                        disabledTextColor = HMColors.Dark.Text950,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = HMColors.Dark.Primary500,
                        unfocusedIndicatorColor = HMColors.Dark.Text300,
                        cursorColor = HMColors.Dark.Primary500
                    )
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    roles.forEach { r ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    r,
                                    color = HMColors.Dark.Text50
                                )
                            },
                            onClick = {
                                role = r
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = { onUpdate(role) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = HMColors.Dark.Primary500
                ),
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Update role", color = HMColors.Dark.Text950)
            }
        }
    }
}