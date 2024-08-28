package com.ulfbenjaminsson.lifecycledemo

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity(), View.OnClickListener  {
    private val tag = "MainActivity"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        findViewById<Button>(R.id.myButton)?.setOnClickListener(this)
        Log.d(tag, "Activity A - onCreate")
    }

    override fun onClick(view: View) {
        val intent = Intent(this, SecondActivity::class.java)
        startActivity(intent)
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(tag, "Activity A - onRestart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(tag, "Activity A - onResume")
    }

    override fun onStart() {
        super.onStart()
        Log.d(tag, "Activity A - onStart")
    }

    override fun onPause() {
        Log.d(tag, "Activity A - onPause")
        super.onPause()
    }

    override fun onStop() {
        Log.d(tag, "Activity A - onStop")
        super.onStop()
    }

    override fun onDestroy() {
        Log.d(tag, "Activity A - onDestroy")
        super.onDestroy()
    }
}