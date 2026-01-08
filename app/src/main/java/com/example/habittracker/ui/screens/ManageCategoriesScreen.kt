package com.example.habittracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.habittracker.R
import com.example.habittracker.ui.viewmodel.CategoryViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageCategoriesScreen(
    onBack: () -> Unit,
    viewModel: CategoryViewModel = hiltViewModel()
) {
    val categories by viewModel.categories.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }
    var showWarningDialog by remember { mutableStateOf(false) }
    var categoryToDelete by remember { mutableStateOf<com.example.habittracker.data.local.Category?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Categories") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Category")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = category.name,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        IconButton(onClick = {
                            categoryToDelete = category
                            showWarningDialog = true
                        }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }

    // Warning Dialog for category in use
    if (showWarningDialog && categoryToDelete != null) {
        val scope = rememberCoroutineScope()
        var canDelete by remember { mutableStateOf<Boolean?>(null) }
        
        LaunchedEffect(categoryToDelete) {
            canDelete = viewModel.canDeleteCategory(categoryToDelete!!)
        }
        
        when (canDelete) {
            true -> {
                AlertDialog(
                    onDismissRequest = {
                        showWarningDialog = false
                        categoryToDelete = null
                    },
                    title = { Text("Delete Category?") },
                    text = { Text("Are you sure you want to delete '${categoryToDelete?.name}'?") },
                    confirmButton = {
                        TextButton(onClick = {
                            viewModel.deleteCategory(categoryToDelete!!)
                            showWarningDialog = false
                            categoryToDelete = null
                        }) {
                            Text("Delete", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            showWarningDialog = false
                            categoryToDelete = null
                        }) {
                            Text(stringResource(R.string.btn_cancel))
                        }
                    }
                )
            }
            false -> {
                AlertDialog(
                    onDismissRequest = {
                        showWarningDialog = false
                        categoryToDelete = null
                    },
                    title = { Text("Cannot Delete Category") },
                    text = { Text("The category '${categoryToDelete?.name}' is currently being used by one or more habits. Please reassign those habits to a different category before deleting.") },
                    confirmButton = {
                        TextButton(onClick = {
                            showWarningDialog = false
                            categoryToDelete = null
                        }) {
                            Text("OK")
                        }
                    }
                )
            }
            null -> {
                // Loading state - show nothing or a loading indicator
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                showDialog = false
                newCategoryName = ""
            },
            title = { Text("Add New Category") },
            text = {
                OutlinedTextField(
                    value = newCategoryName,
                    onValueChange = { newCategoryName = it },
                    label = { Text("Category Name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newCategoryName.isNotBlank()) {
                            viewModel.addCategory(newCategoryName.trim())
                            newCategoryName = ""
                            showDialog = false
                        }
                    }
                ) {
                    Text(stringResource(R.string.btn_save))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDialog = false
                    newCategoryName = ""
                }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            }
        )
    }
}
