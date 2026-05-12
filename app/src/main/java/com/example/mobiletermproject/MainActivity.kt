package com.example.mobiletermproject

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.mobiletermproject.data.DBHelper
import com.example.mobiletermproject.ui.info.InfoFragment
import com.example.mobiletermproject.ui.list.RecordListFragment
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DBHelper
    private lateinit var recordListFragment: RecordListFragment
    private lateinit var infoFragment: InfoFragment
    private var activeFragment: Fragment? = null
    private var sortByDateAscending = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.fragmentContainer)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, 0)
            insets
        }

        dbHelper = DBHelper(this)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarMain)
        setSupportActionBar(toolbar)

        recordListFragment = supportFragmentManager.findFragmentByTag(TAG_RECORDS) as? RecordListFragment
            ?: RecordListFragment()
        infoFragment = supportFragmentManager.findFragmentByTag(TAG_INFO) as? InfoFragment
            ?: InfoFragment()

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.fragmentContainer, infoFragment, TAG_INFO)
                .hide(infoFragment)
                .add(R.id.fragmentContainer, recordListFragment, TAG_RECORDS)
                .commit()
            activeFragment = recordListFragment
        } else {
            activeFragment = supportFragmentManager.fragments
                .lastOrNull { it.isVisible && it.isAdded }
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_records -> {
                    showFragment(recordListFragment)
                    true
                }
                R.id.nav_info -> {
                    showFragment(infoFragment)
                    true
                }
                else -> false
            }
        }
        bottomNav.selectedItemId = R.id.nav_records

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (supportFragmentManager.backStackEntryCount > 0) {
                    supportFragmentManager.popBackStack()
                    activeFragment = supportFragmentManager.fragments
                        .lastOrNull { it.isVisible && it.isAdded }
                    syncBottomNavWithActiveFragment()
                } else {
                    finish()
                }
            }
        })
    }

    private fun showFragment(target: Fragment) {
        if (activeFragment === target) return
        val current = activeFragment
        supportFragmentManager.beginTransaction().apply {
            current?.let { hide(it) }
            show(target)
            addToBackStack(null)
        }.commit()
        activeFragment = target
    }

    private fun syncBottomNavWithActiveFragment() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        when (activeFragment) {
            is RecordListFragment -> bottomNav.selectedItemId = R.id.nav_records
            is InfoFragment -> bottomNav.selectedItemId = R.id.nav_info
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_options_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_sort -> {
                sortByDateAscending = !sortByDateAscending
                recordListFragment.applySortOrder(sortByDateAscending)
                val msg = if (sortByDateAscending) R.string.msg_sort_asc else R.string.msg_sort_desc
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                true
            }
            R.id.action_delete_all -> {
                confirmDeleteAll()
                true
            }
            R.id.action_app_info -> {
                showAppInfoDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun confirmDeleteAll() {
        val count = dbHelper.getRecordCount()
        if (count == 0) {
            Toast.makeText(this, R.string.msg_no_records, Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_delete_all_title)
            .setMessage(getString(R.string.dialog_delete_all_message, count))
            .setPositiveButton(R.string.menu_delete) { _, _ ->
                try {
                    dbHelper.deleteAll()
                    recordListFragment.reloadList()
                    Toast.makeText(this, R.string.msg_deleted_all, Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(this, R.string.error_delete_failed, Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.button_cancel, null)
            .show()
    }

    private fun showAppInfoDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.menu_app_info)
            .setMessage(R.string.app_info_message)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    override fun onDestroy() {
        if (::dbHelper.isInitialized) {
            dbHelper.close()
        }
        super.onDestroy()
    }

    companion object {
        private const val TAG_RECORDS = "records"
        private const val TAG_INFO = "info"
    }
}
