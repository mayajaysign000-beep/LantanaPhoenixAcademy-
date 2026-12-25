package com.example.model

/**
 * Official Lantana Phoenix Academy catalog derived strictly from the academy brief.
 * No invented courses, prices, certificates, reviews, or achievements are included.
 */
object OfficialCatalog {

    val courses: List<CatalogCourse> = listOf(
        // School Education
        CatalogCourse(
            id = "seed_school_1_5",
            title = "Grades 1–5 Academic Foundation",
            department = CourseDepartment.SCHOOL.name,
            category = "School Education",
            level = "Grades 1–5",
            duration = "",
            priceText = "Contact for Pricing",
            description = "Structured online tutoring covering core primary school subjects: Tamil, English, Basic Maths, Science, and Social Science.",
            subjects = listOf("Tamil", "English", "Basic Maths", "Science", "Social Science"),
            isOfficialSeed = true
        ),
        CatalogCourse(
            id = "seed_school_6_10",
            title = "Grades 6–10 Core Subjects",
            department = CourseDepartment.SCHOOL.name,
            category = "School Education",
            level = "Grades 6–10",
            duration = "",
            priceText = "Contact for Pricing",
            description = "Focused online academic guidance for middle and high school learners across Tamil, English, and Social Science.",
            subjects = listOf("Tamil", "English", "Social Science"),
            isOfficialSeed = true
        ),
        CatalogCourse(
            id = "seed_school_12",
            title = "Grade 12 Higher Secondary",
            department = CourseDepartment.SCHOOL.name,
            category = "School Education",
            level = "Grade 12",
            duration = "",
            priceText = "Contact for Pricing",
            description = "Dedicated Grade 12 online coaching for Commerce, Accountancy, Economics, Tamil, English, and History.",
            subjects = listOf("Commerce", "Accountancy", "Economics", "Tamil", "English", "History"),
            isOfficialSeed = true
        ),

        // College Education
        CatalogCourse(
            id = "seed_college_bcom",
            title = "B.Com – All Years",
            department = CourseDepartment.COLLEGE.name,
            category = "College Education",
            level = "Undergraduate",
            duration = "All Years",
            priceText = "Contact for Pricing",
            description = "Online teaching support for Bachelor of Commerce students across all academic years.",
            subjects = listOf("Online Teaching Support"),
            isOfficialSeed = true
        ),
        CatalogCourse(
            id = "seed_college_bba",
            title = "BBA – All Years",
            department = CourseDepartment.COLLEGE.name,
            category = "College Education",
            level = "Undergraduate",
            duration = "All Years",
            priceText = "Contact for Pricing",
            description = "Online teaching support for Bachelor of Business Administration students across all academic years.",
            subjects = listOf("Online Teaching Support"),
            isOfficialSeed = true
        ),
        CatalogCourse(
            id = "seed_college_ba_eng",
            title = "BA English Literature – All Years",
            department = CourseDepartment.COLLEGE.name,
            category = "College Education",
            level = "Undergraduate",
            duration = "All Years",
            priceText = "Contact for Pricing",
            description = "Online teaching support for BA English Literature students across all academic years.",
            subjects = listOf("Online Teaching Support"),
            isOfficialSeed = true
        ),

        // English Learning Programs
        CatalogCourse(
            id = "seed_english_beginner",
            title = "English Master Course – Beginner",
            department = CourseDepartment.ENGLISH.name,
            category = "English Learning",
            level = "Beginner",
            duration = "",
            priceText = "₹499",
            description = "Foundational English learning program designed to build everyday grammar, vocabulary, and reading confidence.",
            isOfficialSeed = true
        ),
        CatalogCourse(
            id = "seed_english_intermediate",
            title = "English Master Course – Intermediate",
            department = CourseDepartment.ENGLISH.name,
            category = "English Learning",
            level = "Intermediate",
            duration = "",
            priceText = "₹999",
            description = "Step-up English communication program focused on sentence fluency, workplace writing, and active comprehension.",
            isOfficialSeed = true
        ),
        CatalogCourse(
            id = "seed_english_advanced",
            title = "English Master Course – Advanced",
            department = CourseDepartment.ENGLISH.name,
            category = "English Learning",
            level = "Advanced",
            duration = "",
            priceText = "₹1,599",
            description = "Comprehensive advanced English track for refined communication, structured expression, and professional confidence.",
            isOfficialSeed = true
        ),
        CatalogCourse(
            id = "seed_english_young",
            title = "Young Learner English",
            department = CourseDepartment.ENGLISH.name,
            category = "English Learning",
            level = "Young Learners",
            duration = "3 Months",
            priceText = "Contact for Pricing",
            description = "A 3-month guided English program tailored for young learners building strong language fundamentals.",
            isOfficialSeed = true
        ),
        CatalogCourse(
            id = "seed_english_spoken",
            title = "Spoken English",
            department = CourseDepartment.ENGLISH.name,
            category = "English Learning",
            level = "All Levels",
            duration = "3 Sessions",
            priceText = "Contact for Pricing",
            description = "Focused 3-session spoken English practice to strengthen everyday conversation and speaking clarity.",
            isOfficialSeed = true
        ),

        // Skill Development
        CatalogCourse(
            id = "seed_skill_excel",
            title = "Advanced Excel",
            department = CourseDepartment.SKILL.name,
            category = "Skill Development",
            level = "Practical",
            duration = "",
            priceText = "Contact for Pricing",
            description = "Hands-on spreadsheet training for academic, accounting, and workplace productivity.",
            isOfficialSeed = true
        ),
        CatalogCourse(
            id = "seed_skill_tally",
            title = "Tally Prime",
            department = CourseDepartment.SKILL.name,
            category = "Skill Development",
            level = "Practical",
            duration = "",
            priceText = "Contact for Pricing",
            description = "Practical accounting software training using Tally Prime workflows for students and professionals.",
            isOfficialSeed = true
        ),
        CatalogCourse(
            id = "seed_skill_python",
            title = "Python Basics",
            department = CourseDepartment.SKILL.name,
            category = "Skill Development",
            level = "Beginner",
            duration = "",
            priceText = "Contact for Pricing",
            description = "Introduction to core Python programming concepts for beginners starting their coding journey.",
            isOfficialSeed = true
        ),
        CatalogCourse(
            id = "seed_skill_sql",
            title = "SQL Basics",
            department = CourseDepartment.SKILL.name,
            category = "Skill Development",
            level = "Beginner",
            duration = "",
            priceText = "Contact for Pricing",
            description = "Learn fundamental database queries and structured data concepts using SQL.",
            isOfficialSeed = true
        ),
        CatalogCourse(
            id = "seed_skill_interview",
            title = "Interview Skills",
            department = CourseDepartment.SKILL.name,
            category = "Skill Development",
            level = "Career Prep",
            duration = "",
            priceText = "Contact for Pricing",
            description = "Preparation for job interviews covering communication, readiness, and confident self-presentation.",
            isOfficialSeed = true
        ),
        CatalogCourse(
            id = "seed_skill_public_speaking",
            title = "Public Speaking",
            department = CourseDepartment.SKILL.name,
            category = "Skill Development",
            level = "All Levels",
            duration = "",
            priceText = "Contact for Pricing",
            description = "Develop structured presentation and confident speaking skills for academic and professional settings.",
            isOfficialSeed = true
        )
    )

    val services: List<CatalogService> = listOf(
        // Accounting Services
        CatalogService(
            id = "seed_acc_starter",
            title = "Starter Package",
            department = ServiceDepartment.ACCOUNTING.name,
            priceText = "₹3,500/month",
            description = "Monthly accounting package suited for small businesses handling fewer than 50 bills per month.",
            highlights = listOf(
                "Less than 50 bills per month",
                "Weekly Tally Prime data entry",
                "One bank reconciliation",
                "GST preparation support for GSTR-1 and GSTR-3B"
            ),
            isOfficialSeed = true
        ),
        CatalogService(
            id = "seed_acc_growth",
            title = "Growth Package",
            department = ServiceDepartment.ACCOUNTING.name,
            priceText = "₹6,500/month",
            description = "Expanded monthly accounting support suited for growing businesses with fewer than 150 bills per month.",
            highlights = listOf(
                "Less than 150 bills per month",
                "Accounting data entry",
                "Profit and Loss / Expense Sheet",
                "Receivables Management"
            ),
            isOfficialSeed = true
        ),
        CatalogService(
            id = "seed_acc_bookkeeping",
            title = "Bookkeeping Service",
            department = ServiceDepartment.ACCOUNTING.name,
            priceText = "Contact for Pricing",
            description = "Organized day-to-day bookkeeping support tailored to your business records and reporting schedule.",
            highlights = listOf(
                "Routine transaction recording",
                "Structured ledger maintenance",
                "Request a custom quote based on bill volume"
            ),
            isOfficialSeed = true
        ),

        // Digital Services (8 individual services)
        CatalogService(
            id = "seed_dig_resume",
            title = "Resume Preparation",
            department = ServiceDepartment.DIGITAL.name,
            priceText = "Contact for Pricing",
            description = "Structured, professional resume drafting and formatting tailored for students, freshers, and job seekers.",
            isOfficialSeed = true
        ),
        CatalogService(
            id = "seed_dig_online_app",
            title = "Online Application Assistance",
            department = ServiceDepartment.DIGITAL.name,
            priceText = "Contact for Pricing",
            description = "Guided help with filling, reviewing, and submitting online portal applications accurately.",
            disclaimer = GOV_APPROVAL_DISCLAIMER,
            isOfficialSeed = true
        ),
        CatalogService(
            id = "seed_dig_aadhaar",
            title = "Aadhaar Application Assistance",
            department = ServiceDepartment.DIGITAL.name,
            priceText = "Contact for Pricing",
            description = "Form preparation and online slot/document guidance for Aadhaar applications and updates.",
            disclaimer = GOV_APPROVAL_DISCLAIMER,
            isOfficialSeed = true
        ),
        CatalogService(
            id = "seed_dig_pan",
            title = "PAN Application Assistance",
            department = ServiceDepartment.DIGITAL.name,
            priceText = "Contact for Pricing",
            description = "Guided documentation and online application support for new PAN requests and corrections.",
            disclaimer = GOV_APPROVAL_DISCLAIMER,
            isOfficialSeed = true
        ),
        CatalogService(
            id = "seed_dig_ration",
            title = "Ration Card Application Assistance",
            department = ServiceDepartment.DIGITAL.name,
            priceText = "Contact for Pricing",
            description = "Assistance preparing documents and submitting online ration card applications.",
            disclaimer = GOV_APPROVAL_DISCLAIMER,
            isOfficialSeed = true
        ),
        CatalogService(
            id = "seed_dig_govt_exam",
            title = "Government Exam Application Assistance",
            department = ServiceDepartment.DIGITAL.name,
            priceText = "Contact for Pricing",
            description = "Careful assistance with competitive and government exam registrations, forms, and upload formatting.",
            disclaimer = GOV_APPROVAL_DISCLAIMER,
            isOfficialSeed = true
        ),
        CatalogService(
            id = "seed_dig_project",
            title = "Project and Assignment Assistance",
            department = ServiceDepartment.DIGITAL.name,
            priceText = "Contact for Pricing",
            description = "Formatting, documentation, and academic project presentation support for school and college learners.",
            isOfficialSeed = true
        ),
        CatalogService(
            id = "seed_dig_handwritten",
            title = "Handwritten Work Assistance",
            department = ServiceDepartment.DIGITAL.name,
            priceText = "Contact for Pricing",
            description = "Neat handwritten record, notes, and submission preparation support as requested.",
            isOfficialSeed = true
        ),

        // Digital Marketing Services (10 individual services, ALL Contact for Pricing)
        CatalogService(
            id = "seed_mkt_instagram",
            title = "Instagram Account Setup",
            department = ServiceDepartment.MARKETING.name,
            priceText = "Contact for Pricing",
            description = "Professional setup and optimization of your business Instagram profile, bio, highlights, and contact links.",
            isOfficialSeed = true
        ),
        CatalogService(
            id = "seed_mkt_facebook",
            title = "Facebook Page Setup",
            department = ServiceDepartment.MARKETING.name,
            priceText = "Contact for Pricing",
            description = "Complete setup of your business Facebook Page with essential details, branding, and call-to-action buttons.",
            isOfficialSeed = true
        ),
        CatalogService(
            id = "seed_mkt_smm",
            title = "Social Media Management",
            department = ServiceDepartment.MARKETING.name,
            priceText = "Contact for Pricing",
            description = "Consistent scheduling, posting coordination, and profile upkeep across your business social channels.",
            isOfficialSeed = true
        ),
        CatalogService(
            id = "seed_mkt_content",
            title = "Content Creation",
            department = ServiceDepartment.MARKETING.name,
            priceText = "Contact for Pricing",
            description = "Brand-aligned captions, educational posts, and promotional copy crafted for your target audience.",
            isOfficialSeed = true
        ),
        CatalogService(
            id = "seed_mkt_poster",
            title = "Poster Design",
            department = ServiceDepartment.MARKETING.name,
            priceText = "Contact for Pricing",
            description = "Clean, eye-catching digital posters for announcements, offers, events, and educational promotions.",
            isOfficialSeed = true
        ),
        CatalogService(
            id = "seed_mkt_reels",
            title = "Reels Creation",
            department = ServiceDepartment.MARKETING.name,
            priceText = "Contact for Pricing",
            description = "Short-form vertical video concepting and editing tailored for social media visibility.",
            isOfficialSeed = true
        ),
        CatalogService(
            id = "seed_mkt_gbp",
            title = "Google Business Profile Setup",
            department = ServiceDepartment.MARKETING.name,
            priceText = "Contact for Pricing",
            description = "Setup and organization of your Google Business Profile to help local customers discover your business.",
            isOfficialSeed = true
        ),
        CatalogService(
            id = "seed_mkt_google_ads",
            title = "Google Ads Support",
            department = ServiceDepartment.MARKETING.name,
            priceText = "Contact for Pricing",
            description = "Campaign setup and ongoing guidance for businesses promoting services on Google Search.",
            isOfficialSeed = true
        ),
        CatalogService(
            id = "seed_mkt_meta_ads",
            title = "Meta Ads Management",
            department = ServiceDepartment.MARKETING.name,
            priceText = "Contact for Pricing",
            description = "Structured planning, targeting, and campaign management across Facebook and Instagram ads.",
            isOfficialSeed = true
        ),
        CatalogService(
            id = "seed_mkt_promo",
            title = "Business Promotion",
            department = ServiceDepartment.MARKETING.name,
            priceText = "Contact for Pricing",
            description = "Coordinated digital promotion strategies to strengthen visibility for small businesses and services.",
            isOfficialSeed = true
        )
    )

    val allOfferingTitles: List<String> by lazy {
        courses.map {
            if (it.priceText.isNotBlank() && it.priceText != "Contact for Pricing") {
                "${it.title} (${it.priceText})"
            } else {
                it.title
            }
        } + services.map {
            if (it.priceText.isNotBlank() && it.priceText != "Contact for Pricing") {
                "${it.title} (${it.priceText})"
            } else {
                it.title
            }
        }
    }
}
