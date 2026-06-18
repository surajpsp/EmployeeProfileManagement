package com.silentdev.employeeprofilemanagement.core_database

import com.silentdev.employeeprofilemanagement.core_utils.PhoneNormalizer
import com.silentdev.employeeprofilemanagement.db.AppDatabase
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn

/**
 * Seeds 12 default employees the first time the DB is created (when empty).
 * Keys for gender/department/employmentType/skills match the domain enum `name`s
 * so each feature's mapper decodes them correctly. Idempotent: no-op if any row exists.
 */
object EmployeeSeeder {

    fun seedIfEmpty(db: AppDatabase) {
        val q = db.employeeQueries
        if (q.countAll().executeAsOne() > 0L) return
        q.transaction {
            DEFAULTS.forEachIndexed { i, e ->
                q.seedUpsert(
                    id = "emp_seed_${i + 1}",
                    fullName = e.name,
                    title = e.title,
                    email = e.email,
                    phone = e.phone,
                    normalizedPhone = PhoneNormalizer.normalize(e.phone),
                    address = e.address,
                    gender = e.gender,
                    department = e.dept,
                    skills = e.skills.joinToString(","),
                    employmentType = e.type,
                    isActive = if (e.active) 1L else 0L,
                    joiningDate = LocalDate.parse(e.joined).atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds(),
                    salary = e.salary,
                    profileImagePath = null,
                    resumePath = null,
                    resumeName = null,
                    resumeSize = null,
                    // descending createdAt keeps insertion order stable in selectAll
                    createdAt = BASE_CREATED_AT - i,
                )
            }
        }
    }

    private const val BASE_CREATED_AT = 1_700_000_000_000L

    private data class Seed(
        val name: String, val title: String, val email: String, val phone: String, val address: String,
        val gender: String, val dept: String, val type: String, val salary: Double,
        val joined: String, val active: Boolean, val skills: List<String>,
    )

    private val DEFAULTS = listOf(
        Seed("Raj Patel", "Principal Engineer", "raj.patel@nimbus.co", "+91 98200 11234", "412, Koregaon Park, Pune 411001",
            "Male", "Engineering", "FullTime", 3_400_000.0, "2018-03-12", true, listOf("Kotlin", "Go", "SQL")),
        Seed("Omar Hassan", "Group Product Manager", "omar.hassan@nimbus.co", "+91 99876 55012", "88 MG Road, Bengaluru 560001",
            "Male", "Product", "FullTime", 3_200_000.0, "2019-07-01", true, listOf("Roadmap", "Analytics")),
        Seed("Aisha Khan", "Senior PM", "aisha.khan@nimbus.co", "+91 90040 23410", "21 Banjara Hills, Hyderabad 500034",
            "Female", "Product", "FullTime", 2_950_000.0, "2020-01-20", true, listOf("Roadmap", "SQL")),
        Seed("Maya Sharma", "Staff Engineer", "maya.sharma@nimbus.co", "+91 98111 78420", "5C, Indiranagar, Bengaluru 560038",
            "Female", "Engineering", "FullTime", 2_850_000.0, "2017-11-05", true, listOf("Compose", "Kotlin", "Swift")),
        Seed("Liam O'Brien", "Senior Engineer", "liam.obrien@nimbus.co", "+91 97400 90011", "14 Hill View, Goa 403001",
            "Male", "Engineering", "FullTime", 2_600_000.0, "2021-02-15", true, listOf("React", "Go")),
        Seed("Daniel Cho", "Engineer II", "daniel.cho@nimbus.co", "+91 90909 44556", "302 Sector 44, Gurugram 122003",
            "Male", "Engineering", "FullTime", 2_400_000.0, "2021-09-30", false, listOf("Python", "SQL")),
        Seed("Nina Petrova", "Finance Lead", "nina.petrova@nimbus.co", "+91 98330 21987", "7 Marine Drive, Mumbai 400020",
            "Female", "Finance", "FullTime", 2_300_000.0, "2019-05-18", true, listOf("SQL", "Analytics")),
        Seed("Tom Becker", "Account Executive", "tom.becker@nimbus.co", "+91 96500 33221", "63 Park Street, Kolkata 700016",
            "Male", "Sales", "FullTime", 2_100_000.0, "2022-04-11", true, listOf("Analytics")),
        Seed("Wei Chen", "Mobile Engineer", "wei.chen@nimbus.co", "+91 90120 77654", "9 Anna Salai, Chennai 600002",
            "Other", "Engineering", "Contract", 2_050_000.0, "2023-01-09", true, listOf("Swift", "Compose")),
        Seed("Priya Nair", "Lead Designer", "priya.nair@nimbus.co", "+91 98470 56128", "33 Marine Lines, Kochi 682011",
            "Female", "Design", "FullTime", 1_950_000.0, "2020-08-24", true, listOf("Figma", "DesignSystems")),
        Seed("Kabir Singh", "Backend Engineer", "kabir.singh@nimbus.co", "+91 99100 88210", "120 Civil Lines, Jaipur 302006",
            "Male", "Engineering", "Contract", 1_800_000.0, "2022-11-02", false, listOf("Go", "SQL", "Python")),
        Seed("Sofia Garcia", "Product Designer", "sofia.garcia@nimbus.co", "+91 90880 41200", "48 Residency Rd, Bengaluru 560025",
            "Female", "Design", "FullTime", 1_750_000.0, "2021-06-19", true, listOf("Figma", "React")),
        Seed("Chloe Martin", "HR Business Partner", "chloe.martin@nimbus.co", "+91 98215 60097", "17 Brigade Rd, Bengaluru 560001",
            "Female", "HR", "FullTime", 1_650_000.0, "2019-12-03", true, listOf("Analytics")),
        Seed("Elena Rossi", "Growth Marketer", "elena.rossi@nimbus.co", "+91 97650 12340", "5 FC Road, Pune 411004",
            "Female", "Marketing", "PartTime", 1_200_000.0, "2023-03-27", true, listOf("SEO", "Analytics")),
    )
}
