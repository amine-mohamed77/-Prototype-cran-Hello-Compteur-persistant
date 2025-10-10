# Prototype-cran-Hello-Compteur-persistant

This project is an **Android application using Kotlin and Jetpack Compose** that allows users to add names to a list and display them directly on the screen, with a **persistent counter** that saves values between sessions.

---

## 📌 Project Goals
1. Build a Compose screen with a **text input field** and a **button** that adds a first name to a displayed list.
2. The first names are stored in an observable collection (**mutableStateListOf**).
3. Each name is displayed with a small **emoji** and styled using **MaterialTheme.typography.bodyLarge**.

### Example
```kotlin
persons.forEach { p ->
    Text("👤 ${p.name}", style = MaterialTheme.typography.bodyLarge)
}
