package com.rom.chamaup.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rom.chamaup.data.local.entity.Contribution
import com.rom.chamaup.ui.theme.ChamaUpTheme
import com.rom.chamaup.viewmodel.AuthViewModel
import com.rom.chamaup.viewmodel.ChamaViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    authViewModel: AuthViewModel,
    viewModel: ChamaViewModel,
    onNavigateToPay: () -> Unit = {},
    onNavigateToMembers: () -> Unit = {},
    onNavigateToLoans: () -> Unit = {},
    onNavigateToStats: () -> Unit = {}
) {
    val memberCount by viewModel.memberCount.collectAsState()
    val totalPaid by viewModel.totalPaid.collectAsState()
    val totalUnpaid by viewModel.totalUnpaid.collectAsState()
    val contributions by viewModel.contributions.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()
    val selectedChama by viewModel.selectedChama.collectAsState()

    DashboardContent(
        chamaName = selectedChama?.name ?: "ChamaUp",
        memberCount = memberCount,
        totalPaid = totalPaid ?: 0.0,
        totalUnpaid = totalUnpaid ?: 0.0,
        recentContributions = contributions.sortedByDescending { it.id }.take(5),
        onSeedData = { viewModel.seedData(currentUser?.id ?: 0) },
        onPayClick = onNavigateToPay,
        onMembersClick = onNavigateToMembers,
        onLoansClick = onNavigateToLoans,
        onStatsClick = onNavigateToStats
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardContent(
    chamaName: String,
    memberCount: Int,
    totalPaid: Double,
    totalUnpaid: Double,
    recentContributions: List<Contribution>,
    onSeedData: () -> Unit,
    onPayClick: () -> Unit = {},
    onMembersClick: () -> Unit = {},
    onLoansClick: () -> Unit = {},
    onStatsClick: () -> Unit = {}
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Column {
                        Text(
                            "Welcome Back,",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            chamaName,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 28.sp
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                    }
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profile")
                    }
                },
                scrollBehavior = scrollBehavior
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                BalanceCard(totalPaid, totalUnpaid)
            }

            item {
                Column {
                    Text(
                        "Quick Actions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        QuickActionItem(Icons.Default.Payments, "Pay", MaterialTheme.colorScheme.primary, onPayClick)
                        QuickActionItem(
                            Icons.Default.Groups, 
                            "Members ($memberCount)", 
                            MaterialTheme.colorScheme.secondary, 
                            onMembersClick
                        )
                        QuickActionItem(Icons.Default.RequestQuote, "Loans", Color(0xFFE91E63), onLoansClick)
                        QuickActionItem(Icons.Default.Insights, "Stats", Color(0xFFFF9800), onStatsClick)
                    }
                }
            }

            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Recent Activity",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = onPayClick) {
                            Text("View All")
                        }
                    }
                    
                    if (recentContributions.isEmpty()) {
                        EmptyRecentActivity(onSeedData)
                    } else {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                recentContributions.forEach { contribution ->
                                    RecentContributionItem(contribution)
                                    if (contribution != recentContributions.last()) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                            thickness = 0.5.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun BalanceCard(paid: Double, unpaid: Double) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        val total = paid + unpaid
        val progress = if (total > 0.0) (paid / total).toFloat() else 0f

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
                        )
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Total Group Savings",
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Icon(
                        Icons.Default.AccountBalanceWallet,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.6f)
                    )
                }
                Text(
                    "Ksh ${String.format(Locale.getDefault(), "%.2f", total)}",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                Spacer(modifier = Modifier.weight(1f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    BalanceStat("Collected", "Ksh ${String.format(Locale.getDefault(), "%.0f", paid)}")
                    BalanceStat("Target", "Ksh ${String.format(Locale.getDefault(), "%.0f", total)}")

                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.size(44.dp),
                            color = Color.White,
                            strokeWidth = 4.dp,
                            trackColor = Color.White.copy(alpha = 0.2f),
                        )
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BalanceStat(label: String, value: String) {
    Column {
        Text(
            label,
            color = Color.White.copy(alpha = 0.7f),
            style = MaterialTheme.typography.labelSmall
        )
        Text(
            value,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun QuickActionItem(icon: ImageVector, label: String, color: Color, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(80.dp)
            .clickable(onClick = onClick)
    ) {
        Surface(
            modifier = Modifier.size(60.dp),
            shape = RoundedCornerShape(18.dp),
            color = color.copy(alpha = 0.12f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    icon, 
                    contentDescription = null, 
                    tint = color,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun RecentContributionItem(contribution: Contribution) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    if (contribution.paid) Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (contribution.paid) Icons.Default.CheckCircle else Icons.Default.History,
                contentDescription = null,
                tint = if (contribution.paid) Color(0xFF2E7D32) else Color(0xFFEF6C00),
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                contribution.memberName,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                if (contribution.paid) "Contribution Success" else "Pending Payment",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            "Ksh ${contribution.amount}",
            fontWeight = FontWeight.ExtraBold,
            color = if (contribution.paid) Color(0xFF2E7D32) else Color(0xFFF44336)
        )
    }
}

@Composable
fun EmptyRecentActivity(onSeedData: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.History,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.outlineVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "No recent activity",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        TextButton(onClick = onSeedData) {
            Text("Seed Data")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardPreview() {
    ChamaUpTheme {
        DashboardContent(
            chamaName = "Investment Group",
            memberCount = 10,
            totalPaid = 50000.0,
            totalUnpaid = 15000.0,
            recentContributions = listOf(
                Contribution(id = 1, chamaId = 1, memberId = 1, memberName = "John Doe", amount = 1000.0, paid = true),
                Contribution(id = 2, chamaId = 1, memberId = 2, memberName = "Jane Smith", amount = 1500.0, paid = true),
                Contribution(id = 3, chamaId = 1, memberId = 3, memberName = "Mike Johnson", amount = 1000.0, paid = false)
            ),
            onSeedData = {}
        )
    }
}
