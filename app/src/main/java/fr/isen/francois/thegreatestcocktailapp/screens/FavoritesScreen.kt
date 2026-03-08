package fr.isen.francois.thegreatestcocktailapp.screens

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil3.compose.AsyncImage
import fr.isen.francois.thegreatestcocktailapp.DetailCocktailActivity
import fr.isen.francois.thegreatestcocktailapp.dataClasses.Drink
import fr.isen.francois.thegreatestcocktailapp.managers.FavoritesManager
import fr.isen.francois.thegreatestcocktailapp.models.AppBarState

@Composable
fun FavoritesScreen(modifier: Modifier, onComposing: (AppBarState) -> Unit) {
    val context = LocalContext.current
    val favoritesManager = FavoritesManager()
    val lifecycleOwner = LocalLifecycleOwner.current
    val lifeCycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsState()

    var favorites = remember {
        mutableStateOf<List<Drink>>(favoritesManager.getFavorites(context))
    }

    LaunchedEffect(lifeCycleState) {
        onComposing(
            AppBarState("Favorites")
        )

        when(lifeCycleState) {
            Lifecycle.State.RESUMED -> {
                favorites.value = favoritesManager.getFavorites(context)
            }
            else -> { }
        }
    }
    LazyColumn(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(favorites.value) { item ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable {
                    val intent = Intent(context, DetailCocktailActivity::class.java)
                    intent.putExtra(DetailCocktailActivity.DRINKID, item.idDrink)
                    context.startActivity(intent)
                },
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 8.dp, bottomEnd = 24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = item.strDrinkThumb,
                        "",
                        Modifier.width(80.dp)
                            .height(80.dp)
                            .clip(RoundedCornerShape(topStart = 24.dp, bottomStart = 8.dp))
                    )
                    Text(
                        item.strDrink ?: "",
                        Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}