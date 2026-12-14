# No `!!`

Never use the not-null assertion operator `!!`. Model absence with a nullable type handled explicitly (`?.`, `?:`, `when`), a sealed result, or a non-null type earlier in the flow. detekt (`UnsafeCallOnNullableType`) and Konsist enforce it.
