package com.example.homework.data

import android.content.Context
import android.content.SharedPreferences
import com.example.homework.ui.theme.Purple40
import org.json.JSONArray
import org.json.JSONObject

data class Note(
    val id: Long,
    var title: String,
    var content: String,
    var category: String,
    var createdAt: Long,
    var updatedAt: Long
)

data class Category(
    val id: Long,
    val name: String,
    val color: String
)

object DataStore {
    private const val PREF_NAME = "notes_prefs"
    private const val KEY_NOTES = "notes"
    private const val KEY_CATEGORIES = "categories"
    
    private lateinit var prefs: SharedPreferences
    private var categories = mutableListOf<Category>()
    private var notes = mutableListOf<Note>()
    
    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        loadCategories()
        loadNotes()
        
        if (categories.isEmpty()) {
            categories = mutableListOf(
                Category(1, "工作", "#EF5350"),
                Category(2, "学习", "#42A5F5"),
                Category(3, "生活", "#66BB6A"),
                Category(4, "计划", "#FFCA28"),
                Category(5, "其他", "#7E57C2")
            )
            saveCategories()
        }
    }
    
    fun getCategories(): List<Category> = categories.toList()
    
    fun getNotes(): List<Note> = notes.sortedByDescending { it.updatedAt }
    
    fun getNotesByCategory(categoryName: String): List<Note> {
        return if (categoryName == "全部") {
            getNotes()
        } else {
            notes.filter { it.category == categoryName }.sortedByDescending { it.updatedAt }
        }
    }
    
    fun addNote(title: String, content: String, category: String) {
        val now = System.currentTimeMillis()
        val id = if (notes.isEmpty()) 1 else (notes.maxOf { it.id } + 1)
        notes.add(Note(id, title, content, category, now, now))
        saveNotes()
    }
    
    fun updateNote(id: Long, title: String, content: String, category: String) {
        notes.find { it.id == id }?.let {
            it.title = title
            it.content = content
            it.category = category
            it.updatedAt = System.currentTimeMillis()
            saveNotes()
        }
    }
    
    fun deleteNote(id: Long) {
        notes.removeAll { it.id == id }
        saveNotes()
    }
    
    fun addCategory(name: String, color: String) {
        val id = if (categories.isEmpty()) 1 else (categories.maxOf { it.id } + 1)
        categories.add(Category(id, name, color))
        saveCategories()
    }
    
    fun deleteCategory(id: Long) {
        // 先找到要删除的分类名
        val categoryToDelete = categories.find { it.id == id }
        val categoryName = categoryToDelete?.name
        
        // 删除属于该分类的笔记
        if (categoryName != null) {
            notes.removeAll { it.category == categoryName }
            saveNotes()
        }
        
        // 删除分类
        categories.removeAll { it.id == id }
        saveCategories()
    }
    
    private fun loadCategories() {
        val json = prefs.getString(KEY_CATEGORIES, null) ?: return
        try {
            val array = JSONArray(json)
            categories.clear()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                categories.add(Category(
                    obj.getLong("id"),
                    obj.getString("name"),
                    obj.getString("color")
                ))
            }
        } catch (e: Exception) { e.printStackTrace() }
    }
    
    private fun saveCategories() {
        val array = JSONArray()
        categories.forEach {
            val obj = JSONObject()
            obj.put("id", it.id)
            obj.put("name", it.name)
            obj.put("color", it.color)
            array.put(obj)
        }
        prefs.edit().putString(KEY_CATEGORIES, array.toString()).apply()
    }
    
    private fun loadNotes() {
        val json = prefs.getString(KEY_NOTES, null) ?: return
        try {
            val array = JSONArray(json)
            notes.clear()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                notes.add(Note(
                    obj.getLong("id"),
                    obj.getString("title"),
                    obj.getString("content"),
                    obj.getString("category"),
                    obj.getLong("createdAt"),
                    obj.getLong("updatedAt")
                ))
            }
        } catch (e: Exception) { e.printStackTrace() }
    }
    
    private fun saveNotes() {
        val array = JSONArray()
        notes.forEach {
            val obj = JSONObject()
            obj.put("id", it.id)
            obj.put("title", it.title)
            obj.put("content", it.content)
            obj.put("category", it.category)
            obj.put("createdAt", it.createdAt)
            obj.put("updatedAt", it.updatedAt)
            array.put(obj)
        }
        prefs.edit().putString(KEY_NOTES, array.toString()).apply()
    }
}
