# One class or object per file

Each Kotlin file declares at most one top-level class, interface, object or enum, and the file is named after it (`Account.kt` holds `Account`).

```kotlin
// Yes: Account.kt
data class Account(val id: AccountId, val name: AccountName)

// Yes: AccountId.kt
@JvmInline
value class AccountId(val value: String)

// No: Account.kt
data class Account(val id: AccountId, val name: AccountName)
value class AccountId(val value: String)
```

- Nested and sealed subtypes declared inside their parent stay in the parent's file: `sealed interface TransferResult { data object Done : TransferResult }`.
- Top-level functions and constants may sit next to the class they serve, or in a file of their own named after what they do (`HealthRoutes.kt`).
- A Konsist test (`CodingConventionsTest`) enforces it, together with detekt's `MatchingDeclarationName`.
