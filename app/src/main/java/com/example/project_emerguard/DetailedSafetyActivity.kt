package com.example.project_emerguard

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.project_emerguard.databinding.ActivitySafetyDetailedBinding

class DetailedSafetyActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySafetyDetailedBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySafetyDetailedBinding.inflate(layoutInflater)
        setContentView(binding.root)


        val intent = this.intent
        if (intent != null) {
            val name = intent.getStringExtra("name")
            val description = intent.getIntExtra("description", R.string.Gempa)
            val image = intent.getIntExtra("image", R.drawable.earthquake)

            binding.detailName.text = name
            binding.detailDescription.setText(description)
            binding.detailImage.setImageResource(image)
        }
    }
}