package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.DesignServices
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.AcademyRepository
import com.example.data.attemptAutoSignIn
import com.example.data.signOutFromAcademy
import com.example.model.Announcement
import com.example.model.AppDestination
import com.example.model.Assignment
import com.example.model.BOOTSTRAPPED_ADMIN_EMAIL
import com.example.model.CatalogCourse
import com.example.model.CatalogService
import com.example.model.Certificate
import com.example.model.ClientRequest
import com.example.model.Enquiry
import com.example.model.Enrollment
import com.example.model.OfficialCatalog
import com.example.model.PortalTab
import com.example.model.RequestType
import com.example.model.ServiceDepartment
import com.example.model.SupportTicket
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.viewmodel.AcademyAuthenticatedViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun AcademyApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onUnauthenticated = {},
            scope = scope
        )
    }

    var destination by remember { mutableStateOf(AppDestination.HOME) }
    var serviceDepartment by remember { mutableStateOf(ServiceDepartment.ACCOUNTING) }
    var enquiryItem by remember { mutableStateOf("") }
    var enquiryType by remember { mutableStateOf(RequestType.ENQUIRE) }
    var activePortal by remember { mutableStateOf(PortalTab.STUDENT) }

    BackHandler(enabled = destination != AppDestination.HOME) {
        destination = AppDestination.HOME
    }

    val signedInUser = currentUser
    if (signedInUser != null) {
        key(signedInUser.uid) {
            val isAdmin = signedInUser.email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) &&
                signedInUser.isEmailVerified
            val authVm: AcademyAuthenticatedViewModel = viewModel(
                key = signedInUser.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val dbId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(dbId)
                        AcademyAuthenticatedViewModel(AcademyRepository(db), signedInUser.uid, isAdmin)
                    }
                }
            )
            val feedback by authVm.feedbackMessage.collectAsStateWithLifecycle()
            LaunchedEffect(feedback) {
                feedback?.let {
                    snackbarHostState.showSnackbar(it)
                    authVm.clearFeedback()
                }
            }

            val profileState by authVm.userProfile.collectAsStateWithLifecycle()
            val announcementsState by authVm.announcements.collectAsStateWithLifecycle()
            val managedCoursesState by authVm.managedCourses.collectAsStateWithLifecycle()
            val managedServicesState by authVm.managedServices.collectAsStateWithLifecycle()
            val enquiriesState by authVm.enquiries.collectAsStateWithLifecycle()
            val enrollmentsState by authVm.enrollments.collectAsStateWithLifecycle()
            val assignmentsState by authVm.assignments.collectAsStateWithLifecycle()
            val certificatesState by authVm.certificates.collectAsStateWithLifecycle()
            val clientRequestsState by authVm.clientRequests.collectAsStateWithLifecycle()
            val ticketsState by authVm.supportTickets.collectAsStateWithLifecycle()
            val allUsersState by authVm.allUsers.collectAsStateWithLifecycle()
            val isSubmitting by authVm.isSubmitting.collectAsStateWithLifecycle()

            val mergedCourses = remember(managedCoursesState) {
                val managed = (managedCoursesState as? UiState.Success)?.data.orEmpty()
                OfficialCatalog.courses + managed
            }
            val mergedServices = remember(managedServicesState) {
                val managed = (managedServicesState as? UiState.Success)?.data.orEmpty()
                OfficialCatalog.services + managed
            }

            AcademyScaffold(
                destination = destination,
                onSelectDestination = { destination = it },
                snackbarHostState = snackbarHostState
            ) {
                AcademyDestinationContent(
                    destination = destination,
                    isSignedIn = true,
                    isAdmin = isAdmin,
                    authDisplayName = signedInUser.displayName.orEmpty(),
                    authEmail = signedInUser.email.orEmpty(),
                    courses = mergedCourses,
                    services = mergedServices,
                    serviceDepartment = serviceDepartment,
                    onServiceDepartmentChange = { serviceDepartment = it },
                    enquiryItem = enquiryItem,
                    enquiryType = enquiryType,
                    activePortal = activePortal,
                    onPortalChange = { activePortal = it },
                    isSubmitting = isSubmitting,
                    profileState = profileState,
                    announcementsState = announcementsState,
                    managedCoursesState = managedCoursesState,
                    managedServicesState = managedServicesState,
                    enquiriesState = enquiriesState,
                    enrollmentsState = enrollmentsState,
                    assignmentsState = assignmentsState,
                    certificatesState = certificatesState,
                    clientRequestsState = clientRequestsState,
                    ticketsState = ticketsState,
                    allUsersState = allUsersState,
                    onNavigateCourses = { destination = AppDestination.COURSES },
                    onNavigateServices = { dept ->
                        serviceDepartment = dept
                        destination = AppDestination.SERVICES
                    },
                    onOpenEnquiry = { item, type ->
                        enquiryItem = item
                        enquiryType = type
                        destination = AppDestination.ENQUIRE
                    },
                    onOpenPortal = { tab ->
                        activePortal = tab
                        destination = AppDestination.PORTALS
                    },
                    onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                    onAuthError = { msg -> /* handled via snackbar below if needed */ },
                    onSubmitEnquiry = authVm::submitEnquiry,
                    onSaveProfile = authVm::saveProfile,
                    onSubmitAssignment = authVm::submitAssignment,
                    onCreateClientRequest = authVm::createClientRequest,
                    onUpdateClientDocNote = authVm::updateClientDocumentNote,
                    onCreateTicket = authVm::createSupportTicket,
                    onUpdateEnquiryStatus = authVm::updateEnquiryStatus,
                    onSaveAnnouncement = authVm::saveAnnouncement,
                    onDeleteAnnouncement = authVm::deleteAnnouncement,
                    onSaveCourse = authVm::saveCourse,
                    onDeleteCourse = authVm::deleteCourse,
                    onSaveService = authVm::saveService,
                    onDeleteService = authVm::deleteService,
                    onCreateEnrollment = authVm::createEnrollment,
                    onUpdateEnrollment = authVm::updateEnrollmentProgress,
                    onIssueCertificate = authVm::issueCertificate,
                    onUpdateClientRequestAdmin = authVm::updateClientRequestAdmin,
                    onReplyTicket = authVm::replySupportTicket,
                    onSignOut = {
                        signOutFromAcademy(credentialManager, scope) {
                            currentUser = null
                            activePortal = PortalTab.STUDENT
                            destination = AppDestination.HOME
                        }
                    }
                )
            }
        }
    } else {
        var authErrorMessage by remember { mutableStateOf<String?>(null) }
        LaunchedEffect(authErrorMessage) {
            authErrorMessage?.let {
                snackbarHostState.showSnackbar(it)
                authErrorMessage = null
            }
        }

        AcademyScaffold(
            destination = destination,
            onSelectDestination = { destination = it },
            snackbarHostState = snackbarHostState
        ) {
            AcademyDestinationContent(
                destination = destination,
                isSignedIn = false,
                isAdmin = false,
                authDisplayName = "",
                authEmail = "",
                courses = OfficialCatalog.courses,
                services = OfficialCatalog.services,
                serviceDepartment = serviceDepartment,
                onServiceDepartmentChange = { serviceDepartment = it },
                enquiryItem = enquiryItem,
                enquiryType = enquiryType,
                activePortal = activePortal,
                onPortalChange = { activePortal = it },
                isSubmitting = false,
                profileState = UiState.Success(null),
                announcementsState = UiState.Success(emptyList()),
                managedCoursesState = UiState.Success(emptyList()),
                managedServicesState = UiState.Success(emptyList()),
                enquiriesState = UiState.Success(emptyList()),
                enrollmentsState = UiState.Success(emptyList()),
                assignmentsState = UiState.Success(emptyList()),
                certificatesState = UiState.Success(emptyList()),
                clientRequestsState = UiState.Success(emptyList()),
                ticketsState = UiState.Success(emptyList()),
                allUsersState = UiState.Success(emptyList()),
                onNavigateCourses = { destination = AppDestination.COURSES },
                onNavigateServices = { dept ->
                    serviceDepartment = dept
                    destination = AppDestination.SERVICES
                },
                onOpenEnquiry = { item, type ->
                    enquiryItem = item
                    enquiryType = type
                    destination = AppDestination.ENQUIRE
                },
                onOpenPortal = { tab ->
                    activePortal = tab
                    destination = AppDestination.PORTALS
                },
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onAuthError = { authErrorMessage = it },
                onSubmitEnquiry = { _, _, _, _, _, _, _ -> },
                onSaveProfile = { _, _, _, _, _ -> },
                onSubmitAssignment = { _, _, _, _ -> },
                onCreateClientRequest = { _, _, _, _ -> },
                onUpdateClientDocNote = { _, _, _ -> },
                onCreateTicket = { _, _, _, _ -> },
                onUpdateEnquiryStatus = { _, _ -> },
                onSaveAnnouncement = { _, _, _, _ -> },
                onDeleteAnnouncement = {},
                onSaveCourse = { _, _, _, _, _, _, _, _, _ -> },
                onDeleteCourse = {},
                onSaveService = { _, _, _, _, _, _, _ -> },
                onDeleteService = {},
                onCreateEnrollment = { _, _, _, _, _, _, _ -> },
                onUpdateEnrollment = { _, _, _ -> },
                onIssueCertificate = { _, _, _, _, _, _ -> },
                onUpdateClientRequestAdmin = { _, _, _, _, _ -> },
                onReplyTicket = { _, _, _, _ -> },
                onSignOut = {}
            )
        }
    }
}

@Composable
private fun AcademyScaffold(
    destination: AppDestination,
    onSelectDestination: (AppDestination) -> Unit,
    snackbarHostState: SnackbarHostState,
    content: @Composable () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        AppDestination.entries.forEach { dest ->
                            NavigationBarItem(
                                selected = destination == dest,
                                onClick = { onSelectDestination(dest) },
                                icon = { Icon(dest.icon(destination == dest), contentDescription = dest.label) },
                                label = { Text(dest.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${dest.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            if (useRail) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavigationRail {
                        AppDestination.entries.forEach { dest ->
                            NavigationRailItem(
                                selected = destination == dest,
                                onClick = { onSelectDestination(dest) },
                                icon = { Icon(dest.icon(destination == dest), contentDescription = dest.label) },
                                label = { Text(dest.label, maxLines = 1) },
                                modifier = Modifier.testTag("rail_${dest.name.lowercase()}")
                            )
                        }
                    }
                    Box(modifier = Modifier.weight(1f).fillMaxSize()) { content() }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) { content() }
            }
        }
    }
}

@Composable
private fun AcademyDestinationContent(
    destination: AppDestination,
    isSignedIn: Boolean,
    isAdmin: Boolean,
    authDisplayName: String,
    authEmail: String,
    courses: List<CatalogCourse>,
    services: List<CatalogService>,
    serviceDepartment: ServiceDepartment,
    onServiceDepartmentChange: (ServiceDepartment) -> Unit,
    enquiryItem: String,
    enquiryType: RequestType,
    activePortal: PortalTab,
    onPortalChange: (PortalTab) -> Unit,
    isSubmitting: Boolean,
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
    onNavigateCourses: () -> Unit,
    onNavigateServices: (ServiceDepartment) -> Unit,
    onOpenEnquiry: (String, RequestType) -> Unit,
    onOpenPortal: (PortalTab) -> Unit,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onSubmitEnquiry: (String, String, String, String, String, String, () -> Unit) -> Unit,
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
    onSignOut: () -> Unit
) {
    when (destination) {
        AppDestination.HOME -> {
            val featuredCourses = remember(courses) {
                courses.filter { it.priceText.startsWith("₹") }.ifEmpty { courses.take(3) }
            }
            val accountingHighlights = remember(services) {
                services.filter { it.department == ServiceDepartment.ACCOUNTING.name && it.priceText.startsWith("₹") }
            }
            HomeScreen(
                isSignedIn = isSignedIn,
                isAdmin = isAdmin,
                userName = (profileState as? UiState.Success)?.data?.fullName?.ifBlank { authDisplayName } ?: authDisplayName.ifBlank { null },
                featuredCourses = featuredCourses,
                accountingHighlights = accountingHighlights,
                announcementsState = announcementsState,
                onExploreCourses = onNavigateCourses,
                onExploreServices = onNavigateServices,
                onOpenEnquiry = onOpenEnquiry,
                onOpenPortal = onOpenPortal
            )
        }

        AppDestination.COURSES -> CoursesScreen(
            courses = courses,
            onApplyOrEnquire = onOpenEnquiry
        )

        AppDestination.SERVICES -> ServicesScreen(
            services = services,
            selectedDepartment = serviceDepartment,
            onDepartmentChange = onServiceDepartmentChange,
            onRequestService = onOpenEnquiry
        )

        AppDestination.ENQUIRE -> EnquiryScreen(
            isSignedIn = isSignedIn,
            defaultName = (profileState as? UiState.Success)?.data?.fullName?.ifBlank { authDisplayName } ?: authDisplayName,
            defaultEmail = authEmail,
            initialItem = enquiryItem,
            initialRequestType = enquiryType,
            isSubmitting = isSubmitting,
            enquiriesState = enquiriesState,
            onAuthSuccess = onAuthSuccess,
            onAuthError = onAuthError,
            onSubmit = onSubmitEnquiry
        )

        AppDestination.PORTALS -> {
            if (!isSignedIn) {
                AuthScreen(onAuthSuccess = onAuthSuccess, onAuthError = onAuthError)
            } else {
                PortalsScreen(
                    isAdmin = isAdmin,
                    authDisplayName = authDisplayName,
                    authEmail = authEmail,
                    activePortal = activePortal,
                    onPortalChange = onPortalChange,
                    profileState = profileState,
                    announcementsState = announcementsState,
                    managedCoursesState = managedCoursesState,
                    managedServicesState = managedServicesState,
                    enquiriesState = enquiriesState,
                    enrollmentsState = enrollmentsState,
                    assignmentsState = assignmentsState,
                    certificatesState = certificatesState,
                    clientRequestsState = clientRequestsState,
                    ticketsState = ticketsState,
                    allUsersState = allUsersState,
                    onSaveProfile = onSaveProfile,
                    onSubmitAssignment = onSubmitAssignment,
                    onCreateClientRequest = onCreateClientRequest,
                    onUpdateClientDocNote = onUpdateClientDocNote,
                    onCreateTicket = onCreateTicket,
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
                    onUpdateClientRequestAdmin = onUpdateClientRequestAdmin,
                    onReplyTicket = onReplyTicket,
                    onSignOut = onSignOut
                )
            }
        }
    }
}

private fun AppDestination.icon(selected: Boolean): ImageVector = when (this) {
    AppDestination.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    AppDestination.COURSES -> if (selected) Icons.Rounded.School else Icons.Outlined.School
    AppDestination.SERVICES -> if (selected) Icons.Rounded.DesignServices else Icons.Outlined.DesignServices
    AppDestination.ENQUIRE -> if (selected) Icons.Rounded.EditNote else Icons.Outlined.EditNote
    AppDestination.PORTALS -> if (selected) Icons.Rounded.AccountCircle else Icons.Outlined.AccountCircle
}
