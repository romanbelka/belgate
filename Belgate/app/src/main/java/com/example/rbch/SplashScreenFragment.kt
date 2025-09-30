package com.example.rbch

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup


class SplashScreenFragment : Fragment(R.layout.fragment_splash_screen) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Handler().postDelayed({
            if (savedInstanceState == null) {
                parentFragmentManager
                    .beginTransaction()
                    .replace(R.id.hera, MainFragment())
                    .commit()
            }
        }, 3000)
    }
}