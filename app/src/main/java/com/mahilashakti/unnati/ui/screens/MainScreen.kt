package com.mahilashakti.unnati.ui.screens

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mahilashakti.unnati.data.entities.Member
import com.mahilashakti.unnati.network.GeminiService
import com.mahilashakti.unnati.utils.ShareUtil
import com.mahilashakti.unnati.viewmodel.FinanceViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: FinanceViewModel, geminiService: GeminiService) {
    val members by viewModel.members.collectAsState(initial = emptyList())
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showAddMemberDialog by remember { mutableStateOf(false) }
    var selectedMember by remember { mutableStateOf<Member?>(null) }
    var aiQuestion by remember { mutableStateOf("") }
    var aiAnswer by remember { mutableStateOf("") }
    var isAiLoading by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mahila Shakti Unnati") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddMemberDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Member")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { Spacer(Modifier.height(8.dp)) }

            // ── Member list ──────────────────────────────────────────────
            item {
                Text(
                    "Members (${members.size})",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (members.isEmpty()) {
                item {
                    Text(
                        "No members yet. Tap + to add one.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(members) { member ->
                MemberCard(
                    member = member,
                    onSelect = { selectedMember = member },
                    onShare = {
                        val summary = "Member: ${member.name}\nPhone: ${member.phone}\nRole: ${member.role}"
                        ShareUtil.shareFinancialSummary(context, summary)
                    }
                )
            }

            // ── Loan actions for selected member ─────────────────────────
            selectedMember?.let { member ->
                item { Spacer(Modifier.height(8.dp)) }
                item { LoanSection(member = member, viewModel = viewModel) }
            }

            // ── AI assistant ─────────────────────────────────────────────
            item { Spacer(Modifier.height(8.dp)) }
            item {
                AiAssistantSection(
                    question = aiQuestion,
                    onQuestionChange = { aiQuestion = it },
                    answer = aiAnswer,
                    isLoading = isAiLoading,
                    onAsk = {
                        if (aiQuestion.isNotBlank()) {
                            scope.launch {
                                isAiLoading = true
                                val context = """
                                    You are the AI Financial Assistant for 'Mahila Shakti Unnati', an app designed for Women's Self-Help Groups (SHGs). 
                                    The group currently has ${members.size} active members. 
                                    Your goal is to provide financial advice, explain government schemes, and help with group management. 
                                    Keep answers simple, encouraging, and relevant to women entrepreneurs.
                                """.trimIndent()
                                aiAnswer = geminiService.askFinancialQuestion(aiQuestion, context)
                                isAiLoading = false
                            }
                        }
                    }
                )
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    // ── Dialogs ───────────────────────────────────────────────────────────
    if (showAddMemberDialog) {
        AddMemberDialog(
            onDismiss = { showAddMemberDialog = false },
            onConfirm = { name, phone, role ->
                viewModel.addMember(name, phone, null, role)
                showAddMemberDialog = false
            }
        )
    }
}

// ── Member Card ───────────────────────────────────────────────────────────────

@Composable
fun MemberCard(member: Member, onSelect: () -> Unit, onShare: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onSelect
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(40.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(member.name, style = MaterialTheme.typography.bodyLarge)
                    Text(member.phone, style = MaterialTheme.typography.bodySmall)
                    Text(member.role, style = MaterialTheme.typography.labelSmall)
                }
            }
            TextButton(onClick = onShare) { Text("Share") }
        }
    }
}

// ── Loan Section ──────────────────────────────────────────────────────────────

@Composable
fun LoanSection(member: Member, viewModel: FinanceViewModel) {
    var loanAmount by remember { mutableStateOf("") }
    var interestRate by remember { mutableStateOf("12") }
    var repayAmount by remember { mutableStateOf("") }
    var loanId by remember { mutableStateOf("") }

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Loan Actions — ${member.name}", style = MaterialTheme.typography.titleSmall)

            OutlinedTextField(
                value = loanAmount,
                onValueChange = { loanAmount = it },
                label = { Text("Loan Amount (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = interestRate,
                onValueChange = { interestRate = it },
                label = { Text("Interest Rate (%)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Button(
                onClick = {
                    val amt = loanAmount.toDoubleOrNull() ?: return@Button
                    val rate = interestRate.toDoubleOrNull() ?: return@Button
                    viewModel.issueLoan(member.id, amt, rate)
                    loanAmount = ""
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Issue Loan") }

            Divider()

            OutlinedTextField(
                value = loanId,
                onValueChange = { loanId = it },
                label = { Text("Loan ID") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = repayAmount,
                onValueChange = { repayAmount = it },
                label = { Text("Repayment Amount (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Button(
                onClick = {
                    val id = loanId.toIntOrNull() ?: return@Button
                    val amt = repayAmount.toDoubleOrNull() ?: return@Button
                    viewModel.recordRepayment(id, amt)
                    repayAmount = ""; loanId = ""
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Record Repayment") }
        }
    }
}

// ── AI Assistant ──────────────────────────────────────────────────────────────

@Composable
fun AiAssistantSection(
    question: String,
    onQuestionChange: (String) -> Unit,
    answer: String,
    isLoading: Boolean,
    onAsk: () -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("AI Financial Assistant", style = MaterialTheme.typography.titleSmall)
            OutlinedTextField(
                value = question,
                onValueChange = onQuestionChange,
                label = { Text("Ask a financial question…") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            Button(
                onClick = onAsk,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                if (isLoading) CircularProgressIndicator(modifier = Modifier.size(20.dp))
                else Text("Send")
            }
            if (answer.isNotBlank()) {
                Text(answer, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

// ── Add Member Dialog ─────────────────────────────────────────────────────────

@Composable
fun AddMemberDialog(onDismiss: () -> Unit, onConfirm: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("MEMBER") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Member") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = role == "MEMBER", onClick = { role = "MEMBER" })
                    Text("Member")
                    Spacer(Modifier.width(16.dp))
                    RadioButton(selected = role == "ADMIN", onClick = { role = "ADMIN" })
                    Text("Admin")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (name.isNotBlank() && phone.isNotBlank()) onConfirm(name, phone, role) }
            ) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
