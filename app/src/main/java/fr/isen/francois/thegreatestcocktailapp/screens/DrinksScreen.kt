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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import fr.isen.francois.thegreatestcocktailapp.DetailCocktailActivity
import fr.isen.francois.thegreatestcocktailapp.dataClasses.DrinkFilterResponse
import fr.isen.francois.thegreatestcocktailapp.dataClasses.DrinkPreview
import fr.isen.francois.thegreatestcocktailapp.network.ApiClient
import retrofit2.Call
import retrofit2.Response

@Composable
fun DrinksScreen(modifier: Modifier, category: String) {

    var drinks = remember { mutableStateOf<List<DrinkPreview>?>(null) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        val call = ApiClient.retrofit.getDrinksPreview(category)
        call.enqueue(object : retrofit2.Callback<DrinkFilterResponse> {
            override fun onResponse(
                call: Call<DrinkFilterResponse?>?,
                response: Response<DrinkFilterResponse?>?
            ) {
                drinks.value = response?.body()?.drinks
            }

            override fun onFailure(
                call: Call<DrinkFilterResponse?>?,
                t: Throwable?
            ) {
                // Handle failure
            }
        })
    }

    drinks.value?.let { drinks ->
        LazyColumn(modifier
            .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(drinks){ drink ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable {
                        val intent = Intent(context, DetailCocktailActivity::class.java)
                        intent.putExtra(DetailCocktailActivity.DRINKID, drink.idDrink)
                        context.startActivity(intent)
                    },
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 8.dp, bottomEnd = 24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = drink.strDrinkThumb,
                            "",
                            Modifier.width(80.dp)
                                .height(80.dp)
                                .clip(RoundedCornerShape(topStart = 24.dp, bottomStart = 8.dp))
                        )
                        Text("${drink.strDrink}",
                            Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            style = MaterialTheme.typography.titleMedium)
                    }

                }
            }
        }
    }
}