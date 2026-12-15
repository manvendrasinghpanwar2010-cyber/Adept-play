package com.example.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AdminBottomNav
import com.example.ui.components.MessageBanner
import com.example.viewmodel.MainViewModel

@Composable
fun DepositWithdrawalRequestsScreen(viewModel: MainViewModel) {
    var isDepositTab by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Payment, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Payment Requests", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }
        },
        bottomBar = { AdminBottomNav(viewModel) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            MessageBanner(message = viewModel.message, isError = viewModel.isError, onDismiss = { viewModel.clearMessage() })

            TabRow(
                selectedTabIndex = if (isDepositTab) 0 else 1,
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Tab(
                    selected = isDepositTab,
                    onClick = { isDepositTab = true },
                    text = { Text("Deposits (${viewModel.depositRequests.count { it.status == "Pending" }} Pending)") }
                )
                Tab(
                    selected = !isDepositTab,
                    onClick = { isDepositTab = false },
                    text = { Text("Withdrawals (${viewModel.withdrawalRequests.count { it.status == "Pending" }} Pending)") }
                )
            }

            if (isDepositTab) {
                val deposits = viewModel.depositRequests
                if (deposits.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Text("No deposit requests found.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(deposits) { d ->
                            val user = viewModel.users.find { it.id == d.userId }
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("User: ${user?.username ?: "Unknown"}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                        Text("₹${d.amount}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary, fontSize = 16.sp)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Txn ID / UTR: ${d.transactionId}", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                    Text("Status: ${d.status}", fontSize = 13.sp, color = if (d.status == "Pending") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)

                                    if (d.status == "Pending") {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = { viewModel.approveDeposit(d.id) },
                                                modifier = Modifier.weight(1f),
                                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                                            ) {
                                                Text("Approve")
                                            }
                                            OutlinedButton(
                                                onClick = { viewModel.rejectDeposit(d.id) },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Reject")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                val withdrawals = viewModel.withdrawalRequests
                if (withdrawals.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Text("No withdrawal requests found.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(withdrawals) { w ->
                            val user = viewModel.users.find { it.id == w.userId }
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("User: ${user?.username ?: "Unknown"}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                        Text("₹${w.amount}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error, fontSize = 16.sp)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("UPI ID for Payout: ${user?.upiId ?: "Not Set"}", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                    Text("Status: ${w.status}", fontSize = 13.sp, color = if (w.status == "Pending") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)

                                    if (w.status == "Pending") {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = { viewModel.approveWithdrawal(w.id) },
                                                modifier = Modifier.weight(1f),
                                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                                            ) {
                                                Text("Mark Paid & Complete")
                                            }
                                            OutlinedButton(
                                                onClick = { viewModel.rejectWithdrawal(w.id) },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Reject")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
