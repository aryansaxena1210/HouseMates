package com.example.androidexample.features.members.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.androidexample.core.ui.theme.HMColors
import com.example.androidexample.features.members.viewmodel.MemberTasksViewModel
import com.example.androidexample.features.tasks.ui.components.AdminTaskCard
import com.example.androidexample.features.members.viewmodel.MemberTasksViewModelFactory

@Composable
fun MemberTasksScreen(
    memberId: Long,
    onBack: () -> Unit
) {
    val vm: MemberTasksViewModel = viewModel(
        factory = MemberTasksViewModelFactory(memberId)
    )
    val ui = vm.state.value

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // background
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF261547),
                            HMColors.Dark.Background
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top row: back + title
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = HMColors.Dark.Text50)
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    "Tasks",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = HMColors.Dark.Text50
                    )
                )
            }

            // User header (avatar + name)
            val user = ui.user
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = HMColors.Dark.Bg100,
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "Avatar",
                            tint = HMColors.Dark.Text900
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = user?.name ?: "Unknown member",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = HMColors.Dark.Text50
                        )
                    )
                    Text(
                        text = (user?.role ?: "MEMBER").uppercase(),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = HMColors.Dark.Text200
                        )
                    )
                }
            }

            if (ui.loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (ui.error != null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(ui.error!!, color = HMColors.Dark.Text50)
                }
            } else {
                if (ui.tasks.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            "No tasks assigned",
                            color = HMColors.Dark.Text300
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 120.dp)
                    ) {
                        items(ui.tasks, key = { it.id }) { t ->
                            AdminTaskCard(
                                task = t,
                                onDelete = { vm.delete(t.id) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}