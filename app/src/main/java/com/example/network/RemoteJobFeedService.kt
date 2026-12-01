package com.example.network

import android.util.Log
import androidx.core.text.HtmlCompat
import com.example.model.RemoteJobUi
import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.TimeUnit

private const val TAG = "RemoteJobFeedService"

data class RemotiveResponse(
    @Json(name = "jobs") val jobs: List<RemotiveJobDto> = emptyList()
)

data class RemotiveJobDto(
    @Json(name = "id") val id: Long = 0L,
    @Json(name = "url") val url: String = "",
    @Json(name = "title") val title: String = "",
    @Json(name = "company_name") val companyName: String = "",
    @Json(name = "category") val category: String = "",
    @Json(name = "tags") val tags: List<String> = emptyList(),
    @Json(name = "job_type") val jobType: String = "",
    @Json(name = "publication_date") val publicationDate: String = "",
    @Json(name = "candidate_required_location") val location: String = "",
    @Json(name = "salary") val salary: String = "",
    @Json(name = "description") val description: String = ""
)

data class ArbeitnowResponse(
    @Json(name = "data") val data: List<ArbeitnowJobDto> = emptyList()
)

data class ArbeitnowJobDto(
    @Json(name = "slug") val slug: String = "",
    @Json(name = "company_name") val companyName: String = "",
    @Json(name = "title") val title: String = "",
    @Json(name = "description") val description: String = "",
    @Json(name = "remote") val remote: Boolean = false,
    @Json(name = "url") val url: String = "",
    @Json(name = "tags") val tags: List<String> = emptyList(),
    @Json(name = "location") val location: String = "",
    @Json(name = "created_at") val createdAt: Long = 0L
)

private interface RemotiveApi {
    @GET("api/remote-jobs")
    suspend fun fetchRemoteJobs(@Query("limit") limit: Int = 45): RemotiveResponse
}

private interface ArbeitnowApi {
    @GET("api/job-board-api")
    suspend fun fetchJobs(): ArbeitnowResponse
}

class RemoteJobFeedService {

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val remotiveApi: RemotiveApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://remotive.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(RemotiveApi::class.java)
    }

    private val arbeitnowApi: ArbeitnowApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://www.arbeitnow.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(ArbeitnowApi::class.java)
    }

    /**
     * Surfs live remote job boards (Remotive + Arbeitnow) and normalizes rich job descriptions.
     * Merges with curated verified remote + accessible generic listings so multi-tier discovery
     * stays responsive even when remote feeds return a subset or offline fallback is needed.
     */
    suspend fun fetchSurfedRemoteJobs(extraCatalog: List<RemoteJobUi>): List<RemoteJobUi> =
        withContext(Dispatchers.IO) {
            val liveJobs = mutableListOf<RemoteJobUi>()

            try {
                val remotive = remotiveApi.fetchRemoteJobs(limit = 40)
                liveJobs += remotive.jobs.mapNotNull { dto ->
                    mapRemotiveToUi(dto)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Remotive feed unavailable: ${e.message}")
            }

            try {
                val arbeitnow = arbeitnowApi.fetchJobs()
                liveJobs += arbeitnow.data
                    .filter { it.remote || it.location.contains("remote", ignoreCase = true) }
                    .take(25)
                    .mapNotNull { dto -> mapArbeitnowToUi(dto) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Arbeitnow feed unavailable: ${e.message}")
            }

            val seen = mutableSetOf<String>()
            val combined = mutableListOf<RemoteJobUi>()
            (liveJobs + extraCatalog).forEach { job ->
                val signature = "${job.company.trim().lowercase(Locale.US)}::${job.title.trim().lowercase(Locale.US)}"
                if (seen.add(signature)) {
                    combined += job
                }
            }
            combined
        }

    /**
     * Best-effort fetch of public job/company site text to enrich parallel hiring-round extraction.
     */
    suspend fun fetchCompanySiteSnippet(jobUrl: String, companyName: String): String =
        withContext(Dispatchers.IO) {
            val targetUrl = jobUrl.trim().takeIf {
                it.startsWith("https://", ignoreCase = true) || it.startsWith("http://", ignoreCase = true)
            } ?: return@withContext ""

            try {
                val request = Request.Builder()
                    .url(targetUrl)
                    .header("User-Agent", "SmartApply-Android/1.0")
                    .build()

                okHttpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@withContext ""
                    val rawHtml = response.body?.string().orEmpty().take(90_000)
                    if (rawHtml.isBlank()) return@withContext ""
                    val cleaned = stripHtmlToPlainText(rawHtml)
                    // Focus around interview / process / hiring / qualification sections
                    val interviewKeywords = listOf("interview", "hiring process", "assessment", "stage", "round", "apply", "responsibilities")
                    val lines = cleaned.lines().map { it.trim() }.filter { it.length > 20 }
                    val relevant = lines.filter { line ->
                        interviewKeywords.any { kw -> line.contains(kw, ignoreCase = true) } ||
                            line.contains(companyName, ignoreCase = true)
                    }
                    val snippet = (relevant.ifEmpty { lines }).take(18).joinToString("\n")
                    snippet.take(2600)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.d(TAG, "Company site snippet skipped for $companyName: ${e.message}")
                ""
            }
        }

    private fun mapRemotiveToUi(dto: RemotiveJobDto): RemoteJobUi? {
        if (dto.title.isBlank() || dto.companyName.isBlank()) return null
        val plain = stripHtmlToPlainText(dto.description)
        val parsed = parseStructuredSections(plain, dto.title, dto.tags)
        return RemoteJobUi(
            id = "remotive-${dto.id}",
            title = dto.title.trim(),
            company = dto.companyName.trim(),
            source = "Remotive",
            category = inferCategoryKey(dto.category, dto.title, dto.tags),
            location = dto.location.ifBlank { "Remote (Worldwide)" },
            compensation = dto.salary.ifBlank { "Competitive Remote Comp" },
            postedDaysAgo = computeDaysAgoFromIso(dto.publicationDate),
            url = dto.url,
            summary = parsed.summary,
            fullDescription = parsed.fullDescription,
            responsibilities = parsed.responsibilities,
            requirements = parsed.requirements,
            tags = parsed.tags,
            skillDemandCount = parsed.tags.size
        )
    }

    private fun mapArbeitnowToUi(dto: ArbeitnowJobDto): RemoteJobUi? {
        if (dto.title.isBlank() || dto.companyName.isBlank()) return null
        val plain = stripHtmlToPlainText(dto.description)
        val parsed = parseStructuredSections(plain, dto.title, dto.tags)
        val daysAgo = if (dto.createdAt > 0L) {
            ((System.currentTimeMillis() / 1000L - dto.createdAt) / 86_400L).toInt().coerceIn(0, 30)
        } else 2
        return RemoteJobUi(
            id = "arbeitnow-${dto.slug.take(40)}",
            title = dto.title.trim(),
            company = dto.companyName.trim(),
            source = "Arbeitnow",
            category = inferCategoryKey("", dto.title, dto.tags),
            location = dto.location.ifBlank { "Remote" },
            compensation = "Market Rate (Remote)",
            postedDaysAgo = daysAgo,
            url = dto.url,
            summary = parsed.summary,
            fullDescription = parsed.fullDescription,
            responsibilities = parsed.responsibilities,
            requirements = parsed.requirements,
            tags = parsed.tags,
            skillDemandCount = parsed.tags.size
        )
    }

    private fun stripHtmlToPlainText(html: String): String {
        val noScripts = html
            .replace(Regex("(?is)<script[^>]*>.*?</script>"), " ")
            .replace(Regex("(?is)<style[^>]*>.*?</style>"), " ")
        val spanned = HtmlCompat.fromHtml(noScripts, HtmlCompat.FROM_HTML_MODE_COMPACT).toString()
        return spanned
            .replace(Regex("[ \\t]+"), " ")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()
    }

    private data class ParsedJdSections(
        val summary: String,
        val fullDescription: String,
        val responsibilities: List<String>,
        val requirements: List<String>,
        val tags: List<String>
    )

    private fun parseStructuredSections(
        plainText: String,
        title: String,
        rawTags: List<String>
    ): ParsedJdSections {
        val clean = plainText.ifBlank { "Remote opportunity for $title." }
        val lines = clean.lines().map { it.trim() }.filter { it.isNotBlank() }
        val summary = lines.firstOrNull { it.length >= 40 }?.take(220)
            ?: clean.take(200)

        val bullets = lines.filter {
            it.startsWith("•") || it.startsWith("-") || it.startsWith("*") || it.length in 25..150
        }.map { it.trimStart('•', '-', '*', ' ') }

        val responsibilities = bullets.filter {
            it.contains("build", true) || it.contains("design", true) || it.contains("collaborate", true) ||
                it.contains("manage", true) || it.contains("support", true) || it.contains("develop", true) ||
                it.contains("maintain", true) || it.contains("deliver", true)
        }.distinct().take(5).ifEmpty {
            listOf(
                "Own core deliverables for the $title role in an async remote environment.",
                "Collaborate with cross-functional partners to ship reliable work.",
                "Document workflows clearly and participate in regular team check-ins."
            )
        }

        val requirements = bullets.filter {
            it.contains("experience", true) || it.contains("knowledge", true) || it.contains("skill", true) ||
                it.contains("proficien", true) || it.contains("familiar", true) || it.contains("communicat", true)
        }.distinct().take(5).ifEmpty {
            rawTags.take(4).map { "Hands-on comfort with $it or willingness to ramp quickly." }
                .ifEmpty { listOf("Strong written communication and reliable remote collaboration habits.") }
        }

        val extractedTags = (rawTags + inferSkillTagsFromText("$title $clean"))
            .map { it.trim() }
            .filter { it.isNotBlank() && it.length <= 28 }
            .distinctBy { it.lowercase(Locale.US) }
            .take(8)

        return ParsedJdSections(
            summary = summary,
            fullDescription = clean.take(4000),
            responsibilities = responsibilities,
            requirements = requirements,
            tags = extractedTags
        )
    }

    private fun inferSkillTagsFromText(text: String): List<String> {
        val known = listOf(
            "Python", "Golang", "Go", "Kotlin", "Android", "Java", "TypeScript", "JavaScript",
            "React", "HTML", "CSS", "FastAPI", "Docker", "Kubernetes", "AWS", "GCP",
            "SQL", "PostgreSQL", "AI/Agents", "LLM", "NLP", "REST APIs", "Git",
            "Customer Support", "QA Testing", "Data Entry", "Documentation", "Excel",
            "Communication", "Operations", "Writing", "Project Coordination"
        )
        return known.filter { text.contains(it, ignoreCase = true) }
    }

    private fun inferCategoryKey(category: String, title: String, tags: List<String>): String {
        val combined = "$category $title ${tags.joinToString(" ")}".lowercase(Locale.US)
        return when {
            combined.contains("ai") || combined.contains("ml") || combined.contains("agent") || combined.contains("llm") -> "AI/ML/Agent"
            combined.contains("golang") || combined.contains("backend") || combined.contains("systems") || combined.contains("api") -> "Golang/Backend"
            combined.contains("devops") || combined.contains("cloud") || combined.contains("sre") || combined.contains("infra") -> "Server/DevOps"
            combined.contains("support") || combined.contains("coordinator") || combined.contains("assistant") || combined.contains("qa") || combined.contains("data entry") || combined.contains("operations") -> "General/Support"
            else -> "Full-Stack/UI"
        }
    }

    private fun computeDaysAgoFromIso(dateStr: String): Int {
        if (dateStr.isBlank()) return 2
        return try {
            val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
            val parsed = fmt.parse(dateStr.take(19)) ?: return 2
            ((System.currentTimeMillis() - parsed.time) / 86_400_000L).toInt().coerceIn(0, 45)
        } catch (_: Exception) {
            2
        }
    }
}
