---
name: backend-wiring
description: Use when wiring a Ktor backend endpoint into the Employee Profile Management KMP app. Covers DTOs, EmployeeApiService methods (GET/POST/PUT/DELETE), DTO-to-domain mapping, repository, Koin registration, error handling, and token refresh.
---

# Skill: backend-wiring

Use when connecting a new Ktor backend endpoint to the KMP app.

## Input
User describes: which backend endpoint to wire, what data it returns, which repository uses it.

## Exact Steps

### 1. Add DTO — `data/remote/dto/`
```kotlin
// shared/src/commonMain/kotlin/.../data/remote/dto/FooDto.kt
@Serializable
data class FooDto(
    val id: String,
    val userId: String,
    val name: String,
    val createdAt: Long,
)

@Serializable
data class CreateFooRequest(val name: String)
```

### 2. Add method to EmployeeApiService — `data/remote/EmployeeApiService.kt`
```kotlin
// GET — returns list
suspend fun getFoos(): List<FooDto> =
    client.get("$baseUrl/api/v1/foos") {
        bearerAuth(prefs.accessToken ?: "")
    }.body()

// GET — single item
suspend fun getFoo(id: String): FooDto =
    client.get("$baseUrl/api/v1/foos/$id") {
        bearerAuth(prefs.accessToken ?: "")
    }.body()

// POST — create
suspend fun createFoo(req: CreateFooRequest): FooDto =
    client.post("$baseUrl/api/v1/foos") {
        bearerAuth(prefs.accessToken ?: "")
        contentType(ContentType.Application.Json)
        setBody(req)
    }.body()

// PUT — update
suspend fun updateFoo(id: String, req: CreateFooRequest): FooDto =
    client.put("$baseUrl/api/v1/foos/$id") {
        bearerAuth(prefs.accessToken ?: "")
        contentType(ContentType.Application.Json)
        setBody(req)
    }.body()

// DELETE
suspend fun deleteFoo(id: String) {
    client.delete("$baseUrl/api/v1/foos/$id") {
        bearerAuth(prefs.accessToken ?: "")
    }
}
```

### 3. Map DTO → Domain model — in Repository
```kotlin
// In FooRepositoryImpl or existing repo:
private fun FooDto.toDomain() = Foo(
    id = id,
    userId = userId,
    name = name,
    createdAt = createdAt,
)
```

### 4. Call from Repository
```kotlin
class FooRepositoryImpl(
    private val api: EmployeeApiService,
    private val prefs: AppPreferences,
) : FooRepository {

    override suspend fun getFoos(): List<Foo> =
        api.getFoos().map { it.toDomain() }

    override suspend fun createFoo(name: String): Foo =
        api.createFoo(CreateFooRequest(name)).toDomain()
}
```

### 5. Register in DataModule — `di/DataModule.kt`
```kotlin
single<FooRepository> { FooRepositoryImpl(get<EmployeeApiService>(), get()) }
```

## Error Handling Pattern
```kotlin
// In ViewModel — wrap in try/catch, map to UiState.Error
fun load() {
    viewModelScope.launch {
        _state.value = UiState.Loading
        try {
            _state.value = UiState.Success(getFoosUseCase())
        } catch (e: ClientRequestException) {
            // 4xx errors from backend
            val msg = when (e.response.status.value) {
                401 -> "Session expired — please login again"
                403 -> "Pro subscription required"
                404 -> "Not found"
                else -> "Request failed: ${e.response.status.description}"
            }
            _state.value = UiState.Error(msg)
        } catch (e: Exception) {
            _state.value = UiState.Error(e.message ?: "Something went wrong")
        }
    }
}
```

## Token Refresh (when 401 received)
```kotlin
// In BackendAuthRepository
suspend fun refreshTokenIfNeeded(): Boolean {
    val refreshToken = prefs.refreshToken ?: return false
    return try {
        val response = api.refreshToken(RefreshTokenRequest(refreshToken))
        prefs.accessToken = response.accessToken
        prefs.refreshToken = response.refreshToken
        true
    } catch (e: Exception) {
        prefs.accessToken = null
        prefs.refreshToken = null
        false
    }
}
```

## EmployeeApiService reference
File: `shared/src/commonMain/kotlin/com/silentdev/employeeprofilemanagement/data/remote/EmployeeApiService.kt`

The service takes `baseUrl: String` and `httpClient: HttpClient` injected via Koin.  
`prefs.accessToken` is the JWT access token stored after login.

## Rules
- ALWAYS use `bearerAuth(prefs.accessToken ?: "")` for authenticated endpoints
- DTOs in `data/remote/dto/` — must be `@Serializable`
- Domain models in `domain/model/` — plain Kotlin, no serialization annotations
- Map DTO → domain in repository, never expose DTOs to ViewModel or UI
- `ClientRequestException` for 4xx, `ServerResponseException` for 5xx
- On 401: call `BackendAuthRepository.refreshTokenIfNeeded()` — if false, navigate to auth screen
