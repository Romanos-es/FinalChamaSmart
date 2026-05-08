package com.rom.chamaup.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rom.chamaup.data.local.entity.User
import com.rom.chamaup.ui.theme.ChamaUpTheme
import com.rom.chamaup.viewmodel.AuthViewModel
import com.rom.chamaup.viewmodel.ChamaViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    authViewModel: AuthViewModel,
    chamaViewModel: ChamaViewModel,
    onNavigateBack: () -> Unit = {}
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val totalPaid by chamaViewModel.totalPaid.collectAsState()
    val totalUnpaid by chamaViewModel.totalUnpaid.collectAsState()
    val memberCount by chamaViewModel.memberCount.collectAsState()

    AnalyticsContent(
        currentUser = currentUser,
        totalPaid = totalPaid ?: 0.0,
        totalUnpaid = totalUnpaid ?: 0.0,
        memberCount = memberCount,
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsContent(
    currentUser: User?,
    totalPaid: Double,
    totalUnpaid: Double,
    memberCount: Int,
    onNavigateBack: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "Admin Insights", 
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        if (currentUser?.role != "ADMIN") {
            AccessDeniedScreen(Modifier.padding(padding))
        } else {
            val total = totalPaid + totalUnpaid

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Summary Cards Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        SummaryCard(
                            modifier = Modifier.weight(1f),
                            title = "Total Members",
                            value = memberCount.toString(),
                            icon = Icons.Default.TrendingUp,
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                        SummaryCard(
                            modifier = Modifier.weight(1f),
                            title = "Efficiency",
                            value = "${if (total > 0) (totalPaid * 100 / total).toInt() else 0}%",
                            icon = Icons.Default.Insights,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    }
                }

                item {
                    Text(
                        text = "Contribution Statistics",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                item {
                    AnalyticsChartCard(paid = totalPaid, unpaid = totalUnpaid, total = total)
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Text(
                                "Financial Breakdown",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            
                            AnalyticsRow(
                                "Total Collected", 
                                "Ksh ${String.format(Locale.getDefault(), "%,.0f", totalPaid)}", 
                                MaterialTheme.colorScheme.primary
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 0.5.dp)
                            
                            AnalyticsRow(
                                "Pending Collections", 
                                "Ksh ${String.format(Locale.getDefault(), "%,.0f", totalUnpaid)}", 
                                MaterialTheme.colorScheme.error
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 0.5.dp)
                            
                            AnalyticsRow(
                                "Expected Total", 
                                "Ksh ${String.format(Locale.getDefault(), "%,.0f", total)}", 
                                MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun SummaryCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: ImageVector,
    containerColor: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(
                icon, 
                contentDescription = null, 
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AnalyticsChartCard(paid: Double, unpaid: Double, total: Double) {
    val paidWeight = if (total > 0) (paid / total).toFloat() else 0.5f
    val unpaidWeight = if (total > 0) (unpaid / total).toFloat() else 0.5f

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.PieChart, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text("Collection Status", fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(24.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.outlineVariant)
                ) {
                    if (paidWeight > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(paidWeight)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                                    )
                                )
                        )
                    }
                    if (unpaidWeight > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(unpaidWeight)
                                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.6f))
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    LegendItem("Paid (${(paidWeight * 100).toInt()}%)", MaterialTheme.colorScheme.primary)
                    LegendItem("Unpaid (${(unpaidWeight * 100).toInt()}%)", MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun AnalyticsRow(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, color = color, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
    }
}

@Composable
fun AccessDeniedScreen(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Surface(
                modifier = Modifier.size(80.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("!", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Access Denied", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "This section is exclusively for Chama Administrators. If you believe this is an error, please contact support.",
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AnalyticsPreview() {
    ChamaUpTheme {
        AnalyticsContent(
            currentUser = User(id = 1, username = "admin", email = "admin@example.com", password = "", role = "ADMIN"),
            totalPaid = 152500.0,
            totalUnpaid = 45000.0,
            memberCount = 24
        )
    }
}
