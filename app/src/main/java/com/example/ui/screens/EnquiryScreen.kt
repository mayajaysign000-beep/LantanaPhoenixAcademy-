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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.GoogleSignInButton
import com.example.model.Enquiry
import com.example.model.OfficialCatalog
import com.example.model.RequestType
import com.example.model.UiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.InfoDisclaimerBanner
import com.example.ui.components.LoadingStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EnquiryScreen(
    isSignedIn: Boolean,
    defaultName: String,
    defaultEmail: String,
    initialItem: String,
    initialRequestType: RequestType,
    isSubmitting: Boolean,
    enquiriesState: UiState<List<Enquiry>>,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onSubmit: (
        fullName: String,
        mobile: String,
        email: String,
        interestedItem: String,
        requestType: String,
        message: String,
        onDone: () -> Unit
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var fullName by remember(defaultName) { mutableStateOf(defaultName) }
    var mobile by remember { mutableStateOf("") }
    var email by remember(defaultEmail) { mutableStateOf(defaultEmail) }
    var interestedItem by remember(initialItem) {
        mutableStateOf(initialItem.ifBlank { OfficialCatalog.allOfferingTitles.first() })
    }
    var requestType by remember(initialRequestType) { mutableStateOf(initialRequestType) }
    var message by remember { mutableStateOf("") }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var submittedConfirmation by remember { mutableStateOf(false) }

    LaunchedEffect(initialItem) {
        if (initialItem.isNotBlank()) {
            interestedItem = initialItem
            submittedConfirmation = false
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                title = "Admission & Booking",
                subtitle = "Apply, enquire, book a consultation, or request service pricing"
            )
        }

        if (!isSignedIn) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "Sign in to submit & track requests",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "To protect your contact details and save your request directly to our cloud database, please sign in with Google before submitting.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        GoogleSignInButton(
                            onAuthSuccess = onAuthSuccess,
                            onAuthError = onAuthError,
                            label = "Sign in with Google to Submit",
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "enquiry_sign_in_button"
                        )
                    }
                }
            }
        }

        if (submittedConfirmation) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = StatusSuccessContainer,
                    border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = StatusSuccess)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Request saved! You can track its status below under My Submitted Requests.",
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusSuccess
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Request Type", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RequestType.entries.forEach { type ->
                            FilterChip(
                                selected = requestType == type,
                                onClick = { requestType = type },
                                label = { Text(type.label) },
                                modifier = Modifier.testTag("request_type_${type.name.lowercase()}")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it; validationError = null },
                        label = { Text("Full Name *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("enquiry_name_input")
                    )

                    OutlinedTextField(
                        value = mobile,
                        onValueChange = { mobile = it; validationError = null },
                        label = { Text("Mobile Number *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("enquiry_mobile_input")
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; validationError = null },
                        label = { Text("Email Address *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("enquiry_email_input")
                    )

                    ExposedDropdownMenuBox(
                        expanded = dropdownExpanded,
                        onExpandedChange = { dropdownExpanded = !dropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = interestedItem,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Interested Course or Service *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                                .testTag("enquiry_course_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            OfficialCatalog.allOfferingTitles.forEach { title ->
                                DropdownMenuItem(
                                    text = { Text(title, maxLines = 2) },
                                    onClick = {
                                        interestedItem = title
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it; validationError = null },
                        label = { Text("Message (Optional)") },
                        placeholder = { Text("Share batch preference, bill volume, or questions…") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("enquiry_message_input")
                    )

                    validationError?.let { err ->
                        Text(
                            err,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Button(
                        onClick = {
                            if (!isSignedIn) {
                                validationError = "Please sign in with Google above so we can save your request securely."
                                return@Button
                            }
                            val nameTrim = fullName.trim()
                            val mobileDigits = mobile.filter { it.isDigit() }
                            val emailTrim = email.trim()
                            when {
                                nameTrim.length < 2 -> validationError = "Please enter your full name."
                                mobileDigits.length < 7 -> validationError = "Please enter a valid mobile number (at least 7 digits)."
                                !emailTrim.contains("@") || !emailTrim.contains(".") -> validationError = "Please enter a valid email address."
                                interestedItem.isBlank() -> validationError = "Please choose a course or service."
                                else -> {
                                    validationError = null
                                    onSubmit(
                                        nameTrim,
                                        mobile.trim(),
                                        emailTrim,
                                        interestedItem,
                                        requestType.name,
                                        message.trim()
                                    ) {
                                        submittedConfirmation = true
                                        message = ""
                                    }
                                }
                            }
                        },
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("enquiry_submit_button")
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Submitting…")
                        } else {
                            Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Submit Request")
                        }
                    }

                    InfoDisclaimerBanner(
                        text = "No online payment is collected inside this app. Requests are saved directly for review by Lantana Phoenix Academy."
                    )
                }
            }
        }

        if (isSignedIn) {
            item {
                SectionHeader(
                    title = "My Submitted Requests",
                    subtitle = "Live status from Lantana Phoenix Academy"
                )
            }
            when (enquiriesState) {
                is UiState.Loading -> item { LoadingStateCard("Loading your requests…") }
                is UiState.Error -> item { ErrorStateCard(enquiriesState.message) }
                is UiState.Success -> {
                    val list = enquiriesState.data
                    if (list.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Outlined.Inbox,
                                title = "No requests yet",
                                subtitle = "Submit the form above to apply for a course or request a service."
                            )
                        }
                    } else {
                        items(list, key = { it.id }) { enq ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            enq.interestedItem,
                                            style = MaterialTheme.typography.titleMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        StatusPill(enq.status, enq.status)
                                    }
                                    Text(
                                        "${enq.requestType} • ${enq.mobile}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (enq.message.isNotBlank()) {
                                        Text(
                                            enq.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
