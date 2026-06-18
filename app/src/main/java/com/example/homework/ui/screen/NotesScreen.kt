package com.example.homework.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.homework.data.Category
import com.example.homework.data.DataStore
import com.example.homework.data.Note
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen(
    onAddNote: () -> Unit,
    onEditNote: (Note) -> Unit,
    onCategoryClick: (String) -> Unit,
    onManageCategories: () -> Unit,
    refreshTrigger: Int = 0
) {
    val categories = remember { DataStore.getCategories() }
    var selectedCategory by remember { mutableStateOf("全部") }
    var notesList by remember(refreshTrigger) { mutableStateOf(DataStore.getNotes()) }
    
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("我的笔记", fontSize = 20.sp, fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onManageCategories) {
                        Icon(Icons.Default.Settings, "分类管理", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    onAddNote()
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, "添加笔记", tint = Color.White)
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            // 分类筛选栏
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CategoryChip(name = "全部", color = "#6200EE", isSelected = selectedCategory == "全部") {
                    selectedCategory = "全部"
                    notesList = DataStore.getNotes()
                }
                categories.forEach { category ->
                    CategoryChip(
                        name = category.name,
                        color = category.color,
                        isSelected = selectedCategory == category.name
                    ) {
                        selectedCategory = category.name
                        notesList = DataStore.getNotesByCategory(category.name)
                    }
                }
            }
            
            // 笔记列表
            if (notesList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("暂无笔记", fontSize = 18.sp, color = Color.Gray)
                        Text("点击右下角按钮添加新笔记", fontSize = 14.sp, color = Color.LightGray)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(notesList) { note ->
                        NoteCard(
                            note = note,
                            category = categories.find { it.name == note.category },
                            onEdit = {
                                onEditNote(note)
                            },
                            onDelete = {
                                DataStore.deleteNote(note.id)
                                notesList = if (selectedCategory == "全部") {
                                    DataStore.getNotes()
                                } else {
                                    DataStore.getNotesByCategory(selectedCategory)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryChip(name: String, color: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) Color(android.graphics.Color.parseColor(color)) else Color.LightGray.copy(alpha = 0.3f))
            .then(Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name,
            color = if (isSelected) Color.White else Color.Black,
            fontSize = 14.sp,
            modifier = Modifier.padding(vertical = 4.dp)
        )
    }
}

@Composable
fun NoteCard(note: Note, category: Category?, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        onClick = onEdit
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(note.title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                category?.let {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Color(android.graphics.Color.parseColor(it.color)))
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                note.content,
                fontSize = 14.sp,
                color = Color.Gray,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(formatDate(note.updatedAt), fontSize = 12.sp, color = Color.LightGray)
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, "删除", tint = Color.Red)
                }
            }
        }
    }
}

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
