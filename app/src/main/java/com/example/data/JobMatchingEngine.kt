package com.example.data

import com.example.model.ExperienceLevel
import com.example.model.JobPriorityTier
import com.example.model.RemoteJobUi
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Extracts broad-spectrum skills from resumes and implements Step 4's 3-tier job priority ordering:
 * 1. Target Roles (selected by user during onboarding or profile settings)
 * 2. Resume Skills + Extra Skills (including cross-domain opportunities unlocked by extra skills)
 * 3. Accessible / Generic Least-Skill Roles (promoted clearly when resume has few demanding skills)
 */
object JobMatchingEngine {

    val suggestedTargetRoles = listOf(
        "AI / ML / Agent Developer",
        "Golang / Backend Engineer",
        "Full-Stack / UI Engineer",
        "Android / Mobile Engineer",
        "Cloud / DevOps Engineer",
        "Data Analyst / SQL",
        "QA / Test Engineer",
        "Technical Support Specialist",
        "Product / Operations Coordinator",
        "Content & AI Data Specialist"
    )

    val suggestedExtraSkills = listOf(
        "Python", "Golang", "Kotlin", "JavaScript", "React", "FastAPI",
        "Docker", "Kubernetes", "AWS/GCP", "SQL", "AI/Agents", "LangChain",
        "REST APIs", "QA Testing", "Technical Writing", "Customer Support",
        "Project Coordination", "Data Analysis", "Excel / Sheets", "Git"
    )

    private val highDemandTechSkills = setOf(
        "python", "golang", "go", "kotlin", "java", "c++", "c", "c/c++",
        "typescript", "javascript", "react", "fastapi", "flask", "docker",
        "kubernetes", "aws", "gcp", "aws/gcp", "ai/agents", "llm", "langchain",
        "nlp", "grpc", "postgresql", "sql", "terraform", "devops", "microservices"
    )

    private val knownSkillDictionary = listOf(
        "Python", "Golang", "Kotlin", "Jetpack Compose", "Android", "Java",
        "C++", "C", "JavaScript", "TypeScript", "HTML5", "CSS3", "React",
        "FastAPI", "Flask", "REST APIs", "GraphQL", "gRPC", "Microservices",
        "AI/Agents", "LLM", "NLP", "Deep Learning", "OCR", "LangChain", "RAG",
        "AWS", "GCP", "Docker", "Kubernetes", "Linux", "CI/CD", "Git",
        "SQL", "PostgreSQL", "Firestore", "Vector DBs", "QA Testing",
        "Technical Writing", "Customer Support", "Communication", "Operations",
        "Data Entry", "Data Analysis", "Excel / Sheets", "Project Coordination",
        "Problem Solving", "Documentation"
    )

    fun extractSkills(rawResumeText: String): List<String> {
        if (rawResumeText.isBlank()) return emptyList()
        val lower = rawResumeText.lowercase(Locale.US)
        val found = mutableListOf<String>()

        knownSkillDictionary.forEach { skill ->
            val key = skill.lowercase(Locale.US)
            val matched = when (key) {
                "c" -> Regex("\\bc\\b").containsMatchIn(lower)
                "go" -> Regex("\\bgo\\b").containsMatchIn(lower) || lower.contains("golang")
                "aws/gcp" -> lower.contains("aws") || lower.contains("gcp")
                "ai/agents" -> lower.contains("agent") || lower.contains("ai ") || lower.contains("llm")
                else -> lower.contains(key)
            }
            if (matched) found += skill
        }

        // Normalize Golang/Go
        if (lower.contains("golang") && !found.contains("Golang")) found += "Golang"
        if ((lower.contains("aws") || lower.contains("gcp")) && !found.contains("AWS/GCP")) {
            found += "AWS/GCP"
        }
        if ((lower.contains("javascript") || lower.contains("html") || lower.contains("css")) &&
            !found.contains("JS/HTML/CSS")
        ) {
            found += "JS/HTML/CSS"
        }

        return found.distinct().take(45)
    }

    fun inferExperienceLevel(rawResumeText: String): ExperienceLevel {
        val lower = rawResumeText.lowercase(Locale.US)
        return when {
            lower.contains("principal") || lower.contains("vp ") || lower.contains("director") -> ExperienceLevel.EXECUTIVE
            lower.contains("staff engineer") || lower.contains("tech lead") || lower.contains("architect") -> ExperienceLevel.STAFF_LEAD
            lower.contains("senior") || lower.contains("7+ years") || lower.contains("6+ years") -> ExperienceLevel.SENIOR
            lower.contains("intern") || lower.contains("junior") || lower.contains("fresher") || rawResumeText.length < 350 -> ExperienceLevel.ENTRY
            else -> ExperienceLevel.MID
        }
    }

    fun hasLowDemandingSkills(resumeSkills: List<String>, extraSkills: List<String>): Boolean {
        val allLower = (resumeSkills + extraSkills).map { it.lowercase(Locale.US) }.toSet()
        val demandingCount = allLower.count { skill ->
            highDemandTechSkills.any { hd -> skill.contains(hd) || hd.contains(skill) }
        }
        return resumeSkills.isEmpty() || demandingCount < 3
    }

    fun parseCommaSkills(csv: String): List<String> =
        csv.split(",", "\n", ";")
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase(Locale.US) }

    /**
     * Ranks all remote jobs according to Step 4:
     * 1. Target Role Matches
     * 2. Resume Skill + Extra Skill Matches
     * 3. Generic Least-Skill / Low-Barrier Jobs (surfaced prominently if resume lacks demanding skills)
     */
    fun rankJobs(
        rawJobs: List<RemoteJobUi>,
        targetRoles: List<String>,
        resumeText: String,
        resumeSkills: List<String>,
        extraSkills: List<String>
    ): List<RemoteJobUi> {
        val cleanTargetRoles = targetRoles.map { it.trim().lowercase(Locale.US) }.filter { it.isNotBlank() }
        val effectiveCoreSkills = (if (resumeSkills.isNotEmpty()) resumeSkills else extractSkills(resumeText))
            .map { it.trim() }
            .filter { it.isNotBlank() }
        val effectiveExtraSkills = extraSkills.map { it.trim() }.filter { it.isNotBlank() }
        val coreLower = effectiveCoreSkills.map { it.lowercase(Locale.US) }
        val extraLower = effectiveExtraSkills.map { it.lowercase(Locale.US) }
        val lowDemandProfile = hasLowDemandingSkills(effectiveCoreSkills, effectiveExtraSkills)

        val scored = rawJobs.map { job ->
            val jobCorpus = "${job.title} ${job.category} ${job.summary} ${job.fullDescription} ${job.tags.joinToString(" ")}".lowercase(Locale.US)

            val matchedCore = job.tags.filter { tag ->
                val t = tag.lowercase(Locale.US)
                coreLower.any { s -> skillMatches(s, t) } || (resumeText.isNotBlank() && resumeText.contains(tag, ignoreCase = true))
            }

            val matchedExtra = job.tags.filter { tag ->
                val t = tag.lowercase(Locale.US)
                tag !in matchedCore && extraLower.any { s -> skillMatches(s, t) }
            }

            val missing = job.tags.filter { it !in matchedCore && it !in matchedExtra }

            // Check target role fit
            val targetRoleHit = cleanTargetRoles.any { role ->
                val tokens = role.split(" ", "/", "&", "-").map { it.trim() }.filter { it.length >= 2 }
                val jobTitleLower = job.title.lowercase(Locale.US)
                val jobCatLower = job.category.lowercase(Locale.US)
                jobTitleLower.contains(role) ||
                    tokens.count { tok -> jobTitleLower.contains(tok) || jobCatLower.contains(tok) } >= 1
            }

            val tagCount = job.tags.size.coerceAtLeast(1)
            val coreRatio = matchedCore.size.toFloat() / tagCount
            val extraRatio = matchedExtra.size.toFloat() / tagCount

            val isLeastSkillGeneric = job.category == "General/Support" || job.skillDemandCount <= 3

            val rawScore = when {
                resumeText.isBlank() && effectiveExtraSkills.isEmpty() -> {
                    when {
                        targetRoleHit -> 78
                        isLeastSkillGeneric -> 72
                        else -> 42
                    }
                }
                else -> {
                    val base = (coreRatio * 68f) + (extraRatio * 24f) + (if (targetRoleHit) 18f else 0f)
                    val entryBoost = if (lowDemandProfile && isLeastSkillGeneric) 22f else 0f
                    (base + entryBoost).roundToInt().coerceIn(28, 99)
                }
            }

            // Tier assignment strictly follows Step 4
            val tier = when {
                targetRoleHit -> JobPriorityTier.TARGET_ROLE
                matchedCore.isNotEmpty() || matchedExtra.isNotEmpty() ||
                    (resumeText.isNotBlank() && jobCorpus.containsAnyToken(coreLower + extraLower)) ->
                    JobPriorityTier.SKILL_MATCH
                else -> JobPriorityTier.GENERIC_ENTRY
            }

            job.copy(
                previewMatchScore = rawScore,
                priorityTier = tier,
                matchedTags = matchedCore,
                extraMatchedTags = matchedExtra,
                missingTags = missing
            )
        }

        // Strict Step 4 ordering:
        // Tier 1 (TARGET_ROLE) -> Tier 2 (SKILL_MATCH) -> Tier 3 (GENERIC_ENTRY / least-skill roles)
        return scored.sortedWith(
            compareBy<RemoteJobUi> { it.priorityTier.priorityOrder }
                .thenByDescending { it.previewMatchScore }
                .thenBy { if (lowDemandProfile) it.skillDemandCount else 0 }
                .thenBy { it.postedDaysAgo }
        )
    }

    private fun skillMatches(userSkillLower: String, jobTagLower: String): Boolean {
        if (userSkillLower == jobTagLower) return true
        if (userSkillLower.contains(jobTagLower) || jobTagLower.contains(userSkillLower)) return true
        val userTokens = userSkillLower.split("/", " ", ",").map { it.trim() }.filter { it.length >= 2 }
        val tagTokens = jobTagLower.split("/", " ", ",").map { it.trim() }.filter { it.length >= 2 }
        return userTokens.any { u -> tagTokens.any { t -> u == t } }
    }

    private fun String.containsAnyToken(tokens: List<String>): Boolean =
        tokens.any { it.length >= 3 && this.contains(it, ignoreCase = true) }
}
