package com.bignerdranch.android.criminalintentt

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrimeStorage.init(this)
        setContentView(R.layout.activity_main)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction().add(R.id.fragment_container, CrimeFragment()).commit()
        }

        findViewById<FloatingActionButton>(R.id.fab_new_crime).setOnClickListener {
            supportFragmentManager.beginTransaction().replace(R.id.fragment_container, CrimeFragment()).addToBackStack(null).commit()
        }
    }
}