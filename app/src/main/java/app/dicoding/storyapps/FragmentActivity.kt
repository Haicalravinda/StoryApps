package app.dicoding.storyapps

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import app.dicoding.storyapps.databinding.ActivityFragmentBinding
import app.dicoding.storyapps.profile.ProfileFragment
import app.dicoding.storyapps.story.StoryFragment

@Suppress("DEPRECATION")
class FragmentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFragmentBinding
    private var currentFragmentId: Int = R.id.beranda

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFragmentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.bottomNavigationView.setOnNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.beranda -> {
                    currentFragmentId = R.id.beranda
                    replaceFragment(StoryFragment())
                    true
                }
                R.id.profile -> {
                    currentFragmentId = R.id.profile
                    replaceFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }

        if (savedInstanceState != null) {
            currentFragmentId = savedInstanceState.getInt("currentFragmentId", R.id.beranda)
        }

        when (currentFragmentId) {
            R.id.beranda -> replaceFragment(StoryFragment())
            R.id.profile -> replaceFragment(ProfileFragment())
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("currentFragmentId", currentFragmentId)
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.frame_layout, fragment)
            .commit()
    }
}