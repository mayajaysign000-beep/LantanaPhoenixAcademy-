package com.example.data

import android.content.Context
import com.example.R
import com.example.model.Announcement
import com.example.model.Assignment
import com.example.model.CatalogCourse
import com.example.model.CatalogService
import com.example.model.Certificate
import com.example.model.ClientRequest
import com.example.model.Enquiry
import com.example.model.Enrollment
import com.example.model.SupportTicket
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AcademyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to access cloud data.")

    private fun <T> observeQuery(
        path: String,
        expectedUid: String,
        query: Query,
        clazz: Class<T>
    ): Flow<List<T>> = query
        .snapshots()
        .map { snapshot ->
            snapshot.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == expectedUid) {
                handleFirestoreError(toLog, OperationType.LIST, path)
            }
            throw error
        }

    // --- Public-to-signed-in Catalog & Announcements ---

    fun observeAnnouncements(uid: String): Flow<List<Announcement>> =
        observeQuery(
            path = "announcements",
            expectedUid = uid,
            query = db.collection("announcements"),
            clazz = Announcement::class.java
        )

    fun observeManagedCourses(uid: String): Flow<List<CatalogCourse>> =
        observeQuery(
            path = "catalog_courses",
            expectedUid = uid,
            query = db.collection("catalog_courses"),
            clazz = CatalogCourse::class.java
        )

    fun observeManagedServices(uid: String): Flow<List<CatalogService>> =
        observeQuery(
            path = "catalog_services",
            expectedUid = uid,
            query = db.collection("catalog_services"),
            clazz = CatalogService::class.java
        )

    // --- User Profile ---

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveUserProfile(
        fullName: String,
        mobile: String,
        role: String,
        existsAlready: Boolean
    ): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val cleanName = fullName.trim()
            val cleanMobile = mobile.trim()
            val email = auth.currentUser?.email.orEmpty().trim()
            require(cleanName.length in 2..100) { "Full name must be between 2 and 100 characters." }
            require(cleanMobile.length <= 20) { "Mobile number is too long." }
            val safeRole = if (role == "CLIENT") "CLIENT" else "STUDENT"
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path

            if (existsAlready) {
                docRef.update(
                    mapOf(
                        "fullName" to cleanName,
                        "mobile" to cleanMobile,
                        "role" to safeRole,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "fullName" to cleanName,
                        "email" to email.take(120),
                        "mobile" to cleanMobile,
                        "role" to safeRole,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeAllUsers(uid: String): Flow<List<UserProfile>> =
        observeQuery(
            path = "users",
            expectedUid = uid,
            query = db.collection("users"),
            clazz = UserProfile::class.java
        )

    // --- Enquiries ---

    fun observeEnquiries(uid: String, asAdmin: Boolean): Flow<List<Enquiry>> {
        val query = if (asAdmin) db.collection("enquiries")
        else db.collection("enquiries").whereEqualTo("userId", uid)
        return observeQuery("enquiries", uid, query, Enquiry::class.java)
    }

    suspend fun submitEnquiry(
        fullName: String,
        mobile: String,
        email: String,
        interestedItem: String,
        requestType: String,
        message: String
    ): Result<Unit> {
        var docPath = "enquiries"
        return try {
            val uid = requireUserId()
            val cleanName = fullName.trim()
            val cleanMobile = mobile.trim()
            val cleanEmail = email.trim()
            val cleanItem = interestedItem.trim()
            val cleanMessage = message.trim()
            require(cleanName.length in 2..100) { "Please enter your full name (2–100 characters)." }
            require(cleanMobile.length in 7..20) { "Please enter a valid mobile number (7–20 characters)." }
            require(cleanEmail.length in 5..120 && cleanEmail.contains("@")) { "Please enter a valid email address." }
            require(cleanItem.length in 2..140) { "Please select an interested course or service." }
            require(cleanMessage.length <= 1000) { "Message must be 1000 characters or fewer." }
            val allowedTypes = setOf("APPLY", "ENQUIRE", "CONSULTATION", "ACCOUNTING", "PRICING")
            val safeType = if (requestType in allowedTypes) requestType else "ENQUIRE"

            val docRef = db.collection("enquiries").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "fullName" to cleanName,
                    "mobile" to cleanMobile,
                    "email" to cleanEmail,
                    "interestedItem" to cleanItem,
                    "requestType" to safeType,
                    "message" to cleanMessage,
                    "status" to "NEW",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateEnquiryStatus(enquiryId: String, status: String): Result<Unit> {
        val docPath = "enquiries/$enquiryId"
        return try {
            requireUserId()
            require(enquiryId.isNotBlank())
            require(status in setOf("NEW", "CONTACTED", "APPROVED", "CLOSED"))
            db.collection("enquiries").document(enquiryId).update(
                mapOf(
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- Student Portal: Enrollments, Assignments, Certificates ---

    fun observeEnrollments(uid: String, asAdmin: Boolean): Flow<List<Enrollment>> {
        val query = if (asAdmin) db.collection("enrollments")
        else db.collection("enrollments").whereEqualTo("userId", uid)
        return observeQuery("enrollments", uid, query, Enrollment::class.java)
    }

    suspend fun createEnrollment(
        studentUid: String,
        studentEmail: String,
        courseTitle: String,
        progressPercent: Int,
        scheduleText: String,
        materialLink: String
    ): Result<Unit> {
        var docPath = "enrollments"
        return try {
            requireUserId()
            require(studentUid.isNotBlank() && studentUid.length <= 128) { "Student UID is required." }
            require(courseTitle.trim().length in 2..140) { "Course title must be 2–140 characters." }
            val safeProgress = progressPercent.coerceIn(0, 100)
            val docRef = db.collection("enrollments").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to studentUid.trim(),
                    "studentEmail" to studentEmail.trim().take(120),
                    "courseTitle" to courseTitle.trim(),
                    "progressPercent" to safeProgress,
                    "scheduleText" to scheduleText.trim().take(200),
                    "materialLink" to materialLink.trim().take(300),
                    "status" to if (safeProgress >= 100) "COMPLETED" else "ACTIVE",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateEnrollmentProgress(
        enrollmentId: String,
        progressPercent: Int,
        status: String
    ): Result<Unit> {
        val docPath = "enrollments/$enrollmentId"
        return try {
            requireUserId()
            require(status in setOf("ACTIVE", "COMPLETED", "PAUSED"))
            db.collection("enrollments").document(enrollmentId).update(
                mapOf(
                    "progressPercent" to progressPercent.coerceIn(0, 100),
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeAssignments(uid: String, asAdmin: Boolean): Flow<List<Assignment>> {
        val query = if (asAdmin) db.collection("assignments")
        else db.collection("assignments").whereEqualTo("userId", uid)
        return observeQuery("assignments", uid, query, Assignment::class.java)
    }

    suspend fun submitAssignment(
        courseTitle: String,
        title: String,
        submissionNotes: String
    ): Result<Unit> {
        var docPath = "assignments"
        return try {
            val uid = requireUserId()
            require(courseTitle.trim().length in 2..140) { "Please enter a course title." }
            require(title.trim().length in 2..140) { "Please enter an assignment title." }
            require(submissionNotes.trim().length in 2..1000) { "Please add your submission notes." }
            val docRef = db.collection("assignments").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "courseTitle" to courseTitle.trim(),
                    "title" to title.trim(),
                    "submissionNotes" to submissionNotes.trim(),
                    "status" to "SUBMITTED",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observeCertificates(uid: String, asAdmin: Boolean): Flow<List<Certificate>> {
        val query = if (asAdmin) db.collection("certificates")
        else db.collection("certificates").whereEqualTo("userId", uid)
        return observeQuery("certificates", uid, query, Certificate::class.java)
    }

    suspend fun issueCertificate(
        studentUid: String,
        recipientName: String,
        courseTitle: String,
        certificateCode: String,
        issuedDateText: String
    ): Result<Unit> {
        var docPath = "certificates"
        return try {
            requireUserId()
            require(studentUid.trim().length in 1..128) { "Student UID is required." }
            require(recipientName.trim().length in 2..120) { "Recipient name is required." }
            require(courseTitle.trim().length in 2..140) { "Course title is required." }
            require(certificateCode.trim().length in 2..60) { "Certificate code is required." }
            require(issuedDateText.trim().length in 2..40) { "Issued date is required." }
            val docRef = db.collection("certificates").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to studentUid.trim(),
                    "recipientName" to recipientName.trim(),
                    "courseTitle" to courseTitle.trim(),
                    "certificateCode" to certificateCode.trim(),
                    "issuedDateText" to issuedDateText.trim(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // --- Client Portal ---

    fun observeClientRequests(uid: String, asAdmin: Boolean): Flow<List<ClientRequest>> {
        val query = if (asAdmin) db.collection("client_requests")
        else db.collection("client_requests").whereEqualTo("userId", uid)
        return observeQuery("client_requests", uid, query, ClientRequest::class.java)
    }

    suspend fun createClientRequest(
        clientName: String,
        packageOrService: String,
        documentNote: String
    ): Result<Unit> {
        var docPath = "client_requests"
        return try {
            val uid = requireUserId()
            require(clientName.trim().length in 2..120) { "Please enter your name or business name." }
            require(packageOrService.trim().length in 2..140) { "Please select a package or service." }
            require(documentNote.trim().length <= 500) { "Document note must be 500 characters or fewer." }
            val docRef = db.collection("client_requests").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "clientName" to clientName.trim(),
                    "packageOrService" to packageOrService.trim(),
                    "documentNote" to documentNote.trim(),
                    "adminNote" to "",
                    "status" to "REQUESTED",
                    "paymentStatus" to "PENDING",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateClientDocumentNote(requestId: String, documentNote: String): Result<Unit> {
        val docPath = "client_requests/$requestId"
        return try {
            requireUserId()
            require(documentNote.trim().length <= 500) { "Document note must be 500 characters or fewer." }
            db.collection("client_requests").document(requestId).update(
                mapOf(
                    "documentNote" to documentNote.trim(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateClientRequestAdmin(
        requestId: String,
        status: String,
        paymentStatus: String,
        adminNote: String
    ): Result<Unit> {
        val docPath = "client_requests/$requestId"
        return try {
            requireUserId()
            require(status in setOf("REQUESTED", "IN_PROGRESS", "COMPLETED"))
            require(paymentStatus in setOf("PENDING", "INVOICED", "VERIFIED"))
            db.collection("client_requests").document(requestId).update(
                mapOf(
                    "status" to status,
                    "paymentStatus" to paymentStatus,
                    "adminNote" to adminNote.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- Support Tickets ---

    fun observeSupportTickets(uid: String, asAdmin: Boolean): Flow<List<SupportTicket>> {
        val query = if (asAdmin) db.collection("support_tickets")
        else db.collection("support_tickets").whereEqualTo("userId", uid)
        return observeQuery("support_tickets", uid, query, SupportTicket::class.java)
    }

    suspend fun createSupportTicket(
        portalType: String,
        subject: String,
        message: String
    ): Result<Unit> {
        var docPath = "support_tickets"
        return try {
            val uid = requireUserId()
            val safePortal = if (portalType == "CLIENT") "CLIENT" else "STUDENT"
            require(subject.trim().length in 2..140) { "Subject must be 2–140 characters." }
            require(message.trim().length in 2..1000) { "Message must be 2–1000 characters." }
            val docRef = db.collection("support_tickets").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "portalType" to safePortal,
                    "subject" to subject.trim(),
                    "message" to message.trim(),
                    "reply" to "",
                    "status" to "OPEN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun replySupportTicket(ticketId: String, reply: String, status: String): Result<Unit> {
        val docPath = "support_tickets/$ticketId"
        return try {
            requireUserId()
            require(status in setOf("OPEN", "ANSWERED", "CLOSED"))
            db.collection("support_tickets").document(ticketId).update(
                mapOf(
                    "reply" to reply.trim().take(1000),
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- Admin Catalog & Announcements CRUD ---

    suspend fun saveAnnouncement(title: String, body: String, category: String): Result<Unit> {
        var docPath = "announcements"
        return try {
            requireUserId()
            require(title.trim().length in 2..120) { "Title must be 2–120 characters." }
            require(body.trim().length in 2..800) { "Announcement text must be 2–800 characters." }
            val safeCategory = if (category in setOf("GENERAL", "ADMISSION", "COURSE", "SERVICE")) category else "GENERAL"
            val docRef = db.collection("announcements").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "title" to title.trim(),
                    "body" to body.trim(),
                    "category" to safeCategory,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAnnouncement(id: String): Result<Unit> = deleteById("announcements", id)

    suspend fun saveCourse(
        existingId: String?,
        title: String,
        department: String,
        category: String,
        level: String,
        duration: String,
        priceText: String,
        description: String
    ): Result<Unit> {
        var docPath = "catalog_courses"
        return try {
            requireUserId()
            require(title.trim().length in 2..120) { "Course title must be 2–120 characters." }
            require(category.trim().length in 2..60) { "Category must be 2–60 characters." }
            require(description.trim().length in 2..600) { "Description must be 2–600 characters." }
            val safeDept = if (department in setOf("SCHOOL", "COLLEGE", "ENGLISH", "SKILL")) department else "SCHOOL"
            val docRef = if (!existingId.isNullOrBlank()) {
                db.collection("catalog_courses").document(existingId)
            } else {
                db.collection("catalog_courses").document()
            }
            docPath = docRef.path
            if (!existingId.isNullOrBlank()) {
                docRef.update(
                    mapOf(
                        "title" to title.trim(),
                        "department" to safeDept,
                        "category" to category.trim(),
                        "level" to level.trim().take(40),
                        "duration" to duration.trim().take(40),
                        "priceText" to priceText.trim().take(40),
                        "description" to description.trim(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "title" to title.trim(),
                        "department" to safeDept,
                        "category" to category.trim(),
                        "level" to level.trim().take(40),
                        "duration" to duration.trim().take(40),
                        "priceText" to priceText.trim().take(40),
                        "description" to description.trim(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCourse(id: String): Result<Unit> = deleteById("catalog_courses", id)

    suspend fun saveService(
        existingId: String?,
        title: String,
        department: String,
        priceText: String,
        description: String,
        disclaimer: String
    ): Result<Unit> {
        var docPath = "catalog_services"
        return try {
            requireUserId()
            require(title.trim().length in 2..120) { "Service title must be 2–120 characters." }
            require(description.trim().length in 2..600) { "Description must be 2–600 characters." }
            val safeDept = if (department in setOf("ACCOUNTING", "DIGITAL", "MARKETING")) department else "ACCOUNTING"
            val docRef = if (!existingId.isNullOrBlank()) {
                db.collection("catalog_services").document(existingId)
            } else {
                db.collection("catalog_services").document()
            }
            docPath = docRef.path
            if (!existingId.isNullOrBlank()) {
                docRef.update(
                    mapOf(
                        "title" to title.trim(),
                        "department" to safeDept,
                        "priceText" to priceText.trim().take(50),
                        "description" to description.trim(),
                        "disclaimer" to disclaimer.trim().take(240),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "title" to title.trim(),
                        "department" to safeDept,
                        "priceText" to priceText.trim().take(50),
                        "description" to description.trim(),
                        "disclaimer" to disclaimer.trim().take(240),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteService(id: String): Result<Unit> = deleteById("catalog_services", id)

    private suspend fun deleteById(collection: String, id: String): Result<Unit> {
        val docPath = "$collection/$id"
        return try {
            requireUserId()
            require(id.isNotBlank())
            db.collection(collection).document(id).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
