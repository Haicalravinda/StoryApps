package app.dicoding.storyapps.story

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import app.dicoding.storyapps.ViewModelFactory
import app.dicoding.storyapps.settings.AuthViewModel
import app.dicoding.storyapps.settings.SettingsPreferences
import app.dicoding.storyapps.adapter.StoryAdapter
import app.dicoding.storyapps.data.response.StoryListResponse
import app.dicoding.storyapps.databinding.FragmentStoryBinding
import app.dicoding.storyapps.settings.lightStatusBar
import app.dicoding.storyapps.login.dataStore
import com.google.android.material.snackbar.Snackbar

class StoryFragment : Fragment() {
    private lateinit var binding: FragmentStoryBinding
    private lateinit var prefen: SettingsPreferences
    private lateinit var token: String
    private lateinit var viewModel: StoryViewModel
    private lateinit var storyAdapter: StoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentStoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefen = SettingsPreferences.getInstance(requireContext().dataStore)
        lightStatusBar(requireActivity().window, true)
        storyAdapter = StoryAdapter()
        viewModel = obtainViewModel()
        floatingClick()
        showRecyclerView()
        refreshData()

        val authViewModel =
            ViewModelProvider(this, StoryModelFactory(prefen))[AuthViewModel::class.java]
        authViewModel.getUserLoginToken().observe(viewLifecycleOwner) {
            token = it
            viewModel.getStory(token)
        }

        viewModel.isLoadingStory.observe(viewLifecycleOwner) {
            showLoading(it)
        }

        viewModel.storyStatus.observe(viewLifecycleOwner) { storyStatus ->
            val isError = viewModel.isErrorStory

            if (isError && !storyStatus.isNullOrEmpty()) {
                binding.rvStory.visibility = View.GONE
                binding.tvNotfound.visibility = View.VISIBLE
                binding.imgNotfound.visibility = View.VISIBLE
                Snackbar.make(binding.root, storyStatus, Snackbar.LENGTH_SHORT).show()

            } else if (!isError && !storyStatus.isNullOrEmpty()) {
                binding.rvStory.visibility = View.VISIBLE
                setStoryData(viewModel.liststory)
            }
        }
    }

    private fun showRecyclerView() {
        val layoutManager = LinearLayoutManager(requireContext())
        binding.rvStory.layoutManager = layoutManager
        binding.rvStory.setHasFixedSize(true)
        binding.rvStory.adapter = storyAdapter
        storyAdapter.setOnItemClickCallback(object : StoryAdapter.OnItemClickCallback {
            override fun onItemClicked(data: StoryListResponse) {
                selectedStory(data)
            }
        })
    }

    private fun obtainViewModel(): StoryViewModel {
        val factory = ViewModelFactory.getInstance(requireActivity().application)
        return ViewModelProvider(requireActivity(), factory)[StoryViewModel::class.java]
    }

    private fun setStoryData(storyList: List<StoryListResponse>) {
        if (::storyAdapter.isInitialized) {
            if (storyList.isNotEmpty()) {
                binding.tvNotfound.visibility = View.GONE
                binding.imgNotfound.visibility = View.GONE
                storyAdapter.setData(storyList)
            } else {
                binding.rvStory.visibility = View.GONE
                binding.tvNotfound.visibility = View.VISIBLE
                binding.imgNotfound.visibility = View.VISIBLE
            }
        }
    }

    private fun floatingClick(){
        binding.apply {
            btnFloating.setOnClickListener{
                val intent = Intent(requireContext(), StoryUploadActivity::class.java)
                startActivity(intent)
            }
        }
    }

    private fun selectedStory(story: StoryListResponse) {
        val intent = Intent(requireContext(), StoryDetailActivity::class.java)
        intent.putExtra(StoryDetailActivity.EXTRA_DETAIL_STORY, story)
        intent.putExtra(StoryDetailActivity.EXTRA_DETAIL_STORY_ID, story.id)
        startActivity(intent)
    }

    private fun refreshData() {
        binding.swpRefresh.setOnRefreshListener {
            viewModel.getStory(token)
            binding.swpRefresh.isRefreshing = false
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }
}
