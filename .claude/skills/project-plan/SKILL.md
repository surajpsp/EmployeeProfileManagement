---
name: project-plan
description: Source-of-truth requirements for the Employee Profile Management KMP app (interview assignment). Use when building any feature, screen, module, model, validation, DSA logic, or test for this project — it defines screens, fields, validations, algorithms, architecture, libraries, and the test checklist. Full spec in reference.md.
---

# Employee Profile Management — Project Plan

KMP + Compose Multiplatform employee CRUD app. Targets: Android + iOS (simulator). Full spec: `reference.md`.

## Stack decisions (authoritative for this repo)
- **Database: SQLDelight** (repo decision; the plan doc says Room — ignore that, use SQLDelight).
- **DI: Koin** (modules in commonMain, no manual ViewModel instantiation).
- **Navigation: Compose Navigation** (JetBrains multiplatform `navigation-compose`).
- **Architecture: multi-module.** Core modules under `core/`: `core_utils`, `core_theme`, `core_ui`, `core_koin`, `core_navigation`, `core_database`, `core_camera`. `shared` = iOS-framework umbrella that depends on + exports cores.
- Clean Architecture + MVVM, unidirectional state (`StateFlow<UiState>`).
- `expect/actual` ONLY for ImagePicker + FilePicker + permissions (core_camera). Everything else common.
- `PriorityQueue` / collections from `kotlin.collections` (commonMain), never `java.util`.

## Screens (16 total)
Required (7): Employee List `/list`, Add `/add`, Edit `/edit/{id}`, Detail `/detail/{id}`, Top Earners `/top-earners`, Dept Summary `/dept-summary`, Top-N Settings (sheet).
Extra (5): Splash, Recently Viewed, Settings (dark mode + Top-N), Export/Share, Empty State.
Sheets/dialogs (4): Image Picker, Filter Panel, Sort Options, Delete Confirm (5s undo snackbar).

## Form — 12 fields (all validate on blur, not just submit; inline errors)
Profile image (optional), Full Name (≥3, no dup), Email (format, lowercase, no dup), Phone (10 digits, store normalized), Address (≥6), Gender (radio), Department (dropdown, sealed class), Skills (≥1 chip, comma string), Employment Type (dropdown), Is Active (switch, default ON), Joining Date (not future), Salary (>0). Resume upload PDF/DOC/DOCX ≤5MB. Submit disabled until valid + no duplicate.

## Enums (one file `EmployeeEnums.kt`): Department, Skills, EmploymentType, Gender.

## DSA (commonMain, KDoc complexity MANDATORY)
- Duplicate detection: `HashSet<String>` x2 (email + normalizedPhone). O(1) avg.
- `normalizePhone()`: regex strip `[\s()\-+]`, drop `91`/`0` prefix. O(L).
- Top-N earners: min-heap `PriorityQueue(n, compareBy{salary})`. O(m log n).
- Undo delete: `ArrayDeque` as stack, max depth 10. O(1).
- Recently viewed: `ArrayDeque` as queue, max 10, session only. O(1).
- Search: `Flow.combine(searchFlow, filterFlow, sortFlow)`, search debounce 300ms.

## Tests (commonTest, 18 listed, ≥15 required)
phone normalize (prefix/strip), isDuplicate (true/false cases), topNBySalary (top5, N>size, empty, sorted desc), undo stack (push/pop/overflow-10), validators (name<3, email, phone, salary≤0, future date), recentlyViewed max-10. See reference.md §6.

## Deliverables: public GitHub (incremental meaningful commits), Android + iOS screen recordings, debug APK, README (setup + arch + iOS gaps + APK link), ≥15 commonTest.
