package com.example.lab_8

//Librerias importadas
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import java.net.URLEncoder
import java.net.URLDecoder

//Atributos de los personajes
@Serializable
data class Character(
    val id: Int,
    val name: String,
    val species: String,
    val status: String,
    val gender: String,
    val image: String
)

//Clase con los contructores de Characters.
private val Characters = listOf(
    Character(1, "Rick Sanchez", "Human", "Alive", "Male", "https://rickandmortyapi.com/api/character/avatar/1.jpeg"),
    Character(2, "Morty Smith", "Human", "Alive", "Male", "https://rickandmortyapi.com/api/character/avatar/2.jpeg"),
    Character(3, "Summer Smith", "Human", "Alive", "Female", "https://rickandmortyapi.com/api/character/avatar/3.jpeg"),
    Character(4, "Beth Smith", "Human", "Alive", "Female", "https://rickandmortyapi.com/api/character/avatar/4.jpeg"),
    Character(5, "Jerry Smith", "Human", "Alive", "Male", "https://rickandmortyapi.com/api/character/avatar/5.jpeg"),
    Character(6, "Abadango Cluster Princess", "Alien", "Alive", "Female", "https://rickandmortyapi.com/api/character/avatar/6.jpeg"),
    Character(7, "Abradolf Lincler", "Human", "unknown", "Male", "https://rickandmortyapi.com/api/character/avatar/7.jpeg"),
    Character(8, "Adjudicator Rick", "Human", "Dead", "Male", "https://rickandmortyapi.com/api/character/avatar/8.jpeg"),
    Character(9, "Agency Director", "Human", "Dead", "Male", "https://rickandmortyapi.com/api/character/avatar/9.jpeg"),
    Character(10, "Alan Rails", "Human", "Dead", "Male", "https://rickandmortyapi.com/api/character/avatar/10.jpeg")
)

//Main activity
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Lab8() }
    }
}

//Funcion de control de rutas y pantallas
@Preview(showBackground = true)
@Composable
fun Lab8() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "inicio") {
        composable("inicio") {
            Inicio(navController)
        }
        composable("characters") {
            Characters(navController)
        }
        composable(
            route = "character/{personajes}",
            arguments = listOf(navArgument("personajes") { type = NavType.StringType })
        ) { backStack ->
            val encoded = backStack.arguments?.getString("personajes") ?: return@composable
            val json = URLDecoder.decode(encoded, "UTF-8")
            val character = Json.decodeFromString<Character>(json)

            CharacterDetalle(
                character = character,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

//Pantalla de inicio
@Composable
fun Inicio(navController: NavHostController) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AsyncImage(
                model = "https://vectorseek.com/wp-content/uploads/2023/07/Rick-and-Morty-Logo-Vector.jpg",
                contentDescription = null
            )

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = { navController.navigate("characters") },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF27CFF5)),
                modifier = Modifier.width(200.dp)
            ) {
                Text(text = "Entrar")
            }

            Spacer(Modifier.height(300.dp))

            Text(text = "Arodi Josué Chávez Ramírez - #241112")
        }
    }
}

//Pantalla de lista de personajes.
@Composable
fun Characters(navController: NavHostController) {
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(Color(0xFF27CFF5))
                .height(50.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(Modifier.width(20.dp))
            Text(
                text = "Characters",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        LazyColumn(Modifier.fillMaxSize()) {
            items(Characters) { c ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable {
                            val json = Json.encodeToString<Character>(c) // ✅ FIX aplicado
                            val encoded = URLEncoder.encode(json, "UTF-8")
                            navController.navigate("character/$encoded")
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = c.image,
                        contentDescription = null,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                    )

                    Spacer(Modifier.width(12.dp))

                    Column(Modifier.weight(1f)) {
                        Text(c.name, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Text("${c.species} · ${c.status}", fontSize = 13.sp, color = Color.Gray)
                    }
                }
                Divider()
            }
        }
    }
}

//Pantalla de detalle
@Composable
fun CharacterDetalle(character: Character, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(Color(0xFF27CFF5))
                .height(50.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(Modifier.width(12.dp))
            Text(
                text = "←",
                color = Color.White,
                fontSize = 22.sp,
                modifier = Modifier
                    .clickable { onBack() }
                    .padding(end = 8.dp)
            )
            Text(
                text = "Character Detail",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = character.image,
                contentDescription = null,
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
            )

            Spacer(Modifier.height(12.dp))

            Text(character.name, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)

            Spacer(Modifier.height(24.dp))

            Orden("Status:", character.status)
            Orden("Species:", character.species)
            Orden("Gender:", character.gender)
        }
    }
}

//Funcion auxiliar
@Composable
private fun Orden(label: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label)
        Text(value, fontWeight = FontWeight.Medium)
    }
}
