package com.example.prototype_compoes.ui


import android.R.attr.text
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.prototype_compoes.ui.Person

val  person = mutableStateListOf<Person>()

@Preview(showBackground = true)
@Composable
fun FirstNameScreen() {
    var name by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(26.dp)
            .padding(top = 30.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextField(value = name, onValueChange = { name = it }, label = { Text("Enter first name") } ,    modifier = Modifier.weight(1f)
            )

            Button(onClick = { if (name.isNotBlank()){ person.add(Person(name))
                name= ""
                }

            }) {
                Text("add person")
            }

        }
        person.forEach { p ->
            Text("👤 ${p.name}", style = MaterialTheme.typography.bodyLarge)
        }
    }

}

