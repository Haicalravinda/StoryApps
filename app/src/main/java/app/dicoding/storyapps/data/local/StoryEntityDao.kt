package app.dicoding.storyapps.data.local

import androidx.room.*

@Dao
interface StoryEntityDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(story: List<StoryEntity>)

    @Query("SELECT * FROM StoryEntity")
    fun getAllStory(): List<StoryEntity>

    @Query("DELETE FROM StoryEntity")
    fun delete()
}