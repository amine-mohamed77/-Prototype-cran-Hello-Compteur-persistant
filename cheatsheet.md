# -Prototype-cran-Hello-Compteur-persistantpackage com.example.prototype_compoes.ui

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

// -------------------- Data Class --------------------
data class Person(var name: String, var count: Int = 1)

// -------------------- SharedPreferences Helper --------------------
object Prefs {
    private const val PREFS_NAME = "persons_prefs"
    private const val KEY_PERSONS = "persons_list"

    fun savePersons(context: Context, list: List<Person>) {
        val encoded = list.joinToString(";") { p ->
            URLEncoder.encode(p.name, StandardCharsets.UTF_8.name()) + "|" + p.count
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_PERSONS, encoded).apply()
    }

    fun loadPersons(context: Context): List<Person> {
        val data = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_PERSONS, "") ?: ""
        if (data.isBlank()) return emptyList()
        return data.split(";").mapNotNull {
            val parts = it.split("|")
            if (parts.size == 2) {
                val name = URLDecoder.decode(parts[0], StandardCharsets.UTF_8.name())
                val count = parts[1].toIntOrNull() ?: 1
                Person(name, count)
            } else null
        }
    }
}

// -------------------- Main Activity --------------------
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PersonsApp() }
    }
}

// -------------------- App with Theme --------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonsApp()
// -------------------- Main Screen --------------------
@Composable
fun FirstNameScreen(
    persons: SnapshotStateList<Person>,
    onPersonsChanged: (List<Person>) -> Unit,
    snackbarHost: SnackbarHostState,
    isDark: Boolean,
    onToggleDark: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var name by rememberSaveable { mutableStateOf("") }
    var search by rememberSaveable { mutableStateOf("") }

    var showEditDialog by remember { mutableStateOf(false) }
    var editIndex by remember { mutableStateOf(-1) }
    var editName by remember { mutableStateOf("") }

    var showResetConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 🔍 Search + Dark Mode
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Search") },
                modifier = Modifier.weight(1f)
            )
            Switch(checked = isDark, onCheckedChange = onToggleDark)
        }

        // 🧍‍♂️ Add name field
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Enter first name") },
                modifier = Modifier.weight(1f)
            )
            Button(onClick = {
                if (name.isBlank()) {
                    scope.launch { snackbarHost.showSnackbar("⚠️ Name cannot be empty") }
                    return@Button
                }
                val existing = persons.find { it.name.equals(name, true) }
                if (existing != null) existing.count++
                else persons.add(Person(name))
                onPersonsChanged(persons)
                name = ""
            }) {
                Text("Add")
            }
        }

        // 🔢 Total count
        Text(
            "Total persons: ${persons.sumOf { it.count }}",
            fontWeight = FontWeight.Bold
        )

        // 📋 Filtered list
        val filtered = if (search.isBlank()) persons else persons.filter {
            it.name.contains(search, true)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(filtered) { _, person ->
                Card(
                    shape = RoundedCornerShape(8.dp),
                    elevation = CardDefaults.cardElevation(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "👤 ${person.name}" + if (person.count > 1) " +${person.count}" else "",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row {
                            TextButton(onClick = {
                                editIndex = persons.indexOf(person)
                                editName = person.name
                                showEditDialog = true
                            }) { Text("Edit") }
                            TextButton(onClick = {
                                persons.remove(person)
                                onPersonsChanged(persons)
                            }) { Text("🗑️ Delete") }
                        }
                    }
                }
            }
        }

        // 🔴 Reset button
        if (persons.isNotEmpty()) {
            Button(
                onClick = { showResetConfirm = true },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Reset All 🗑️")
            }
        }
    }

    // ✏️ Edit dialog
    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit name") },
            text = {
                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    label = { Text("New name") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (editName.isNotBlank() && editIndex >= 0) {
                        persons[editIndex].name = editName.trim()
                        onPersonsChanged(persons)
                    }
                    showEditDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showEditDialog = false }) { Text("Cancel") } }
        )
    }

    // ⚠️ Confirm reset dialog
    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Confirm Reset") },
            text = { Text("Are you sure you want to delete all persons?") },
            confirmButton = {
                TextButton(onClick = {
                    persons.clear()
                    onPersonsChanged(persons)
                    showResetConfirm = false
                }) { Text("Yes") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("No") }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewPersonsApp() {
    val demo = remember {
        mutableStateListOf(Person("Amin", 2), Person("Sara"), Person("Omar", 3))
    }
    FirstNameScreen(
        persons = demo,
        onPersonsChanged = {},
        snackbarHost = SnackbarHostState(),
        isDark = false,
        onToggleDark = {}
    )
}
