package com.example.resepin.ui.home

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.resepin.R
import com.example.resepin.databinding.ActivityMainBinding
import com.example.resepin.ui.category.CategoryFragment
import com.example.resepin.ui.favorite.FavoriteFragment
import com.example.resepin.ui.profile.ProfileFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val homeFragment     = HomeFragment()
    private val categoryFragment = CategoryFragment()
    private val favoriteFragment = FavoriteFragment()
    private val profileFragment  = ProfileFragment()

    private var activeFragment: Fragment = homeFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            initFragments()
        } else {
            // Restore active fragment after process-death
            val tag = savedInstanceState.getString(KEY_ACTIVE, HomeFragment.TAG)
            activeFragment = supportFragmentManager.findFragmentByTag(tag) ?: homeFragment
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home     -> showFragment(homeFragment)
                R.id.nav_category -> showFragment(categoryFragment)
                R.id.nav_favorite -> showFragment(favoriteFragment)
                R.id.nav_profile  -> showFragment(profileFragment)
            }
            true
        }
    }

    private fun initFragments() {
        supportFragmentManager.beginTransaction().apply {
            add(R.id.container, homeFragment,     HomeFragment.TAG)
            add(R.id.container, categoryFragment, CategoryFragment.TAG).hide(categoryFragment)
            add(R.id.container, favoriteFragment, FavoriteFragment.TAG).hide(favoriteFragment)
            add(R.id.container, profileFragment,  ProfileFragment.TAG).hide(profileFragment)
        }.commit()
    }

    private fun showFragment(target: Fragment) {
        if (target == activeFragment) return
        supportFragmentManager.beginTransaction()
            .hide(activeFragment)
            .show(target)
            .commit()
        activeFragment = target
    }

    override fun onSaveInstanceState(out: Bundle) {
        super.onSaveInstanceState(out)
        out.putString(KEY_ACTIVE, activeFragment.tag)
    }

    companion object { private const val KEY_ACTIVE = "active_frag" }
}