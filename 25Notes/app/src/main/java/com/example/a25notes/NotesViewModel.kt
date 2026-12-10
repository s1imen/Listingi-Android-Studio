package com.example.a25notes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class NotesViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).noteDao()

    val notes: LiveData<List<Note>> = dao.getAll().asLiveData()

    fun add(text: String) {
        viewModelScope.launch {
            dao.insert(Note(text = text, createdAt = System.currentTimeMillis()))
        }
    }

    fun delete(note: Note) {
        viewModelScope.launch {
            dao.delete(note)
        }
    }
}