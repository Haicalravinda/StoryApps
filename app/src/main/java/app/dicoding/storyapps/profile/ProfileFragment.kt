package app.dicoding.storyapps.profile

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings.ACTION_LOCALE_SETTINGS
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import app.dicoding.storyapps.settings.AuthViewModel
import app.dicoding.storyapps.R
import app.dicoding.storyapps.settings.SettingsPreferences
import app.dicoding.storyapps.databinding.FragmentProfileBinding
import app.dicoding.storyapps.settings.lightStatusBar
import app.dicoding.storyapps.login.LoginActivity
import app.dicoding.storyapps.login.dataStore

class ProfileFragment : Fragment() {
    private lateinit var binding: FragmentProfileBinding
    private lateinit var prefen: SettingsPreferences
    private lateinit var name: String
    private lateinit var uid: String
    private lateinit var email: String
    private lateinit var lastlogin: String

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefen = SettingsPreferences.getInstance(requireContext().dataStore)
        lightStatusBar(requireActivity().window, true)
        floatingClick()

        val authViewModel =
            ViewModelProvider(this, ProfileModelFactory(prefen))[AuthViewModel::class.java]
        authViewModel.getUserLoginName()
            .observe(viewLifecycleOwner) {
                name = it
                binding.tvName.text = name
            }
        authViewModel.getUserLoginUid()
            .observe(viewLifecycleOwner) {
                uid = it
                binding.tvUid.text = uid
            }
        authViewModel.getUserLoginEmail()
            .observe(viewLifecycleOwner) {
                email = it
                binding.tvEmail.text = email
            }
        authViewModel.getUserLastLoginSession()
            .observe(viewLifecycleOwner) {
                lastlogin = it
                binding.tvLastlogin.text = getString(R.string.LAST_LOGIN) + " $lastlogin"
            }
        binding.tvLogout.setOnClickListener {
            val builder = AlertDialog.Builder(requireContext())
            val alert = builder.create()
            builder
                .setTitle(getString(R.string.LOGOUT_CONFIRMATION_TITLE))
                .setMessage(getString(R.string.LOGOUT_CONFIRMATION_MESSAGE))
                .setPositiveButton(getString(R.string.LOGOUT_CONFIRMATION_YES)) { _, _ ->
                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
                    startActivity(intent)
                    authViewModel.deleteUserLoginSession()
                }
                .setNegativeButton(getString(R.string.LOGOUT_CONFIRMATION_CANCEL)) { _, _ ->
                    alert.cancel()
                }
                .show()
        }
    }

    private fun openInstagram() {
        try {
            val uri = Uri.parse("https://instagram.com/_u/louis_michael_")
            val intent = Intent(Intent.ACTION_VIEW, uri)
            startActivity(intent)
        } catch (_: Exception) {
        }
    }

    private fun floatingClick() {
        binding.apply {
            tvLanguage.setOnClickListener {
                startActivity(Intent(ACTION_LOCALE_SETTINGS))
            }
            tvReport.setOnClickListener{
                openInstagram()
            }
        }
    }
}
