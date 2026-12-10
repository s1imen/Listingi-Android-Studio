package com.example.a26files

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.a26files.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: FilesViewModel by viewModels()
    private val adapter = FileAdapter { item ->
        if (item.isFolder) {
            viewModel.open(item.file)
            binding.etSearch.setText("")
        } else {
            Toast.makeText(
                this, "${item.file.name}: ${formatSize(item.size)}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private val requestPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { checkAccess() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars =
                insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.rvFiles.adapter = adapter

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    adapter.submitList(state.items)
                    binding.progress.isVisible = state.loading
                    binding.tvPath.text = pathTitle(state)
                    binding.tvStatus.text = statusText(state)
                    binding.btnUp.isEnabled = state.folder != viewModel.root ||
                            state.query.isNotEmpty()
                }
            }
        }

        binding.etSearch.doAfterTextChanged{ viewModel.search(it.toString().trim()) }
        binding.btnUp.setOnClickListener { viewModel.goUp() }
        onBackPressedDispatcher.addCallback(this) {
            if (!viewModel.goUp()) finish()
        }
        binding.btnGrant.setOnClickListener { askAccess() }
    }

    override fun onResume() {
        super.onResume()
        checkAccess()
    }

    private fun hasAccess(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) ==
                    PackageManager.PERMISSION_GRANTED
        }
    }

    private fun askAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val intent = Intent(
                Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        } else {
            requestPermission.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    private fun checkAccess() {
        val access = hasAccess()
        binding.layoutNoAccess.isVisible = !access
        binding.rvFiles.isVisible = access
        binding.etSearch.isVisible = access
        binding.tvStatus.isVisible = access
        if (access && viewModel.state.value.items.isEmpty() && !
            viewModel.state.value.loading
        ) {
            viewModel.open(viewModel.state.value.folder)
        }
    }

    private fun pathTitle(state: FilesState): String {
        val relative = state.folder.path.removePrefix(viewModel.root.path)
        return "Память$relative".replace("/", " / ")
    }

    private fun statusText(state: FilesState): String {
        if (state.loading) return if (state.query.isEmpty()) "Читаю папку…" else
            "Ищу «${state.query}»…"
        if (state.query.isNotEmpty()) return "Найдено: ${state.items.size}"
        val folders = state.items.count { it.isFolder }
        val files = state.items.size - folders
        return if (state.items.isEmpty()) "Папка пуста" else "Папок: $folders,файлов: $files"
    }
}
