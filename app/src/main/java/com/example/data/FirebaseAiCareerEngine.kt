package com.example.data

import android.util.Log
import com.example.model.RemoteJobUi
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "FirebaseAiCareerEngine"
private const val AI_TIMEOUT_MS = 45_000L

data class AiTailoredCvResult(
    val rationale: String,
    val tailoredSummary: String,
    val highlightedSkills: List<String>,
    val bridgeNote: String,
    val fullTailoredCv: String
)

data class ExtractedRoundStep(
    val title: String,
    val insightTip: String
)

data class ExtractedCompanyLoopResult(
    val totalCompanyRounds: Int,
    val sourceLabel: String,
    val roundsExtracted: Boolean,
    val rounds: List<ExtractedRoundStep>
)

/**
 * Powered by Firebase AI Logic (`gemini-3.8-flash`) with App Check attestation.
 * Lazy model initialization ensures FirebaseApp + App Check are ready before inference.
 */
class FirebaseAiCareerEngine {

    private val tailoredCvSchema = Schema.obj(
        properties = mapOf(
            "rationale" to Schema.string("1-2 sentences explaining how this CV targets the JD using base & extra skills"),
            "tailoredSummary" to Schema.string("Concise 2-3 sentence targeted summary for the role"),
            "highlightedSkills" to Schema.array(
                items = Schema.string(),
                description = "Top 5-8 matching or transferable skills to spotlight"
            ),
            "bridgeNote" to Schema.string("Short note on how extra/adjacent skills bridge domain gaps"),
            "fullTailoredCv" to Schema.string("Complete, clean, ready-to-submit plain-text CV tailored faithfully to the JD")
        )
    )

    private val companyLoopSchema = Schema.obj(
        properties = mapOf(
            "sourceLabel" to Schema.string("Short label like 'Company Career Process' or 'Role Interview Standard'"),
            "roundsExtracted" to Schema.boolean("True if company-specific interview rounds are known or observed in site snippet"),
            "rounds" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string("Exact round name from company's hiring process (or 'Round 1', etc. if unknown)"),
                        "insightTip" to Schema.string("Actionable 1-2 sentence prep insight for this exact stage based on company public data or stage type")
                    )
                ),
                description = "Exact ordered list of interview rounds for this company and role (2 to 8 rounds)"
            )
        )
    )

    private val outcomeFeedbackSchema = Schema.obj(
        properties = mapOf(
            "message" to Schema.string("Encouraging celebration if passed, OR warm positive reaffirmation + 3 concrete stage-specific improvements if rejected")
        )
    )

    private val tailorModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = tailoredCvSchema
            }
        )
    }

    private val companyLoopModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = companyLoopSchema
            }
        )
    }

    private val feedbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = outcomeFeedbackSchema
            }
        )
    }

    suspend fun tailorCvForJob(
        baseResumeText: String,
        selectedExtraSkills: List<String>,
        extraContextNotes: String,
        manualQuickTweak: String,
        job: RemoteJobUi
    ): Result<AiTailoredCvResult> {
        return try {
            val prompt = buildString {
                appendLine("You are an expert remote career CV editor.")
                appendLine("Rewrite and tailor the candidate's CV specifically for the target job description below.")
                appendLine("Rules:")
                appendLine("1. Preserve truthfulness — do NOT invent fake companies or degrees.")
                appendLine("2. Actively integrate and highlight the candidate's SELECTED EXTRA SKILLS where relevant to the JD.")
                appendLine("3. Honor any MANUAL TWEAK INSTRUCTION from the user.")
                appendLine("4. Output clean, ATS-friendly plain text in `fullTailoredCv` ready for manual fine-tuning.")
                appendLine()
                appendLine("TARGET JOB:")
                appendLine("Company: ${job.company}")
                appendLine("Role: ${job.title}")
                appendLine("Required/Matched Tags: ${job.tags.joinToString(", ")}")
                appendLine("Job Description:\n${job.fullDescription.take(2500)}")
                appendLine()
                appendLine("CANDIDATE BASE CV:\n${baseResumeText.ifBlank { "No base resume provided yet — draft a clean starter CV structure using the extra skills below." }.take(6000)}")
                appendLine()
                appendLine("SELECTED EXTRA SKILLS TO EMPHASIZE: ${selectedExtraSkills.joinToString(", ").ifBlank { "None selected" }}")
                if (extraContextNotes.isNotBlank()) {
                    appendLine("ADDITIONAL VERSATILITY CONTEXT: ${extraContextNotes.take(1200)}")
                }
                if (manualQuickTweak.isNotBlank()) {
                    appendLine("MANUAL TWEAK INSTRUCTION: $manualQuickTweak")
                }
            }

            val response = withTimeout(AI_TIMEOUT_MS) {
                tailorModel.generateContent(prompt)
            }
            val jsonText = response.text ?: throw IllegalStateException("AI returned an empty response.")
            val json = JSONObject(jsonText)
            val skillsArray = json.optJSONArray("highlightedSkills")
            val skills = buildList {
                if (skillsArray != null) {
                    for (i in 0 until skillsArray.length()) {
                        skillsArray.optString(i).takeIf { it.isNotBlank() }?.let { add(it) }
                    }
                }
            }

            Result.success(
                AiTailoredCvResult(
                    rationale = json.optString("rationale", "Tailored your CV for ${job.company}."),
                    tailoredSummary = json.optString("tailoredSummary", "Targeted application for ${job.title}."),
                    highlightedSkills = skills,
                    bridgeNote = json.optString("bridgeNote", ""),
                    fullTailoredCv = json.optString("fullTailoredCv", baseResumeText)
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "CV tailoring timed out", e)
            Result.failure(Exception("AI tailoring timed out after 45 seconds. You can keep editing manually or retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "CV tailoring failed", e)
            Result.failure(Exception(e.localizedMessage ?: "AI tailoring failed."))
        }
    }

    /**
     * Step 7 & Step 8: Extracts exact hiring loop stages and per-stage insights from company public process
     * + optional site snippet. Falls back safely to deterministic company/generic stage insights on network error.
     */
    suspend fun extractCompanyHiringProcess(
        companyName: String,
        jobTitle: String,
        jobUrl: String,
        siteSnippet: String
    ): ExtractedCompanyLoopResult {
        return try {
            val prompt = buildString {
                appendLine("Analyze the hiring process for this remote role and return the EXACT total rounds used by the company.")
                appendLine("Company: $companyName")
                appendLine("Role: $jobTitle")
                if (jobUrl.isNotBlank()) appendLine("Job URL: $jobUrl")
                if (siteSnippet.isNotBlank()) {
                    appendLine("Public site text snippet:\n${siteSnippet.take(2200)}")
                }
                appendLine()
                appendLine("Instructions:")
                appendLine("- Use known publicly documented interview loop stages for $companyName if available (for example, Google has Recruiter Screen, Technical Phone Screen, 3-4 Onsite Loops, Team Match/Hiring Committee; Stripe has Recruiter Screen, Live Coding Screen, Integration/Bug Squash, System Architecture, Hiring Manager).")
                appendLine("- If $companyName's specific stages are unknown and not in the snippet, set `roundsExtracted` = false and return sensible role-appropriate stages named 'Round 1', 'Round 2', etc.")
                appendLine("- For EVERY round, give a crisp 1-2 sentence `insightTip` from publicly available company patterns or stage best practices (e.g., for coding/DSA stages: recommend practicing DSA graphs, trees, time complexity; for live/behavioral/manager interviews: recommend STAR metrics, clarity, and staying calm and self-confident).")
            }

            val response = withTimeout(AI_TIMEOUT_MS) {
                companyLoopModel.generateContent(prompt)
            }
            val jsonText = response.text ?: throw IllegalStateException("Empty loop response")
            val json = JSONObject(jsonText)
            val roundsArray = json.optJSONArray("rounds")
            val parsedRounds = mutableListOf<ExtractedRoundStep>()
            if (roundsArray != null) {
                for (i in 0 until roundsArray.length()) {
                    val obj = roundsArray.optJSONObject(i) ?: continue
                    val title = obj.optString("title").trim()
                    val tip = obj.optString("insightTip").trim()
                    if (title.isNotBlank()) {
                        parsedRounds += ExtractedRoundStep(
                            title = title.take(120),
                            insightTip = tip.ifBlank { genericTipForStage(title) }.take(450)
                        )
                    }
                }
            }

            if (parsedRounds.isEmpty()) {
                fallbackCompanyLoop(companyName, jobTitle)
            } else {
                val capped = parsedRounds.take(10)
                ExtractedCompanyLoopResult(
                    totalCompanyRounds = capped.size,
                    sourceLabel = json.optString("sourceLabel", "Extracted Company Loop").take(60),
                    roundsExtracted = json.optBoolean("roundsExtracted", true),
                    rounds = capped
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Company loop AI extraction falling back for $companyName: ${e.message}")
            fallbackCompanyLoop(companyName, jobTitle)
        }
    }

    suspend fun generateOutcomeFeedback(
        companyName: String,
        roleTitle: String,
        passed: Boolean,
        stageTitle: String,
        completedCount: Int,
        totalRounds: Int
    ): Result<String> {
        return try {
            val prompt = if (passed) {
                """
                The candidate PASSED the entire hiring process ($completedCount/$totalRounds rounds) for "$roleTitle" at "$companyName"!
                Write a warm, uplifting, personalized 3-4 sentence congratulatory message celebrating their preparation, resilience, and next-step confidence.
                """.trimIndent()
            } else {
                """
                The candidate did NOT pass the "$stageTitle" stage ($completedCount/$totalRounds rounds completed) for "$roleTitle" at "$companyName".
                Write a supportive response with:
                1. Genuine positive reaffirmation acknowledging how valuable reaching "$stageTitle" at $companyName is.
                2. Specific, practical, constructive feedback and 3 concrete action items to improve for "$stageTitle" next time (e.g. DSA edge-case dry runs for technical screens, trade-off communication for architecture, or STAR clarity and calm self-confidence for interviews).
                Keep it concise (4-6 sentences max), warm, and actionable.
                """.trimIndent()
            }

            val response = withTimeout(AI_TIMEOUT_MS) {
                feedbackModel.generateContent(prompt)
            }
            val json = JSONObject(response.text ?: throw IllegalStateException("Empty feedback"))
            val message = json.optString("message").trim()
            if (message.isBlank()) throw IllegalStateException("Blank feedback")
            Result.success(message)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Outcome feedback fallback used: ${e.message}")
            Result.success(fallbackOutcomeFeedback(companyName, roleTitle, passed, stageTitle))
        }
    }

    fun fallbackCompanyLoop(companyName: String, jobTitle: String): ExtractedCompanyLoopResult {
        val lower = companyName.lowercase()
        val rounds = when {
            lower.contains("google") -> listOf(
                ExtractedRoundStep("Recruiter Screen", "Keep your remote experience summary concise and clarify location/team preferences clearly."),
                ExtractedRoundStep("Technical Phone Screen (Coding)", "Practice core DSA (trees, graphs, hash maps, two-pointers) and narrate time/space complexity aloud."),
                ExtractedRoundStep("Onsite Loop 1: Algorithms & DSA", "Test edge cases systematically on small examples before finalizing your optimal code."),
                ExtractedRoundStep("Onsite Loop 2: Architecture & Systems", "Clarify scale constraints, data flow, bottlenecks, and trade-offs step-by-step."),
                ExtractedRoundStep("Onsite Loop 3: Googleyness & Leadership", "Stay calm and self-confident; use STAR stories highlighting collaboration and ambiguity handling."),
                ExtractedRoundStep("Team Match & Hiring Committee", "Ask thoughtful questions about team roadmap and remote engineering cadence.")
            )
            lower.contains("stripe") -> listOf(
                ExtractedRoundStep("Recruiter Screen", "Highlight practical engineering impact, API quality, and product sense."),
                ExtractedRoundStep("Technical Screen (Live Coding)", "Stripe favors practical string/JSON parsing and clean edge cases in your IDE over trick puzzles."),
                ExtractedRoundStep("Bug Squash & Integration Loop", "Read unfamiliar codebase modules calmly, isolate failing assertions, and explain your hypothesis."),
                ExtractedRoundStep("System Architecture", "Focus on idempotency, reliability, clear API contracts, and failure recovery."),
                ExtractedRoundStep("Hiring Manager Final", "Be self-confident, authentic, and share concrete ownership stories using the STAR method.")
            )
            lower.contains("gitlab") || lower.contains("canonical") || lower.contains("anthropic") -> listOf(
                ExtractedRoundStep("Written Application & Portfolio Review", "Ensure clear asynchronous written examples and concise technical highlights."),
                ExtractedRoundStep("Technical / Domain Assessment", "Focus on clean, readable solutions, edge-case coverage, and structured problem solving."),
                ExtractedRoundStep("Deep-Dive Technical Interview", "Practice explaining past architecture decisions, trade-offs, and debugging steps calmly."),
                ExtractedRoundStep("Values & Hiring Manager Interview", "Show self-confidence, async remote ownership, and thoughtful questions about team culture.")
            )
            jobTitle.contains("support", true) || jobTitle.contains("coordinator", true) || jobTitle.contains("qa", true) -> listOf(
                ExtractedRoundStep("Round 1: Recruiter Intro", "Show clear communication, empathy, and comfort with async remote workflows."),
                ExtractedRoundStep("Round 2: Practical Scenario Assessment", "Respond calmly to sample customer/QA scenarios with structured, step-by-step clarity."),
                ExtractedRoundStep("Round 3: Team & Manager Interview", "Stay confident and highlight reliability, written communication, and attention to detail.")
            )
            else -> listOf(
                ExtractedRoundStep("Round 1", "Clarify your top 3 relevant skills and align your background smoothly to the $jobTitle JD."),
                ExtractedRoundStep("Round 2", "If this is a technical screen, practice DSA fundamentals and clean code structure beforehand."),
                ExtractedRoundStep("Round 3", "Focus on system or role architecture trade-offs and walk through real project impact."),
                ExtractedRoundStep("Round 4", "Be self-confident, speak clearly with STAR examples, and ask sharp questions to the hiring manager.")
            )
        }
        val knownExtracted = lower.contains("google") || lower.contains("stripe") ||
            lower.contains("gitlab") || lower.contains("canonical") || lower.contains("anthropic")
        return ExtractedCompanyLoopResult(
            totalCompanyRounds = rounds.size,
            sourceLabel = if (knownExtracted) "Company Hiring Standard" else "Fallback Sequential Rounds",
            roundsExtracted = knownExtracted,
            rounds = rounds
        )
    }

    fun genericTipForStage(stageTitle: String): String {
        val lower = stageTitle.lowercase()
        return when {
            lower.contains("dsa") || lower.contains("coding") || lower.contains("algorithm") || lower.contains("technical") || lower.contains("assessment") ->
                "Practice core DSA patterns (arrays, trees, graphs, hash maps), clarify constraints first, and dry-run edge cases."
            lower.contains("system") || lower.contains("architecture") || lower.contains("design") ->
                "Start by clarifying requirements and scale, sketch core APIs and data models, and explain reliability trade-offs."
            lower.contains("recruiter") || lower.contains("intro") || lower.contains("screen") ->
                "Deliver a crisp 60-second pitch connecting your experience and extra skills directly to the job description."
            else ->
                "Stay calm and self-confident; anchor answers in concise STAR examples showing ownership and measurable impact."
        }
    }

    fun fallbackOutcomeFeedback(
        companyName: String,
        roleTitle: String,
        passed: Boolean,
        stageTitle: String
    ): String = if (passed) {
        "Congratulations on completing and passing $companyName's hiring process for $roleTitle! Your persistence, preparation across every stage, and adaptability stood out. Take a moment to celebrate this milestone and review your offer details calmly."
    } else {
        "Reaching $stageTitle at $companyName for $roleTitle already proves your profile is competitive—don't let one outcome shake your momentum. To sharpen your next attempt at a $stageTitle stage:\n• Review what felt slowest during the round and practice timed mock drills.\n• Keep thinking aloud cleanly and double-check edge cases before concluding.\n• Stay self-confident and treat this loop as live calibration for your next offer."
    }
}
