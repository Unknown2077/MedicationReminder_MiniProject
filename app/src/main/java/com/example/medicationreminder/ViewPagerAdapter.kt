package com.example.medicationreminder

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class ViewPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {
    
    private val fragments = mutableListOf<Fragment>()
    private val titles = mutableListOf<String>()
    
    fun addFragment(fragment: Fragment, title: String) {
        fragments.add(fragment)
        titles.add(title)
    }
    
    fun getPageTitle(position: Int): String {
        return titles[position]
    }
    
    override fun getItemCount(): Int = fragments.size
    
    override fun createFragment(position: Int): Fragment = fragments[position]
    
    fun getItem(position: Int): Fragment = fragments[position]
}

