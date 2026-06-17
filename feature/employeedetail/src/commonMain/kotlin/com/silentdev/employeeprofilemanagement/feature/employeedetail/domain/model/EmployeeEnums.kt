package com.silentdev.employeeprofilemanagement.feature.employeedetail.domain.model

/**
 * All employee value enums in one place (per project plan).
 * `label` is the display string; `name`/key is what we persist.
 */

enum class Department(val label: String, val colorHex: Long) {
    Engineering("Engineering", 0xFF6366F1),
    Design("Design", 0xFFEC4899),
    Product("Product", 0xFFF59E0B),
    Marketing("Marketing", 0xFF10B981),
    Sales("Sales", 0xFF3B82F6),
    Finance("Finance", 0xFF8B5CF6),
    HR("HR", 0xFFEF4444);

    companion object {
        fun fromKey(key: String?): Department? = entries.firstOrNull { it.name == key }
    }
}

enum class EmploymentType(val label: String) {
    FullTime("Full-Time"),
    PartTime("Part-Time"),
    Contract("Contract");

    companion object {
        fun fromKey(key: String?): EmploymentType? = entries.firstOrNull { it.name == key }
    }
}

enum class Gender(val label: String) {
    Male("Male"),
    Female("Female"),
    Other("Other");

    companion object {
        fun fromKey(key: String?): Gender? = entries.firstOrNull { it.name == key }
    }
}

enum class Skill(val label: String) {
    Kotlin("Kotlin"),
    Compose("Compose"),
    Swift("Swift"),
    Figma("Figma"),
    React("React"),
    SQL("SQL"),
    Python("Python"),
    Go("Go"),
    DesignSystems("Design Systems"),
    Roadmap("Roadmap"),
    SEO("SEO"),
    Analytics("Analytics");

    companion object {
        /** Comma-joined keys for storage. */
        fun encode(skills: Collection<Skill>): String = skills.joinToString(",") { it.name }

        fun decode(raw: String): Set<Skill> =
            raw.split(",").mapNotNull { key -> entries.firstOrNull { it.name == key.trim() } }.toSet()
    }
}
