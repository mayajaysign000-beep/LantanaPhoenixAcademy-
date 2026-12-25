package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.ClientRequest
import com.example.model.OfficialCatalog
import com.example.model.SupportTicket
import com.example.model.UiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.InfoDisclaimerBanner
import com.example.ui.components.LoadingStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientPortalContent(
    defaultName: String,
    clientRequestsState: UiState<List<ClientRequest>>,
    ticketsState: UiState<List<SupportTicket>>,
    onCreateRequest: (clientName: String, packageOrService: String, docNote: String, onDone: () -> Unit) -> Unit,
    onUpdateDocNote: (requestId: String, docNote: String, onDone: () -> Unit) -> Unit,
    onCreateTicket: (subject: String, message: String, onDone: () -> Unit) -> Unit
) {
    var showNewRequest by remember { mutableStateOf(false) }
    var editingRequest by remember { mutableStateOf<ClientRequest?>(null) }
    var showTicketDialog by remember { mutableStateOf(false) }

    val serviceOptions = remember {
        OfficialCatalog.services.map {
            if (it.priceText.startsWith("₹")) "${it.title} (${it.priceText})" else it.title
        }
    }

    if (showNewRequest) {
        var clientName by remember { mutableStateOf(defaultName) }
        var selectedPackage by remember { mutableStateOf(serviceOptions.first()) }
        var docNote by remember { mutableStateOf("") }
        var expanded by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showNewRequest = false },
            title = { Text("New Service Request") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = clientName,
                        onValueChange = { clientName = it },
                        label = { Text("Business / Client Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = selectedPackage,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Selected Package / Service") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            serviceOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        selectedPackage = option
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = docNote,
                        onValueChange = { docNote = it },
                        label = { Text("Document Submission Notes") },
                        placeholder = { Text("Describe bills/documents ready for sharing…") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (clientName.trim().length < 2) {
                        error = "Please enter your client or business name."
                    } else {
                        onCreateRequest(clientName, selectedPackage, docNote) { showNewRequest = false }
                    }
                }) { Text("Submit") }
            },
            dismissButton = {
                TextButton(onClick = { showNewRequest = false }) { Text("Cancel") }
            }
        )
    }

    editingRequest?.let { req ->
        var note by remember { mutableStateOf(req.documentNote) }
        AlertDialog(
            onDismissRequest = { editingRequest = null },
            title = { Text("Update Document Notes") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(req.packageOrService, style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Document Checklist / Link Note") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "Note: Binary file upload requires Firebase Storage. Share document references or secure folder links here.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateDocNote(req.id, note) { editingRequest = null }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingRequest = null }) { Text("Cancel") }
            }
        )
    }

    if (showTicketDialog) {
        var subject by remember { mutableStateOf("") }
        var message by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showTicketDialog = false },
            title = { Text("Client Support & Communication") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Subject") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Message") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (subject.trim().length < 2 || message.trim().length < 2) {
                        error = "Please enter both subject and message."
                    } else {
                        onCreateTicket(subject, message) { showTicketDialog = false }
                    }
                }) { Text("Send") }
            },
            dismissButton = {
                TextButton(onClick = { showTicketDialog = false }) { Text("Cancel") }
            }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        InfoDisclaimerBanner(
            text = "Payment status is verified manually by academy administrators. No fake payment confirmation is generated in-app."
        )

        SectionHeader(
            title = "Service Requests & Packages",
            subtitle = "Track project status, documents & payment verification",
            trailing = {
                Button(
                    onClick = { showNewRequest = true },
                    modifier = Modifier.height(48.dp).testTag("client_new_request_button")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("New")
                }
            }
        )

        when (clientRequestsState) {
            is UiState.Loading -> LoadingStateCard("Loading client requests…")
            is UiState.Error -> ErrorStateCard(clientRequestsState.message)
            is UiState.Success -> {
                if (clientRequestsState.data.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Outlined.BusinessCenter,
                        title = "No active service requests",
                        subtitle = "Select an accounting package, digital service, or marketing service to begin tracking."
                    )
                } else {
                    clientRequestsState.data.forEach { req ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(req.packageOrService, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    req.clientName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    StatusPill("Project: ${req.status}", req.status)
                                    StatusPill("Payment: ${req.paymentStatus}", req.paymentStatus)
                                }
                                if (req.documentNote.isNotBlank()) {
                                    Text(
                                        "Documents: ${req.documentNote}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                if (req.adminNote.isNotBlank()) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            "Academy Update: ${req.adminNote}",
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                                if (req.status != "COMPLETED") {
                                    OutlinedButton(
                                        onClick = { editingRequest = req },
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Update Document Notes")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        SectionHeader(
            title = "Client Support & Communication",
            trailing = {
                OutlinedButton(
                    onClick = { showTicketDialog = true },
                    modifier = Modifier.height(48.dp).testTag("client_new_ticket_button")
                ) {
                    Icon(Icons.Outlined.SupportAgent, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Message")
                }
            }
        )

        when (ticketsState) {
            is UiState.Loading -> LoadingStateCard()
            is UiState.Error -> ErrorStateCard(ticketsState.message)
            is UiState.Success -> {
                val clientTickets = ticketsState.data.filter { it.portalType == "CLIENT" }
                if (clientTickets.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Outlined.SupportAgent,
                        title = "No messages yet",
                        subtitle = "Send a message to our accounting or digital team anytime."
                    )
                } else {
                    clientTickets.forEach { SupportTicketCard(it) }
                }
            }
        }
    }
}
