package app.dicoding.storyapps.data.local.repository

import android.app.Application
import app.dicoding.storyapps.data.local.StoryEntity
import app.dicoding.storyapps.data.local.StoryEntityDao
import app.dicoding.storyapps.data.local.database.StoryEntityDatabase
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class StoryEntityRepository (application: Application) {
    private val mStoryEntityDao: StoryEntityDao
    private val executorService: ExecutorService = Executors.newSingleThreadExecutor()

    init {
        val db = StoryEntityDatabase.getDatabase(application)
        mStoryEntityDao = db.storyentityDao()
    }

    fun insert(story: List<StoryEntity>) {
        executorService.execute { mStoryEntityDao.insert(story) }
    }

    fun delete() {
        executorService.execute { mStoryEntityDao.delete() }
    }
}