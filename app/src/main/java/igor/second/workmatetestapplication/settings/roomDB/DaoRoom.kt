package igor.second.workmatetestapplication.settings.roomDB

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DaoRoom {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(dataRoom: DataRoom)

    @Delete
    suspend fun deleteItem(dataRoom: DataRoom)

    @Query("SELECT * FROM DataRoom")
    fun getAllItems(): Flow<List<DataRoom>>
}