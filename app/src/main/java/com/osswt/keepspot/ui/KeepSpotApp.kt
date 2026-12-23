@file:OptIn(ExperimentalMaterial3Api::class)

package com.osswt.keepspot.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.osswt.keepspot.model.InventoryLogic
import com.osswt.keepspot.model.ItemCategory
import com.osswt.keepspot.model.Rooms
import com.osswt.keepspot.model.StoredItem
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class AppDestination(val label: String, val icon: ImageVector) {
    SPOTS("Spots", Icons.Default.Home),
    FAVORITES("Favorites", Icons.Default.Star),
    INSIGHTS("Insights", Icons.Default.Insights),
}

@Composable
fun KeepSpotApp(viewModel: KeepSpotViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val storedItems = uiState.items
    var destination by rememberSaveable { mutableStateOf(AppDestination.SPOTS) }
    var selectedItem by remember { mutableStateOf<StoredItem?>(null) }
    var editingItem by remember { mutableStateOf<StoredItem?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.testTag("keepSpotScaffold"),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            KeepSpotNavigation(
                current = destination,
                onSelect = { destination = it },
            )
        },
        floatingActionButton = {
            if (destination != AppDestination.INSIGHTS) {
                FloatingActionButton(
                    onClick = {
                        editingItem = null
                        showEditor = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.testTag("addItemButton"),
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add item")
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding).testTag("inventoryLoading"),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            AnimatedContent(
                targetState = destination,
                label = "destination",
                modifier = Modifier.padding(innerPadding),
            ) { screen ->
                when (screen) {
                    AppDestination.SPOTS -> SpotsScreen(
                        allItems = storedItems,
                        favoritesOnly = false,
                        onItemClick = { selectedItem = it },
                        onFavorite = viewModel::toggleFavorite,
                    )

                    AppDestination.FAVORITES -> SpotsScreen(
                        allItems = storedItems,
                        favoritesOnly = true,
                        onItemClick = { selectedItem = it },
                        onFavorite = viewModel::toggleFavorite,
                    )

                    AppDestination.INSIGHTS -> InsightsScreen(storedItems)
                }
            }
        }
    }

    selectedItem?.let { current ->
        val latest = storedItems.firstOrNull { it.id == current.id }
        if (latest != null) {
            ItemDetailSheet(
                item = latest,
                onDismiss = { selectedItem = null },
                onFound = {
                    viewModel.markFound(latest)
                    selectedItem = null
                    scope.launch { snackbarHostState.showSnackbar("Marked ${latest.name} as found") }
                },
                onEdit = {
                    editingItem = latest
                    selectedItem = null
                    showEditor = true
                },
                onDelete = {
                    viewModel.deleteItem(latest)
                    selectedItem = null
                    scope.launch { snackbarHostState.showSnackbar("Removed ${latest.name}") }
                },
            )
        } else {
            LaunchedEffect(current.id) { selectedItem = null }
        }
    }

    if (showEditor) {
        ItemEditorSheet(
            existing = editingItem,
            onDismiss = { showEditor = false },
            onSave = { draft ->
                val wasNew = editingItem == null
                val saved = viewModel.saveItem(draft, editingItem)
                showEditor = false
                scope.launch {
                    snackbarHostState.showSnackbar(if (wasNew) "Saved ${saved.name}" else "Updated ${saved.name}")
                }
            },
        )
    }
}

@Composable
private fun KeepSpotNavigation(current: AppDestination, onSelect: (AppDestination) -> Unit) {
    NavigationBar(
        modifier = Modifier.navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
    ) {
        AppDestination.entries.forEach { destination ->
            NavigationBarItem(
                selected = current == destination,
                onClick = { onSelect(destination) },
                icon = { Icon(destination.icon, contentDescription = null) },
                label = { Text(destination.label) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier.testTag("nav${destination.label}"),
            )
        }
    }
}

@Composable
private fun SpotsScreen(
    allItems: List<StoredItem>,
    favoritesOnly: Boolean,
    onItemClick: (StoredItem) -> Unit,
    onFavorite: (StoredItem) -> Unit,
) {
    var query by rememberSaveable(favoritesOnly) { mutableStateOf("") }
    var selectedRoom by rememberSaveable(favoritesOnly) { mutableStateOf<String?>(null) }
    val visibleItems = remember(allItems, query, selectedRoom, favoritesOnly) {
        InventoryLogic.filter(allItems, query, selectedRoom, favoritesOnly)
    }
    val rooms = remember(allItems) { allItems.map { it.room }.distinct().sorted() }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag(if (favoritesOnly) "favoritesScreen" else "spotsScreen"),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            AppHeader(
                title = if (favoritesOnly) "Saved spots" else "Everything has a place.",
                subtitle = if (favoritesOnly) "The items you want close at hand." else "Find what you need without searching twice.",
                compact = favoritesOnly,
            )
        }

        item {
            SearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Search item, room, or exact spot",
            )
        }

        if (!favoritesOnly && rooms.isNotEmpty()) {
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp),
                ) {
                    item {
                        FilterChip(
                            selected = selectedRoom == null,
                            onClick = { selectedRoom = null },
                            label = { Text("All rooms") },
                        )
                    }
                    items(rooms) { room ->
                        FilterChip(
                            selected = selectedRoom == room,
                            onClick = { selectedRoom = if (selectedRoom == room) null else room },
                            label = { Text(room) },
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (query.isNotBlank() || selectedRoom != null) "Matches" else if (favoritesOnly) "Favorites" else "Recently updated",
                    style = MaterialTheme.typography.titleLarge,
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = CircleShape,
                ) {
                    Text(
                        text = "${visibleItems.size}",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }

        if (visibleItems.isEmpty()) {
            item {
                EmptyState(favoritesOnly = favoritesOnly, filtered = query.isNotBlank() || selectedRoom != null)
            }
        } else {
            items(visibleItems, key = { it.id }) { item ->
                StoredItemCard(
                    item = item,
                    onClick = { onItemClick(item) },
                    onFavorite = { onFavorite(item) },
                )
            }
        }
    }
}

@Composable
private fun AppHeader(title: String, subtitle: String, compact: Boolean) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(13.dp),
                color = MaterialTheme.colorScheme.primary,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Place,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            Spacer(Modifier.width(11.dp))
            Text("KeepSpot", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(if (compact) 22.dp else 30.dp))
        Text(
            text = title,
            style = if (compact) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.displaySmall,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun SearchField(value: String, onValueChange: (String) -> Unit, placeholder: String) {
    val focusManager = LocalFocusManager.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().testTag("searchField"),
        placeholder = { Text(placeholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            AnimatedVisibility(visible = value.isNotBlank(), enter = fadeIn(), exit = fadeOut()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Clear search")
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(18.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
    )
}

@Composable
private fun StoredItemCard(item: StoredItem, onClick: () -> Unit, onFavorite: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().testTag("itemCard${item.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(17.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(17.dp),
                color = categoryColor(item.category),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(item.category.emoji, fontSize = 25.sp)
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Place,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${item.room} · ${item.spot}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                item.lastFoundAt?.let {
                    Spacer(Modifier.height(7.dp))
                    Text(
                        text = "Found ${relativeTime(it)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
            IconButton(onClick = onFavorite) {
                Icon(
                    imageVector = if (item.favorite) Icons.Default.Star else Icons.Outlined.StarBorder,
                    contentDescription = if (item.favorite) "Remove ${item.name} from favorites" else "Add ${item.name} to favorites",
                    tint = if (item.favorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun EmptyState(favoritesOnly: Boolean, filtered: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(24.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 26.dp, vertical = 38.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(if (favoritesOnly) "☆" else "⌕", fontSize = 34.sp, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(12.dp))
            Text(
                text = when {
                    filtered -> "No matching spot"
                    favoritesOnly -> "No favorites yet"
                    else -> "Your home map starts here"
                },
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = when {
                    filtered -> "Try another item, room, or location."
                    favoritesOnly -> "Tap the star on an item you reach for often."
                    else -> "Add an item and record exactly where it lives."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun InsightsScreen(items: List<StoredItem>) {
    val summary = remember(items) { InventoryLogic.summary(items) }
    val roomCounts = remember(items) {
        items.groupingBy { it.room }.eachCount().entries.sortedByDescending { it.value }
    }
    val maxCount = roomCounts.maxOfOrNull { it.value }?.coerceAtLeast(1) ?: 1

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("insightsScreen"),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            AppHeader(
                title = "Your home, mapped.",
                subtitle = "A simple view of what you have and where it lives.",
                compact = false,
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InsightCard("Items", summary.total.toString(), Icons.Default.Inventory2, Modifier.weight(1f))
                InsightCard("Rooms", summary.rooms.toString(), Icons.Default.Home, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InsightCard("Favorites", summary.favorites.toString(), Icons.Default.Star, Modifier.weight(1f))
                InsightCard("Found this week", summary.foundThisWeek.toString(), Icons.Default.CheckCircle, Modifier.weight(1f))
            }
        }
        item {
            Text("Items by room", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 12.dp))
        }
        if (roomCounts.isEmpty()) {
            item { EmptyState(favoritesOnly = false, filtered = false) }
        } else {
            items(roomCounts.toList(), key = { it.key }) { entry ->
                RoomProgress(entry.key, entry.value, entry.value.toFloat() / maxCount)
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            ) {
                Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("✦", fontSize = 24.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("A small habit that saves time", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Update an item whenever you move it. Your future self will know exactly where to look.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightCard(label: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(128.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(17.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column {
                Text(value, style = MaterialTheme.typography.headlineSmall)
                Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun RoomProgress(room: String, count: Int, progress: Float) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(17.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(room, style = MaterialTheme.typography.titleMedium)
                Text("$count ${if (count == 1) "item" else "items"}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                color = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.secondaryContainer,
            )
        }
    }
}

@Composable
private fun ItemDetailSheet(
    item: StoredItem,
    onDismiss: () -> Unit,
    onFound: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 30.dp)) {
            item.photoPath?.let { path ->
                val photo = remember(path) { BitmapFactory.decodeFile(path) }
                if (photo != null) Image(bitmap = photo.asImageBitmap(), contentDescription = item.name, modifier = Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(18.dp)), contentScale = ContentScale.Crop)
                Spacer(Modifier.height(16.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(66.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = categoryColor(item.category),
                ) { Box(contentAlignment = Alignment.Center) { Text(item.category.emoji, fontSize = 31.sp) } }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.name, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(item.category.label, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Edit item") }
            }
            Spacer(Modifier.height(24.dp))
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.Place, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(item.room.uppercase(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(4.dp))
                        Text(item.spot, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
            if (item.note.isNotBlank()) {
                Spacer(Modifier.height(18.dp))
                Text("NOTE", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                Text(item.note, style = MaterialTheme.typography.bodyLarge)
            }
            Spacer(Modifier.height(22.dp))
            FilledTonalButton(
                onClick = onFound,
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("foundButton"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Found it here")
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onDelete, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(Modifier.width(6.dp))
                Text("Delete item", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun ItemEditorSheet(existing: StoredItem?, onDismiss: () -> Unit, onSave: (StoredItem) -> Unit) {
    var name by rememberSaveable(existing?.id) { mutableStateOf(existing?.name.orEmpty()) }
    var room by rememberSaveable(existing?.id) { mutableStateOf(existing?.room ?: Rooms.defaults.first()) }
    var spot by rememberSaveable(existing?.id) { mutableStateOf(existing?.spot.orEmpty()) }
    var note by rememberSaveable(existing?.id) { mutableStateOf(existing?.note.orEmpty()) }
    var categoryName by rememberSaveable(existing?.id) { mutableStateOf(existing?.category?.name ?: ItemCategory.ESSENTIALS.name) }
    var attempted by rememberSaveable { mutableStateOf(false) }
    var photoPath by rememberSaveable(existing?.id) { mutableStateOf(existing?.photoPath) }
    val context = LocalContext.current
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) photoPath = saveKeepSpotPhoto(context, bitmap)
    }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) photoPath = copyKeepSpotPhoto(context, uri)
    }
    val category = ItemCategory.valueOf(categoryName)
    val validName = InventoryLogic.normalizeName(name)
    val validSpot = InventoryLogic.normalizeLocation(spot)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val focusManager = LocalFocusManager.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().testTag("itemEditor"),
            contentPadding = PaddingValues(start = 22.dp, end = 22.dp, bottom = 34.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Text(if (existing == null) "Remember a new spot" else "Update this spot", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Add just enough detail to find it without thinking.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(60) },
                    label = { Text("Item name") },
                    placeholder = { Text("e.g. Spare house key") },
                    isError = attempted && validName.isBlank(),
                    supportingText = if (attempted && validName.isBlank()) {
                        { Text("Enter an item name") }
                    } else {
                        null
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("itemNameField"),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                )
            }
            item {
                Text("CATEGORY", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(7.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ItemCategory.entries) { option ->
                        FilterChip(
                            selected = category == option,
                            onClick = { categoryName = option.name },
                            label = { Text("${option.emoji}  ${option.label}") },
                        )
                    }
                }
            }
            item {
                Text("ROOM", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(7.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(Rooms.defaults) { option ->
                        FilterChip(
                            selected = room == option,
                            onClick = { room = option },
                            label = { Text(option) },
                        )
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = spot,
                    onValueChange = { spot = it.take(80) },
                    label = { Text("Exact spot") },
                    placeholder = { Text("e.g. Top drawer · red pouch") },
                    isError = attempted && validSpot.isBlank(),
                    supportingText = if (attempted && validSpot.isBlank()) {
                        { Text("Describe the exact spot") }
                    } else {
                        null
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("itemSpotField"),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("物品照片", style = MaterialTheme.typography.titleMedium)
                    photoPath?.let { path ->
                        val photo = remember(path) { BitmapFactory.decodeFile(path) }
                        if (photo != null) Image(
                            bitmap = photo.asImageBitmap(),
                            contentDescription = "物品照片",
                            modifier = Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { cameraLauncher.launch(null) }) { Text("拍照") }
                        OutlinedButton(onClick = { galleryLauncher.launch("image/*") }) { Text("从相册选择") }
                        if (photoPath != null) TextButton(onClick = { photoPath = null }) { Text("移除") }
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(160) },
                    label = { Text("Note (optional)") },
                    placeholder = { Text("Anything useful to remember") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) { Text("Cancel") }
                    FilledTonalButton(
                        onClick = {
                            attempted = true
                            if (validName.isNotBlank() && validSpot.isNotBlank()) {
                                onSave(
                                    StoredItem(
                                        id = existing?.id ?: 0,
                                        name = validName,
                                        room = room,
                                        spot = validSpot,
                                        category = category,
                                        note = note.trim(),
                                        photoPath = photoPath,
                                    ),
                                )
                            }
                        },
                        modifier = Modifier.weight(1f).height(52.dp).testTag("saveItemButton"),
                        shape = RoundedCornerShape(16.dp),
                    ) { Text("Save spot") }
                }
            }
        }
    }
}

@Composable
private fun categoryColor(category: ItemCategory): Color = when (category) {
    ItemCategory.ESSENTIALS -> MaterialTheme.colorScheme.secondaryContainer
    ItemCategory.DOCUMENTS -> MaterialTheme.colorScheme.primaryContainer
    ItemCategory.TECH -> MaterialTheme.colorScheme.tertiaryContainer
    ItemCategory.TOOLS -> MaterialTheme.colorScheme.surfaceVariant
    ItemCategory.HOME -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
    ItemCategory.OTHER -> MaterialTheme.colorScheme.surfaceVariant
}

private fun relativeTime(timestamp: Long): String {
    val difference = (System.currentTimeMillis() - timestamp).coerceAtLeast(0L)
    val minutes = difference / 60_000
    val hours = difference / 3_600_000
    val days = difference / 86_400_000
    return when {
        minutes < 1 -> "just now"
        minutes < 60 -> "$minutes min ago"
        hours < 24 -> "$hours hr ago"
        days < 7 -> "$days d ago"
        else -> SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(timestamp))
    }
}
\n\nprivate fun saveKeepSpotPhoto(context: Context, bitmap: Bitmap): String {\n    val dir = File(context.filesDir, "item_photos").apply { mkdirs() }\n    val file = File(dir, "item_${System.currentTimeMillis()}.jpg")\n    FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 88, it) }\n    return file.absolutePath\n}\n\nprivate fun copyKeepSpotPhoto(context: Context, uri: Uri): String? = runCatching {\n    val dir = File(context.filesDir, "item_photos").apply { mkdirs() }\n    val file = File(dir, "item_${System.currentTimeMillis()}.jpg")\n    context.contentResolver.openInputStream(uri)?.use { input -> file.outputStream().use { output -> input.copyTo(output) } }\n        ?: return null\n    file.absolutePath\n}.getOrNull()\n