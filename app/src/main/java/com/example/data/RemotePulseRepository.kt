package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.BaseResumeDoc
import com.example.model.ExperienceLevel
import com.example.model.InterviewRoundDoc
import com.example.model.JobApplicationDoc
import com.example.model.RemoteJobUi
import com.example.model.UserProfileDoc
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RemotePulseRepository(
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
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun observeUserProfile(userId: String): Flow<UserProfileDoc?> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfileDoc::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
        )
    }

    fun observeResumes(userId: String): Flow<List<BaseResumeDoc>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        emitAll(
            db.collection("users").document(userId).collection("resumes")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        BaseResumeDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
        )
    }

    fun observeApplications(userId: String): Flow<List<JobApplicationDoc>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        emitAll(
            db.collection("users").document(userId).collection("applications")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        JobApplicationDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.appliedAtEpochMs }
                }
        )
    }

    suspend fun ensureUserProfile(userId: String, displayName: String?): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID mismatch" }
            val docRef = db.collection("users").document(userId)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "workspaceName" to (displayName?.takeIf { it.isNotBlank() }?.take(80) ?: "Remote Candidate"),
                    "preferredExperienceLevel" to ExperienceLevel.MID.name,
                    "targetRoles" to emptyList<String>(),
                    "onboardingCompleted" to false,
                    "technicalVersatility" to "",
                    "versatilityTags" to emptyList<String>(),
                    "preferredCategories" to emptyList<String>(),
                    "preferredJobTypes" to listOf("Full-Time"),
                    "preferredRegion" to "Worldwide",
                    "dailyGoal" to 5L,
                    "retentionDays" to 30L,
                    "autoDeleteOld" to false,
                    "filtersConfigured" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveTargetRoles(
        userId: String,
        targetRoles: List<String>,
        markOnboardingCompleted: Boolean? = null
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val cleaned = targetRoles.map { it.trim().take(80) }.filter { it.isNotBlank() }.distinct().take(15)
            val updates = mutableMapOf<String, Any>(
                "targetRoles" to cleaned,
                "filtersConfigured" to cleaned.isNotEmpty(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (markOnboardingCompleted != null) {
                updates["onboardingCompleted"] = markOnboardingCompleted
            }
            db.collection("users").document(userId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveExtraSkillsAndPreferences(
        userId: String,
        extraSkills: List<String>,
        extraNotes: String,
        dailyGoal: Int? = null,
        retentionDays: Int? = null,
        autoDeleteOld: Boolean? = null,
        markOnboarded: Boolean? = null
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val updates = mutableMapOf<String, Any>(
                "versatilityTags" to extraSkills.map { it.trim().take(60) }.filter { it.isNotBlank() }.distinct().take(35),
                "technicalVersatility" to extraNotes.trim().take(8000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (dailyGoal != null) updates["dailyGoal"] = dailyGoal.coerceIn(1, 50).toLong()
            if (retentionDays != null) updates["retentionDays"] = retentionDays.coerceIn(1, 365).toLong()
            if (autoDeleteOld != null) updates["autoDeleteOld"] = autoDeleteOld
            if (markOnboarded != null) updates["onboardingCompleted"] = markOnboarded

            db.collection("users").document(userId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun savePrimaryResume(
        userId: String,
        rawText: String,
        fileName: String
    ): Result<BaseResumeDoc> {
        val resumeId = "primary_resume"
        val path = "users/$userId/resumes/$resumeId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val cleanText = rawText.trim().take(30_000)
            require(cleanText.isNotBlank()) { "Resume text cannot be blank." }

            val extractedSkills = JobMatchingEngine.extractSkills(cleanText).take(60)
            val expLevel = JobMatchingEngine.inferExperienceLevel(cleanText)
            val summary = cleanText.lines().firstOrNull { it.trim().length > 20 }?.trim()?.take(300)
                ?: cleanText.take(200)
            val docRef = db.collection("users").document(userId).collection("resumes").document(resumeId)
            val existing = docRef.get().await()

            val spectrum = listOf("CORE_DOMAIN", "TOOLS_PLATFORMS")
            val healthStatus = if (extractedSkills.size >= 2) "READY" else "MISALIGNED"
            val issues = if (extractedSkills.size < 2) listOf("Add specific technical or domain skills to improve match scoring.") else emptyList()

            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "title" to "Master Resume (${expLevel.label})",
                        "fileName" to fileName.trim().ifBlank { "Manual Entry" }.take(160),
                        "rawText" to cleanText,
                        "experienceLevel" to expLevel.name,
                        "extractedSkills" to extractedSkills,
                        "spectrumCategories" to spectrum,
                        "healthStatus" to healthStatus,
                        "auditIssues" to issues,
                        "summary" to summary,
                        "primaryResume" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to "Master Resume (${expLevel.label})",
                        "fileName" to fileName.trim().ifBlank { "Manual Entry" }.take(160),
                        "rawText" to cleanText,
                        "experienceLevel" to expLevel.name,
                        "extractedSkills" to extractedSkills,
                        "spectrumCategories" to spectrum,
                        "healthStatus" to healthStatus,
                        "auditIssues" to issues,
                        "summary" to summary,
                        "primaryResume" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(
                BaseResumeDoc(
                    id = resumeId,
                    userId = uid,
                    title = "Master Resume (${expLevel.label})",
                    fileName = fileName,
                    rawText = cleanText,
                    experienceLevel = expLevel.name,
                    extractedSkills = extractedSkills,
                    spectrumCategories = spectrum,
                    healthStatus = healthStatus,
                    auditIssues = issues,
                    summary = summary,
                    primaryResume = true
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePrimaryResume(userId: String): Result<Unit> {
        val path = "users/$userId/resumes/primary_resume"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(userId).collection("resumes").document("primary_resume").delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveTailoredResume(
        userId: String,
        baseResumeId: String,
        job: RemoteJobUi,
        highlightedSkills: List<String>,
        tailoredSummary: String,
        bridgeNote: String,
        fullText: String
    ): Result<String> {
        val docRef = db.collection("users").document(userId).collection("tailoredResumes").document()
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val cleanFull = fullText.trim().take(35_000)
            require(cleanFull.isNotBlank()) { "Tailored CV cannot be empty." }

            val payload = mapOf(
                "userId" to uid,
                "baseResumeId" to baseResumeId.ifBlank { "none" }.take(128),
                "jobId" to job.id.take(128),
                "jobTitle" to job.title.take(200),
                "companyName" to job.company.take(140),
                "jobUrl" to job.url.take(600),
                "tailoredSummary" to tailoredSummary.trim().ifBlank { cleanFull.take(220) }.take(4000),
                "highlightedSkills" to highlightedSkills.take(60),
                "customizedBullets" to listOf("Tailored CV saved for ${job.company}"),
                "versatilityBridgeNote" to bridgeNote.take(3000),
                "fullMarkdownText" to cleanFull,
                "estimatedMatchScore" to job.previewMatchScore.coerceIn(0, 100).toLong(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun createTrackedApplication(
        userId: String,
        jobId: String,
        jobTitle: String,
        companyName: String,
        jobUrl: String,
        sourceName: String,
        remoteScope: String,
        salaryText: String,
        tailoredResumeId: String?,
        matchScore: Int,
        rounds: List<InterviewRoundDoc>,
        roundTitlesExtracted: Boolean
    ): Result<String> {
        val docRef = db.collection("users").document(userId).collection("applications").document()
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeRounds = rounds.ifEmpty {
                listOf(InterviewRoundDoc(title = "Round 1", status = "IN_PROGRESS", roundOrder = 1L, done = false))
            }.take(15)
            val firstTitle = safeRounds.first().title.take(140)
            val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

            val payload = mapOf(
                "userId" to uid,
                "jobId" to jobId.take(128),
                "jobTitle" to jobTitle.trim().take(200),
                "companyName" to companyName.trim().take(140),
                "jobUrl" to jobUrl.take(600),
                "sourceName" to sourceName.take(80),
                "remoteScope" to remoteScope.take(140),
                "salaryText" to salaryText.take(140),
                "tailoredResumeId" to tailoredResumeId?.take(128),
                "matchScore" to matchScore.coerceIn(0, 100).toLong(),
                "appliedDateKey" to dateKey,
                "appliedAtEpochMs" to System.currentTimeMillis(),
                "rounds" to safeRounds.map { roundToMap(it) },
                "totalCompanyRounds" to safeRounds.size.toLong(),
                "activeRoundTitle" to firstTitle,
                "activeRoundStatus" to "IN_PROGRESS",
                "roundTitlesExtracted" to roundTitlesExtracted,
                "outcomeStatus" to "ACTIVE",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateApplicationRounds(
        userId: String,
        applicationId: String,
        rounds: List<InterviewRoundDoc>,
        activeRoundTitle: String,
        activeRoundStatus: String,
        roundTitlesExtracted: Boolean,
        outcomeStatus: String = "ACTIVE"
    ): Result<Unit> {
        val path = "users/$userId/applications/$applicationId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeRounds = rounds.take(15)
            db.collection("users").document(userId)
                .collection("applications").document(applicationId)
                .update(
                    mapOf(
                        "rounds" to safeRounds.map { roundToMap(it) },
                        "totalCompanyRounds" to safeRounds.size.toLong(),
                        "activeRoundTitle" to activeRoundTitle.take(140),
                        "activeRoundStatus" to activeRoundStatus,
                        "roundTitlesExtracted" to roundTitlesExtracted,
                        "outcomeStatus" to outcomeStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordApplicationOutcome(
        userId: String,
        applicationId: String,
        outcomeStatus: String,
        activeRoundTitle: String,
        activeRoundStatus: String,
        failedRoundTitle: String?,
        feedback: String,
        rounds: List<InterviewRoundDoc>
    ): Result<Unit> {
        val path = "users/$userId/applications/$applicationId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val updates = mutableMapOf<String, Any>(
                "outcomeStatus" to outcomeStatus,
                "activeRoundTitle" to activeRoundTitle.take(140),
                "activeRoundStatus" to activeRoundStatus,
                "outcomeFeedback" to feedback.take(4000),
                "rounds" to rounds.take(15).map { roundToMap(it) },
                "totalCompanyRounds" to rounds.size.coerceIn(1, 15).toLong(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!failedRoundTitle.isNullOrBlank()) {
                updates["failedRoundTitle"] = failedRoundTitle.take(140)
            }
            db.collection("users").document(userId)
                .collection("applications").document(applicationId)
                .update(updates)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteApplication(userId: String, applicationId: String): Result<Unit> {
        val path = "users/$userId/applications/$applicationId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(userId)
                .collection("applications").document(applicationId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun dismissStaleApplications(userId: String, applicationIds: List<String>): Result<Int> {
        return try {
            val uid = requireUserId()
            check(uid == userId)
            var count = 0
            applicationIds.forEach { appId ->
                db.collection("users").document(userId)
                    .collection("applications").document(appId)
                    .delete()
                    .await()
                count++
            }
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$userId/applications")
            Result.failure(e)
        }
    }

    private fun roundToMap(r: InterviewRoundDoc): Map<String, Any> = mapOf(
        "title" to r.title.take(140),
        "status" to r.status,
        "roundOrder" to r.roundOrder,
        "done" to r.done,
        "insightTip" to r.insightTip.take(500),
        "notes" to r.notes.take(500)
    )
}
