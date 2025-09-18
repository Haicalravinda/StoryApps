package app.dicoding.storyapps.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import app.dicoding.storyapps.data.local.StoryEntity
import app.dicoding.storyapps.data.local.StoryEntityDao

@Database(entities = [StoryEntity::class], version = 5, exportSchema = false)
abstract class StoryEntityDatabase : RoomDatabase() {
    abstract fun storyentityDao(): StoryEntityDao

    companion object {
        @Volatile
        private var INSTANCE: StoryEntityDatabase? = null

        @JvmStatic
        fun getDatabase(context: Context): StoryEntityDatabase {
            if (INSTANCE == null) {
                synchronized(StoryEntityDatabase::class.java) {
                    INSTANCE = Room.databaseBuilder(
                        context.applicationContext,
                        StoryEntityDatabase::class.java,
                        "story.db"
                    ).build()
                }
            }
            return INSTANCE as StoryEntityDatabase
        }
    }
}