package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcademyRepository
import com.example.model.Announcement
import com.example.model.Assignment
import com.example.model.CatalogCourse
import com.example.model.CatalogService
import com.example.model.Certificate
import com.example.model.ClientRequest
import com.example.model.Enquiry
import com.example.model.Enrollment
import com.example.model.SupportTicket
import com.example.model.UiState
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AcademyAuthenticatedViewModel(
    private val repository: AcademyRepository,
    val currentUserId: String,
    val isAdmin: Boolean
) : ViewModel() {

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private fun <T> Flow<T>.asUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to load $label."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).asUiState("profile")

    val announcements: StateFlow<UiState<List<Announcement>>> =
        repository.observeAnnouncements(currentUserId).asUiState("announcements")

    val managedCourses: StateFlow<UiState<List<CatalogCourse>>> =
        repository.observeManagedCourses(currentUserId).asUiState("courses")

    val managedServices: StateFlow<UiState<List<CatalogService>>> =
        repository.observeManagedServices(currentUserId).asUiState("services")

    val enquiries: StateFlow<UiState<List<Enquiry>>> =
        repository.observeEnquiries(currentUserId, isAdmin).asUiState("enquiries")

    val enrollments: StateFlow<UiState<List<Enrollment>>> =
        repository.observeEnrollments(currentUserId, isAdmin).asUiState("enrollments")

    val assignments: StateFlow<UiState<List<Assignment>>> =
        repository.observeAssignments(currentUserId, isAdmin).asUiState("assignments")

    val certificates: StateFlow<UiState<List<Certificate>>> =
        repository.observeCertificates(currentUserId, isAdmin).asUiState("certificates")

    val clientRequests: StateFlow<UiState<List<ClientRequest>>> =
        repository.observeClientRequests(currentUserId, isAdmin).asUiState("client requests")

    val supportTickets: StateFlow<UiState<List<SupportTicket>>> =
        repository.observeSupportTickets(currentUserId, isAdmin).asUiState("support requests")

    val allUsers: StateFlow<UiState<List<UserProfile>>> =
        if (isAdmin) repository.observeAllUsers(currentUserId).asUiState("users")
        else flowOf<UiState<List<UserProfile>>>(UiState.Success(emptyList()))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Success(emptyList()))

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    private fun runAction(successMessage: String, onSuccess: () -> Unit = {}, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = block()
            _isSubmitting.value = false
            result.fold(
                onSuccess = {
                    _feedbackMessage.value = successMessage
                    onSuccess()
                },
                onFailure = { err ->
                    _feedbackMessage.value = err.localizedMessage ?: "Action could not be completed."
                }
            )
        }
    }

    fun saveProfile(fullName: String, mobile: String, role: String, existsAlready: Boolean, onDone: () -> Unit = {}) {
        runAction("Profile updated successfully.", onDone) {
            repository.saveUserProfile(fullName, mobile, role, existsAlready)
        }
    }

    fun submitEnquiry(
        fullName: String,
        mobile: String,
        email: String,
        interestedItem: String,
        requestType: String,
        message: String,
        onDone: () -> Unit
    ) {
        runAction("Your request has been saved to Lantana Phoenix Academy.", onDone) {
            repository.submitEnquiry(fullName, mobile, email, interestedItem, requestType, message)
        }
    }

    fun updateEnquiryStatus(enquiryId: String, status: String) {
        runAction("Enquiry status updated to $status.") {
            repository.updateEnquiryStatus(enquiryId, status)
        }
    }

    fun submitAssignment(courseTitle: String, title: String, notes: String, onDone: () -> Unit) {
        runAction("Assignment submitted successfully.", onDone) {
            repository.submitAssignment(courseTitle, title, notes)
        }
    }

    fun createClientRequest(clientName: String, packageOrService: String, docNote: String, onDone: () -> Unit) {
        runAction("Service request submitted. Payment status starts as Pending.", onDone) {
            repository.createClientRequest(clientName, packageOrService, docNote)
        }
    }

    fun updateClientDocumentNote(requestId: String, docNote: String, onDone: () -> Unit) {
        runAction("Document notes updated.", onDone) {
            repository.updateClientDocumentNote(requestId, docNote)
        }
    }

    fun updateClientRequestAdmin(requestId: String, status: String, paymentStatus: String, adminNote: String, onDone: () -> Unit) {
        runAction("Client request updated.", onDone) {
            repository.updateClientRequestAdmin(requestId, status, paymentStatus, adminNote)
        }
    }

    fun createSupportTicket(portalType: String, subject: String, message: String, onDone: () -> Unit) {
        runAction("Support request submitted.", onDone) {
            repository.createSupportTicket(portalType, subject, message)
        }
    }

    fun replySupportTicket(ticketId: String, reply: String, status: String, onDone: () -> Unit) {
        runAction("Support reply saved.", onDone) {
            repository.replySupportTicket(ticketId, reply, status)
        }
    }

    fun saveAnnouncement(title: String, body: String, category: String, onDone: () -> Unit) {
        runAction("Announcement published.", onDone) {
            repository.saveAnnouncement(title, body, category)
        }
    }

    fun deleteAnnouncement(id: String) {
        runAction("Announcement removed.") { repository.deleteAnnouncement(id) }
    }

    fun saveCourse(
        existingId: String?,
        title: String,
        department: String,
        category: String,
        level: String,
        duration: String,
        priceText: String,
        description: String,
        onDone: () -> Unit
    ) {
        runAction(if (existingId.isNullOrBlank()) "Course added." else "Course updated.", onDone) {
            repository.saveCourse(existingId, title, department, category, level, duration, priceText, description)
        }
    }

    fun deleteCourse(id: String) {
        runAction("Course deleted.") { repository.deleteCourse(id) }
    }

    fun saveService(
        existingId: String?,
        title: String,
        department: String,
        priceText: String,
        description: String,
        disclaimer: String,
        onDone: () -> Unit
    ) {
        runAction(if (existingId.isNullOrBlank()) "Service added." else "Service updated.", onDone) {
            repository.saveService(existingId, title, department, priceText, description, disclaimer)
        }
    }

    fun deleteService(id: String) {
        runAction("Service deleted.") { repository.deleteService(id) }
    }

    fun createEnrollment(
        studentUid: String,
        studentEmail: String,
        courseTitle: String,
        progressPercent: Int,
        scheduleText: String,
        materialLink: String,
        onDone: () -> Unit
    ) {
        runAction("Student enrolled successfully.", onDone) {
            repository.createEnrollment(studentUid, studentEmail, courseTitle, progressPercent, scheduleText, materialLink)
        }
    }

    fun updateEnrollmentProgress(enrollmentId: String, progressPercent: Int, status: String) {
        runAction("Enrollment updated.") {
            repository.updateEnrollmentProgress(enrollmentId, progressPercent, status)
        }
    }

    fun issueCertificate(
        studentUid: String,
        recipientName: String,
        courseTitle: String,
        certificateCode: String,
        issuedDateText: String,
        onDone: () -> Unit
    ) {
        runAction("Certificate issued to student.", onDone) {
            repository.issueCertificate(studentUid, recipientName, courseTitle, certificateCode, issuedDateText)
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5000L
    }
}
