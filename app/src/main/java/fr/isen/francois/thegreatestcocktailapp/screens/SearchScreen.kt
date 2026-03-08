package fr.isen.francois.thegreatestcocktailapp.screens

import android.content.Intent
import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import fr.isen.francois.thegreatestcocktailapp.DetailCocktailActivity
import fr.isen.francois.thegreatestcocktailapp.R
import fr.isen.francois.thegreatestcocktailapp.dataClasses.CocktailResponse
import fr.isen.francois.thegreatestcocktailapp.dataClasses.DrinkFilterResponse
import fr.isen.francois.thegreatestcocktailapp.dataClasses.DrinkPreview
import fr.isen.francois.thegreatestcocktailapp.models.AppBarState
import fr.isen.francois.thegreatestcocktailapp.network.ApiClient
import retrofit2.Call
import retrofit2.Response

@Composable
fun SearchScreen(modifier: Modifier, onComposing: (AppBarState) -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    var searchByName by remember { mutableStateOf(true) }
    var searchResults by remember { mutableStateOf<List<DrinkPreview>?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val searchTitle = stringResource(R.string.tab_item_search)
    LaunchedEffect(Unit) {
        onComposing(AppBarState(searchTitle))
    }

    fun performSearch() {
        if (searchQuery.isBlank()) return
        isLoading = true
        searchResults = null

        if (searchByName) {
            ApiClient.retrofit.searchCocktailsByName(searchQuery).enqueue(object : retrofit2.Callback<CocktailResponse> {
                override fun onResponse(call: Call<CocktailResponse>, response: Response<CocktailResponse>) {
                    isLoading = false
                    val drinks = response.body()?.drinks
                    searchResults = drinks?.map { DrinkPreview(it.idDrink, it.strDrink, it.strDrinkThumb) }
                }
                override fun onFailure(call: Call<CocktailResponse>, t: Throwable) {
                    isLoading = false
                    Log.e("SearchScreen", "Search by name failed", t)
                }
            })
        } else {
            ApiClient.retrofit.filterCocktailsByIngredient(searchQuery).enqueue(object : retrofit2.Callback<DrinkFilterResponse> {
                override fun onResponse(call: Call<DrinkFilterResponse>, response: Response<DrinkFilterResponse>) {
                    isLoading = false
                    searchResults = response.body()?.drinks
                }
                override fun onFailure(call: Call<DrinkFilterResponse>, t: Throwable) {
                    isLoading = false
                    Log.e("SearchScreen", "Search by ingredient failed", t)
                }
            })
        }
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.search_hint)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
            ),
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { performSearch() })
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = searchByName, onClick = { searchByName = true })
                Text(stringResource(R.string.search_by_name))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = !searchByName, onClick = { searchByName = false })
                Text(stringResource(R.string.search_by_ingredient))
            }
        }

        Button(
            onClick = { performSearch() },
            modifier = Modifier.align(Alignment.End),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(stringResource(R.string.tab_item_search))
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (searchResults != null) {
            if (searchResults!!.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.no_results))
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(searchResults!!) { drink ->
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
                                    contentDescription = null,
                                    modifier = Modifier
                                        .width(80.dp)
                                        .height(80.dp)
                                        .clip(RoundedCornerShape(topStart = 24.dp, bottomStart = 8.dp))
                                )
                                Text(
                                    text = drink.strDrink ?: "",
                                    modifier = Modifier
                                        .padding(16.dp)
                                        .fillMaxWidth()
                                        .align(Alignment.CenterVertically),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}