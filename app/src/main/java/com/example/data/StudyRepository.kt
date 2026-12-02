package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Locale

class StudyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id),
        ),
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before accessing cloud data.")

    private fun requireVerifiedEmail(): String {
        val user = auth.currentUser
            ?: throw IllegalStateException("Please sign in with Google first.")
        val email = user.email?.trim()?.lowercase(Locale.ROOT)
        require(!email.isNullOrBlank()) { "Google account email is unavailable." }
        return email
    }

    // --- Real-Time Observers ---

    fun observePublishedModules(): Flow<List<StudyModule>> = flow {
        val uid = requireUserId()
        val path = "study_modules"
        emitAll(
            db.collection(path)
                .whereEqualTo("published", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudyModule::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedWith(
                        compareBy<StudyModule> { it.sortOrder }
                            .thenByDescending { it.createdAt ?: Timestamp(0, 0) },
                    )
                }
                .catch { error ->
                    val root = error.unwrapFirestoreError()
                    if (root === error && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    fun observeAllModulesForAdmin(): Flow<List<StudyModule>> = flow {
        val uid = requireUserId()
        val path = "study_modules"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudyModule::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedWith(
                        compareBy<StudyModule> { it.sortOrder }
                            .thenByDescending { it.createdAt ?: Timestamp(0, 0) },
                    )
                }
                .catch { error ->
                    val root = error.unwrapFirestoreError()
                    if (root === error && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    fun observeAppConfig(): Flow<AppConfig> = flow {
        val uid = requireUserId()
        val path = "app_config/global"
        emitAll(
            db.collection("app_config")
                .document("global")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            AppConfig::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                        ) ?: AppConfig()
                    } else {
                        AppConfig()
                    }
                }
                .catch { error ->
                    val root = error.unwrapFirestoreError()
                    if (root === error && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.GET, path)
                    }
                    throw error
                },
        )
    }

    fun observeUserAccessTier(emailRaw: String?): Flow<UserAccessTier> = flow {
        val uid = requireUserId()
        val normalized = emailRaw?.trim()?.lowercase(Locale.ROOT).orEmpty()
        if (normalized == BOOTSTRAPPED_OWNER_EMAIL) {
            emit(UserAccessTier.OWNER)
            return@flow
        }
        if (!EMAIL_REGEX.matches(normalized)) {
            emit(UserAccessTier.STUDENT)
            return@flow
        }
        val path = "admin_emails/$normalized"
        emitAll(
            db.collection("admin_emails")
                .document(normalized)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        val roleRaw = snapshot.getString("role")
                        UserAccessTier.fromRaw(roleRaw)
                    } else {
                        UserAccessTier.STUDENT
                    }
                }
                .catch { error ->
                    val root = error.unwrapFirestoreError()
                    if (root === error && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.GET, path)
                    }
                    emit(UserAccessTier.STUDENT)
                },
        )
    }

    fun observeAdminRoles(): Flow<List<AdminRoleEntry>> = flow {
        val uid = requireUserId()
        val path = "admin_emails"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AdminRoleEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedBy { it.email }
                }
                .catch { error ->
                    val root = error.unwrapFirestoreError()
                    if (root === error && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        require(uid == userId) { "Refusing cross-user profile observation." }
        val path = "users/$userId"
        emitAll(
            db.collection("users")
                .document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val root = error.unwrapFirestoreError()
                    if (root === error && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.GET, path)
                    }
                    throw error
                },
        )
    }

    fun observeUserBookmarks(userId: String): Flow<Map<String, ModuleBookmark>> = flow {
        val uid = requireUserId()
        require(uid == userId) { "Refusing cross-user bookmarks observation." }
        val path = "users/$userId/bookmarks"
        emitAll(
            db.collection("users")
                .document(userId)
                .collection("bookmarks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ModuleBookmark::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).associateBy { it.moduleId.ifBlank { it.id } }
                }
                .catch { error ->
                    val root = error.unwrapFirestoreError()
                    if (root === error && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    // --- Learner Profile & Bookmark Mutations ---

    suspend fun ensureUserProfileSynced(): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = user.uid
        val docPath = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            val safeName = (user.displayName?.trim()?.take(80)).takeIf { !it.isNullOrBlank() } ?: "Learner"
            val safeEmail = (user.email?.trim()?.take(128)).takeIf { !it.isNullOrBlank() } ?: "user@example.com"
            val safePhoto = user.photoUrl?.toString()?.take(500)

            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "photoUrl" to safePhoto,
                    "modulesOpenedCount" to 0L,
                    "preferredBrowser" to BrowserMode.CHROME_TAB.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (safePhoto != null) {
                    updates["photoUrl"] = safePhoto
                }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updatePreferredBrowser(mode: BrowserMode): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "preferredBrowser" to mode.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordModuleOpen(moduleId: String): Result<Unit> {
        var docPath = "users/unauthenticated/bookmarks/$moduleId"
        return try {
            val uid = requireUserId()
            require(DOC_ID_REGEX.matches(moduleId)) { "Invalid module ID" }
            val userRef = db.collection("users").document(uid)
            val bookmarkRef = userRef.collection("bookmarks").document(moduleId)
            docPath = bookmarkRef.path

            val bookmarkSnap = bookmarkRef.get().await()
            if (!bookmarkSnap.exists()) {
                bookmarkRef.set(
                    mapOf(
                        "moduleId" to moduleId,
                        "bookmarked" to false,
                        "completed" to false,
                        "openCount" to 1L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                val currentCount = (bookmarkSnap.getLong("openCount") ?: 0L).coerceAtMost(99999L)
                bookmarkRef.update(
                    mapOf(
                        "openCount" to (currentCount + 1L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }

            val userSnap = userRef.get().await()
            if (userSnap.exists()) {
                val currentTotal = (userSnap.getLong("modulesOpenedCount") ?: 0L).coerceAtMost(999999L)
                userRef.update(
                    mapOf(
                        "modulesOpenedCount" to (currentTotal + 1L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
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

    suspend fun toggleBookmark(moduleId: String, current: ModuleBookmark?): Result<Unit> {
        var docPath = "users/unauthenticated/bookmarks/$moduleId"
        return try {
            val uid = requireUserId()
            require(DOC_ID_REGEX.matches(moduleId)) { "Invalid module ID" }
            val bookmarkRef = db.collection("users").document(uid)
                .collection("bookmarks").document(moduleId)
            docPath = bookmarkRef.path

            val snap = bookmarkRef.get().await()
            val nextBookmarked = !(current?.bookmarked ?: (snap.getBoolean("bookmarked") ?: false))
            if (!snap.exists()) {
                bookmarkRef.set(
                    mapOf(
                        "moduleId" to moduleId,
                        "bookmarked" to nextBookmarked,
                        "completed" to false,
                        "openCount" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                bookmarkRef.update(
                    mapOf(
                        "bookmarked" to nextBookmarked,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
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

    suspend fun toggleCompleted(moduleId: String, current: ModuleBookmark?): Result<Unit> {
        var docPath = "users/unauthenticated/bookmarks/$moduleId"
        return try {
            val uid = requireUserId()
            require(DOC_ID_REGEX.matches(moduleId)) { "Invalid module ID" }
            val bookmarkRef = db.collection("users").document(uid)
                .collection("bookmarks").document(moduleId)
            docPath = bookmarkRef.path

            val snap = bookmarkRef.get().await()
            val nextCompleted = !(current?.completed ?: (snap.getBoolean("completed") ?: false))
            if (!snap.exists()) {
                bookmarkRef.set(
                    mapOf(
                        "moduleId" to moduleId,
                        "bookmarked" to false,
                        "completed" to nextCompleted,
                        "openCount" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                bookmarkRef.update(
                    mapOf(
                        "completed" to nextCompleted,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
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

    // --- Admin & Owner Mutations (Synced Live to All App Users) ---

    suspend fun saveStudyModule(input: StudyModuleInput): Result<Unit> {
        var docPath = "study_modules"
        return try {
            val uid = requireUserId()
            val title = input.title.trim()
            val subtitle = input.subtitle.trim()
            val category = input.category.trim()
            val url = input.url.trim()
            val iconKey = input.iconKey.trim().ifBlank { "menu_book" }
            val accentColorKey = input.accentColorKey.trim().lowercase(Locale.ROOT)
                .takeIf { it in ALLOWED_ACCENTS } ?: "cyan"
            val badgeText = input.badgeText.trim().take(24)
            val sortOrder = input.sortOrder.coerceIn(0L, 10000L)

            require(title.length in 2..120) { "Title must be between 2 and 120 characters." }
            require(subtitle.length <= 240) { "Subtitle must be 240 characters or fewer." }
            require(category.length in 2..48) { "Category must be between 2 and 48 characters." }
            require(URL_REGEX.matches(url) && url.length in 8..1000) {
                "URL must start with https:// or http:// (8–1000 characters)."
            }

            val existingId = input.existingId
            if (existingId.isNullOrBlank()) {
                val docRef = db.collection("study_modules").document()
                docPath = docRef.path
                val payload = mapOf(
                    "title" to title,
                    "subtitle" to subtitle,
                    "category" to category,
                    "url" to url,
                    "iconKey" to iconKey,
                    "accentColorKey" to accentColorKey,
                    "badgeText" to badgeText,
                    "openMode" to input.openMode.name,
                    "sortOrder" to sortOrder,
                    "published" to input.published,
                    "featured" to input.featured,
                    "createdBy" to uid,
                    "updatedBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            } else {
                require(DOC_ID_REGEX.matches(existingId)) { "Invalid module ID." }
                val docRef = db.collection("study_modules").document(existingId)
                docPath = docRef.path
                val updates = mapOf(
                    "title" to title,
                    "subtitle" to subtitle,
                    "category" to category,
                    "url" to url,
                    "iconKey" to iconKey,
                    "accentColorKey" to accentColorKey,
                    "badgeText" to badgeText,
                    "openMode" to input.openMode.name,
                    "sortOrder" to sortOrder,
                    "published" to input.published,
                    "featured" to input.featured,
                    "updatedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleModulePublished(moduleId: String, published: Boolean): Result<Unit> {
        val docPath = "study_modules/$moduleId"
        return try {
            val uid = requireUserId()
            require(DOC_ID_REGEX.matches(moduleId)) { "Invalid module ID." }
            db.collection("study_modules").document(moduleId).update(
                mapOf(
                    "published" to published,
                    "updatedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleModuleFeatured(moduleId: String, featured: Boolean): Result<Unit> {
        val docPath = "study_modules/$moduleId"
        return try {
            val uid = requireUserId()
            require(DOC_ID_REGEX.matches(moduleId)) { "Invalid module ID." }
            db.collection("study_modules").document(moduleId).update(
                mapOf(
                    "featured" to featured,
                    "updatedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteStudyModule(moduleId: String): Result<Unit> {
        val docPath = "study_modules/$moduleId"
        return try {
            requireUserId()
            require(DOC_ID_REGEX.matches(moduleId)) { "Invalid module ID." }
            db.collection("study_modules").document(moduleId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun seedStarterModules(): Result<Int> {
        val docPath = "study_modules"
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            StarterStudyModules.forEachIndexed { index, starter ->
                val docRef = db.collection("study_modules").document("starter_mod_${index + 1}")
                batch.set(
                    docRef,
                    mapOf(
                        "title" to starter.title,
                        "subtitle" to starter.subtitle,
                        "category" to starter.category,
                        "url" to starter.url,
                        "iconKey" to starter.iconKey,
                        "accentColorKey" to starter.accentColorKey,
                        "badgeText" to starter.badgeText,
                        "openMode" to starter.openMode.name,
                        "sortOrder" to starter.sortOrder,
                        "published" to starter.published,
                        "featured" to starter.featured,
                        "createdBy" to uid,
                        "updatedBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.commit().await()
            Result.success(StarterStudyModules.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveAppConfig(input: AppConfigInput): Result<Unit> {
        val docPath = "app_config/global"
        return try {
            val uid = requireUserId()
            val appTitle = input.appTitle.trim()
            val headline = input.welcomeHeadline.trim()
            val announcement = input.announcementText.trim()
            val portalUrl = input.defaultPortalUrl.trim()

            require(appTitle.length in 2..40) { "App title must be 2–40 characters." }
            require(headline.length in 2..100) { "Headline must be 2–100 characters." }
            require(announcement.length <= 280) { "Announcement must be 280 characters or fewer." }
            require(URL_REGEX.matches(portalUrl) && portalUrl.length in 8..1000) {
                "Default portal URL must start with https:// or http://."
            }

            val docRef = db.collection("app_config").document("global")
            val snap = docRef.get().await()
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "appTitle" to appTitle,
                        "welcomeHeadline" to headline,
                        "announcementText" to announcement,
                        "announcementActive" to input.announcementActive,
                        "maintenanceMode" to input.maintenanceMode,
                        "defaultPortalUrl" to portalUrl,
                        "updatedBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "appTitle" to appTitle,
                        "welcomeHeadline" to headline,
                        "announcementText" to announcement,
                        "announcementActive" to input.announcementActive,
                        "maintenanceMode" to input.maintenanceMode,
                        "defaultPortalUrl" to portalUrl,
                        "updatedBy" to uid,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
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

    // --- Owner Role Governance ---

    suspend fun upsertAdminEmail(
        emailRaw: String,
        role: UserAccessTier,
        labelRaw: String,
    ): Result<Unit> {
        val email = emailRaw.trim().lowercase(Locale.ROOT)
        val docPath = "admin_emails/$email"
        return try {
            val uid = requireUserId()
            val actorEmail = requireVerifiedEmail()
            require(EMAIL_REGEX.matches(email) && email.length in 5..128) {
                "Enter a valid Google email address."
            }
            require(role == UserAccessTier.ADMIN || role == UserAccessTier.OWNER) {
                "Role must be ADMIN or OWNER."
            }
            val label = labelRaw.trim().take(60)
            val docRef = db.collection("admin_emails").document(email)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "email" to email,
                        "role" to role.name,
                        "label" to label,
                        "addedBy" to uid,
                        "addedByEmail" to actorEmail,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "role" to role.name,
                        "label" to label,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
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

    suspend fun removeAdminEmail(emailRaw: String): Result<Unit> {
        val email = emailRaw.trim().lowercase(Locale.ROOT)
        val docPath = "admin_emails/$email"
        return try {
            requireUserId()
            require(email != BOOTSTRAPPED_OWNER_EMAIL) {
                "The primary owner account cannot be removed."
            }
            require(EMAIL_REGEX.matches(email)) { "Invalid email address." }
            db.collection("admin_emails").document(email).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    companion object {
        private val DOC_ID_REGEX = Regex("^[a-zA-Z0-9_\\-]{1,128}$")
        private val EMAIL_REGEX = Regex("^[a-z0-9._%+\\-]+@[a-z0-9.\\-]+\\.[a-z]{2,}$")
        private val URL_REGEX = Regex("^https?://.+")
        private val ALLOWED_ACCENTS = setOf("cyan", "cobalt", "emerald", "amber", "coral", "violet")
    }
}
