package com.example.focuslog

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.focuslog.databinding.ActivityMainBinding

/**
 * メインActivity
 *
 * 【学習ポイント】
 * - Navigation Componentのホストとして機能
 * - ViewBindingでレイアウトを参照
 * - シンプルにNavHostFragmentを配置するだけ
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}
