package com.motionssalt.saltyui.scaffold

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.motionssalt.saltygraphics.uikit.controls.SaltySearchField
import com.motionssalt.saltygraphics.uikit.controls.SaltySegmentedChips
import com.motionssalt.saltygraphics.uikit.controls.SaltyTextField
import com.motionssalt.saltygraphics.uikit.controls.SegmentChipItem
import com.motionssalt.saltygraphics.uikit.structure.SaltyAdaptiveGrid
import com.motionssalt.saltygraphics.uikit.structure.SaltyBox
import com.motionssalt.saltygraphics.uikit.structure.SaltyButton
import com.motionssalt.saltygraphics.uikit.structure.SaltyCard
import com.motionssalt.saltygraphics.uikit.structure.SaltyColumn
import com.motionssalt.saltygraphics.uikit.structure.SaltyEmptyState
import com.motionssalt.saltygraphics.uikit.structure.SaltyInlineConfirm
import com.motionssalt.saltygraphics.uikit.structure.SaltyJustify
import com.motionssalt.saltygraphics.uikit.structure.SaltyLazyColumn
import com.motionssalt.saltygraphics.uikit.structure.SaltyLoadingSkeleton
import com.motionssalt.saltygraphics.uikit.structure.SaltyOutlinedButton
import com.motionssalt.saltygraphics.uikit.structure.SaltyProjectCard
import com.motionssalt.saltygraphics.uikit.structure.SaltyRow
import com.motionssalt.saltygraphics.uikit.structure.SaltyScreenScaffold
import com.motionssalt.saltygraphics.uikit.structure.SaltySectionCard
import com.motionssalt.saltygraphics.uikit.structure.SaltySpace
import com.motionssalt.saltygraphics.uikit.structure.SaltyText
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextStyle
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextTone
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextWeight
import com.motionssalt.saltygraphics.uikit.structure.SaltyTopBarAction
import com.motionssalt.saltygraphics.uikit.structure.saltyFillMaxSize
import com.motionssalt.saltygraphics.uikit.structure.saltyFillMaxWidth
import com.motionssalt.saltygraphics.uikit.structure.saltyGridItems
import com.motionssalt.saltygraphics.uikit.structure.saltyListItems
import com.motionssalt.saltygraphics.uikit.structure.saltyPadding
import com.motionssalt.saltygraphics.uikit.tokens.SaltyIcons

data class SaltyHomeItem(
    val id: String,
    val name: String,
    val width: Int,
    val height: Int,
    val subtitle: String,
    val thumbnail: Bitmap? = null
)

data class SaltySortOption(val id: String, val label: String)

/**
 * Domain-free Home screen shell (DS row 42): search, sort, storage readout, grid/list toggle,
 * tap-to-open, long-press multi-select, inline rename with validation, and inline delete confirm
 * (zero dialogs or popups).
 */
@Composable
fun SaltyHomeShell(
    title: String,
    items: List<SaltyHomeItem>,
    selectedIds: Set<String>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    sortOptions: List<SaltySortOption>,
    selectedSortId: String,
    onSortSelect: (String) -> Unit,
    storageSummary: String,
    onSelectionChange: (Set<String>) -> Unit,
    onOpenItem: (String) -> Unit,
    onNewItem: () -> Unit,
    onDuplicateItem: (String) -> Unit,
    onRenameItem: (String, String) -> Unit,
    onDeleteItems: (Set<String>) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    validateName: (String) -> String? = { if (it.isBlank()) "Name is empty" else null },
    isLoading: Boolean = false,
    isGrid: Boolean = true,
    onToggleViewMode: (() -> Unit)? = null,
    emptyMessage: String = "No projects yet. Tap + to create a project.",
    newActionLabel: String = "New Project"
) {
    val isSelectionMode = selectedIds.isNotEmpty()
    var confirmingDelete by remember(selectedIds) { mutableStateOf(false) }
    var renamingId by remember(selectedIds) { mutableStateOf<String?>(null) }
    var renameText by remember { mutableStateOf("") }

    val topActions = buildList {
        if (isSelectionMode) {
            if (selectedIds.size == 1) {
                add(
                    SaltyTopBarAction(
                        icon = SaltyIcons.Edit,
                        contentDescription = "Rename"
                    ) {
                        val id = selectedIds.first()
                        val item = items.firstOrNull { it.id == id }
                        if (item != null) {
                            renamingId = id
                            renameText = item.name
                            confirmingDelete = false
                        }
                    }
                )
                add(
                    SaltyTopBarAction(
                        icon = SaltyIcons.ContentCopy,
                        contentDescription = "Duplicate"
                    ) {
                        onDuplicateItem(selectedIds.first())
                        onSelectionChange(emptySet())
                    }
                )
            }
            add(
                SaltyTopBarAction(
                    icon = SaltyIcons.Delete,
                    contentDescription = "Delete",
                    tone = SaltyTextTone.ERROR
                ) {
                    renamingId = null
                    confirmingDelete = true
                }
            )
            add(
                SaltyTopBarAction(
                    icon = SaltyIcons.Close,
                    contentDescription = "Clear Selection"
                ) {
                    confirmingDelete = false
                    renamingId = null
                    onSelectionChange(emptySet())
                }
            )
        } else {
            if (onToggleViewMode != null) {
                add(
                    SaltyTopBarAction(
                        icon = if (isGrid) SaltyIcons.Sort else SaltyIcons.GridView,
                        contentDescription = if (isGrid) "List view" else "Grid view",
                        tone = SaltyTextTone.SECONDARY,
                        onClick = onToggleViewMode
                    )
                )
            }
            add(
                SaltyTopBarAction(
                    icon = SaltyIcons.Settings,
                    contentDescription = "Settings",
                    tone = SaltyTextTone.SECONDARY,
                    onClick = onOpenSettings
                )
            )
        }
    }

    SaltyScreenScaffold(
        title = if (isSelectionMode) "${selectedIds.size} Selected" else title,
        modifier = modifier.testTag("home_shell"),
        accentTitle = !isSelectionMode,
        actions = topActions,
        fabIcon = if (isSelectionMode) null else SaltyIcons.Add,
        fabContentDescription = newActionLabel,
        onFabClick = if (isSelectionMode) null else onNewItem
    ) { innerPadding ->
        SaltyColumn(
            modifier = Modifier
                .saltyFillMaxSize()
                .saltyPadding(innerPadding)
                .saltyPadding(horizontal = SaltySpace.LG, vertical = SaltySpace.SM),
            spacing = SaltySpace.MD
        ) {
            if (confirmingDelete && isSelectionMode) {
                SaltyInlineConfirm(
                    message = "Delete ${selectedIds.size} selected project(s)?",
                    confirmLabel = "Confirm Delete",
                    destructive = true,
                    modifier = Modifier.testTag("home_delete_confirm"),
                    onConfirm = {
                        onDeleteItems(selectedIds)
                        confirmingDelete = false
                        onSelectionChange(emptySet())
                    },
                    onCancel = { confirmingDelete = false }
                )
            }

            val targetRenameId = renamingId
            if (targetRenameId != null) {
                val renameError = validateName(renameText)
                SaltySectionCard(title = "Rename Project", modifier = Modifier.testTag("home_rename_panel")) {
                    SaltyTextField(
                        value = renameText,
                        onValueChange = { renameText = it },
                        label = "Project name",
                        isError = renameError != null,
                        modifier = Modifier.testTag("home_rename_field")
                    )
                    if (renameError != null) {
                        SaltyText(
                            text = renameError,
                            style = SaltyTextStyle.BODY_SMALL,
                            tone = SaltyTextTone.ERROR,
                            modifier = Modifier.testTag("home_rename_error")
                        )
                    }
                    SaltyRow(
                        modifier = Modifier.saltyFillMaxWidth(),
                        spacing = SaltySpace.SM,
                        justify = SaltyJustify.END
                    ) {
                        SaltyOutlinedButton(text = "Cancel", onClick = { renamingId = null })
                        SaltyButton(
                            text = "Save",
                            enabled = renameError == null,
                            modifier = Modifier.testTag("home_rename_save"),
                            onClick = {
                                onRenameItem(targetRenameId, renameText.trim())
                                renamingId = null
                                onSelectionChange(emptySet())
                            }
                        )
                    }
                }
            }

            SaltySearchField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = "Search projects",
                modifier = Modifier.testTag("home_search")
            )

            if (sortOptions.isNotEmpty()) {
                SaltySegmentedChips(
                    selected = selectedSortId,
                    options = sortOptions.map { SegmentChipItem(it.id, it.label) },
                    onSelect = onSortSelect,
                    modifier = Modifier.testTag("home_sort")
                )
            }

            SaltyText(
                text = storageSummary,
                style = SaltyTextStyle.LABEL_SMALL,
                tone = SaltyTextTone.SECONDARY,
                modifier = Modifier.testTag("home_storage_line")
            )

            if (isLoading) {
                SaltyLoadingSkeleton(columns = if (isGrid) 2 else 1, count = 4, animated = false)
            } else if (items.isEmpty()) {
                SaltyBox(
                    modifier = Modifier.weight(1f).saltyFillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    SaltyEmptyState(
                        message = if (searchQuery.isBlank()) emptyMessage else "No matching projects.",
                        icon = SaltyIcons.Movie,
                        actionText = if (searchQuery.isBlank()) newActionLabel else null,
                        onAction = if (searchQuery.isBlank()) onNewItem else null
                    )
                }
            } else if (isGrid) {
                SaltyAdaptiveGrid(
                    modifier = Modifier.weight(1f).saltyFillMaxWidth().testTag("home_grid"),
                    spacing = SaltySpace.MD
                ) {
                    saltyGridItems(items, key = { it.id }) { item ->
                        val selected = item.id in selectedIds
                        SaltyProjectCard(
                            name = item.name,
                            width = item.width,
                            height = item.height,
                            layerCount = 0,
                            subtitle = item.subtitle,
                            thumbnailBitmap = item.thumbnail,
                            isSelected = selected,
                            isSelectionMode = isSelectionMode,
                            modifier = Modifier.testTag("home_item_${item.id}"),
                            onClick = {
                                if (isSelectionMode) {
                                    onSelectionChange(if (selected) selectedIds - item.id else selectedIds + item.id)
                                } else {
                                    onOpenItem(item.id)
                                }
                            },
                            onLongClick = {
                                onSelectionChange(if (selected) selectedIds - item.id else selectedIds + item.id)
                            }
                        )
                    }
                }
            } else {
                SaltyLazyColumn(
                    modifier = Modifier.weight(1f).saltyFillMaxWidth().testTag("home_list"),
                    spacing = SaltySpace.SM
                ) {
                    saltyListItems(items, key = { it.id }) { item ->
                        val selected = item.id in selectedIds
                        SaltyCard(
                            isSelected = selected,
                            padding = SaltySpace.MD,
                            spacing = SaltySpace.XXS,
                            modifier = Modifier.testTag("home_item_${item.id}"),
                            onClick = {
                                if (isSelectionMode) {
                                    onSelectionChange(if (selected) selectedIds - item.id else selectedIds + item.id)
                                } else {
                                    onOpenItem(item.id)
                                }
                            },
                            onLongClick = {
                                onSelectionChange(if (selected) selectedIds - item.id else selectedIds + item.id)
                            }
                        ) {
                            SaltyRow(modifier = Modifier.saltyFillMaxWidth(), justify = SaltyJustify.SPACE_BETWEEN) {
                                SaltyText(
                                    text = item.name,
                                    style = SaltyTextStyle.TITLE_MEDIUM,
                                    weight = SaltyTextWeight.MEDIUM,
                                    maxLines = 1,
                                    ellipsis = true
                                )
                                SaltyText("${item.width}x${item.height}", style = SaltyTextStyle.LABEL_SMALL, tone = SaltyTextTone.SECONDARY)
                            }
                            SaltyText(item.subtitle, style = SaltyTextStyle.BODY_SMALL, tone = SaltyTextTone.SECONDARY)
                        }
                    }
                }
            }
        }
    }
}
