package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ACADEMY_EMAIL
import com.example.model.ACADEMY_INSTAGRAM_HANDLE
import com.example.model.Announcement
import com.example.model.CatalogCourse
import com.example.model.CatalogService
import com.example.model.PortalTab
import com.example.model.RequestType
import com.example.model.ServiceDepartment
import com.example.model.UiState
import com.example.ui.components.AcademyLogoBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoDisclaimerBanner
import com.example.ui.components.LoadingStateCard
import com.example.ui.components.OfficialPosterDialog
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.launchEmailIntent
import com.example.ui.components.launchInstagramIntent
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftGold

@Composable
fun HomeScreen(
    isSignedIn: Boolean,
    isAdmin: Boolean,
    userName: String?,
    featuredCourses: List<CatalogCourse>,
    accountingHighlights: List<CatalogService>,
    announcementsState: UiState<List<Announcement>>,
    onExploreCourses: () -> Unit,
    onExploreServices: (ServiceDepartment) -> Unit,
    onOpenEnquiry: (String, RequestType) -> Unit,
    onOpenPortal: (PortalTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showPoster by remember { mutableStateOf(false) }

    if (showPoster) {
        OfficialPosterDialog(onDismiss = { showPoster = false })
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // Editorial Navy + Purple + Gold Hero Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(DeepNavy, NavyContainer, RoyalPurple)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AcademyLogoBadge(size = 72.dp, borderWidth = 2.5.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                color = BurnishedGold.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "LEARN • GROW • BUILD",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = SoftGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Lantana Phoenix Academy",
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White
                            )
                            Text(
                                text = "Learn. Grow. Build Your Future.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.84f)
                            )
                        }
                    }

                    Text(
                        text = if (!userName.isNullOrBlank()) {
                            "Welcome back, $userName. Explore online education, practical skills, accounting packages, and digital services built for students and small businesses."
                        } else {
                            "Welcome to Lantana Phoenix Academy — your trusted online hub for school & college education, English mastery, career skills, accounting, and digital services."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onExploreCourses,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BurnishedGold,
                                contentColor = DeepNavy
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_explore_courses_button")
                        ) {
                            Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Courses", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onExploreServices(ServiceDepartment.ACCOUNTING) },
                            border = BorderStroke(1.2.dp, SoftGold.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_explore_services_button")
                        ) {
                            Icon(Icons.Rounded.DesignServices, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Services", maxLines = 1)
                        }
                    }
                }
            }
        }

        // Quick Navigation Grid
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(
                    title = "Quick Access",
                    subtitle = "Jump straight to admissions, portals, or services"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        icon = Icons.Rounded.Login,
                        title = if (isSignedIn) "Student Portal" else "Student Login",
                        tint = RoyalPurple,
                        onClick = { onOpenPortal(PortalTab.STUDENT) },
                        testTag = "quick_student_login",
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        icon = Icons.Rounded.BusinessCenter,
                        title = "Client Portal",
                        tint = DeepNavy,
                        onClick = { onOpenPortal(PortalTab.CLIENT) },
                        testTag = "quick_client_portal",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        icon = Icons.Rounded.CalendarMonth,
                        title = "Book Consult",
                        tint = BurnishedGold,
                        onClick = { onOpenEnquiry("", RequestType.CONSULTATION) },
                        testTag = "quick_book_consultation",
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        icon = Icons.Outlined.Image,
                        title = "Official Flyer",
                        tint = RoyalPurple,
                        onClick = { showPoster = true },
                        testTag = "quick_official_flyer",
                        modifier = Modifier.weight(1f)
                    )
                }
                if (isAdmin) {
                    Surface(
                        onClick = { onOpenPortal(PortalTab.ADMIN) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quick_admin_dashboard")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Admin Dashboard",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    "Manage courses, prices, enquiries, certificates & reports",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                )
                            }
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                        }
                    }
                }
            }
        }

        // Featured Programs (Horizontal Editorial Cards)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "Featured Programs",
                    subtitle = "Published English Master pricing & accounting packages",
                    trailing = {
                        TextButton(onClick = onExploreCourses) {
                            Text("See all")
                        }
                    },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(featuredCourses, key = { it.id }) { course ->
                        FeaturedCourseCard(
                            course = course,
                            onApply = { onOpenEnquiry(course.title, RequestType.APPLY) }
                        )
                    }
                    items(accountingHighlights, key = { it.id }) { service ->
                        FeaturedServiceCard(
                            service = service,
                            onRequest = { onOpenEnquiry(service.title, RequestType.ACCOUNTING) }
                        )
                    }
                }
            }
        }

        // Departments Overview
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = "Academy Departments",
                    subtitle = "Online education, business accounting, and digital growth"
                )
                DepartmentBannerRow(
                    icon = Icons.Rounded.School,
                    title = "Education & Skill Development",
                    subtitle = "School (Grades 1–12), College (B.Com, BBA, BA), English & 6 Skills",
                    onClick = onExploreCourses
                )
                DepartmentBannerRow(
                    icon = Icons.Outlined.AccountBalance,
                    title = "Accounting Services",
                    subtitle = "Starter ₹3,500/mo • Growth ₹6,500/mo • Bookkeeping",
                    onClick = { onExploreServices(ServiceDepartment.ACCOUNTING) }
                )
                DepartmentBannerRow(
                    icon = Icons.Rounded.DesignServices,
                    title = "Digital Services",
                    subtitle = "Resume, online portals, Aadhaar/PAN/Ration guidance & academic help",
                    onClick = { onExploreServices(ServiceDepartment.DIGITAL) }
                )
                DepartmentBannerRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Digital Marketing",
                    subtitle = "10 brand setup, content, reels & ads services • Contact for Pricing",
                    onClick = { onExploreServices(ServiceDepartment.MARKETING) }
                )
            }
        }

        // Latest Announcements (Live Firestore when signed in)
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = "Latest Announcements",
                    subtitle = if (isSignedIn) "Live updates published by Academy Admin" else "Sign in to view live admin updates"
                )
                if (!isSignedIn) {
                    InfoDisclaimerBanner(
                        text = "Official catalog is displayed for browsing. Sign in via the Portals tab to view live announcements, submit admissions, or access Student/Client dashboards."
                    )
                } else {
                    when (announcementsState) {
                        is UiState.Loading -> LoadingStateCard("Loading announcements…")
                        is UiState.Error -> EmptyStateCard(
                            icon = Icons.Outlined.Campaign,
                            title = "Announcements unavailable",
                            subtitle = announcementsState.message
                        )
                        is UiState.Success -> {
                            val list = announcementsState.data
                            if (list.isEmpty()) {
                                EmptyStateCard(
                                    icon = Icons.Outlined.Campaign,
                                    title = "No announcements yet",
                                    subtitle = "Live academy notices posted by administrators will appear here."
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    list.take(5).forEach { ann ->
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(16.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        ann.title,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    StatusPill(ann.category, "GOLD")
                                                }
                                                Text(
                                                    ann.body,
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
            }
        }

        // Contact Us Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = DeepNavy,
                border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.5f)),
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Contact Us",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SoftGold
                    )
                    Text(
                        "Questions about courses, admissions, accounting packages, or custom digital marketing quotes? Reach out directly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { launchEmailIntent(context) },
                            border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("contact_email_button")
                        ) {
                            Icon(Icons.Outlined.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Email", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { launchInstagramIntent(context) },
                            border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("contact_instagram_button")
                        ) {
                            Icon(Icons.Outlined.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Instagram", maxLines = 1)
                        }
                    }
                    Text(
                        text = "$ACADEMY_EMAIL  •  $ACADEMY_INSTAGRAM_HANDLE",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    title: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.14f))
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FeaturedCourseCard(
    course: CatalogCourse,
    onApply: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .width(248.dp)
            .clickable(onClick = onApply)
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
                StatusPill(course.level.ifBlank { course.category }, "INFO")
                Text(
                    course.priceText.ifBlank { "Contact for Pricing" },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Text(
                course.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                course.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text(
                    "Enquire / Apply",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun FeaturedServiceCard(
    service: CatalogService,
    onRequest: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = DeepNavy,
        border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.55f)),
        modifier = Modifier
            .width(248.dp)
            .clickable(onClick = onRequest)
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
                StatusPill("Accounting", "GOLD")
                Text(
                    service.priceText,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SoftGold
                )
            }
            Text(
                service.title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                service.description,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.8f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text(
                    "Request Support",
                    style = MaterialTheme.typography.labelLarge,
                    color = SoftGold
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = SoftGold,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun DepartmentBannerRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
