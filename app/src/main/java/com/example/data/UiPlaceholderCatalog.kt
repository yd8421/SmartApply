package com.example.data

import com.example.model.RemoteJobUi

object UiPlaceholderCatalog {

    val coreTechChips = listOf(
        "Python", "Golang", "Kotlin", "JS/HTML/CSS", "AWS/GCP", "AI/Agents", "FastAPI", "Customer Support", "QA Testing"
    )

    const val resumeFormatTemplate = """[FULL NAME]
[City, Country] • [Email Address] • [Phone / Portfolio Link]
[Headline or Target Role]

SUMMARY
[2-3 sentences describing your background, strengths, and career focus.]

SKILLS
[Skill 1], [Skill 2], [Skill 3], [Tool / Language / Domain]

WORK EXPERIENCE
[Role Title] | [Company Name] | [Start Date - End Date]
- [Key responsibility or measurable impact]
- [Relevant project, collaboration, or achievement]

PROJECTS (OPTIONAL)
- [Project Name]: [Brief description of what you built or delivered]

EDUCATION
[Degree or Certification] — [School or Institution] ([Year])"""

    val curatedRemoteCatalog = listOf(
        RemoteJobUi(
            id = "curated-google-cloud",
            title = "Cloud Deployment & Systems Engineer (Go / Python / C++)",
            company = "Google",
            source = "Google Careers",
            category = "Server/DevOps",
            location = "Remote (Eligible Regions)",
            compensation = "$135k – $175k",
            postedDaysAgo = 2,
            url = "https://careers.google.com/jobs/results/",
            summary = "Design, deploy, and maintain scalable cloud infrastructure, distributed automation services, and telemetry pipelines.",
            fullDescription = "Join Google's distributed infrastructure engineering team to build, scale, and operate resilient cloud deployment tooling and high-throughput backend services.\n\nYou will collaborate across SRE and product engineering teams to eliminate manual toil, harden production observability, and ship multi-region automation in Golang, Python, and C++.",
            responsibilities = listOf(
                "Build reliable backend deployment services and CLI/API tooling in Go and Python.",
                "Automate production rollout verification, canary diagnostics, and incident recovery.",
                "Partner with infrastructure teams to optimize latency and cloud resource efficiency."
            ),
            requirements = listOf(
                "Experience building production backend or cloud infrastructure services in Go, Python, or C++.",
                "Solid understanding of Linux systems, containers, and distributed debugging.",
                "Clear asynchronous documentation and collaborative problem-solving skills."
            ),
            tags = listOf("Python", "Golang", "C/C++", "AWS/GCP", "Docker"),
            skillDemandCount = 5
        ),
        RemoteJobUi(
            id = "curated-stripe-sdk",
            title = "Backend & Developer SDK Engineer (Golang / APIs)",
            company = "Stripe",
            source = "Stripe Jobs",
            category = "Golang/Backend",
            location = "Remote (Global)",
            compensation = "$140k – $180k",
            postedDaysAgo = 1,
            url = "https://stripe.com/jobs",
            summary = "Build fault-tolerant payment APIs, developer SDKs, and high-reliability microservices in Golang and Python.",
            fullDescription = "Stripe powers global internet commerce with developer-first APIs and rock-solid financial infrastructure.\n\nIn this role, you will architect clean, backward-compatible SDKs and resilient backend microservices handling high-volume API traffic with strong idempotency and observability.",
            responsibilities = listOf(
                "Design and maintain developer SDKs and backend microservices in Golang and Python.",
                "Implement rigorous integration testing, idempotent API handlers, and telemetry.",
                "Collaborate with technical writers and developer relations on API ergonomics."
            ),
            requirements = listOf(
                "Proficiency in Golang or Python with strong API design instincts.",
                "Experience debugging distributed systems and writing comprehensive tests.",
                "Comfort working asynchronously with distributed engineering teams."
            ),
            tags = listOf("Golang", "Python", "REST APIs", "AWS/GCP"),
            skillDemandCount = 4
        ),
        RemoteJobUi(
            id = "curated-benzinga-ai",
            title = "AI / ML Backend Engineer — Real-Time Data APIs",
            company = "Benzinga",
            source = "We Work Remotely",
            category = "AI/ML/Agent",
            location = "Remote (Worldwide)",
            compensation = "$110k – $145k",
            postedDaysAgo = 1,
            url = "https://www.benzinga.com/careers/",
            summary = "Build low-latency FastAPI & Golang microservices powering real-time financial NLP pipelines and agentic ingestion.",
            fullDescription = "Benzinga delivers real-time market intelligence to millions of investors. We are scaling our AI/NLP ingestion and developer API platform.\n\nYou will build FastAPI and Golang services that process live news feeds, run entity extraction, and expose clean low-latency endpoints.",
            responsibilities = listOf(
                "Develop FastAPI and Golang microservices for real-time news classification and NLP.",
                "Integrate LLM/agent pipelines with strict latency and cost guardrails.",
                "Deploy and monitor containerized services on AWS/GCP."
            ),
            requirements = listOf(
                "Hands-on Python (FastAPI/Flask) or Golang backend experience.",
                "Familiarity with NLP, LLMs, or AI agent workflows.",
                "Experience operating cloud APIs and relational/vector stores."
            ),
            tags = listOf("Python", "Golang", "FastAPI", "AI/Agents", "AWS/GCP"),
            skillDemandCount = 5
        ),
        RemoteJobUi(
            id = "curated-anthropic-inference",
            title = "ML Model Integration & Tooling Engineer",
            company = "Anthropic",
            source = "Anthropic Careers",
            category = "AI/ML/Agent",
            location = "Remote (Approved Regions)",
            compensation = "$150k – $195k",
            postedDaysAgo = 3,
            url = "https://www.anthropic.com/careers",
            summary = "Build tool-use agent harnesses, evaluation pipelines, and high-throughput Python/FastAPI inference services.",
            fullDescription = "Work on applied model integration, safe tool-calling agent loops, and reproducible evaluation infrastructure.\n\nYou will bridge core research models with reliable developer APIs and automated evaluation pipelines.",
            responsibilities = listOf(
                "Architect structured-output tool-calling workflows and evaluation harnesses in Python.",
                "Optimize inference latency, timeout handling, and fallback resilience.",
                "Collaborate with safety and product teams on clear technical documentation."
            ),
            requirements = listOf(
                "Strong Python systems engineering and API integration background.",
                "Experience with AI/Agents, LLM evaluations, or backend orchestration.",
                "High ownership and careful attention to reliability."
            ),
            tags = listOf("Python", "AI/Agents", "FastAPI", "LLM"),
            skillDemandCount = 4
        ),
        RemoteJobUi(
            id = "curated-gitlab-python",
            title = "Python & Automation Platform Engineer",
            company = "GitLab",
            source = "GitLab Jobs",
            category = "AI/ML/Agent",
            location = "Remote (All-Remote)",
            compensation = "$105k – $140k",
            postedDaysAgo = 4,
            url = "https://about.gitlab.com/jobs/",
            summary = "Develop scalable Python automation pipelines, developer productivity tooling, and cloud CI workflows in an all-remote team.",
            fullDescription = "GitLab is an all-remote company building the comprehensive AI-powered DevSecOps platform.\n\nYou will craft FastAPI automation microservices and intelligent developer workflow integrations.",
            responsibilities = listOf(
                "Build maintainable Python/FastAPI services automating DevSecOps workflows.",
                "Write clear async RFCs, runbooks, and automated test suites.",
                "Monitor CI/CD cloud deployments and telemetry."
            ),
            requirements = listOf(
                "Experience with Python, REST APIs, and Git-based workflows.",
                "Comfort working asynchronously across global timezones.",
                "Familiarity with Docker or cloud CI/CD pipelines."
            ),
            tags = listOf("Python", "FastAPI", "Git", "AWS/GCP", "Docker"),
            skillDemandCount = 5
        ),
        RemoteJobUi(
            id = "curated-raycast-ui",
            title = "Full-Stack & UI Systems Engineer (AI Workflows)",
            company = "Raycast",
            source = "We Work Remotely",
            category = "Full-Stack/UI",
            location = "Remote (Global Async)",
            compensation = "$110k – $145k",
            postedDaysAgo = 3,
            url = "https://www.raycast.com/jobs",
            summary = "Craft responsive, keyboard-first web dashboards and AI command extensions connected to low-latency backend APIs.",
            fullDescription = "Raycast builds fast productivity tools loved by developers worldwide.\n\nYou will design and implement crisp full-stack web experiences and AI extension APIs with strong attention to UI speed and craft.",
            responsibilities = listOf(
                "Build responsive frontend components and full-stack integrations.",
                "Connect web UIs seamlessly to AI/LLM and REST API endpoints.",
                "Refine interactions, accessibility, and latency with designers."
            ),
            requirements = listOf(
                "Fluency in JavaScript/TypeScript, HTML5, CSS3, or React.",
                "Comfort collaborating with backend APIs and AI tooling.",
                "Strong eye for clean visual hierarchy."
            ),
            tags = listOf("JS/HTML/CSS", "React", "TypeScript", "AI/Agents"),
            skillDemandCount = 4
        ),
        // Accessible / Generic Least-Skill Remote Roles (Step 4 Tier 3)
        RemoteJobUi(
            id = "generic-support-zapier",
            title = "Remote Customer Support & Operations Associate (Entry-Friendly)",
            company = "Zapier",
            source = "Remote Verified",
            category = "General/Support",
            location = "Remote (Worldwide)",
            compensation = "$52k – $68k",
            postedDaysAgo = 1,
            url = "https://zapier.com/jobs",
            summary = "Help remote customers troubleshoot workflows via email and chat with full onboarding training and no advanced coding required.",
            fullDescription = "An accessible remote entry point into SaaS operations and customer success. You will help users set up no-code automations, document helpful solutions, and escalate edge cases to engineering.\n\nFull paid onboarding, clear documentation playbooks, and flexible async hours are included.",
            responsibilities = listOf(
                "Respond warmly and clearly to customer questions via email and live chat.",
                "Reproduce basic workflow issues using step-by-step troubleshooting guides.",
                "Update help-center articles and share recurring user feedback with product."
            ),
            requirements = listOf(
                "Clear written English communication and empathy for users.",
                "Basic comfort navigating web apps and spreadsheets.",
                "No prior software engineering degree required — structured training provided."
            ),
            tags = listOf("Customer Support", "Communication", "Documentation"),
            skillDemandCount = 2
        ),
        RemoteJobUi(
            id = "generic-qa-automattic",
            title = "Junior Remote QA Tester & Bug Verification Specialist",
            company = "Automattic",
            source = "Remote Verified",
            category = "General/Support",
            location = "Remote (Worldwide)",
            compensation = "$58k – $75k",
            postedDaysAgo = 2,
            url = "https://automattic.com/work-with-us/",
            summary = "Execute guided manual test checklists across web and mobile releases, log clear bug reports, and verify fixes asynchronously.",
            fullDescription = "Work directly with product teams to verify new releases before they ship to millions of users.\n\nIdeal for candidates transitioning into tech or with foundational skills who want hands-on product quality exposure without heavy algorithm requirements.",
            responsibilities = listOf(
                "Follow structured QA test plans across desktop and mobile browsers.",
                "Document reproduction steps, screenshots, and expected behavior clearly.",
                "Verify resolved tickets ahead of weekly production releases."
            ),
            requirements = listOf(
                "Strong attention to detail and organized bug reporting.",
                "Basic familiarity with web browsers and mobile apps.",
                "Interest in software quality; coding experience is a bonus, not mandatory."
            ),
            tags = listOf("QA Testing", "Documentation", "Communication"),
            skillDemandCount = 2
        ),
        RemoteJobUi(
            id = "generic-ai-data-scale",
            title = "AI Data Quality & Prompt Evaluation Specialist (Flexible Remote)",
            company = "Scale Operations",
            source = "Remote Verified",
            category = "General/Support",
            location = "Remote (Global)",
            compensation = "$45k – $62k",
            postedDaysAgo = 1,
            url = "https://scale.com/careers",
            summary = "Review, fact-check, and rate AI assistant responses for clarity and accuracy using structured evaluation rubrics.",
            fullDescription = "Support modern AI model quality by evaluating natural language responses, spotting factual gaps, and writing crisp rubric feedback.\n\nRequires strong reading comprehension, structured thinking, and reliable internet — great for candidates building tech credentials.",
            responsibilities = listOf(
                "Evaluate model responses against accuracy, tone, and helpfulness rubrics.",
                "Author clear comparison notes and annotate structured datasets.",
                "Flag edge-case safety or formatting errors."
            ),
            requirements = listOf(
                "Strong reading comprehension and analytical writing.",
                "Comfort working with spreadsheets and web annotation tools.",
                "Self-motivated remote time management."
            ),
            tags = listOf("Data Entry", "Communication", "AI/Agents"),
            skillDemandCount = 2
        ),
        RemoteJobUi(
            id = "generic-ops-notion",
            title = "Remote Knowledge Base & Operations Coordinator",
            company = "Notion",
            source = "Remote Verified",
            category = "General/Support",
            location = "Remote (Flexible)",
            compensation = "$60k – $78k",
            postedDaysAgo = 3,
            url = "https://www.notion.so/careers",
            summary = "Organize internal SOPs, coordinate project trackers, and maintain clean spreadsheets and workspace documentation.",
            fullDescription = "Keep distributed teams aligned by maintaining clear wikis, tracking project milestones, and streamlining onboarding checklists.\n\nLow technical barrier with strong growth into project management and operations.",
            responsibilities = listOf(
                "Maintain structured team documentation, SOPs, and onboarding wikis.",
                "Track cross-team deliverables and highlight upcoming deadlines.",
                "Clean and summarize operational metrics in spreadsheets."
            ),
            requirements = listOf(
                "Organized project coordination and clear writing habits.",
                "Basic spreadsheet/Excel or Notion comfort.",
                "Proactive async communication."
            ),
            tags = listOf("Project Coordination", "Operations", "Excel / Sheets", "Documentation"),
            skillDemandCount = 3
        )
    )
}
