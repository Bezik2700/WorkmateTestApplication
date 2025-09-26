package igor.second.workmatetestapplication.settings.roomDB

import android.app.Application
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

class App: Application(){
    val database by lazy { MainDataBase.createDataBase(this) }
}

@Database(entities = [DataRoom:: class], version = 9, exportSchema = false)
abstract class MainDataBase: RoomDatabase() {
    abstract val daoRoom: DaoRoom
    companion object {
        fun createDataBase(context: Context): MainDataBase{
            intArrayOf(5)
            return Room.databaseBuilder(
                context,
                MainDataBase::class.java,
                "MainDataBase"
            )
                .fallbackToDestructiveMigrationFrom(false, 8)
                .build()
        }
    }
}