package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import com.example.model.Assignment
import com.example.model.CatalogCourse
import com.example.model.CatalogService
import com.example.model.Certificate
import com.example.model.ClientRequest
import com.example.model.Enquiry
import com.example.model.Enrollment
import com.example.model.PortalTab
import com.example.model.SupportTicket
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.AcademyLogoBadge
import com.example.ui.components.StatusPill
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.DeepNavy

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PortalsScreen(
    isAdmin: Boolean,
    authDisplayName: String,
    authEmail: String,
    activePortal: PortalTab,
    onPortalChange: (PortalTab) -> Unit,
    profileState: UiState<UserProfile?>,
    announcementsState: UiState<List<Announcement>>,
    managedCoursesState: UiState<List<CatalogCourse>>,
    managedServicesState: UiState<List<CatalogService>>,
    enquiriesState: UiState<List<Enquiry>>,
    enrollmentsState: UiState<List<Enrollment>>,
    assignmentsState: UiState<List<Assignment>>,
    certificatesState: UiState<List<Certificate>>,
    clientRequestsState: UiState<List<ClientRequest>>,
    ticketsState: UiState<List<SupportTicket>>,
    allUsersState: UiState<List<UserProfile>>,
    onSaveProfile: (String, String, String, Boolean, () -> Unit) -> Unit,
    onSubmitAssignment: (String, String, String, () -> Unit) -> Unit,
    onCreateClientRequest: (String, String, String, () -> Unit) -> Unit,
    onUpdateClientDocNote: (String, String, () -> Unit) -> Unit,
    onCreateTicket: (String, String, String, () -> Unit) -> Unit,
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
    onUpdateClientRequestAdmin: (String, String, String, String, () -> Unit) -> Unit,
    onReplyTicket: (String, String, String, () -> Unit) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val existingProfile = (profileState as? UiState.Success)?.data
    val displayName = existingProfile?.fullName?.ifBlank { authDisplayName } ?: authDisplayName.ifBlank { "Academy Member" }
    val availableTabs = remember(isAdmin) {
        if (isAdmin) listOf(PortalTab.STUDENT, PortalTab.CLIENT, PortalTab.ADMIN)
        else listOf(PortalTab.STUDENT, PortalTab.CLIENT)
    }
    val resolvedPortal = if (activePortal == PortalTab.ADMIN && !isAdmin) PortalTab.STUDENT else activePortal
    var showEditProfile by remember { mutableStateOf(false) }

    if (showEditProfile) {
        var name by remember(existingProfile) { mutableStateOf(displayName) }
        var mobile by remember(existingProfile) { mutableStateOf(existingProfile?.mobile.orEmpty()) }
        var role by remember(existingProfile) { mutableStateOf(existingProfile?.role ?: "STUDENT") }
        AlertDialog(
            onDismissRequest = { showEditProfile = false },
            title = { Text("Update Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(mobile, { mobile = it }, label = { Text("Mobile Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("Primary Portal", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("STUDENT", "CLIENT").forEach { r ->
                            FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveProfile(name, mobile, role, existingProfile != null) { showEditProfile = false }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showEditProfile = false }) { Text("Cancel") } }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Profile Banner
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = DeepNavy,
                border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AcademyLogoBadge(size = 52.dp, borderWidth = 2.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(displayName, style = MaterialTheme.typography.titleMedium, color = androidx.compose.ui.graphics.Color.White)
                        Text(authEmail, style = MaterialTheme.typography.bodySmall, color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.78f))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                            StatusPill(existingProfile?.role ?: "STUDENT", "GOLD")
                            if (isAdmin) StatusPill("ADMIN", "SUCCESS")
                        }
                    }
                    IconButton(onClick = { showEditProfile = true }, modifier = Modifier.testTag("edit_profile_button")) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit profile", tint = androidx.compose.ui.graphics.Color.White)
                    }
                }
            }
        }

        // Portal Tabs + Sign out
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PrimaryTabRow(
                    selectedTabIndex = availableTabs.indexOf(resolvedPortal).coerceAtLeast(0)
                ) {
                    availableTabs.forEach { tab ->
                        Tab(
                            selected = resolvedPortal == tab,
                            onClick = { onPortalChange(tab) },
                            text = {
                                Text(
                                    when (tab) {
                                        PortalTab.STUDENT -> "Student"
                                        PortalTab.CLIENT -> "Client"
                                        PortalTab.ADMIN -> "Admin"
                                    },
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.testTag("portal_tab_${tab.name.lowercase()}")
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.height(48.dp).testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Sign Out")
                    }
                }
            }
        }

        // Active Portal Body
        item {
            when (resolvedPortal) {
                PortalTab.STUDENT -> StudentPortalContent(
                    enrollmentsState = enrollmentsState,
                    assignmentsState = assignmentsState,
                    certificatesState = certificatesState,
                    announcementsState = announcementsState,
                    ticketsState = ticketsState,
                    onSubmitAssignment = onSubmitAssignment,
                    onCreateTicket = { subj, msg, done -> onCreateTicket("STUDENT", subj, msg, done) }
                )

                PortalTab.CLIENT -> ClientPortalContent(
                    defaultName = displayName,
                    clientRequestsState = clientRequestsState,
                    ticketsState = ticketsState,
                    onCreateRequest = onCreateClientRequest,
                    onUpdateDocNote = onUpdateClientDocNote,
                    onCreateTicket = { subj, msg, done -> onCreateTicket("CLIENT", subj, msg, done) }
                )

                PortalTab.ADMIN -> AdminDashboardContent(
                    enquiriesState = enquiriesState,
                    announcementsState = announcementsState,
                    managedCoursesState = managedCoursesState,
                    managedServicesState = managedServicesState,
                    usersState = allUsersState,
                    enrollmentsState = enrollmentsState,
                    clientRequestsState = clientRequestsState,
                    ticketsState = ticketsState,
                    onUpdateEnquiryStatus = onUpdateEnquiryStatus,
                    onSaveAnnouncement = onSaveAnnouncement,
                    onDeleteAnnouncement = onDeleteAnnouncement,
                    onSaveCourse = onSaveCourse,
                    onDeleteCourse = onDeleteCourse,
                    onSaveService = onSaveService,
                    onDeleteService = onDeleteService,
                    onCreateEnrollment = onCreateEnrollment,
                    onUpdateEnrollment = onUpdateEnrollment,
                    onIssueCertificate = onIssueCertificate,
                    onUpdateClientRequest = onUpdateClientRequestAdmin,
                    onReplyTicket = onReplyTicket
                )
            }
        }

        item { Spacer(Modifier.height(18.dp)) }
    }
}
