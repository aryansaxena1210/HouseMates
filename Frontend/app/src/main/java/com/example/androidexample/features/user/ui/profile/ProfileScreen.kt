package com.example.androidexample.features.user.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.androidexample.core.ui.theme.HMColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale


@Composable
fun ProfileScreen(
    userName: String,
    onSettingsClick: () -> Unit
) {
    val today = LocalDate.now()
    val dateStr = today.format(
        DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy", Locale.getDefault())
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Hello, $userName",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = HMColors.Dark.Text900,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = HMColors.Dark.Text900
                    )
                )
            }

            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = HMColors.Dark.Text900
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        DashboardCard(title = "Events", subtitle = "Your upcoming events")
        Spacer(Modifier.height(12.dp))
        DashboardCard(title = "Tasks", subtitle = "What’s on your list?")
        Spacer(Modifier.height(12.dp))
        DashboardCard(title = "Messages", subtitle = "Recent conversations")
    }
}

@Composable
private fun DashboardCard(
    title: String,
    subtitle: String
) {
    Surface(
        color = HMColors.Dark.Bg100,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 2.dp,
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 88.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = HMColors.Dark.Text900,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = HMColors.Dark.Text900
                )
            )
        }
    }
}