package igor.second.workmatetestapplication.settings.roomDB

import androidx.room.Entity
import androidx.room.PrimaryKey
import igor.second.workmatetestapplication.settings.api.ExtendedIngredient

@Entity
data class DataRoom(
    @PrimaryKey(autoGenerate = true)
    val id: Int? = null,
    val image: String,
    val title: String,
    val readyInMinutes: String,
    var servings: String,
    var instruction: String,
    var extendedIngredients: String,
    val localImagePath: String = "",
    val dishTypes: String
)