package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.Announcement
import com.example.model.CatalogCourse
import com.example.model.CatalogService
import com.example.model.ClientRequest
import com.example.model.Enquiry
import com.example.model.Enrollment
import com.example.model.SupportTicket
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.LoadingStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.SoftGold

private enum class AdminSection(val label: String) {
    REPORTS("Reports"),
    ENQUIRIES("Enquiries"),
    ANNOUNCEMENTS("Notices"),
    COURSES("Courses"),
    SERVICES("Services"),
    STUDENTS("Students"),
    CLIENTS("Clients")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDashboardContent(
    enquiriesState: UiState<List<Enquiry>>,
    announcementsState: UiState<List<Announcement>>,
    managedCoursesState: UiState<List<CatalogCourse>>,
    managedServicesState: UiState<List<CatalogService>>,
    usersState: UiState<List<UserProfile>>,
    enrollmentsState: UiState<List<Enrollment>>,
    clientRequestsState: UiState<List<ClientRequest>>,
    ticketsState: UiState<List<SupportTicket>>,
    onUpdateEnquiryStatus: (String, String) -> Unit,
    onSaveAnnouncement: (String, String, String, () -> Unit) -> Unit,
    onDeleteAnnouncement: (String) -> Unit,
    onSaveCourse: (String?, String, String, String, String, String, String, String, () -> Unit) -> Unit,
    onDeleteCourse: (String) -> Unit,
    onSaveService: (String?, String, String, String, String, String, () -> Unit) -> Unit,
    onDeleteService: (String) -> Unit,
    onCreateEnrollment: (String, String, String, Int, String, String, () -> Unit) -> Unit,
    onUpdateEnrollment: (String, Int, String) -> Unit,
    onIssueCertificate: (String, String, String, String, String, () -> Unit) -> Unit,
    onUpdateClientRequest: (String, String, String, String, () -> Unit) -> Unit,
    onReplyTicket: (String, String, String, () -> Unit) -> Unit
) {
    var section by remember { mutableStateOf(AdminSection.REPORTS) }
    var showAnnouncementDialog by remember { mutableStateOf(false) }
    var showCourseDialog by remember { mutableStateOf(false) }
    var showServiceDialog by remember { mutableStateOf(false) }
    var showEnrollmentDialog by remember { mutableStateOf(false) }
    var showCertificateDialog by remember { mutableStateOf(false) }
    var editingCourse by remember { mutableStateOf<CatalogCourse?>(null) }
    var editingService by remember { mutableStateOf<CatalogService?>(null) }
    var editingClientReq by remember { mutableStateOf<ClientRequest?>(null) }
    var replyingTicket by remember { mutableStateOf<SupportTicket?>(null) }

    val enquiryList = (enquiriesState as? UiState.Success)?.data.orEmpty()
    val annList = (announcementsState as? UiState.Success)?.data.orEmpty()
    val courseList = (managedCoursesState as? UiState.Success)?.data.orEmpty()
    val serviceList = (managedServicesState as? UiState.Success)?.data.orEmpty()
    val userList = (usersState as? UiState.Success)?.data.orEmpty()
    val enrollmentList = (enrollmentsState as? UiState.Success)?.data.orEmpty()
    val clientReqList = (clientRequestsState as? UiState.Success)?.data.orEmpty()
    val ticketList = (ticketsState as? UiState.Success)?.data.orEmpty()

    if (showAnnouncementDialog) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("GENERAL") }
        AlertDialog(
            onDismissRequest = { showAnnouncementDialog = false },
            title = { Text("Publish Announcement") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(body, { body = it }, label = { Text("Announcement Text") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("GENERAL", "ADMISSION", "COURSE", "SERVICE").forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { onSaveAnnouncement(title, body, category) { showAnnouncementDialog = false } }) { Text("Publish") }
            },
            dismissButton = { TextButton(onClick = { showAnnouncementDialog = false }) { Text("Cancel") } }
        )
    }

    if (showCourseDialog || editingCourse != null) {
        val cur = editingCourse
        var title by remember(cur) { mutableStateOf(cur?.title.orEmpty()) }
        var department by remember(cur) { mutableStateOf(cur?.department ?: "ENGLISH") }
        var category by remember(cur) { mutableStateOf(cur?.category ?: "English Learning") }
        var level by remember(cur) { mutableStateOf(cur?.level.orEmpty()) }
        var duration by remember(cur) { mutableStateOf(cur?.duration.orEmpty()) }
        var priceText by remember(cur) { mutableStateOf(cur?.priceText ?: "Contact for Pricing") }
        var description by remember(cur) { mutableStateOf(cur?.description.orEmpty()) }

        AlertDialog(
            onDismissRequest = { showCourseDialog = false; editingCourse = null },
            title = { Text(if (cur == null) "Add Course" else "Edit Course / Price") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("SCHOOL", "COLLEGE", "ENGLISH", "SKILL").forEach { dept ->
                            FilterChip(selected = department == dept, onClick = { department = dept }, label = { Text(dept) })
                        }
                    }
                    OutlinedTextField(category, { category = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(level, { level = it }, label = { Text("Level") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(duration, { duration = it }, label = { Text("Duration") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(priceText, { priceText = it }, label = { Text("Price (e.g. ₹499)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(description, { description = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveCourse(cur?.id, title, department, category, level, duration, priceText, description) {
                        showCourseDialog = false
                        editingCourse = null
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showCourseDialog = false; editingCourse = null }) { Text("Cancel") }
            }
        )
    }

    if (showServiceDialog || editingService != null) {
        val cur = editingService
        var title by remember(cur) { mutableStateOf(cur?.title.orEmpty()) }
        var department by remember(cur) { mutableStateOf(cur?.department ?: "ACCOUNTING") }
        var priceText by remember(cur) { mutableStateOf(cur?.priceText ?: "Contact for Pricing") }
        var description by remember(cur) { mutableStateOf(cur?.description.orEmpty()) }
        var disclaimer by remember(cur) { mutableStateOf(cur?.disclaimer.orEmpty()) }

        AlertDialog(
            onDismissRequest = { showServiceDialog = false; editingService = null },
            title = { Text(if (cur == null) "Add Service" else "Edit Service") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Service Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("ACCOUNTING", "DIGITAL", "MARKETING").forEach { dept ->
                            FilterChip(selected = department == dept, onClick = { department = dept }, label = { Text(dept) })
                        }
                    }
                    OutlinedTextField(priceText, { priceText = it }, label = { Text("Price / Contact for Pricing") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(description, { description = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(disclaimer, { disclaimer = it }, label = { Text("Disclaimer (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveService(cur?.id, title, department, priceText, description, disclaimer) {
                        showServiceDialog = false
                        editingService = null
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showServiceDialog = false; editingService = null }) { Text("Cancel") } }
        )
    }

    if (showEnrollmentDialog) {
        var studentUid by remember { mutableStateOf(userList.firstOrNull()?.userId.orEmpty()) }
        var studentEmail by remember { mutableStateOf(userList.firstOrNull()?.email.orEmpty()) }
        var courseTitle by remember { mutableStateOf("") }
        var schedule by remember { mutableStateOf("") }
        var materialLink by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showEnrollmentDialog = false },
            title = { Text("Enroll Student") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(studentUid, { studentUid = it }, label = { Text("Student UID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(studentEmail, { studentEmail = it }, label = { Text("Student Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(courseTitle, { courseTitle = it }, label = { Text("Course Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(schedule, { schedule = it }, label = { Text("Class Schedule") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(materialLink, { materialLink = it }, label = { Text("Material Link (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onCreateEnrollment(studentUid, studentEmail, courseTitle, 0, schedule, materialLink) {
                        showEnrollmentDialog = false
                    }
                }) { Text("Enroll") }
            },
            dismissButton = { TextButton(onClick = { showEnrollmentDialog = false }) { Text("Cancel") } }
        )
    }

    if (showCertificateDialog) {
        var studentUid by remember { mutableStateOf(userList.firstOrNull()?.userId.orEmpty()) }
        var recipientName by remember { mutableStateOf(userList.firstOrNull()?.fullName.orEmpty()) }
        var courseTitle by remember { mutableStateOf("") }
        var code by remember { mutableStateOf("") }
        var issuedDate by remember { mutableStateOf("2026-12-25") }
        AlertDialog(
            onDismissRequest = { showCertificateDialog = false },
            title = { Text("Issue Certificate") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(studentUid, { studentUid = it }, label = { Text("Student UID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(recipientName, { recipientName = it }, label = { Text("Recipient Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(courseTitle, { courseTitle = it }, label = { Text("Course Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(code, { code = it }, label = { Text("Certificate Code") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(issuedDate, { issuedDate = it }, label = { Text("Issue Date") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onIssueCertificate(studentUid, recipientName, courseTitle, code, issuedDate) {
                        showCertificateDialog = false
                    }
                }) { Text("Issue") }
            },
            dismissButton = { TextButton(onClick = { showCertificateDialog = false }) { Text("Cancel") } }
        )
    }

    editingClientReq?.let { req ->
        var status by remember(req) { mutableStateOf(req.status) }
        var payStatus by remember(req) { mutableStateOf(req.paymentStatus) }
        var note by remember(req) { mutableStateOf(req.adminNote) }
        AlertDialog(
            onDismissRequest = { editingClientReq = null },
            title = { Text("Update Client Request") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Project Status", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("REQUESTED", "IN_PROGRESS", "COMPLETED").forEach { st ->
                            FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st) })
                        }
                    }
                    Text("Payment Verification", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("PENDING", "INVOICED", "VERIFIED").forEach { st ->
                            FilterChip(selected = payStatus == st, onClick = { payStatus = st }, label = { Text(st) })
                        }
                    }
                    OutlinedTextField(note, { note = it }, label = { Text("Admin Note") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateClientRequest(req.id, status, payStatus, note) { editingClientReq = null }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingClientReq = null }) { Text("Cancel") } }
        )
    }

    replyingTicket?.let { ticket ->
        var reply by remember(ticket) { mutableStateOf(ticket.reply) }
        var status by remember(ticket) { mutableStateOf("ANSWERED") }
        AlertDialog(
            onDismissRequest = { replyingTicket = null },
            title = { Text("Reply to Support Ticket") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(ticket.subject, style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(reply, { reply = it }, label = { Text("Reply") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("OPEN", "ANSWERED", "CLOSED").forEach { st ->
                            FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onReplyTicket(ticket.id, reply, status) { replyingTicket = null }
                }) { Text("Send Reply") }
            },
            dismissButton = { TextButton(onClick = { replyingTicket = null }) { Text("Cancel") } }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AdminSection.entries) { sec ->
                FilterChip(
                    selected = section == sec,
                    onClick = { section = sec },
                    label = { Text(sec.label) },
                    modifier = Modifier.testTag("admin_section_${sec.name.lowercase()}")
                )
            }
        }

        when (section) {
            AdminSection.REPORTS -> {
                SectionHeader("Live Academy Reports", "Real-time counts from Cloud Firestore")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ReportMetricCard("Enquiries", enquiryList.size.toString(), "${enquiryList.count { it.status == "NEW" }} new", Modifier.weight(1f))
                    ReportMetricCard("Students", userList.size.toString(), "${enrollmentList.size} enrollments", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ReportMetricCard("Client Reqs", clientReqList.size.toString(), "${clientReqList.count { it.status == "IN_PROGRESS" }} active", Modifier.weight(1f))
                    ReportMetricCard("Managed", "${courseList.size + serviceList.size}", "${annList.size} notices", Modifier.weight(1f))
                }
                ReportMetricCard(
                    "Support Tickets",
                    ticketList.size.toString(),
                    "${ticketList.count { it.status == "OPEN" }} open requiring response",
                    Modifier.fillMaxWidth()
                )
            }

            AdminSection.ENQUIRIES -> {
                SectionHeader("Manage Enquiries & Registrations")
                when (enquiriesState) {
                    is UiState.Loading -> LoadingStateCard()
                    is UiState.Error -> ErrorStateCard(enquiriesState.message)
                    is UiState.Success -> {
                        if (enquiryList.isEmpty()) {
                            EmptyStateCard(Icons.Outlined.Inbox, "No enquiries yet", "Submitted admissions and bookings will appear here.")
                        } else {
                            enquiryList.forEach { enq ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(enq.fullName, style = MaterialTheme.typography.titleMedium)
                                            StatusPill(enq.status, enq.status)
                                        }
                                        Text("${enq.interestedItem} (${enq.requestType})", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                                        Text("${enq.mobile} • ${enq.email}", style = MaterialTheme.typography.bodySmall)
                                        if (enq.message.isNotBlank()) Text(enq.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            listOf("CONTACTED", "APPROVED", "CLOSED").forEach { next ->
                                                OutlinedButton(
                                                    onClick = { onUpdateEnquiryStatus(enq.id, next) },
                                                    modifier = Modifier.height(48.dp)
                                                ) { Text(next) }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            AdminSection.ANNOUNCEMENTS -> {
                SectionHeader(
                    "Manage Announcements",
                    trailing = {
                        Button(onClick = { showAnnouncementDialog = true }, modifier = Modifier.height(48.dp)) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("New")
                        }
                    }
                )
                annList.forEach { ann ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ann.title, style = MaterialTheme.typography.titleSmall)
                                Text(ann.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onDeleteAnnouncement(ann.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete announcement")
                            }
                        }
                    }
                }
            }

            AdminSection.COURSES -> {
                SectionHeader(
                    "Manage Courses & Prices",
                    trailing = {
                        Button(onClick = { editingCourse = null; showCourseDialog = true }, modifier = Modifier.height(48.dp)) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add")
                        }
                    }
                )
                if (courseList.isEmpty()) {
                    EmptyStateCard(Icons.Outlined.Inbox, "No custom course overrides", "Official catalog courses remain visible. Add a managed course here to publish updates or pricing.")
                } else {
                    courseList.forEach { course ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(course.title, style = MaterialTheme.typography.titleSmall)
                                    Text("${course.department} • ${course.priceText}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                }
                                IconButton(onClick = { editingCourse = course }) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Edit course")
                                }
                                IconButton(onClick = { onDeleteCourse(course.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete course")
                                }
                            }
                        }
                    }
                }
            }

            AdminSection.SERVICES -> {
                SectionHeader(
                    "Manage Services",
                    trailing = {
                        Button(onClick = { editingService = null; showServiceDialog = true }, modifier = Modifier.height(48.dp)) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add")
                        }
                    }
                )
                if (serviceList.isEmpty()) {
                    EmptyStateCard(Icons.Outlined.Inbox, "No custom service overrides", "Official services remain visible. Add or override services here.")
                } else {
                    serviceList.forEach { svc ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(svc.title, style = MaterialTheme.typography.titleSmall)
                                    Text("${svc.department} • ${svc.priceText}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                }
                                IconButton(onClick = { editingService = svc }) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Edit service")
                                }
                                IconButton(onClick = { onDeleteService(svc.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete service")
                                }
                            }
                        }
                    }
                }
            }

            AdminSection.STUDENTS -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { showEnrollmentDialog = true }, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("Enroll Student")
                    }
                    OutlinedButton(onClick = { showCertificateDialog = true }, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("Issue Cert")
                    }
                }
                SectionHeader("Registered Profiles (${userList.size})")
                userList.forEach { u ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(u.fullName, style = MaterialTheme.typography.titleSmall)
                            Text("${u.email} • ${u.role}", style = MaterialTheme.typography.labelSmall)
                            Text("UID: ${u.userId}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                SectionHeader("Enrollments (${enrollmentList.size})")
                enrollmentList.forEach { enr ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${enr.courseTitle} — ${enr.studentEmail}", style = MaterialTheme.typography.titleSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusPill("${enr.progressPercent}%", enr.status)
                                OutlinedButton(onClick = { onUpdateEnrollment(enr.id, (enr.progressPercent.toInt() + 25).coerceAtMost(100), "ACTIVE") }, modifier = Modifier.height(48.dp)) {
                                    Text("+25%")
                                }
                                OutlinedButton(onClick = { onUpdateEnrollment(enr.id, 100, "COMPLETED") }, modifier = Modifier.height(48.dp)) {
                                    Text("Complete")
                                }
                            }
                        }
                    }
                }
            }

            AdminSection.CLIENTS -> {
                SectionHeader("Client Requests (${clientReqList.size})")
                clientReqList.forEach { req ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(req.packageOrService, style = MaterialTheme.typography.titleSmall)
                                Text("${req.clientName} • ${req.status} • Pay: ${req.paymentStatus}", style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(onClick = { editingClientReq = req }, modifier = Modifier.height(48.dp)) {
                                Text("Update")
                            }
                        }
                    }
                }
                SectionHeader("Support Tickets (${ticketList.size})")
                ticketList.forEach { ticket ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("[${ticket.portalType}] ${ticket.subject}", style = MaterialTheme.typography.titleSmall)
                                Text(ticket.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            OutlinedButton(onClick = { replyingTicket = ticket }, modifier = Modifier.height(48.dp)) {
                                Text("Reply")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportMetricCard(
    label: String,
    value: String,
    caption: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DeepNavy,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = SoftGold)
            Text(value, style = MaterialTheme.typography.displayMedium, color = androidx.compose.ui.graphics.Color.White)
            Text(caption, style = MaterialTheme.typography.labelSmall, color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.72f))
        }
    }
}
