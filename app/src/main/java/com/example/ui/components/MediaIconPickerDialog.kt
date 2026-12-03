package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.ImageStorageHelper
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.TaskIconShape
import com.example.ui.localization.AppStrings
import com.example.ui.theme.LocalPulseExtended
import kotlinx.coroutines.launch

@Composable
fun MediaIconPickerDialog(
  currentKey: String?,
  language: AppLanguage,
  strings: AppStrings,
  iconShape: TaskIconShape = TaskIconShape.CIRCLE,
  allowReset: Boolean = true,
  onSelectKey: (String?) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val colors = MaterialTheme.colorScheme
  val extended = LocalPulseExtended.current
  val previewClipShape = resolveTaskIconShape(iconShape)

  var selectedTab by remember { mutableIntStateOf(0) }
  var openedFolderId by remember { mutableStateOf<String?>(null) }
  var selectedAllCategory by remember { mutableStateOf<MediaCategory?>(null) }
  var searchQuery by remember { mutableStateOf("") }

  val galleryPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        scope.launch {
          val copiedPath = ImageStorageHelper.copyPickedImageToAppStorage(context, uri)
          if (copiedPath != null) {
            onSelectKey(copiedPath)
          }
        }
      }
    }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = extended.cardShape,
      color = colors.surface,
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, extended.subtleBorder, extended.cardShape),
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Header row with preview circle and close button
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
          ) {
            TaskCircleAvatar(
              imagePath = currentKey,
              fallbackIcon = extended.workoutIcon,
              contentDescription = strings.mediaPickerTitle,
              onClick = {},
              size = 44.dp,
              iconShape = iconShape,
              testTag = "media_picker_current_preview",
            )
            Text(
              text = strings.mediaPickerTitle,
              style = MaterialTheme.typography.titleMedium,
              color = colors.onSurface,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape)
              .background(colors.surfaceVariant)
              .testTag("media_picker_close_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = strings.cancelLabel,
              tint = colors.onSurface,
              modifier = Modifier.size(18.dp),
            )
          }
        }

        // Men-only gym badge
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.primary.copy(alpha = 0.14f))
            .border(1.dp, colors.primary.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = strings.menOnlyBadge,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = colors.primary,
            textAlign = TextAlign.Center,
          )
        }

        // Device gallery button + Reset default button
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier
              .weight(1f)
              .defaultMinSize(minHeight = 46.dp)
              .clip(extended.tileShape)
              .background(colors.primary)
              .clickable {
                galleryPicker.launch(
                  PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
              }
              .padding(horizontal = 12.dp, vertical = 10.dp)
              .testTag("media_picker_gallery_button"),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.PhotoLibrary,
              contentDescription = null,
              tint = colors.onPrimary,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = strings.pickFromDeviceLabel,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = colors.onPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          if (allowReset && !currentKey.isNullOrBlank()) {
            Box(
              modifier = Modifier
                .defaultMinSize(minWidth = 46.dp, minHeight = 46.dp)
                .clip(extended.tileShape)
                .background(colors.surfaceVariant)
                .clickable { onSelectKey(null) }
                .padding(horizontal = 10.dp)
                .testTag("media_picker_reset_button"),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = strings.removeImageLabel,
                tint = colors.error,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }

        // Main Picker Tabs: Exercise Folders (6) | All Images (115)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          val tabs = listOf(strings.mediaTabPixar, strings.mediaTabBadges)
          tabs.forEachIndexed { idx, label ->
            val active = selectedTab == idx
            Box(
              modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (active) colors.primary.copy(alpha = 0.18f) else colors.surfaceVariant)
                .border(
                  width = if (active) 1.5.dp else 1.dp,
                  color = if (active) colors.primary else Color.Transparent,
                  shape = RoundedCornerShape(12.dp),
                )
                .clickable {
                  selectedTab = idx
                  searchQuery = ""
                  if (idx != 0) openedFolderId = null
                }
                .padding(horizontal = 8.dp, vertical = 8.dp)
                .testTag("media_tab_$idx"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                color = if (active) colors.primary else colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        if (selectedTab == 0) {
          val openedFolder = PixarMediaCatalog.findFolder(openedFolderId)
          if (openedFolder == null) {
            // 6 Men-Only Folders across varied gym & lifestyle backgrounds
            LazyVerticalGrid(
              columns = GridCells.Fixed(2),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 390.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              contentPadding = PaddingValues(vertical = 4.dp),
            ) {
              items(PixarMediaCatalog.folders, key = { it.id }) { folder ->
                Column(
                  modifier = Modifier
                    .clip(extended.tileShape)
                    .background(colors.surfaceVariant)
                    .border(
                      width = 1.dp,
                      color = colors.primary.copy(alpha = 0.35f),
                      shape = extended.tileShape,
                    )
                    .clickable {
                      searchQuery = ""
                      openedFolderId = folder.id
                    }
                    .padding(10.dp)
                    .testTag("pixar_folder_${folder.id}"),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Image(
                    painter = painterResource(id = folder.coverDrawableRes),
                    contentDescription = if (language == AppLanguage.AR) folder.titleAr else folder.titleEn,
                    modifier = Modifier
                      .size(72.dp)
                      .clip(previewClipShape)
                      .border(1.5.dp, colors.primary.copy(alpha = 0.65f), previewClipShape),
                    contentScale = ContentScale.Crop,
                  )
                  Text(
                    text = if (language == AppLanguage.AR) folder.titleAr else folder.titleEn,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(8.dp))
                      .background(colors.primary.copy(alpha = 0.16f))
                      .padding(horizontal = 8.dp, vertical = 2.dp),
                  ) {
                    Text(
                      text = "${folder.items.size} ${strings.iconsCountUnit}",
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color = colors.primary,
                    )
                  }
                }
              }
            }
          } else {
            // Inside selected Folder: Back button + Search + Grid of Real Pixar Character Exercise Photos
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Row(
                  modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceVariant)
                    .clickable {
                      openedFolderId = null
                      searchQuery = ""
                    }
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .testTag("folder_back_button"),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = strings.backToFoldersLabel,
                    tint = colors.primary,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = strings.backToFoldersLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary,
                  )
                }
                Text(
                  text =
                    "${if (language == AppLanguage.AR) openedFolder.titleAr else openedFolder.titleEn} (${openedFolder.items.size})",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = colors.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }

              OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchIconsHint, style = MaterialTheme.typography.bodySmall) },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = extended.mutedText,
                    modifier = Modifier.size(18.dp),
                  )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("folder_search_input"),
              )

              val filteredImages =
                remember(openedFolder.id, searchQuery, language) {
                  val q = searchQuery.trim().lowercase()
                  if (q.isEmpty()) {
                    openedFolder.items
                  } else {
                    openedFolder.items.filter {
                      it.titleEn.lowercase().contains(q) || it.titleAr.lowercase().contains(q)
                    }
                  }
                }

              PixarImageGrid(
                items = filteredImages,
                currentKey = currentKey,
                language = language,
                iconShape = iconShape,
                onSelectKey = onSelectKey,
                maxHeightDp = 310,
              )
            }
          }
        } else {
          // Tab 1: Browse & Filter All 45 Men-Only Varied Background Images
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              val filters =
                listOf(
                  null to strings.filterAllLabel,
                  MediaCategory.CHEST to strings.filterChestLabel,
                  MediaCategory.ARMS_SHOULDERS to (if (language == AppLanguage.AR) "ذراع وكتف" else "Arms & Shoulders"),
                  MediaCategory.BACK to strings.filterBackLabel,
                  MediaCategory.LEGS to strings.filterLegsLabel,
                  MediaCategory.CARDIO to strings.filterCardioLabel,
                  MediaCategory.ABS_CORE to (if (language == AppLanguage.AR) "معدة ولياقة" else "Abs & Core"),
                  MediaCategory.CREATINE_NUTRITION to strings.filterCreatineLabel,
                )
              filters.forEach { (cat, label) ->
                val active = selectedAllCategory == cat
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (active) colors.primary else colors.surfaceVariant)
                    .clickable { selectedAllCategory = cat }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("filter_${cat?.name?.lowercase() ?: "all"}"),
                ) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (active) colors.onPrimary else colors.onSurface,
                  )
                }
              }
            }

            OutlinedTextField(
              value = searchQuery,
              onValueChange = { searchQuery = it },
              placeholder = { Text(strings.searchIconsHint, style = MaterialTheme.typography.bodySmall) },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Rounded.Search,
                  contentDescription = null,
                  tint = extended.mutedText,
                  modifier = Modifier.size(18.dp),
                )
              },
              singleLine = true,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("all_images_search_input"),
            )

            val filteredAll =
              remember(selectedAllCategory, searchQuery, language) {
                val q = searchQuery.trim().lowercase()
                PixarMediaCatalog.allPixarImages.filter { item ->
                  val matchesCat = selectedAllCategory == null || item.category == selectedAllCategory
                  val matchesSearch =
                    q.isEmpty() ||
                      item.titleEn.lowercase().contains(q) ||
                      item.titleAr.lowercase().contains(q)
                  matchesCat && matchesSearch
                }
              }

            PixarImageGrid(
              items = filteredAll,
              currentKey = currentKey,
              language = language,
              iconShape = iconShape,
              onSelectKey = onSelectKey,
              maxHeightDp = 300,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PixarImageGrid(
  items: List<PixarPresetItem>,
  currentKey: String?,
  language: AppLanguage,
  iconShape: TaskIconShape,
  onSelectKey: (String?) -> Unit,
  maxHeightDp: Int,
) {
  val colors = MaterialTheme.colorScheme
  val itemClipShape = resolveTaskIconShape(iconShape)
  LazyVerticalGrid(
    columns = GridCells.Fixed(3),
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(max = maxHeightDp.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    contentPadding = PaddingValues(vertical = 4.dp),
  ) {
    items(items, key = { it.key }) { item ->
      val isSelected = currentKey == item.key
      Column(
        modifier = Modifier
          .clip(RoundedCornerShape(14.dp))
          .background(if (isSelected) colors.primary.copy(alpha = 0.16f) else colors.surfaceVariant)
          .border(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) colors.primary else Color.Transparent,
            shape = RoundedCornerShape(14.dp),
          )
          .clickable { onSelectKey(item.key) }
          .padding(8.dp)
          .testTag("pick_${item.key}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Box(contentAlignment = Alignment.TopEnd) {
          Image(
            painter = painterResource(id = item.drawableRes),
            contentDescription = if (language == AppLanguage.AR) item.titleAr else item.titleEn,
            modifier = Modifier
              .size(62.dp)
              .clip(itemClipShape)
              .border(1.5.dp, colors.primary.copy(alpha = 0.55f), itemClipShape),
            contentScale = ContentScale.Crop,
          )
          if (isSelected) {
            Box(
              modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(colors.primary),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = colors.onPrimary,
                modifier = Modifier.size(12.dp),
              )
            }
          }
        }
        Text(
          text = if (language == AppLanguage.AR) item.titleAr else item.titleEn,
          style = MaterialTheme.typography.labelSmall,
          color = colors.onSurface,
          textAlign = TextAlign.Center,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
