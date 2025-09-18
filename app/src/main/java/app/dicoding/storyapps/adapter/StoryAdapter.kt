package app.dicoding.storyapps.adapter

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.app.ActivityOptionsCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import app.dicoding.storyapps.settings.convertDateTime
import app.dicoding.storyapps.data.response.StoryListResponse
import app.dicoding.storyapps.databinding.ListItemStoryBinding
import app.dicoding.storyapps.settings.getTimeAgo
import androidx.core.util.Pair
import app.dicoding.storyapps.story.StoryDetailActivity
import com.bumptech.glide.Glide
import java.text.SimpleDateFormat
import java.util.Locale

class StoryAdapter : RecyclerView.Adapter<StoryAdapter.ListViewHolder>() {

    private val listStory = ArrayList<StoryListResponse>()
    private lateinit var onItemClickCallback: OnItemClickCallback

    fun setOnItemClickCallback(onItemClickCallback: OnItemClickCallback) {
        this.onItemClickCallback = onItemClickCallback
    }

    fun setData(data: List<StoryListResponse>) {
        val diffCallback = DiffUtilCallback(listStory, data)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        listStory.clear()
        listStory.addAll(data)
        diffResult.dispatchUpdatesTo(this)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListViewHolder {
        val binding =
            ListItemStoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ListViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ListViewHolder, position: Int) {
        val currentArticle = listStory[position]

        holder.itemView.setOnClickListener {
            onItemClickCallback.onItemClicked(currentArticle)
        }

        holder.bind(currentArticle)
    }

    override fun getItemCount(): Int {
        return listStory.size
    }

    class ListViewHolder(private val binding: ListItemStoryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("SetTextI18n")
        fun bind(story: StoryListResponse) {
            val dateTime = convertDateTime(story.createdAt)
            val dateTimeMillis = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).parse(dateTime)!!.time
            val username = story.name
            binding.tvItemName.text = username
            binding.tvItemName.setTypeface(null, Typeface.BOLD)
            val captionText = SpannableStringBuilder()
                .append(username, StyleSpan(Typeface.BOLD), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                .append(" ${story.description}")
            captionText.setSpan(ForegroundColorSpan(Color.BLACK), 0, username.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            binding.tvItemCapstion.text = captionText
            binding.tvItemDate.text = getTimeAgo(dateTimeMillis)

            Glide.with(binding.root)
                .load(story.photoUrl)
                .into(binding.imgItemPhoto)

            itemView.setOnClickListener {
                val intent = Intent(itemView.context, StoryDetailActivity::class.java)
                intent.putExtra(StoryDetailActivity.EXTRA_DETAIL_STORY, story)

                val optionsCompat: ActivityOptionsCompat =
                    ActivityOptionsCompat.makeSceneTransitionAnimation(
                        itemView.context as Activity,
                        Pair(binding.imgItemPhoto, "image"),
                    )
                itemView.context.startActivity(intent, optionsCompat.toBundle())
            }
        }
    }

    interface OnItemClickCallback {
        fun onItemClicked(data: StoryListResponse)
    }

    class DiffUtilCallback(
        private val oldList: List<StoryListResponse>,
        private val newList: List<StoryListResponse>
    ) : DiffUtil.Callback() {

        override fun getOldListSize(): Int = oldList.size
        override fun getNewListSize(): Int = newList.size

        override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            val oldItem = oldList[oldItemPosition]
            val newItem = newList[newItemPosition]
            return oldItem == newItem
        }

        override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            val oldItem = oldList[oldItemPosition]
            val newItem = newList[newItemPosition]
            return oldItem == newItem
        }
    }
}
