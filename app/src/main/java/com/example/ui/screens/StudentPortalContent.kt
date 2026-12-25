package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.Announcement
import com.example.model.Assignment
import com.example.model.Certificate
import com.example.model.Enrollment
import com.example.model.SupportTicket
import com.example.model.UiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.LoadingStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.BurnishedGold

@Composable
fun StudentPortalContent(
    enrollmentsState: UiState<List<Enrollment>>,
    assignmentsState: UiState<List<Assignment>>,
    certificatesState: UiState<List<Certificate>>,
    announcementsState: UiState<List<Announcement>>,
    ticketsState: UiState<List<SupportTicket>>,
    onSubmitAssignment: (courseTitle: String, title: String, notes: String, onDone: () -> Unit) -> Unit,
    onCreateTicket: (subject: String, message: String, onDone: () -> Unit) -> Unit
) {
    val context = LocalContext.current
    var showAssignmentDialog by remember { mutableStateOf(false) }
    var showTicketDialog by remember { mutableStateOf(false) }

    if (showAssignmentDialog) {
        var course by remember { mutableStateOf("") }
        var title by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAssignmentDialog = false },
            title = { Text("Submit Assignment") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = course,
                        onValueChange = { course = it },
                        label = { Text("Course Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Assignment Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Submission Notes / Answer Link") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (course.trim().length < 2 || title.trim().length < 2 || notes.trim().length < 2) {
                        error = "Please complete all fields."
                    } else {
                        onSubmitAssignment(course, title, notes) { showAssignmentDialog = false }
                    }
                }) { Text("Submit") }
            },
            dismissButton = {
                TextButton(onClick = { showAssignmentDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showTicketDialog) {
        var subject by remember { mutableStateOf("") }
        var message by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showTicketDialog = false },
            title = { Text("Student Support Request") },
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
                        label = { Text("How can we help?") },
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
                }) { Text("Send Request") }
            },
            dismissButton = {
                TextButton(onClick = { showTicketDialog = false }) { Text("Cancel") }
            }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        // Enrolled Courses, Progress, Class Schedule & Materials
        SectionHeader(
            title = "Enrolled Courses & Schedule",
            subtitle = "Progress tracking and shared learning materials"
        )
        when (enrollmentsState) {
            is UiState.Loading -> LoadingStateCard("Loading enrollments…")
            is UiState.Error -> ErrorStateCard(enrollmentsState.message)
            is UiState.Success -> {
                if (enrollmentsState.data.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Outlined.School,
                        title = "No enrolled courses yet",
                        subtitle = "Once an academy administrator confirms your admission, your courses, schedule, materials, and progress will appear here."
                    )
                } else {
                    enrollmentsState.data.forEach { item ->
                        val progress = (item.progressPercent.toFloat() / 100f).coerceIn(0f, 1f)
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
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(item.courseTitle, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                    StatusPill(item.status, item.status)
                                }
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth().height(8.dp),
                                    color = BurnishedGold
                                )
                                Text(
                                    "Progress: ${item.progressPercent}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (item.scheduleText.isNotBlank()) {
                                    Text(
                                        "Class Schedule: ${item.scheduleText}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                if (item.materialLink.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = {
                                            try {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.materialLink)))
                                            } catch (_: Exception) {
                                            }
                                        },
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Outlined.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Open Learning Material")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Assignments
        SectionHeader(
            title = "Assignments",
            subtitle = "Submit coursework notes or links",
            trailing = {
                OutlinedButton(
                    onClick = { showAssignmentDialog = true },
                    modifier = Modifier.height(48.dp).testTag("submit_assignment_button")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Submit")
                }
            }
        )
        when (assignmentsState) {
            is UiState.Loading -> LoadingStateCard()
            is UiState.Error -> ErrorStateCard(assignmentsState.message)
            is UiState.Success -> {
                if (assignmentsState.data.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Outlined.Assignment,
                        title = "No assignments submitted",
                        subtitle = "Tap Submit above to log your assignment notes for review."
                    )
                } else {
                    assignmentsState.data.forEach { asgn ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(asgn.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    StatusPill(asgn.status, asgn.status)
                                }
                                Text(asgn.courseTitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                Text(asgn.submissionNotes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Certificates (Never invented!)
        SectionHeader(
            title = "Certificates",
            subtitle = "Issued exclusively by Lantana Phoenix Academy administrators"
        )
        when (certificatesState) {
            is UiState.Loading -> LoadingStateCard()
            is UiState.Error -> ErrorStateCard(certificatesState.message)
            is UiState.Success -> {
                if (certificatesState.data.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Outlined.WorkspacePremium,
                        title = "No certificates issued yet",
                        subtitle = "Completed course certificates appear here only after official issuance by an administrator."
                    )
                } else {
                    certificatesState.data.forEach { cert ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            border = BorderStroke(1.dp, BurnishedGold),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(cert.courseTitle, style = MaterialTheme.typography.titleMedium)
                                Text("Awarded to: ${cert.recipientName}", style = MaterialTheme.typography.bodySmall)
                                Text("Code: ${cert.certificateCode} • Issued: ${cert.issuedDateText}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        // Announcements
        SectionHeader(title = "Academy Announcements")
        when (announcementsState) {
            is UiState.Loading -> LoadingStateCard()
            is UiState.Error -> ErrorStateCard(announcementsState.message)
            is UiState.Success -> {
                if (announcementsState.data.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Outlined.Campaign,
                        title = "No announcements yet",
                        subtitle = "New batch schedules and academy notices will appear here."
                    )
                } else {
                    announcementsState.data.forEach { ann ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(ann.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    StatusPill(ann.category, "GOLD")
                                }
                                Text(ann.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Support Requests
        SectionHeader(
            title = "Student Support Requests",
            trailing = {
                OutlinedButton(
                    onClick = { showTicketDialog = true },
                    modifier = Modifier.height(48.dp).testTag("student_new_ticket_button")
                ) {
                    Icon(Icons.Outlined.SupportAgent, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Ask Support")
                }
            }
        )
        when (ticketsState) {
            is UiState.Loading -> LoadingStateCard()
            is UiState.Error -> ErrorStateCard(ticketsState.message)
            is UiState.Success -> {
                val studentTickets = ticketsState.data.filter { it.portalType == "STUDENT" }
                if (studentTickets.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Outlined.SupportAgent,
                        title = "No support requests",
                        subtitle = "Need help with classes or assignments? Send a request above."
                    )
                } else {
                    studentTickets.forEach { ticket ->
                        SupportTicketCard(ticket)
                    }
                }
            }
        }
    }
}

@Composable
fun SupportTicketCard(ticket: SupportTicket) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(ticket.subject, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                StatusPill(ticket.status, ticket.status)
            }
            Text(ticket.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (ticket.reply.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Admin Reply: ${ticket.reply}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}
