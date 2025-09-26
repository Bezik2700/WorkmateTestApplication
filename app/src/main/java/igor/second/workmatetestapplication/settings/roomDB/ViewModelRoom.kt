package igor.second.workmatetestapplication.settings.roomDB

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ViewModelRoom(
    database: MainDataBase,
    context: Context
): ViewModel() {

    // item list
    private val _itemList = MutableStateFlow<List<DataRoom>>(emptyList())
    val itemList: StateFlow<List<DataRoom>> = _itemList

    // filter flow
    private val _filteredItemList = MutableStateFlow<List<DataRoom>>(emptyList())
    val filteredItemList: StateFlow<List<DataRoom>> = _filteredItemList

    private val _currentDishTypeFilter = MutableStateFlow<String?>(null)
    val currentDishTypeFilter: StateFlow<String?> = _currentDishTypeFilter

    private val dao = database.daoRoom

    val imageDownloader = ImageDownloader(context = context)

    val image = mutableStateOf("")
    val title = mutableStateOf("")
    val readyInMinutes = mutableStateOf("")
    val servings = mutableStateOf("")
    val instruction = mutableStateOf("")
    val extendedIngredients = mutableStateOf("")
    val dishTypes = mutableStateOf("")
    var dataRoom: DataRoom? = null

    init {
        loadItems()
    }

    // start
    private fun loadItems() {
        viewModelScope.launch {
            dao.getAllItems().collectLatest { items ->
                _itemList.value = items
                applyFilters()
            }
        }
    }

    // insert
    fun insertItem() = viewModelScope.launch {
        val localImagePath = imageDownloader.downloadSaveImage(image.value) ?: ""

        val nameItem = dataRoom?.copy(
            image = image.value,
            title = title.value,
            readyInMinutes = readyInMinutes.value,
            servings = servings.value,
            instruction = instruction.value,
            dishTypes = dishTypes.value,
            extendedIngredients = extendedIngredients.value,
            localImagePath = localImagePath
        ) ?: DataRoom(
            image = image.value,
            title = title.value,
            readyInMinutes = readyInMinutes.value,
            servings = servings.value,
            instruction = instruction.value,
            extendedIngredients = extendedIngredients.value,
            localImagePath = localImagePath,
            dishTypes = dishTypes.value
        )

        dao.insertItem(nameItem)
        clearItemInfo()
    }

    // item null
    private fun clearItemInfo() {
        dataRoom = null
        instruction.value = ""
        extendedIngredients.value = ""
        image.value = ""
        title.value = ""
        readyInMinutes.value = ""
        servings.value = ""
    }

    // delete item
    fun deleteItem(item: DataRoom) = viewModelScope.launch {
        if (item.localImagePath.isNotEmpty()) {
            imageDownloader.deleteImage(item.localImagePath)
        }
        dao.deleteItem(item)
    }

    // filter type
    fun filterByDishType(dishType: String?) {
        _currentDishTypeFilter.value = dishType
        applyFilters()
    }

    // main search, filter
    fun searchItems(query: String) {
        applyFilters(query)
    }

    private fun applyFilters(searchQuery: String = "") {
        var filteredList = _itemList.value

        // types
        _currentDishTypeFilter.value?.let { dishType ->
            if (dishType.isNotEmpty()) {
                filteredList = filteredList.filter { recipe ->
                    recipe.dishTypes.contains(dishType, ignoreCase = true)
                }
            }
        }

        // search
        if (searchQuery.isNotEmpty()) {
            filteredList = filteredList.filter { recipe ->
                recipe.title.contains(searchQuery, ignoreCase = true) ||
                        recipe.extendedIngredients.contains(searchQuery, ignoreCase = true) ||
                        recipe.dishTypes.contains(searchQuery, ignoreCase = true)
            }
        }

        _filteredItemList.value = filteredList
    }

    // all types
    fun getUniqueDishTypes(): List<String> {
        return _itemList.value
            .flatMap { it.dishTypes.split(", ") }
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()
    }

    // clear filter
    fun clearFilters() {
        _currentDishTypeFilter.value = null
        _filteredItemList.value = _itemList.value
    }

    companion object {
        val factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>,
                extras: CreationExtras
            ): T {
                val application = checkNotNull(extras[APPLICATION_KEY]) as App
                val database = application.database
                return ViewModelRoom(database, application.applicationContext) as T
            }
        }
    }
}