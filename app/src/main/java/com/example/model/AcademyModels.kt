package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val BOOTSTRAPPED_ADMIN_EMAIL = "www.durgadevi2000@gmail.com"
const val ACADEMY_EMAIL = "lantanaphoenix@gmail.com"
const val ACADEMY_INSTAGRAM_HANDLE = "@lantanaphoenixacademy"
const val ACADEMY_INSTAGRAM_URL = "https://instagram.com/lantanaphoenixacademy"
const val GOV_APPROVAL_DISCLAIMER =
    "Government application approval is subject to the relevant government authority."

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class AppDestination(val label: String) {
    HOME("Home"),
    COURSES("Courses"),
    SERVICES("Services"),
    ENQUIRE("Enquire"),
    PORTALS("Portals")
}

enum class CourseDepartment(val label: String) {
    SCHOOL("School"),
    COLLEGE("College"),
    ENGLISH("English"),
    SKILL("Skills")
}

enum class ServiceDepartment(val label: String) {
    ACCOUNTING("Accounting"),
    DIGITAL("Digital"),
    MARKETING("Marketing")
}

enum class RequestType(val label: String) {
    APPLY("Apply Now"),
    ENQUIRE("Enquire Now"),
    CONSULTATION("Book a Consultation"),
    ACCOUNTING("Accounting Support"),
    PRICING("Contact for Pricing")
}

enum class EnquiryStatus(val label: String) {
    NEW("New"),
    CONTACTED("Contacted"),
    APPROVED("Approved"),
    CLOSED("Closed")
}

enum class PortalTab(val label: String) {
    STUDENT("Student Portal"),
    CLIENT("Client Portal"),
    ADMIN("Admin Dashboard")
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val mobile: String = "",
    val role: String = "STUDENT",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CatalogCourse(
    @DocumentId val id: String = "",
    val title: String = "",
    val department: String = "SCHOOL",
    val category: String = "",
    val level: String = "",
    val duration: String = "",
    val priceText: String = "",
    val description: String = "",
    val isOfficialSeed: Boolean = false,
    val subjects: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CatalogService(
    @DocumentId val id: String = "",
    val title: String = "",
    val department: String = "ACCOUNTING",
    val priceText: String = "",
    val description: String = "",
    val disclaimer: String = "",
    val highlights: List<String> = emptyList(),
    val isOfficialSeed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "GENERAL",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Enquiry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val mobile: String = "",
    val email: String = "",
    val interestedItem: String = "",
    val requestType: String = "ENQUIRE",
    val message: String = "",
    val status: String = "NEW",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Enrollment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentEmail: String = "",
    val courseTitle: String = "",
    val progressPercent: Long = 0L,
    val scheduleText: String = "",
    val materialLink: String = "",
    val status: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Assignment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val courseTitle: String = "",
    val title: String = "",
    val submissionNotes: String = "",
    val status: String = "SUBMITTED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Certificate(
    @DocumentId val id: String = "",
    val userId: String = "",
    val recipientName: String = "",
    val courseTitle: String = "",
    val certificateCode: String = "",
    val issuedDateText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ClientRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val clientName: String = "",
    val packageOrService: String = "",
    val documentNote: String = "",
    val adminNote: String = "",
    val status: String = "REQUESTED",
    val paymentStatus: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val portalType: String = "STUDENT",
    val subject: String = "",
    val message: String = "",
    val reply: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

inline fun <reified T : Enum<T>> safeEnum(raw: String?, default: T): T =
    enumValues<T>().firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: default
