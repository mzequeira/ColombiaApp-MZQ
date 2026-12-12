package co.marcelzequeira.colombiapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import co.marcelzequeira.colombiapp.data.local.dao.PlaceDao
import co.marcelzequeira.colombiapp.data.local.entity.PlaceEntity

@Database(
    entities = [PlaceEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun placeDao(): PlaceDao
}
