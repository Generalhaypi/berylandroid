package com.beryl.esg.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.beryl.berylandroid.ui.theme.BerylDarkBorder
import com.beryl.berylandroid.ui.theme.BerylDarkSurface
import com.beryl.berylandroid.ui.theme.BerylDarkText
import com.beryl.berylandroid.ui.theme.BerylGreen

@Composable
fun ESGMetricCard(title: String, value: String, subtitle: String) {
    val isDark = isSystemInDarkTheme()
    val cardBackground = if (isDark) BerylDarkSurface else MaterialTheme.colorScheme.surface
    val titleColor = if (isDark) BerylDarkText else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
    val valueColor = if (isDark) BerylDarkText else MaterialTheme.colorScheme.onBackground
    val subtitleColor = if (isDark) BerylDarkText else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackground),
        elevation = CardDefaults.cardElevation(if (isDark) 8.dp else 4.dp),
        border = if (isDark) BorderStroke(1.dp, BerylDarkBorder) else null
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontSize = 14.sp, color = titleColor)
            Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = valueColor)
            Text(subtitle, fontSize = 12.sp, color = subtitleColor)
        }
    }
}

@Composable
fun AOQMessageCard(message: String) {
    val isDark = isSystemInDarkTheme()
    val cardBackground = if (isDark) BerylDarkSurface else MaterialTheme.colorScheme.surface
    val textColor = if (isDark) BerylDarkText else MaterialTheme.colorScheme.onBackground
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackground),
        elevation = CardDefaults.cardElevation(if (isDark) 8.dp else 4.dp),
        border = if (isDark) BorderStroke(1.dp, BerylDarkBorder) else null
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(16.dp),
            color = textColor,
            fontSize = 14.sp
        )
    }
}
