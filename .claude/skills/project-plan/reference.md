
KMP Employee Profile Management App
Interview Assignment — Execution Plan & UI Screen Guide


Kotlin Multiplatform  ·  Compose Multiplatform  ·  Android & iOS
Completion: 4 Days  ·  Target: Android APK + iOS Simulator + GitHub Public Repo

Section 1 — 4-Day Execution Plan
Har din ka ek clear focus hai. Sequence follow karo — Day 2 form kaam nahi karega bina Day 1 database ke.

Day 1 — Foundation
• KMP project scaffold
• Gradle multiplatform setup
• Room KMP entity design
• DAO interface + migrations
• Koin DI modules (common)
• Sealed class: Department
• Sealed class: Skills
• Sealed class: EmploymentType
• NavHost skeleton
• MaterialTheme + color tokens
• Splash screen
Day 2 — Form & Persistence
• Employee form Composable
• All 12 field validations
• Blur-triggered error display
• Image picker (expect/actual)
• Camera + gallery permissions
• Document upload (PDF/DOC)
• 5MB file size check
• Room CRUD operations
• HashSet duplicate detection
• normalizePhone() function
• ViewModel + StateFlow wiring
Day 3 — List & Algorithms
• Employee list LazyColumn
• Search bar (debounce 300ms)
• Filter bottom sheet UI
• Multi-select filter chips
• Sort options bottom sheet
• combine() reactive pipeline
• Min-heap top-N earners
• Undo delete (ArrayDeque)
• Undo snackbar (5s timer)
• Department summary screen
• Top Earners screen
Day 4 — Polish & Delivery
• Unit tests (15+ in commonTest)
• iOS simulator build + fix
• Dark mode ColorScheme
• DataStore preference persist
• AnimatedVisibility list items
• Shared element transition
• Export to PDF / share
• Recently viewed screen
• README.md complete
• Android screen recording
• iOS screen recording
• APK build + GitHub release

Section 2 — Complete Screen Inventory
Total 16 screens: 7 required + 5 extra + 4 bottom sheets/dialogs. Extra screens add interview impression without blowing scope.

2A — Required Screens (7)
Screen
Route
Key Components
Assignment Section
Employee List
/list
Search bar, LazyColumn, filter badge, FAB
Section 4
Add Employee
/add
Full form, profile image, doc upload, submit
Section 1 + 2
Edit Employee
/edit/{id}
Pre-filled form, same as Add
Section 1 + 2
Employee Detail
/detail/{id}
Read-only profile, doc preview, edit/delete
Section 4
Top Earners
/top-earners
Min-heap results, rank cards (1st 2nd...)
Section 6.2
Dept. Summary
/dept-summary
Headcount per dept, bar/pie visual
Deliverables
Top-N Settings
bottom sheet
N stepper 1–10, reactive recompute
Section 6.2 bonus

2B — Extra Screens Recommended (5)
Ye screens assignment mein mention nahi hain, lekin interviewer ko impress karte hain. Scope light hai — ek din mein ho jaata hai.

Screen
What it shows
Why add it
Splash Screen
App logo, animated entry
Professional polish, sets theme
Recently Viewed
Stack of last 10 viewed profiles
Demonstrates Stack/Queue DSA beyond undo
Settings
Dark mode toggle, Top-N config
Shows DataStore + preferences pattern
Export / Share
PDF list export, share intent
Shows platform API integration (Android)
Empty State
Illustrated no-data screen
Proper UX edge case, not just blank screen

2C — Bottom Sheets & Dialogs (4)
Sheet / Dialog
Trigger
Contents
Image Picker Sheet
Camera icon tap
Two options: Take Photo + Choose from Gallery. Runtime permission handled.
Filter Panel Sheet
Filter icon in AppBar
Multi-select chips: Department, Active status, Employment Type. Clear All button.
Sort Options Sheet
Sort icon in AppBar
Radio groups: Name A-Z/Z-A, Date Newest/Oldest, Salary High/Low.
Delete Confirm Dialog
Long press → Delete
AlertDialog with confirm + cancel. On confirm: delete + undo snackbar (5s).

Section 3 — UI Specification Per Screen
Screen 1 — Employee List
Main screen. Har cheez yahan se start hoti hai.

TopAppBar
Title 'Employees', Filter icon (badge = active count), Sort icon, Search toggle
Search bar
TextField, always visible below AppBar. Debounce 300ms. Searches name + email + dept.
Filter badge
Number badge on filter icon showing count of active filters
LazyColumn
EmployeeCard per item. AnimatedVisibility for enter/exit (Day 4 bonus)
EmployeeCard
Circular avatar (initials fallback), Name (bold), Dept badge, Employment chip, Salary, Joining date, Active dot
Long-press menu
DropdownMenu: Edit, View Details, Delete (with confirm dialog)
FAB
Add employee → navigates to /add
Empty state
Illustration + 'No employees yet' + Add button CTA
Bottom nav / tabs
List tab + Top Earners tab + Dept Summary tab

Screen 2/3 — Add / Edit Employee Form
Reusable Composable — same screen for both add and edit. Pre-fills data when editing.

Field
UI Component
Validation
Notes
Profile Image
Circular Avatar 80dp
Optional
Camera icon overlay. Tap → bottom sheet. Store local path.
Full Name
TextField (single)
Min 3 chars, required
Trim whitespace. No duplicate names.
Email
TextField (email)
Valid format, required
Lowercase before store. Duplicate check.
Phone
TextField (numeric)
10 digits only
Strip +, spaces, dashes. Store normalizedPhone.
Address
TextField (multi-line)
Min 6 chars, required
4 visible lines.
Gender
RadioButton group
Required selection
Male / Female / Prefer not to say
Department
ExposedDropdown
Required selection
Driven by Department sealed class/enum.
Skills
Checkbox chip group
Min 1 selected
Scrollable chip row. Stored as comma string.
Employment Type
ExposedDropdown
Required selection
Full-Time / Part-Time / Contract
Is Active
Switch/Toggle
—
Default ON
Joining Date
DatePicker dialog
Not future date, required
Display: DD MMM YYYY
Salary
TextField (numeric)
Positive number, required
Currency symbol prefix (₹ or $)
Resume Upload
File picker button
PDF/DOC/DOCX, max 5MB
Show: icon, name, size, × remove

Form rules
Validation triggers on field blur (focus lost) — NOT only on submit
Submit button disabled until all fields valid AND no duplicate found
Inline error message below each field (not Toast/Snackbar)
Department and Skills lists come from sealed class / enum, no hardcoded strings in Composable
ViewModel holds FormState as StateFlow<EmployeeFormUiState>

Screen 4 — Employee Detail

Header
Large circular avatar (120dp), Name, Department badge, Active chip
Contact section
Email (mailto link), Phone (tel link)
Employment section
Type, Joining date, Salary
Address
Multi-line address block
Skills
Chip row (read-only)
Document
PDF icon + filename + size + 'Open' button
Actions
Edit FAB (bottom right), Delete option in overflow menu

Screen 5 — Top Earners

TopAppBar
'Top Earners', back arrow
N stepper (bonus)
Row with − button, current N value, + button. Range 1-10. Triggers recompute.
Rank cards
Each card: Medal badge (1st/2nd/3rd), Avatar, Name, Department, Salary formatted
Algorithm label
Small text showing 'O(n log N) min-heap' for interview context
Empty state
If no employees, show prompt to add employees first

Screen 6 — Department Summary (Extra)
Assignment mentions this in deliverables recording. Simple screen hai, banao zaroor.

Bar chart or pie chart: employee count per department
Table below chart: Department | Count | Active | Avg. Salary
Clicking a dept row filters the main list to that department
Use Canvas-based charting or a simple custom Composable — no heavy lib needed

Screen 7 — Recently Viewed (Extra, Recommended)
ArrayDeque as a Stack — max 10 items. Push on every profile view. Quick access panel.

Horizontal scrollable chip row at top of List screen (or separate screen)
Each chip: Avatar initials + Name. Tap → go to Employee Detail
Clear All button
Stored in ViewModel (session-scoped) — no DB persistence needed
KDoc: 'Time O(1) push/pop. Space O(k) where k = max depth (10)'

Section 4 — DSA Implementation Cheatsheet
Sab implementations commonMain mein jaayenge. KDoc with complexity MANDATORY hai.

Algorithm
Data Structure
Complexity
Where Used
Duplicate detection
HashSet<String> x2
O(1) avg check, O(n) space
ViewModel.isDuplicate()
Phone normalization
Regex replace
O(L) where L = phone len
normalizePhone()
Top-N salaries
PriorityQueue (MinHeap)
O(n log N) time, O(N) space
topNBySalary()
Undo delete
ArrayDeque as Stack
O(1) push/pop
deleteStack max depth 10
Recently viewed
ArrayDeque as Queue
O(1) push/pop, O(k) space
recentStack max 10
Search combine
Flow.combine()
O(n) per query
searchFlow + filterFlow + sortFlow

Key Code Patterns
Duplicate Detection ViewModel
private val emailIndex = HashSet<String>()
private val phoneIndex = HashSet<String>()

/** O(1) avg - HashSet contains() */
fun isDuplicate(email: String, phone: String): Boolean =
    email.lowercase() in emailIndex || normalizePhone(phone) in phoneIndex

fun normalizePhone(raw: String): String =
    raw.replace(Regex("[\\s()\\-+]"), "").removePrefix("91").removePrefix("0")

Min-Heap Top-N
/** O(m log n) time, O(n) space. Why not sort? Full sort = O(m log m).
 *  When n<<m (e.g. n=5, m=500), heap is significantly faster. */
fun topNBySalary(employees: List<Employee>, n: Int = 5): List<Employee> {
    val minHeap = PriorityQueue<Employee>(n, compareBy { it.salary })
    for (emp in employees) {
        if (minHeap.size < n) minHeap.add(emp)
        else if (emp.salary > (minHeap.peek()?.salary ?: 0.0)) {
            minHeap.poll(); minHeap.add(emp)
        }
    }
    return minHeap.sortedByDescending { it.salary }
}

Undo Delete Stack
private val deleteStack = ArrayDeque<Employee>()
private val MAX_UNDO = 10

/** O(1) push */
fun onDelete(emp: Employee) {
    if (deleteStack.size >= MAX_UNDO) deleteStack.removeFirst()
    deleteStack.addLast(emp)
    viewModelScope.launch { repo.delete(emp) }
    showUndoSnackbar(timeoutMs = 5000)
}

/** O(1) pop */
fun onUndo() {
    val emp = deleteStack.removeLastOrNull() ?: return
    viewModelScope.launch { repo.insert(emp) }
}

Section 5 — Architecture Overview
Clean Architecture + MVVM + Decompose (or Navigation Compose). Common logic maximum, platform code minimum.

Layer
Module
Contents
Data
commonMain
Room entities, DAOs, Repository impl, TypeConverters
Domain
commonMain
Use cases, Employee model, DSA logic (heap, hashset, stack)
Presentation
commonMain
ViewModels, UiState sealed classes, StateFlow
UI
androidMain
Composables, NavHost, Activity, platform permissions
UI
iosMain
UIViewControllerRepresentable / ComposeUIViewController
DI
commonMain
Koin modules: repositoryModule, viewModelModule, useCaseModule

Module Structure
composeApp/src/commonMain/kotlin — ViewModel, UseCase, Repository interface, DSA logic
composeApp/src/commonMain/kotlin/db — Room entities, DAO, TypeConverters
composeApp/src/androidMain/kotlin — expect/actual: ImagePicker, FilePicker, permissions
composeApp/src/iosMain/kotlin — expect/actual: iOS camera, photo library
composeApp/src/commonTest/kotlin — All unit tests for DSA + validation

Section 6 — Unit Tests Checklist (15+ Required)
commonTest mein likhna hai. Platform-specific code test nahi karna. Sirf pure Kotlin/logic test karo.

#
Test description
Covers
T01
normalizePhone strips +91 prefix
Duplicate detection
T02
normalizePhone strips spaces, dashes, parentheses
Duplicate detection
T03
isDuplicate returns true for existing email
Duplicate detection
T04
isDuplicate returns true for existing normalized phone
Duplicate detection
T05
isDuplicate returns false for new email + phone
Duplicate detection
T06
topNBySalary returns top 5 from list of 20
Min-heap
T07
topNBySalary with N > list size returns all employees sorted
Min-heap edge case
T08
topNBySalary with empty list returns empty
Min-heap edge case
T09
topNBySalary result is sorted descending by salary
Min-heap
T10
onDelete pushes to deleteStack
Undo stack
T11
onUndo pops and reinserts last deleted
Undo stack
T12
deleteStack max depth 10 — oldest removed on overflow
Undo stack
T13
validateFullName rejects < 3 chars
Form validation
T14
validateEmail rejects invalid format
Form validation
T15
validatePhone rejects non-numeric / wrong length
Form validation
T16
validateSalary rejects zero and negative values
Form validation
T17
validateJoiningDate rejects future dates
Form validation
T18
recentlyViewedStack respects max 10 limit
Recently viewed (bonus)

Section 7 — Deliverables Checklist


Item
Details
☐
GitHub Repository
Public. Incremental commits — no single dump. Reviewers read commit history.
☐
Android Screen Recording
Add employee, duplicate warning, edit, delete + undo, search, filter, sort, dept summary, top earners.
☐
iOS Screen Recording
List, add, search, recently viewed. Note any missing iOS features.
☐
Android Debug APK
GitHub Release or Google Drive link in README.
☐
README.md
Setup instructions, architecture overview, known iOS gaps, APK link.
☐
commonTest unit tests
Minimum 15. DSA + form validation + phone normalization.

Bonus Points (Optional but Recommended)

Feature
What to implement
Pts
☐
Unit Tests
commonTest — 15+ tests for DSA, validation, normalization
+4
☐
Koin DI
Define modules in commonMain. No manual ViewModel instantiation.
+3
☐
Pagination
Paging 3 (Android) or cursor-based DAO. Loading indicator at bottom.
+3
☐
Dark Mode
Light + dark ColorScheme. DataStore preference persist.
+2
☐
Animations
AnimatedVisibility list items. Shared element transition card → detail.
+2

Section 8 — Interview Tips for This Assignment

Commit history review hogi — 'Day 1: Room setup', 'Day 2: Form validation' jaise meaningful commits likho
KDoc with complexity EVERY algorithm pe — ye sabse pehle dekha jaata hai
iOS build thoda broken bhi chale toh chalega — README mein honestly mention karo kya works, kya nahi
expect/actual sirf ImagePicker aur FilePicker pe use karo — baaki sab common code
ViewModel mein koi business logic directly mat daalo — UseCases ke through jaao
normalizePhone aur isDuplicate ko separate UseCase class mein rakho — testable hoga
PriorityQueue kotlin.collections use karo (commonMain compatible) — java.util nahi
Department + Skills sealed class ek file mein likho 'EmployeeEnums.kt' — easy to find
Screen recording mein duplicate warning zaroor dikhao — ye interviewer specifically dekh raha hai
README mein likho: '18 unit tests, Koin DI, dark mode, undo delete with 5s snackbar'

All the best bhai — 4 din mein ho jayega. Commit karte raho.   🚀

