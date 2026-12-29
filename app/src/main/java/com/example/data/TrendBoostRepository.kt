package com.example.data

import android.content.Context
import com.example.R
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

private val DATE_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")
private val TIME_REGEX = Regex("^\\d{2}:\\d{2}$")

class TrendBoostRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Vous devez être connecté avec Google pour effectuer cette action.")
        if (expectedUserId != null && uid != expectedUserId) {
            throw IllegalStateException("Session utilisateur modifiée. Veuillez réessayer.")
        }
        return uid
    }

    fun observeContents(userId: String): Flow<List<GeneratedContent>> = flow {
        val path = "users/$userId/contents"
        emitAll(
            db.collection("users")
                .document(userId)
                .collection("contents")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        GeneratedContent::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePlannedPosts(userId: String): Flow<List<PlannedPost>> = flow {
        val path = "users/$userId/plannedPosts"
        emitAll(
            db.collection("users")
                .document(userId)
                .collection("plannedPosts")
                .orderBy("scheduledDate", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PlannedPost::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveGeneratedContent(
        userId: String,
        toolType: AiToolType,
        platform: ContentPlatform,
        title: String,
        topic: String,
        output: String,
        tone: String
    ): Result<String> {
        var docPath = "users/$userId/contents"
        return try {
            val uid = requireUserId(userId)
            val cleanTitle = title.trim().take(140)
            val cleanTopic = topic.trim().take(300)
            val cleanOutput = output.trim().take(12000)
            val cleanTone = tone.trim().take(60)
            require(cleanTitle.isNotEmpty()) { "Le titre ne peut pas être vide." }
            require(cleanTopic.isNotEmpty()) { "Le sujet ne peut pas être vide." }
            require(cleanOutput.isNotEmpty()) { "Le contenu généré ne peut pas être vide." }

            val docRef = db.collection("users")
                .document(uid)
                .collection("contents")
                .document()
            docPath = docRef.path

            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "toolType" to toolType.name,
                "platform" to platform.name,
                "title" to cleanTitle,
                "topic" to cleanTopic,
                "output" to cleanOutput,
                "favorite" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanTone.isNotEmpty()) {
                payload["tone"] = cleanTone
            }

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleFavoriteContent(
        userId: String,
        contentId: String,
        newFavorite: Boolean
    ): Result<Unit> {
        val docPath = "users/$userId/contents/$contentId"
        return try {
            requireUserId(userId)
            require(contentId.isNotBlank()) { "Identifiant de contenu manquant." }
            db.collection("users")
                .document(userId)
                .collection("contents")
                .document(contentId)
                .update(
                    mapOf(
                        "favorite" to newFavorite,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteContent(userId: String, contentId: String): Result<Unit> {
        val docPath = "users/$userId/contents/$contentId"
        return try {
            requireUserId(userId)
            require(contentId.isNotBlank()) { "Identifiant de contenu manquant." }
            db.collection("users")
                .document(userId)
                .collection("contents")
                .document(contentId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createPlannedPost(
        userId: String,
        title: String,
        platform: PlannerPlatform,
        scheduledDate: String,
        scheduledTime: String,
        status: PostStatus,
        notes: String
    ): Result<String> {
        var docPath = "users/$userId/plannedPosts"
        return try {
            val uid = requireUserId(userId)
            val cleanTitle = title.trim().take(140)
            val cleanDate = scheduledDate.trim()
            val cleanTime = scheduledTime.trim()
            val cleanNotes = notes.trim().take(4000)

            require(cleanTitle.isNotEmpty()) { "Veuillez saisir un titre pour cette publication." }
            require(DATE_REGEX.matches(cleanDate)) { "Format de date invalide (attendu : AAAA-MM-JJ)." }
            if (cleanTime.isNotEmpty()) {
                require(TIME_REGEX.matches(cleanTime)) { "Format d'heure invalide (attendu : HH:mm)." }
            }

            val docRef = db.collection("users")
                .document(uid)
                .collection("plannedPosts")
                .document()
            docPath = docRef.path

            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "title" to cleanTitle,
                "platform" to platform.name,
                "scheduledDate" to cleanDate,
                "status" to status.name,
                "notes" to cleanNotes,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanTime.isNotEmpty()) {
                payload["scheduledTime"] = cleanTime
            }

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updatePlannedPostStatus(
        userId: String,
        postId: String,
        newStatus: PostStatus
    ): Result<Unit> {
        val docPath = "users/$userId/plannedPosts/$postId"
        return try {
            requireUserId(userId)
            require(postId.isNotBlank()) { "Identifiant de publication manquant." }
            db.collection("users")
                .document(userId)
                .collection("plannedPosts")
                .document(postId)
                .update(
                    mapOf(
                        "status" to newStatus.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updatePlannedPost(
        userId: String,
        postId: String,
        title: String,
        platform: PlannerPlatform,
        scheduledDate: String,
        scheduledTime: String,
        status: PostStatus,
        notes: String
    ): Result<Unit> {
        val docPath = "users/$userId/plannedPosts/$postId"
        return try {
            requireUserId(userId)
            val cleanTitle = title.trim().take(140)
            val cleanDate = scheduledDate.trim()
            val cleanTime = scheduledTime.trim()
            val cleanNotes = notes.trim().take(4000)

            require(postId.isNotBlank()) { "Identifiant de publication manquant." }
            require(cleanTitle.isNotEmpty()) { "Veuillez saisir un titre pour cette publication." }
            require(DATE_REGEX.matches(cleanDate)) { "Format de date invalide (attendu : AAAA-MM-JJ)." }
            if (cleanTime.isNotEmpty()) {
                require(TIME_REGEX.matches(cleanTime)) { "Format d'heure invalide (attendu : HH:mm)." }
            }

            val updates = mutableMapOf<String, Any>(
                "title" to cleanTitle,
                "platform" to platform.name,
                "scheduledDate" to cleanDate,
                "status" to status.name,
                "notes" to cleanNotes,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanTime.isNotEmpty()) {
                updates["scheduledTime"] = cleanTime
            } else {
                updates["scheduledTime"] = FieldValue.delete()
            }

            db.collection("users")
                .document(userId)
                .collection("plannedPosts")
                .document(postId)
                .update(updates)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePlannedPost(userId: String, postId: String): Result<Unit> {
        val docPath = "users/$userId/plannedPosts/$postId"
        return try {
            requireUserId(userId)
            require(postId.isNotBlank()) { "Identifiant de publication manquant." }
            db.collection("users")
                .document(userId)
                .collection("plannedPosts")
                .document(postId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
