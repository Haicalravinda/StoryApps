package app.dicoding.storyapps.story

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import app.dicoding.storyapps.R
import app.dicoding.storyapps.settings.convertDateTime
import app.dicoding.storyapps.data.response.StoryListResponse
import app.dicoding.storyapps.databinding.ActivityStoryDetailBinding
import app.dicoding.storyapps.settings.lightStatusBar
import com.bumptech.glide.Glide

@Suppress("DEPRECATION")
class StoryDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityStoryDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStoryDetailBinding.inflate(layoutInflater)
        lightStatusBar(window, true)
        setContentView(binding.root)

        val storydetail = intent.getParcelableExtra<StoryListResponse>(EXTRA_DETAIL_STORY) as StoryListResponse
        showViewModel(storydetail)
    }

    @SuppressLint("SetTextI18n")
    private fun showViewModel(story: StoryListResponse) {
        binding.apply {
            tvDetailStory.text =  getString(R.string.MSG_DETAIL_STORY) + " ${story.name}"
            tvUsername.text = story.name
            tvCapstion.text = story.description
            tvDate.text = convertDateTime(story.createdAt)
        }
        Glide.with(this)
            .load(story.photoUrl)
            .into(binding.imgStory)
    }

    companion object {
        const val EXTRA_DETAIL_STORY = "extra_detail_story"
        const val EXTRA_DETAIL_STORY_ID = "extra_detail_story_id"
    }
}