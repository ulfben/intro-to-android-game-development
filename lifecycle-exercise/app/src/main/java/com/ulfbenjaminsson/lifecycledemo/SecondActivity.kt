package com.ulfbenjaminsson.lifecycledemo

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SecondActivity : AppCompatActivity() {
    private val tag = "SecondActivity"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_second)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        Log.d(tag, "Activity B - onCreate")
    }
    override fun onRestart() {
        super.onRestart()
        Log.d(tag, "Activity B - onRestart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(tag, "Activity B - onResume")
    }

    override fun onStart() {
        super.onStart()
        Log.d(tag, "Activity B - onStart")
    }

    override fun onPause() {
        Log.d(tag, "Activity B - onPause")
        super.onPause()
    }

    override fun onStop() {
        Log.d(tag, "Activity B - onStop")
        super.onStop()
    }

    override fun onDestroy() {
        Log.d(tag, "Activity B - onDestroy")
        super.onDestroy()
    }
}