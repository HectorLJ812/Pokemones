package com.example.pokemones

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import com.example.pokemones.ui.theme.PokemonesTheme

val AmarilloPokedex  = Color(0xFFFFCC00)
val RojoPokedex      = Color(0xFFCC0000)
val AmarilloOscuro   = Color(0xFFBABD5B)
val AmarilloMedio    = Color(0xFFBABD5B)
val AmarilloClaro    = Color(0xFFEAED8E)
val TextoBlanco      = Color(0xFFFFFFFF)
val TextoGris        = Color(0xFF4A4A2A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PokemonesTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = AmarilloOscuro
                ) {
                    AppNavegacion()
                }
            }
        }
    }
}

@Composable
fun AppNavegacion() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "lista") {
        composable("lista") {
            PantallaLista(
                onAgregarClick = { navController.navigate("agregar") }
            )
        }
        composable("agregar") {
            PantallaAgregar(
                onVolver = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun PantallaLista(onAgregarClick: () -> Unit) {
    val entornoCorrutina = rememberCoroutineScope()
    val contexto = LocalContext.current

    var listaPokemones by remember { mutableStateOf(listOf<Pokemon>()) }

    fun cargarLista() {
        entornoCorrutina.launch {
            try {
                listaPokemones = ApiCliente.instancia.obtenerPokemones()
            } catch (e: Exception) {
                Toast.makeText(contexto, "Error al cargar...: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    LaunchedEffect(Unit) {
        cargarLista()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AmarilloOscuro)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Pokédex",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = RojoPokedex
        )
        Text(
            text = "Tus Pokémon registrados",
            fontSize = 14.sp,
            color = TextoGris
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onAgregarClick,
            colors = ButtonDefaults.buttonColors(containerColor = RojoPokedex),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = "+ Agregar Pokémon",
                color = TextoBlanco,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = AmarilloClaro)
            Text(
                text = "  ${listaPokemones.size} Pokémon  ",
                color = TextoGris,
                fontSize = 13.sp
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = AmarilloClaro)
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(listaPokemones) { pokemon ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = AmarilloMedio)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (pokemon.obtenida == 1) RojoPokedex else AmarilloClaro
                                )
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pokemon.nombre,
                                color = TextoBlanco,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Elemento: ${pokemon.elemento}",
                                color = TextoGris,
                                fontSize = 13.sp
                            )
                        }
                        Text(
                            text = if (pokemon.obtenida == 1) "Obtenido" else "Pendiente",
                            color = if (pokemon.obtenida == 1) RojoPokedex else AmarilloClaro,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaAgregar(onVolver: () -> Unit) {
    val entornoCorrutina = rememberCoroutineScope()
    val contexto = LocalContext.current

    var campoNombre by remember { mutableStateOf("") }
    var campoElemento by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AmarilloOscuro)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Nuevo Pokémon",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = RojoPokedex
        )
        Text(
            text = "Rellene los datos...",
            fontSize = 14.sp,
            color = TextoGris
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = AmarilloMedio)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {

                Text(
                    text = "Datos del Pokémon",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = RojoPokedex
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = campoNombre,
                    onValueChange = { campoNombre = it },
                    label = { Text("Nombre del Pokémon", color = TextoGris) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RojoPokedex,
                        unfocusedBorderColor = AmarilloClaro,
                        focusedTextColor = TextoBlanco,
                        unfocusedTextColor = TextoBlanco,
                        cursorColor = RojoPokedex
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = campoElemento,
                    onValueChange = { campoElemento = it },
                    label = { Text("Elemento del Pokémon", color = TextoGris) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RojoPokedex,
                        unfocusedBorderColor = AmarilloClaro,
                        focusedTextColor = TextoBlanco,
                        unfocusedTextColor = TextoBlanco,
                        cursorColor = RojoPokedex
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (campoNombre.isNotEmpty() && campoElemento.isNotEmpty()) {
                            val nuevoPokemon = Pokemon(
                                nombre = campoNombre,
                                elemento = campoElemento,
                                obtenida = 1
                            )
                            entornoCorrutina.launch {
                                try {
                                    ApiCliente.instancia.guardarPokemon(nuevoPokemon)
                                    Toast.makeText(contexto, "Pokémon guardado!", Toast.LENGTH_SHORT).show()
                                    onVolver()
                                } catch (e: Exception) {
                                    Toast.makeText(contexto, "Error al guardar...: ${e.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                        } else {
                            Toast.makeText(contexto, "Rellena todos los campos", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RojoPokedex),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "Guardar Pokémon",
                        color = TextoBlanco,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onVolver,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextoGris)
                ) {
                    Text(
                        text = "Volver",
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}