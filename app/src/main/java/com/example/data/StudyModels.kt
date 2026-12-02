package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val BOOTSTRAPPED_OWNER_EMAIL = "kusagarareli222@gmail.com"

enum class UserAccessTier {
    STUDENT,
    ADMIN,
    OWNER;

    val canManageModules: Boolean
        get() = this == ADMIN || this == OWNER

    val canManageRoles: Boolean
        get() = this == OWNER

    companion object {
        fun fromRaw(raw: String?): UserAccessTier =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: STUDENT
    }
}

enum class BrowserMode {
    CHROME_TAB,
    IN_APP_WEB;

    companion object {
        fun fromRaw(raw: String?): BrowserMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: CHROME_TAB
    }
}

@Keep
@IgnoreExtraProperties
data class StudyModule(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val category: String = "General",
    val url: String = "https://www.khanacademy.org",
    val iconKey: String = "menu_book",
    val accentColorKey: String = "cyan",
    val badgeText: String = "",
    val openMode: String = BrowserMode.CHROME_TAB.name,
    val sortOrder: Long = 0L,
    val published: Boolean = true,
    val featured: Boolean = false,
    val createdBy: String = "",
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val resolvedBrowserMode: BrowserMode
        get() = BrowserMode.fromRaw(openMode)
}

@Keep
@IgnoreExtraProperties
data class AppConfig(
    @DocumentId val id: String = "global",
    val appTitle: String = "StudyGlass",
    val welcomeHeadline: String = "Focus in Liquid Clarity",
    val announcementText: String = "Welcome! Tap any study module to launch directly inside Chrome.",
    val announcementActive: Boolean = false,
    val maintenanceMode: Boolean = false,
    val defaultPortalUrl: String = "https://www.khanacademy.org",
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AdminRoleEntry(
    @DocumentId val id: String = "",
    val email: String = "",
    val role: String = UserAccessTier.ADMIN.name,
    val label: String = "",
    val addedBy: String = "",
    val addedByEmail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val accessTier: UserAccessTier
        get() = UserAccessTier.fromRaw(role)
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val modulesOpenedCount: Long = 0L,
    val preferredBrowser: String = BrowserMode.CHROME_TAB.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val resolvedBrowserMode: BrowserMode
        get() = BrowserMode.fromRaw(preferredBrowser)
}

@Keep
@IgnoreExtraProperties
data class ModuleBookmark(
    @DocumentId val id: String = "",
    val moduleId: String = "",
    val bookmarked: Boolean = false,
    val completed: Boolean = false,
    val openCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class StudyModuleInput(
    val existingId: String? = null,
    val title: String,
    val subtitle: String,
    val category: String,
    val url: String,
    val iconKey: String,
    val accentColorKey: String,
    val badgeText: String,
    val openMode: BrowserMode,
    val sortOrder: Long,
    val published: Boolean,
    val featured: Boolean,
)

data class AppConfigInput(
    val appTitle: String,
    val welcomeHeadline: String,
    val announcementText: String,
    val announcementActive: Boolean,
    val maintenanceMode: Boolean,
    val defaultPortalUrl: String,
)

val StudyCategories = listOf(
    "Mathematics",
    "Physics",
    "Computer Science",
    "Chemistry",
    "Exam Prep",
    "Languages",
    "General",
)

val StarterStudyModules: List<StudyModuleInput> = listOf(
    StudyModuleInput(
        title = "Calculus & Linear Algebra",
        subtitle = "Step-by-step derivatives, integrals, matrices, and visual intuition.",
        category = "Mathematics",
        url = "https://www.khanacademy.org/math/calculus-1",
        iconKey = "calculate",
        accentColorKey = "cyan",
        badgeText = "CORE",
        openMode = BrowserMode.CHROME_TAB,
        sortOrder = 1,
        published = true,
        featured = true,
    ),
    StudyModuleInput(
        title = "Interactive Physics Labs",
        subtitle = "Hands-on mechanics, optics, waves, and electromagnetism simulations.",
        category = "Physics",
        url = "https://phet.colorado.edu/en/simulations/filter?subjects=physics",
        iconKey = "science",
        accentColorKey = "cobalt",
        badgeText = "LIVE LAB",
        openMode = BrowserMode.CHROME_TAB,
        sortOrder = 2,
        published = true,
        featured = true,
    ),
    StudyModuleInput(
        title = "Algorithms & Web Engineering",
        subtitle = "Modern data structures, JavaScript, Kotlin, and system architecture docs.",
        category = "Computer Science",
        url = "https://developer.mozilla.org/en-US/docs/Learn_web_development",
        iconKey = "code",
        accentColorKey = "emerald",
        badgeText = "PRO",
        openMode = BrowserMode.CHROME_TAB,
        sortOrder = 3,
        published = true,
        featured = true,
    ),
    StudyModuleInput(
        title = "MIT OpenCourseWare Hub",
        subtitle = "Full university lecture notes, assignments, and exams from MIT.",
        category = "Exam Prep",
        url = "https://ocw.mit.edu/",
        iconKey = "school",
        accentColorKey = "violet",
        badgeText = "UNIVERSITY",
        openMode = BrowserMode.CHROME_TAB,
        sortOrder = 4,
        published = true,
        featured = false,
    ),
    StudyModuleInput(
        title = "Organic & Physical Chemistry",
        subtitle = "Periodic trends, reaction pathways, stoichiometry, and thermodynamics.",
        category = "Chemistry",
        url = "https://openstax.org/subjects/science",
        iconKey = "biotech",
        accentColorKey = "coral",
        badgeText = "TEXTBOOK",
        openMode = BrowserMode.CHROME_TAB,
        sortOrder = 5,
        published = true,
        featured = false,
    ),
    StudyModuleInput(
        title = "Graphing & Formula Studio",
        subtitle = "Real-time 2D/3D function plotting and equation exploration in Chrome.",
        category = "Mathematics",
        url = "https://www.desmos.com/calculator",
        iconKey = "bolt",
        accentColorKey = "amber",
        badgeText = "TOOL",
        openMode = BrowserMode.CHROME_TAB,
        sortOrder = 6,
        published = true,
        featured = false,
    ),
    StudyModuleInput(
        title = "Competitive Coding Arena",
        subtitle = "Curated DSA tracks, complexity guides, and practice problem sets.",
        category = "Computer Science",
        url = "https://www.geeksforgeeks.org/dsa/dsa-tutorial-learn-data-structures-and-algorithms/",
        iconKey = "terminal",
        accentColorKey = "cyan",
        badgeText = "PRACTICE",
        openMode = BrowserMode.CHROME_TAB,
        sortOrder = 7,
        published = true,
        featured = false,
    ),
    StudyModuleInput(
        title = "Academic Writing & Grammar",
        subtitle = "Essay structure, research citations, vocabulary, and speaking clarity.",
        category = "Languages",
        url = "https://owl.purdue.edu/owl/general_writing/index.html",
        iconKey = "language",
        accentColorKey = "emerald",
        badgeText = "GUIDE",
        openMode = BrowserMode.CHROME_TAB,
        sortOrder = 8,
        published = true,
        featured = false,
    ),
)
