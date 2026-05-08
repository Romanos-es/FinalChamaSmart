package com.rom.chamaup.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rom.chamaup.data.local.entity.Contribution
import com.rom.chamaup.ui.theme.ChamaUpTheme
import com.rom.chamaup.viewmodel.ChamaViewModel
import com.rom.chamaup.viewmodel.PaymentState

@Composable
fun ContributionsScreen(viewModel: ChamaViewModel) {
    val contributions by viewModel.contributions.collectAsState()
    val paymentState by viewModel.paymentState.collectAsState()

    ContributionsContent(
        contributions = contributions,
        paymentState = paymentState,
        onPayInitiated = { contribution, phone ->
            viewModel.initiatePayment(contribution, phone)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContributionsContent(
    contributions: List<Contribution>,
    paymentState: PaymentState,
    onPayInitiated: (Contribution, String) -> Unit
) {
    var selectedContribution by remember { mutableStateOf<Contribution?>(null) }
    var showPaymentDialog by remember { mutableStateOf(false) }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        "Contributions",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                scrollBehavior = scrollBehavior
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (contributions.isEmpty()) {
                EmptyContributionsState()
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
                ) {
                    items(contributions) { contribution ->
                        ContributionItem(
                            contribution = contribution,
                            onPayClick = {
                                selectedContribution = contribution
                                showPaymentDialog = true
                            }
                        )
                    }
                }
            }

            // Payment Processing Overlay
            if (paymentState is PaymentState.Processing) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Black.copy(alpha = 0.6f)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Processing M-Pesa Payment...",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            
            // Payment Success Dialog
            if (paymentState is PaymentState.Success) {
                AlertDialog(
                    onDismissRequest = { },
                    icon = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(48.dp)) },
                    title = { Text("Payment Successful") },
                    text = { 
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Text("Transaction ID:")
                            Text(
                                text = paymentState.transactionId,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    },
                    confirmButton = {
                        Button(onClick = { /* ViewModel handles clearing state */ }) {
                            Text("Awesome")
                        }
                    }
                )
            }
        }

        if (showPaymentDialog && selectedContribution != null) {
            MpesaSimulationDialog(
                contribution = selectedContribution!!,
                onDismiss = { showPaymentDialog = false },
                onConfirm = { phone ->
                    onPayInitiated(selectedContribution!!, phone)
                    showPaymentDialog = false
                }
            )
        }
    }
}

@Composable
fun ContributionItem(contribution: Contribution, onPayClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (contribution.paid) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contribution.memberName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Amount: Ksh ${contribution.amount}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                if (contribution.paid) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Paid via ${contribution.phoneNumber}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = "Ref: ${contribution.transactionId}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            if (!contribution.paid) {
                Button(
                    onClick = onPayClick,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Pay Now")
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFE8F5E9)
                ) {
                    Text(
                        text = "PAID",
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyContributionsState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("No contributions recorded", color = MaterialTheme.colorScheme.outline)
        }
    }
}

@Composable
fun MpesaSimulationDialog(
    contribution: Contribution,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var phoneNumber by remember { mutableStateOf("07") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                "M-Pesa Express",
                color = Color(0xFF4CAF50),
                fontWeight = FontWeight.Bold
            ) 
        },
        text = {
            Column {
                Text(
                    text = "Pay Ksh ${contribution.amount} for monthly savings.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text("M-Pesa Number") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(phoneNumber) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Send STK Push")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun ContributionsPreview() {
    val sample = listOf(
        Contribution(id = 1, chamaId = 1, memberId = 1, memberName = "John Doe", amount = 1000.0, paid = true, phoneNumber = "0712345678", transactionId = "RLK890JKS"),
        Contribution(id = 2, chamaId = 1, memberId = 2, memberName = "Jane Smith", amount = 1000.0, paid = false)
    )
    ChamaUpTheme {
        ContributionsContent(
            contributions = sample,
            paymentState = PaymentState.Idle,
            onPayInitiated = { _, _ -> }
        )
    }
}
