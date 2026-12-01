package com.shaur.aiscreenshotcompanion

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items as lazyRowItems
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ImageSearch
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import coil.compose.SubcomposeAsyncImage
import com.shaur.aiscreenshotcompanion.data.detector.MediaStoreScreenshotDetector
import com.shaur.aiscreenshotcompanion.data.local.entity.ScreenshotEntity
import com.shaur.aiscreenshotcompanion.data.observer.ScreenshotContentObserver
import com.shaur.aiscreenshotcompanion.data.repository.ScreenshotRepository
import com.shaur.aiscreenshotcompanion.data.worker.OcrWorker
import com.shaur.aiscreenshotcompanion.data.worker.ScreenshotDetectionWorker
import com.shaur.aiscreenshotcompanion.ui.DetailViewerScreen
import com.shaur.aiscreenshotcompanion.ui.FilterOption
import com.shaur.aiscreenshotcompanion.ui.MainViewModel
import com.shaur.aiscreenshotcompanion.ui.SortOption
import com.shaur.aiscreenshotcompanion.ui.theme.AIScreenshotCompanionTheme
import com.shaur.aiscreenshotcompanion.ui.theme.GlassAccent
import com.shaur.aiscreenshotcompanion.ui.theme.GlassAccentBorder
import com.shaur.aiscreenshotcompanion.ui.theme.GlassAccentDim
import com.shaur.aiscreenshotcompanion.ui.theme.GlassAccentFill
import com.shaur.aiscreenshotcompanion.ui.theme.GlassBgPrimary
import com.shaur.aiscreenshotcompanion.ui.theme.GlassBorder
import com.shaur.aiscreenshotcompanion.ui.theme.GlassFavorite
import com.shaur.aiscreenshotcompanion.ui.theme.GlassOnSurface
import com.shaur.aiscreenshotcompanion.ui.theme.GlassOnSurfaceSecondary
import com.shaur.aiscreenshotcompanion.ui.theme.GlassOnSurfaceTertiary
import com.shaur.aiscreenshotcompanion.ui.theme.GlassPane
import com.shaur.aiscreenshotcompanion.ui.theme.GlassPaneElevated
import com.shaur.aiscreenshotcompanion.ui.theme.GlassPaneInput
import com.shaur.aiscreenshotcompanion.ui.theme.GlassPaneSelected
import com.shaur.aiscreenshotcompanion.ui.theme.GlassSheetSurface
import com.shaur.aiscreenshotcompanion.ui.theme.SiftBackground
import com.shaur.aiscreenshotcompanion.util.DeleteAttempt
import com.shaur.aiscreenshotcompanion.util.MediaStoreActions
import com.shaur.aiscreenshotcompanion.util.NotificationHelper
import com.shaur.aiscreenshotcompanion.util.PermissionUtils
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.createNotificationChannel(this)
        setContent { AIScreenshotCompanionTheme { MainScreen(viewModel) } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var hasPermission by remember { mutableStateOf(PermissionUtils.hasStoragePermission(context)) }
    var isPartialPermission by remember { mutableStateOf(PermissionUtils.hasPartialPhotoPermission(context)) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    val searchQuery by viewModel.searchQuery.collectAsState()
    val screenshots by viewModel.screenshots.collectAsState()
    val allScreenshots by viewModel.allScreenshots.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    val sortOption by viewModel.sortOption.collectAsState()
    val libraryLoaded by viewModel.isLibraryLoaded.collectAsState()
    val selectedScreenshotId by viewModel.selectedScreenshotId.collectAsState()
    val selectedScreenshot by viewModel.selectedScreenshot.collectAsState()
    val selectionMode by viewModel.selectionMode.collectAsState()
    val selectedIds by viewModel.selectedIds.collectAsState()
    var headerHeightPx by remember { mutableIntStateOf(0) }
    var pendingConsent by remember { mutableStateOf<CompletableDeferred<Boolean>?>(null) }
    var pendingWritePermission by remember { mutableStateOf<CompletableDeferred<Boolean>?>(null) }
    var showBulkDeleteConfirm by remember { mutableStateOf(false) }

    val consentLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        pendingConsent?.complete(result.resultCode == android.app.Activity.RESULT_OK)
        pendingConsent = null
    }
    val writePermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        pendingWritePermission?.complete(result[android.Manifest.permission.WRITE_EXTERNAL_STORAGE] == true)
        pendingWritePermission = null
    }

    suspend fun requestConsent(sender: android.content.IntentSender): Boolean {
        val waiter = CompletableDeferred<Boolean>()
        pendingConsent = waiter
        consentLauncher.launch(IntentSenderRequest.Builder(sender).build())
        return waiter.await()
    }

    suspend fun ensureLegacyWritePermission(): Boolean {
        if (PermissionUtils.hasLegacyWritePermission(context)) return true
        val waiter = CompletableDeferred<Boolean>()
        pendingWritePermission = waiter
        writePermissionLauncher.launch(PermissionUtils.getLegacyWritePermission())
        return waiter.await()
    }

    suspend fun deleteItems(items: List<ScreenshotEntity>) {
        if (items.isEmpty()) return
        val repo = ScreenshotRepository(context)
        var deletedCount = 0
        var failedCount = 0
        val deletedItems = mutableListOf<ScreenshotEntity>()
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            val attempt = MediaStoreActions.requestDelete(context, items.map { Uri.parse(it.uri) })
            when (attempt) {
                is DeleteAttempt.Failed -> failedCount = items.size
                is DeleteAttempt.Deleted -> items.forEach { if (repo.removeAfterMediaStoreDelete(it.mediaStoreId)) { deletedCount++; deletedItems += it } }
                is DeleteAttempt.NeedsConsent -> {
                    if (requestConsent(attempt.sender)) {
                        for (item in items) {
                            if (MediaStoreActions.exists(context.contentResolver, Uri.parse(item.uri)) == false) {
                                if (repo.removeAfterMediaStoreDelete(item.mediaStoreId)) { deletedCount++; deletedItems += item }
                            } else failedCount++
                        }
                    } else failedCount = items.size
                }
            }
        } else {
            if (!ensureLegacyWritePermission()) {
                snackbar.showSnackbar("Storage permission is needed to delete screenshots on this Android version.")
                return
            }
            for (item in items) {
                val uri = Uri.parse(item.uri)
                var attempt = MediaStoreActions.deleteLegacy(context.contentResolver, uri)
                if (attempt is DeleteAttempt.NeedsConsent) {
                    if (requestConsent(attempt.sender)) attempt = MediaStoreActions.deleteLegacy(context.contentResolver, uri)
                    else attempt = DeleteAttempt.Failed("Deletion canceled.")
                }
                if (attempt is DeleteAttempt.Deleted) {
                    if (repo.removeAfterMediaStoreDelete(item.mediaStoreId)) { deletedCount++; deletedItems += item }
                } else failedCount++
            }
        }
        if (deletedCount > 0) {
            viewModel.clearSelectedIds()
            if (deletedItems.any { it.mediaStoreId == selectedScreenshotId }) viewModel.clearSelection()
            viewModel.refreshAndSync()
        }
        snackbar.showSnackbar(if (failedCount == 0) "Deleted $deletedCount screenshot${if (deletedCount == 1) "" else "s"}" else "Deleted $deletedCount; $failedCount could not be deleted")
    }

    fun refreshScreenshots(notifyNew: Boolean = false) {
        if (!PermissionUtils.hasStoragePermission(context)) return
        val repository = ScreenshotRepository(context)
        val detector = MediaStoreScreenshotDetector(context)
        CoroutineScope(Dispatchers.IO).launch {
            val currentFetched = detector.fetchScreenshots(limit = 500)
            if (notifyNew && screenshots.isNotEmpty()) currentFetched
                .filter { fetched -> screenshots.none { it.mediaStoreId == fetched.id } }
                .forEach { NotificationHelper.showScreenshotDetectedNotification(context, it) }
            repository.syncWithMediaStore()
            OcrWorker.enqueueOcrWork(context)
            val prefs = context.getSharedPreferences("screenshot_detection_prefs", Context.MODE_PRIVATE)
            if (currentFetched.isNotEmpty()) prefs.edit().putLong("last_scan_time", currentFetched.maxOf { it.dateAdded }).apply()
            ScreenshotDetectionWorker.scheduleContentUriTriggerWorker(context, forceReplace = false)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        hasPermission = PermissionUtils.hasStoragePermission(context)
        isPartialPermission = PermissionUtils.hasPartialPhotoPermission(context)
        if (hasPermission) refreshScreenshots()
    }
    LaunchedEffect(hasPermission) { if (hasPermission) refreshScreenshots() }
    DisposableEffect(hasPermission) {
        if (!hasPermission) return@DisposableEffect onDispose { }
        val observer = ScreenshotContentObserver { refreshScreenshots(notifyNew = true) }
        context.contentResolver.registerContentObserver(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, true, observer)
        onDispose { context.contentResolver.unregisterContentObserver(observer) }
    }

    val density = LocalDensity.current
    val headerHeight = with(density) { headerHeightPx.toDp() }
    val selectedItems = allScreenshots.filter { it.mediaStoreId in selectedIds }

    if (selectedScreenshotId != null) {
        DetailViewerScreen(
            screenshot = selectedScreenshot,
            onBack = viewModel::clearSelection,
            onFavoriteChange = viewModel::setFavorite,
            onDeleteRequest = { item -> scope.launch { deleteItems(listOf(item)) } },
            onRetryOcr = { id -> viewModel.retryOcr(id) }
        )
        return
    }

    /* ── Solid graphite canvas ── */
    SiftBackground(modifier) {
        if (hasPermission && screenshots.isNotEmpty()) {
            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalItemSpacing = 12.dp,
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = headerHeight + 12.dp, bottom = if (selectionMode) 112.dp else 24.dp),
                modifier = Modifier.fillMaxSize().imePadding()
            ) {
                items(screenshots, key = { it.mediaStoreId }) { screenshot ->
                    ScreenshotGridItem(
                        screenshot = screenshot,
                        selectionMode = selectionMode,
                        selected = screenshot.mediaStoreId in selectedIds,
                        modifier = Modifier.animateItem(),
                        onClick = { if (selectionMode) viewModel.toggleSelected(screenshot.mediaStoreId) else viewModel.selectScreenshot(screenshot.mediaStoreId) }
                    )
                }
            }
        } else {
            LibraryState(
                hasPermission = hasPermission,
                isPartialPermission = isPartialPermission,
                loaded = libraryLoaded,
                query = searchQuery,
                filter = selectedFilter,
                topPadding = headerHeight,
                onPermissionClick = { if (isPartialPermission) PermissionUtils.openAppSettings(context) else permissionLauncher.launch(PermissionUtils.getRequiredPermissions()) },
                onClearSearch = viewModel::clearSearchQuery
            )
        }

        LibraryHeader(
            query = searchQuery,
            selectedFilter = selectedFilter,
            sortOption = sortOption,
            selectionMode = selectionMode,
            selectionCount = selectedIds.size,
            onQueryChange = viewModel::onSearchQueryChanged,
            onClearQuery = viewModel::clearSearchQuery,
            onFilterSelected = viewModel::setFilter,
            onSortSelected = viewModel::setSort,
            onToggleSelection = viewModel::toggleSelectionMode,
            onSettingsClick = { showSettingsSheet = true },
            modifier = Modifier.align(Alignment.TopCenter).zIndex(1f).onGloballyPositioned { headerHeightPx = it.size.height }
        )

        if (selectionMode && selectedItems.isNotEmpty()) {
            BulkActionBar(
                modifier = Modifier.align(Alignment.BottomCenter).imePadding(),
                onShare = {
                    MediaStoreActions.shareImages(context, selectedItems.map { Uri.parse(it.uri) })
                        .onFailure { error -> scope.launch { snackbar.showSnackbar(error.localizedMessage ?: "Could not share screenshots") } }
                },
                onDelete = { showBulkDeleteConfirm = true },
                onFavorite = {
                    val setFavorite = selectedItems.any { !it.isFavorite }
                    viewModel.setFavorites(selectedItems.map { it.mediaStoreId }, setFavorite)
                    viewModel.clearSelectedIds()
                    scope.launch { snackbar.showSnackbar(if (setFavorite) "Added to favorites" else "Removed from favorites") }
                },
                onCopyText = {
                    val available = selectedItems.filter { it.ocrStatus == "COMPLETED" && !it.ocrText.isNullOrBlank() }
                    if (available.isEmpty()) scope.launch { snackbar.showSnackbar("No selected screenshots have OCR text yet") }
                    else {
                        val combined = available.joinToString("\n\n──────────\n\n") { "${it.fileName}\n\n${it.ocrText.orEmpty()}" }
                        clipboard.setText(AnnotatedString(combined))
                        viewModel.clearSelectedIds()
                        scope.launch { snackbar.showSnackbar("Copied text from ${available.size} screenshot${if (available.size == 1) "" else "s"}") }
                    }
                }
            )
        }

        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).imePadding().padding(bottom = if (selectionMode) 80.dp else 8.dp))

        if (showSettingsSheet) {
            ModalBottomSheet(
                onDismissRequest = { showSettingsSheet = false },
                sheetState = rememberModalBottomSheetState(),
                containerColor = GlassSheetSurface
            ) {
                SettingsSheet(hasPermission, isPartialPermission) {
                    if (isPartialPermission || hasPermission) PermissionUtils.openAppSettings(context)
                    else permissionLauncher.launch(PermissionUtils.getRequiredPermissions())
                }
            }
        }

        if (showBulkDeleteConfirm) {
            AlertDialog(
                onDismissRequest = { showBulkDeleteConfirm = false },
                containerColor = GlassSheetSurface,
                title = { Text("Delete ${selectedItems.size} screenshots?", color = GlassOnSurface) },
                text = { Text("The selected images will be removed from your device. Android may ask you to confirm the deletion.", color = GlassOnSurfaceSecondary) },
                confirmButton = { TextButton(onClick = { showBulkDeleteConfirm = false; scope.launch { deleteItems(selectedItems) } }) { Text("Delete") } },
                dismissButton = { TextButton(onClick = { showBulkDeleteConfirm = false }) { Text("Cancel") } }
            )
        }
    }
}

/* ════════════════════════════════════════════════════════
 *  Library header with search and filters
 * ════════════════════════════════════════════════════════ */
@Composable
private fun LibraryHeader(
    query: String,
    selectedFilter: FilterOption,
    sortOption: SortOption,
    selectionMode: Boolean,
    selectionCount: Int,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onFilterSelected: (FilterOption) -> Unit,
    onSortSelected: (SortOption) -> Unit,
    onToggleSelection: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSortMenu by remember { mutableStateOf(false) }
    val searchInteractions = remember { MutableInteractionSource() }
    val searchFocused by searchInteractions.collectIsFocusedAsState()
    val searchSurface by animateColorAsState(
        targetValue = if (searchFocused) GlassPaneSelected else GlassPaneInput,
        animationSpec = tween(160),
        label = "searchSurface"
    )
    val searchIconColor by animateColorAsState(
        targetValue = if (searchFocused) GlassAccent else GlassOnSurfaceSecondary,
        animationSpec = tween(160),
        label = "searchIcon"
    )
    val searchRadius by animateDpAsState(
        targetValue = if (searchFocused) 12.dp else 10.dp,
        animationSpec = tween(160),
        label = "searchRadius"
    )

    Surface(
        modifier.fillMaxWidth(),
        color = GlassPane,
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Column(Modifier.statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp)) {

            /* ── Title row ── */
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(GlassAccentFill)
                        .border(1.dp, GlassAccentBorder, RoundedCornerShape(10.dp)),
                    Alignment.Center
                ) {
                    Text(
                        "S",
                        color = GlassAccent,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    if (selectionMode) "$selectionCount selected" else "Sift",
                    style = MaterialTheme.typography.titleLarge,
                    color = GlassOnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.weight(1f))

                /* Sort dropdown */
                Box {
                    TextButton(onClick = { showSortMenu = true }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Outlined.Sort, null, tint = GlassOnSurfaceSecondary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (sortOption == SortOption.NEWEST) "Newest" else "Oldest", color = GlassOnSurfaceSecondary)
                        }
                    }
                    DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                        DropdownMenuItem(text = { Text("Newest first") }, onClick = { showSortMenu = false; onSortSelected(SortOption.NEWEST) })
                        DropdownMenuItem(text = { Text("Oldest first") }, onClick = { showSortMenu = false; onSortSelected(SortOption.OLDEST) })
                    }
                }

                TextButton(onClick = onToggleSelection) {
                    Text(
                        if (selectionMode) "Done" else "Select",
                        color = GlassAccent
                    )
                }
                if (!selectionMode) {
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Outlined.Settings, "Settings", tint = GlassOnSurfaceSecondary, modifier = Modifier.size(21.dp))
                    }
                }
            }

            /* ── Search field ── */
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                placeholder = { Text("Search screenshots", color = GlassOnSurfaceTertiary) },
                leadingIcon = { Icon(Icons.Outlined.Search, null, tint = searchIconColor, modifier = Modifier.size(20.dp)) },
                trailingIcon = if (query.isNotEmpty()) {
                    { IconButton(onClick = onClearQuery) { Icon(Icons.Outlined.Clear, "Clear search", tint = GlassOnSurfaceSecondary, modifier = Modifier.size(20.dp)) } }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(searchRadius),
                interactionSource = searchInteractions,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = searchSurface,
                    unfocusedContainerColor = searchSurface,
                    focusedBorderColor = GlassAccent,
                    unfocusedBorderColor = GlassBorder,
                    focusedTextColor = GlassOnSurface,
                    unfocusedTextColor = GlassOnSurface,
                    cursorColor = GlassAccent
                )
            )

            Spacer(Modifier.height(4.dp))

            /* ── Filter chips ── */
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                lazyRowItems(
                    listOf(
                        FilterOption.ALL to "All",
                        FilterOption.TODAY to "Today",
                        FilterOption.THIS_WEEK to "This week",
                        FilterOption.FAVORITES to "Favorites"
                    )
                ) { (filter, label) ->
                    val selected = selectedFilter == filter
                    val chipBackground by animateColorAsState(
                        targetValue = if (selected) GlassAccent else GlassPane,
                        animationSpec = tween(160),
                        label = "filterBackground"
                    )
                    val chipLabel by animateColorAsState(
                        targetValue = if (selected) GlassBgPrimary else GlassOnSurface,
                        animationSpec = tween(160),
                        label = "filterLabel"
                    )
                    FilterChip(
                        selected,
                        { onFilterSelected(filter) },
                        label = {
                            Text(
                                label,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = chipBackground,
                            selectedLabelColor = chipLabel,
                            containerColor = chipBackground,
                            labelColor = chipLabel
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            true,
                            selected,
                            GlassBorder
                        )
                    )
                }
            }

        }
    }
}

/* ════════════════════════════════════════════════════════
 *  Empty / permission / loading states
 * ════════════════════════════════════════════════════════ */
@Composable
private fun LibraryState(
    hasPermission: Boolean,
    isPartialPermission: Boolean,
    loaded: Boolean,
    query: String,
    filter: FilterOption,
    topPadding: androidx.compose.ui.unit.Dp,
    onPermissionClick: () -> Unit,
    onClearSearch: () -> Unit
) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(top = topPadding, start = 24.dp, end = 24.dp, bottom = 24.dp),
        Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = GlassPane),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, GlassBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (hasPermission && !loaded) {
                    CircularProgressIndicator(Modifier.size(24.dp), color = GlassAccentDim, strokeWidth = 2.dp)
                    Spacer(Modifier.height(16.dp))
                    Text("Loading your library", style = MaterialTheme.typography.titleMedium, color = GlassOnSurface)
                    Spacer(Modifier.height(4.dp))
                    Text("Your screenshots will appear here.", style = MaterialTheme.typography.bodyMedium, color = GlassOnSurfaceSecondary, textAlign = TextAlign.Center)
                } else {
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GlassAccentFill)
                            .border(1.dp, GlassAccentBorder, RoundedCornerShape(12.dp)),
                        Alignment.Center
                    ) {
                        Icon(Icons.Outlined.ImageSearch, null, tint = GlassAccent, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.height(16.dp))
                    val title = when {
                        !hasPermission && isPartialPermission -> "More access needed"
                        !hasPermission -> "Let Sift find your screenshots"
                        query.isNotBlank() -> "No matching screenshots"
                        filter == FilterOption.FAVORITES -> "No favorites yet"
                        filter == FilterOption.TODAY -> "No screenshots from today"
                        filter == FilterOption.THIS_WEEK -> "No screenshots from this week"
                        else -> "Your screenshot library is empty"
                    }
                    val body = when {
                        !hasPermission && isPartialPermission -> "Allow access to all photos so Sift can index screenshots on this device."
                        !hasPermission -> "Sift indexes screenshots locally to make them searchable."
                        query.isNotBlank() -> "Try another keyword, or clear your search."
                        filter == FilterOption.FAVORITES -> "Mark a screenshot as a favorite and it will be easy to find here."
                        filter == FilterOption.TODAY || filter == FilterOption.THIS_WEEK -> "Try All to browse your full screenshot library."
                        else -> "Take a screenshot anywhere on your device and it will appear here."
                    }
                    Text(title, style = MaterialTheme.typography.titleLarge, color = GlassOnSurface, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(8.dp))
                    Text(body, style = MaterialTheme.typography.bodyMedium, color = GlassOnSurfaceSecondary, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    if (!hasPermission) Button(onClick = onPermissionClick) { Text(if (isPartialPermission) "Open app settings" else "Allow photo access") }
                    if (hasPermission && query.isNotBlank()) TextButton(onClick = onClearSearch) { Text("Clear search") }
                }
            }
        }
    }
}

/* ════════════════════════════════════════════════════════
 *  Settings bottom sheet
 * ════════════════════════════════════════════════════════ */
@Composable
private fun SettingsSheet(hasPermission: Boolean, isPartialPermission: Boolean, onManagePermissions: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 32.dp)) {
        Text("Settings", style = MaterialTheme.typography.titleLarge, color = GlassOnSurface)
        Spacer(Modifier.height(16.dp))
        Text("Photo access", style = MaterialTheme.typography.titleMedium, color = GlassOnSurface)
        Spacer(Modifier.height(4.dp))
        Text(
            when {
                hasPermission -> "Sift can index screenshots stored on this device."
                isPartialPermission -> "Limited photo access is enabled."
                else -> "Photo access has not been granted."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = GlassOnSurfaceSecondary
        )
        Spacer(Modifier.height(12.dp))
        TextButton(onClick = onManagePermissions) { Text(if (hasPermission || isPartialPermission) "Manage permissions" else "Grant access") }
        Spacer(Modifier.height(16.dp))
        Text(
            "Sift keeps OCR processing on your device.",
            style = MaterialTheme.typography.labelMedium,
            color = GlassOnSurfaceTertiary
        )
    }
}

/* ════════════════════════════════════════════════════════
 *  Bulk-action bar
 * ════════════════════════════════════════════════════════ */
@Composable
private fun BulkActionBar(
    modifier: Modifier = Modifier,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    onFavorite: () -> Unit,
    onCopyText: () -> Unit
) {
    Surface(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        shape = RoundedCornerShape(16.dp),
        color = GlassPaneElevated,
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onShare) { Icon(Icons.Outlined.Share, null, tint = GlassOnSurface); Spacer(Modifier.width(4.dp)); Text("Share", color = GlassOnSurface) }
            TextButton(onClick = onDelete) { Icon(Icons.Outlined.DeleteOutline, null, tint = GlassOnSurface); Spacer(Modifier.width(4.dp)); Text("Delete", color = GlassOnSurface) }
            TextButton(onClick = onFavorite) { Icon(Icons.Outlined.FavoriteBorder, null, tint = GlassFavorite); Spacer(Modifier.width(4.dp)); Text("Favorite", color = GlassOnSurface) }
            TextButton(onClick = onCopyText) { Icon(Icons.Outlined.ContentCopy, null, tint = GlassOnSurface); Spacer(Modifier.width(4.dp)); Text("Copy OCR", color = GlassOnSurface) }
        }
    }
}

/* ════════════════════════════════════════════════════════
 *  Screenshot grid item
 * ════════════════════════════════════════════════════════ */
@Composable
fun ScreenshotGridItem(
    screenshot: ScreenshotEntity,
    selectionMode: Boolean = false,
    selected: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("MMM d", Locale.getDefault()) }
    val timeFormat = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
    val date = remember(screenshot.dateAdded) { Date(screenshot.dateAdded * 1000L) }
    val imageAspect = remember(screenshot.width, screenshot.height) {
        if (screenshot.width > 0 && screenshot.height > 0)
            (screenshot.width.toFloat() / screenshot.height).coerceIn(.58f, 1.25f)
        else .75f
    }

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = tween(110),
        label = "cardPress"
    )

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().graphicsLayer {
            scaleX = pressScale
            scaleY = pressScale
        },
        interactionSource = interactionSource,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = GlassPane),
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) GlassAccent else GlassBorder
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp, pressedElevation = 0.dp)
    ) {
        Column {
            /* ── Image well ── */
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(imageAspect)
                    .heightIn(max = 260.dp)
                    .background(GlassBgPrimary),
                Alignment.Center
            ) {
                SubcomposeAsyncImage(
                    model = Uri.parse(screenshot.uri),
                    contentDescription = "${screenshot.fileName}, ${dateFormat.format(date)}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                    loading = {
                        CircularProgressIndicator(
                            Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                            color = GlassAccentDim
                        )
                    },
                    error = {
                        Text(
                            "Image unavailable",
                            style = MaterialTheme.typography.labelSmall,
                            color = GlassOnSurfaceTertiary
                        )
                    }
                )

                /* Favorite badge */
                if (screenshot.isFavorite) {
                    Icon(
                        Icons.Outlined.FavoriteBorder,
                        "Favorite",
                        tint = GlassFavorite,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(19.dp)
                    )
                }

                /* Selection checkbox */
                if (selectionMode) {
                    Box(
                        Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(if (selected) GlassAccent else GlassPane)
                            .border(1.dp, if (selected) GlassAccent else GlassBorder, CircleShape),
                        Alignment.Center
                    ) {
                        if (selected) Icon(
                            Icons.Outlined.Check,
                            "Selected",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            /* ── Metadata ── */
            Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp)) {
                Text(
                    screenshot.fileName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = GlassOnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.MiddleEllipsis
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        dateFormat.format(date),
                        style = MaterialTheme.typography.labelMedium,
                        color = GlassOnSurfaceSecondary,
                        maxLines = 1
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        timeFormat.format(date),
                        style = MaterialTheme.typography.labelSmall,
                        color = GlassOnSurfaceTertiary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (screenshot.ocrStatus == "COMPLETED") {
                        Box(
                            Modifier
                                .padding(start = 6.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(GlassAccentFill)
                                .border(1.dp, GlassAccentBorder, RoundedCornerShape(5.dp))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(
                                "OCR",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 12.sp),
                                fontWeight = FontWeight.Medium,
                                color = GlassAccent
                            )
                        }
                    }
                }
            }
        }
    }
}
