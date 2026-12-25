package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CatalogService
import com.example.model.GOV_APPROVAL_DISCLAIMER
import com.example.model.RequestType
import com.example.model.ServiceDepartment
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoDisclaimerBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.SoftGold
import com.example.ui.theme.StatusSuccess

@Composable
fun ServicesScreen(
    services: List<CatalogService>,
    selectedDepartment: ServiceDepartment,
    onDepartmentChange: (ServiceDepartment) -> Unit,
    onRequestService: (String, RequestType) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(services, selectedDepartment, searchQuery) {
        val q = searchQuery.trim().lowercase()
        services.filter { svc ->
            svc.department.equals(selectedDepartment.name, ignoreCase = true) &&
                (q.isEmpty() || svc.title.lowercase().contains(q) || svc.description.lowercase().contains(q))
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionHeader(
                title = "Business & Digital Services",
                subtitle = "Accounting packages, online assistance & digital marketing"
            )
            PrimaryTabRow(
                selectedTabIndex = ServiceDepartment.entries.indexOf(selectedDepartment)
            ) {
                ServiceDepartment.entries.forEach { dept ->
                    Tab(
                        selected = selectedDepartment == dept,
                        onClick = { onDepartmentChange(dept) },
                        text = { Text(dept.label, maxLines = 1) },
                        modifier = Modifier.testTag("service_tab_${dept.name.lowercase()}")
                    )
                }
            }
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search ${selectedDepartment.label.lowercase()} services…") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("services_search_input")
            )
        }

        if (filtered.isEmpty()) {
            Column(modifier = Modifier.padding(20.dp)) {
                EmptyStateCard(
                    icon = Icons.Outlined.SearchOff,
                    title = "No matching services",
                    subtitle = "Try another keyword or switch service departments."
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                when (selectedDepartment) {
                    ServiceDepartment.ACCOUNTING -> {
                        item {
                            Button(
                                onClick = {
                                    onRequestService("Accounting Support", RequestType.ACCOUNTING)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BurnishedGold,
                                    contentColor = DeepNavy
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("request_accounting_support_button")
                            ) {
                                Icon(Icons.Outlined.AccountBalance, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Request Accounting Support")
                            }
                        }
                        items(filtered, key = { it.id }) { svc ->
                            AccountingServiceCard(
                                service = svc,
                                onRequest = { onRequestService(svc.title, RequestType.ACCOUNTING) }
                            )
                        }
                    }

                    ServiceDepartment.DIGITAL -> {
                        item {
                            InfoDisclaimerBanner(
                                text = GOV_APPROVAL_DISCLAIMER,
                                icon = Icons.Outlined.Gavel
                            )
                        }
                        items(filtered, key = { it.id }) { svc ->
                            DigitalServiceCard(
                                service = svc,
                                onEnquire = { onRequestService(svc.title, RequestType.ENQUIRE) }
                            )
                        }
                    }

                    ServiceDepartment.MARKETING -> {
                        item {
                            InfoDisclaimerBanner(
                                text = "All Digital Marketing services are quoted individually based on your campaign goals. Tap Contact for Pricing on any service.",
                                icon = Icons.Outlined.Campaign
                            )
                        }
                        items(filtered, key = { it.id }) { svc ->
                            MarketingServiceCard(
                                service = svc,
                                onContactPricing = { onRequestService(svc.title, RequestType.PRICING) }
                            )
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun AccountingServiceCard(
    service: CatalogService,
    onRequest: () -> Unit
) {
    val isFeatured = service.title.contains("Growth", ignoreCase = true)
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isFeatured) DeepNavy else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isFeatured) 1.5.dp else 1.dp,
            color = if (isFeatured) BurnishedGold else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("accounting_card_${service.id}")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    service.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (isFeatured) Color.White else MaterialTheme.colorScheme.onSurface
                )
                StatusPill(
                    text = service.priceText.ifBlank { "Contact for Pricing" },
                    tone = "GOLD"
                )
            }
            Text(
                service.description,
                style = MaterialTheme.typography.bodySmall,
                color = if (isFeatured) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (service.highlights.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    service.highlights.forEach { bullet ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = if (isFeatured) SoftGold else StatusSuccess,
                                modifier = Modifier.size(18.dp).padding(top = 1.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                bullet,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isFeatured) Color.White.copy(alpha = 0.92f) else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
            Button(
                onClick = onRequest,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFeatured) BurnishedGold else MaterialTheme.colorScheme.primary,
                    contentColor = if (isFeatured) DeepNavy else MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Request ${service.title}")
            }
        }
    }
}

@Composable
private fun DigitalServiceCard(
    service: CatalogService,
    onEnquire: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("digital_card_${service.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.DesignServices,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(service.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            }
            Text(
                service.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (service.disclaimer.isNotBlank()) {
                Text(
                    text = "Note: ${service.disclaimer}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.tertiary.let { MaterialTheme.colorScheme.onSurfaceVariant }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(service.priceText.ifBlank { "Contact for Pricing" }, "INFO")
                OutlinedButton(
                    onClick = onEnquire,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Enquire Now")
                }
            }
        }
    }
}

@Composable
private fun MarketingServiceCard(
    service: CatalogService,
    onContactPricing: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("marketing_card_${service.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(service.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            }
            Text(
                service.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill("Contact for Pricing", "GOLD")
                Button(
                    onClick = onContactPricing,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Contact for Pricing")
                }
            }
        }
    }
}
