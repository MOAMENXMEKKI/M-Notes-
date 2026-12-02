package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.ThemeStylePreset
import com.example.ui.localization.displayName
import com.example.ui.theme.CairoFamily
import com.example.ui.theme.GlacierBg
import com.example.ui.theme.GlacierError
import com.example.ui.theme.GlacierMuted
import com.example.ui.theme.GlacierPrimary
import com.example.ui.theme.GlacierSecondary
import com.example.ui.theme.GlacierSurface
import com.example.ui.theme.GlacierText
import com.example.ui.theme.JadeBg
import com.example.ui.theme.JadeError
import com.example.ui.theme.JadeMuted
import com.example.ui.theme.JadePrimary
import com.example.ui.theme.JadeSecondary
import com.example.ui.theme.JadeSurface
import com.example.ui.theme.JadeText
import com.example.ui.theme.NordicBg
import com.example.ui.theme.NordicError
import com.example.ui.theme.NordicMuted
import com.example.ui.theme.NordicPrimary
import com.example.ui.theme.NordicSecondary
import com.example.ui.theme.NordicSurface
import com.example.ui.theme.NordicText
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianError
import com.example.ui.theme.ObsidianMuted
import com.example.ui.theme.ObsidianPrimary
import com.example.ui.theme.ObsidianSecondary
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianText
import com.example.ui.theme.OutfitFamily
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SandstoneBg
import com.example.ui.theme.SandstoneError
import com.example.ui.theme.SandstoneMuted
import com.example.ui.theme.SandstonePrimary
import com.example.ui.theme.SandstoneSecondary
import com.example.ui.theme.SandstoneSurface
import com.example.ui.theme.SandstoneText
import com.example.ui.theme.SolarBg
import com.example.ui.theme.SolarError
import com.example.ui.theme.SolarMuted
import com.example.ui.theme.SolarPrimary
import com.example.ui.theme.SolarSecondary
import com.example.ui.theme.SolarSurface
import com.example.ui.theme.SolarText
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.TajawalFamily
import com.example.ui.theme.VelvetBg
import com.example.ui.theme.VelvetError
import com.example.ui.theme.VelvetMuted
import com.example.ui.theme.VelvetPrimary
import com.example.ui.theme.VelvetSecondary
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.VelvetText
import kotlinx.coroutines.launch

private data class GroupStyleCard(
  val preset: ThemeStylePreset,
  val taglineEn: String,
  val taglineAr: String,
  @param:DrawableRes val previewRes: Int?,
  val background: Color,
  val surface: Color,
  val primary: Color,
  val secondary: Color,
  val error: Color,
  val onBackground: Color,
  val mutedText: Color,
  val cardShape: Shape,
  val tileShape: Shape,
  val fontFamily: FontFamily,
)

private val largeStyleGroup =
  listOf(
    GroupStyleCard(
      preset = ThemeStylePreset.OBSIDIAN_KINETIC,
      taglineEn = "Deep obsidian, chartreuse lime & coral",
      taglineAr = "أوبسيديان داكن مع ليموني مشرق ومرجاني",
      previewRes = R.drawable.obsidian_kinetic_preview_1796229258256,
      background = ObsidianBg,
      surface = ObsidianSurface,
      primary = ObsidianPrimary,
      secondary = ObsidianSecondary,
      error = ObsidianError,
      onBackground = ObsidianText,
      mutedText = ObsidianMuted,
      cardShape = RoundedCornerShape(22.dp),
      tileShape = RoundedCornerShape(14.dp),
      fontFamily = SpaceGroteskFamily,
    ),
    GroupStyleCard(
      preset = ThemeStylePreset.NORDIC_MIST,
      taglineEn = "Glacier mist, frosted white & fjord teal",
      taglineAr = "ضباب جليدي ناصع مع أزرق مخضر هادئ",
      previewRes = R.drawable.nordic_mist_preview_1796229261059,
      background = NordicBg,
      surface = NordicSurface,
      primary = NordicPrimary,
      secondary = NordicSecondary,
      error = NordicError,
      onBackground = NordicText,
      mutedText = NordicMuted,
      cardShape = RoundedCornerShape(28.dp),
      tileShape = RoundedCornerShape(18.dp),
      fontFamily = OutfitFamily,
    ),
    GroupStyleCard(
      preset = ThemeStylePreset.VELVET_PLUM,
      taglineEn = "Deep aubergine, rose gold & soft lilac",
      taglineAr = "باذنجاني مخملي مع ذهبي وردي وأرجواني",
      previewRes = R.drawable.velvet_plum_preview_1796230487013,
      background = VelvetBg,
      surface = VelvetSurface,
      primary = VelvetPrimary,
      secondary = VelvetSecondary,
      error = VelvetError,
      onBackground = VelvetText,
      mutedText = VelvetMuted,
      cardShape = RoundedCornerShape(topStart = 26.dp, topEnd = 10.dp, bottomEnd = 26.dp, bottomStart = 10.dp),
      tileShape = RoundedCornerShape(topStart = 16.dp, topEnd = 6.dp, bottomEnd = 16.dp, bottomStart = 6.dp),
      fontFamily = PlayfairDisplayFamily,
    ),
    GroupStyleCard(
      preset = ThemeStylePreset.SOLAR_EMBER,
      taglineEn = "Warm carbon, amber gold & tangerine",
      taglineAr = "فحمي دافئ مع ذهبي شمسي وبرتقالي",
      previewRes = R.drawable.solar_ember_preview_1796230779445,
      background = SolarBg,
      surface = SolarSurface,
      primary = SolarPrimary,
      secondary = SolarSecondary,
      error = SolarError,
      onBackground = SolarText,
      mutedText = SolarMuted,
      cardShape = RoundedCornerShape(22.dp),
      tileShape = RoundedCornerShape(14.dp),
      fontFamily = SpaceGroteskFamily,
    ),
    GroupStyleCard(
      preset = ThemeStylePreset.GLACIER_INDIGO,
      taglineEn = "Porcelain ice, royal indigo & sky blue",
      taglineAr = "ثلجي صافي مع نيلي ملكي وأزرق سماوي",
      previewRes = R.drawable.glacier_indigo_preview_1796230779152,
      background = GlacierBg,
      surface = GlacierSurface,
      primary = GlacierPrimary,
      secondary = GlacierSecondary,
      error = GlacierError,
      onBackground = GlacierText,
      mutedText = GlacierMuted,
      cardShape = RoundedCornerShape(26.dp),
      tileShape = RoundedCornerShape(16.dp),
      fontFamily = OutfitFamily,
    ),
    GroupStyleCard(
      preset = ThemeStylePreset.JADE_CARBON,
      taglineEn = "Matte pine graphite & luminous emerald",
      taglineAr = "جرافيت داكن مع أخضر زمردي مضيء",
      previewRes = R.drawable.jade_carbon_preview_1796230781505,
      background = JadeBg,
      surface = JadeSurface,
      primary = JadePrimary,
      secondary = JadeSecondary,
      error = JadeError,
      onBackground = JadeText,
      mutedText = JadeMuted,
      cardShape = RoundedCornerShape(topStart = 26.dp, topEnd = 10.dp, bottomEnd = 26.dp, bottomStart = 10.dp),
      tileShape = RoundedCornerShape(14.dp),
      fontFamily = OutfitFamily,
    ),
    GroupStyleCard(
      preset = ThemeStylePreset.SANDSTONE_EDITORIAL,
      taglineEn = "Warm desert sandstone, rust & forest sage",
      taglineAr = "رملي دافئ مع نحاسي وأخضر زيتوني",
      previewRes = null,
      background = SandstoneBg,
      surface = SandstoneSurface,
      primary = SandstonePrimary,
      secondary = SandstoneSecondary,
      error = SandstoneError,
      onBackground = SandstoneText,
      mutedText = SandstoneMuted,
      cardShape = RoundedCornerShape(topStart = 26.dp, topEnd = 10.dp, bottomEnd = 26.dp, bottomStart = 10.dp),
      tileShape = RoundedCornerShape(12.dp),
      fontFamily = PlayfairDisplayFamily,
    ),
  )

@Composable
fun NewStylesShowcaseScreen(
  language: AppLanguage,
  activePreset: ThemeStylePreset,
  pinnedStyles: Set<ThemeStylePreset>,
  onApplyAndAddStyle: (ThemeStylePreset) -> Unit,
  onOpenAppShell: () -> Unit,
) {
  val isArabic = language == AppLanguage.AR
  val initialIndex =
    remember(activePreset) {
      largeStyleGroup.indexOfFirst { it.preset == activePreset }.coerceAtLeast(0)
    }
  val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { largeStyleGroup.size })
  val active = largeStyleGroup[pagerState.currentPage]
  val scope = rememberCoroutineScope()
  var zoomed by remember { mutableStateOf<GroupStyleCard?>(null) }

  val animatedBg by animateColorAsState(
    targetValue = active.background,
    animationSpec = spring(stiffness = Spring.StiffnessLow),
    label = "group_styles_bg",
  )

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = animatedBg,
    contentWindowInsets = WindowInsets.safeDrawing,
  ) { innerPadding ->
    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(vertical = 10.dp),
      ) {
        // Header + Circular 7..12 dots + Home button
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = if (isArabic) "معرض ستايلات M Notes" else "M Notes Style Gallery",
              color = active.onBackground,
              fontSize = 18.sp,
              fontWeight = FontWeight.Bold,
              fontFamily = if (isArabic) CairoFamily else active.fontFamily,
            )
            Text(
              text =
                if (isArabic) "اختياراتك: 1 و 3 و 6 و 7 و 8 و 9 · اسحب للتبديل الفوري"
                else "Your picks: 1, 3, 6 & 7, 8, 9 · Swipe to preview & apply",
              color = active.mutedText,
              fontSize = 11.sp,
              fontFamily = if (isArabic) TajawalFamily else PlusJakartaSansFamily,
            )
          }

          IconButton(
            onClick = onOpenAppShell,
            modifier = Modifier
              .size(48.dp)
              .clip(CircleShape)
              .background(active.surface)
              .border(1.dp, active.mutedText.copy(alpha = 0.3f), CircleShape)
              .testTag("return_to_shell_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Home,
              contentDescription = "Open App Shell",
              tint = active.onBackground,
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Circular indicator row for 7..12
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          largeStyleGroup.forEachIndexed { index, item ->
            val selected = pagerState.currentPage == index
            Box(
              modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (selected) active.primary else active.surface)
                .border(
                  width = 1.dp,
                  color = if (selected) active.primary else active.mutedText.copy(alpha = 0.35f),
                  shape = CircleShape,
                )
                .clickable { scope.launch { pagerState.animateScrollToPage(index) } }
                .testTag("group_style_dot_${item.preset.displayNumber}"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "${item.preset.displayNumber}",
                color = if (selected) active.background else active.onBackground,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        HorizontalPager(
          state = pagerState,
          contentPadding = PaddingValues(horizontal = 20.dp),
          pageSpacing = 14.dp,
          modifier = Modifier.weight(1f),
        ) { page ->
          val item = largeStyleGroup[page]
          val isAdded = item.preset in pinnedStyles
          val isCurrent = item.preset == activePreset

          Surface(
            modifier = Modifier
              .fillMaxSize()
              .verticalScroll(rememberScrollState()),
            shape = item.cardShape,
            color = item.surface,
            tonalElevation = 4.dp,
            shadowElevation = 6.dp,
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = item.preset.displayName(language),
                    color = item.onBackground,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = if (isArabic) CairoFamily else item.fontFamily,
                  )
                  Text(
                    text = if (isArabic) item.taglineAr else item.taglineEn,
                    color = item.mutedText,
                    fontSize = 12.sp,
                  )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  listOf(item.primary, item.secondary, item.error).forEach { swatch ->
                    Box(
                      modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(swatch)
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(12.dp))

              if (item.previewRes != null) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(9f / 12.5f)
                    .clip(item.cardShape)
                    .border(1.dp, item.primary.copy(alpha = 0.3f), item.cardShape)
                    .clickable { zoomed = item }
                    .testTag("zoom_group_style_${item.preset.displayNumber}"),
                ) {
                  Image(
                    painter = painterResource(id = item.previewRes),
                    contentDescription = item.preset.displayName(language),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                  )
                  Box(
                    modifier = Modifier
                      .align(Alignment.BottomEnd)
                      .padding(10.dp)
                      .size(40.dp)
                      .clip(CircleShape)
                      .background(Color.Black.copy(alpha = 0.55f)),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Fullscreen,
                      contentDescription = "Expand preview",
                      tint = Color.White,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                }
              } else {
                LiveStyleMockupPreview(item = item, isArabic = isArabic)
              }

              Spacer(modifier = Modifier.height(12.dp))

              // Organic Add & Apply button (zero pills)
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .defaultMinSize(minHeight = 48.dp)
                  .clip(item.tileShape)
                  .background(if (isCurrent) item.secondary else item.primary)
                  .clickable { onApplyAndAddStyle(item.preset) }
                  .padding(horizontal = 16.dp, vertical = 12.dp)
                  .testTag("add_apply_style_${item.preset.displayNumber}"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = if (isCurrent || isAdded) Icons.Rounded.Check else Icons.Rounded.Add,
                  contentDescription = null,
                  tint = item.background,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text =
                    when {
                      isCurrent && isArabic -> "مُفعّل ومضاف للإعدادات"
                      isCurrent -> "Active & Added to Settings"
                      isAdded && isArabic -> "تطبيق هذا الستايل"
                      isAdded -> "Apply This Style"
                      isArabic -> "إضافة وتفعيل في الإعدادات"
                      else -> "Add & Apply in Settings"
                    },
                  color = item.background,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }

      AnimatedVisibility(
        visible = zoomed != null,
        enter = fadeIn(),
        exit = fadeOut(),
      ) {
        zoomed?.previewRes?.let { resId ->
          val style = zoomed!!
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(Color.Black.copy(alpha = 0.92f))
              .clickable { zoomed = null }
              .padding(20.dp),
            contentAlignment = Alignment.Center,
          ) {
            Image(
              painter = painterResource(id = resId),
              contentDescription = style.preset.displayName(language),
              modifier = Modifier.fillMaxSize().clip(style.cardShape),
              contentScale = ContentScale.Fit,
            )
            IconButton(
              onClick = { zoomed = null },
              modifier = Modifier
                .align(Alignment.TopEnd)
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.18f))
                .testTag("close_group_style_zoom"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Close",
                tint = Color.White,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun LiveStyleMockupPreview(
  item: GroupStyleCard,
  isArabic: Boolean,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(item.cardShape)
      .background(item.background)
      .border(1.dp, item.primary.copy(alpha = 0.25f), item.cardShape)
      .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Progress header
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(item.tileShape)
        .background(item.surface)
        .padding(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = if (isArabic) "تقدّم اليوم" else "Today Workouts",
          color = item.onBackground,
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = if (isArabic) CairoFamily else item.fontFamily,
        )
        Text(
          text = if (isArabic) "2 من 4" else "2 of 4",
          color = item.primary,
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
        )
      }
      Spacer(modifier = Modifier.height(8.dp))
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(10.dp)
          .clip(item.tileShape)
          .background(item.mutedText.copy(alpha = 0.22f))
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth(0.55f)
            .height(10.dp)
            .clip(item.tileShape)
            .background(item.primary)
        )
      }
    }

    // Exercise sample card
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(item.cardShape)
        .background(item.surface)
        .border(1.dp, item.primary.copy(alpha = 0.2f), item.cardShape)
        .padding(12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(item.primary.copy(alpha = 0.16f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.FitnessCenter,
            contentDescription = null,
            tint = item.primary,
            modifier = Modifier.size(20.dp),
          )
        }
        Column {
          Text(
            text = if (isArabic) "تمرين الصباح" else "Morning Mobility",
            color = item.onBackground,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = if (isArabic) CairoFamily else item.fontFamily,
          )
          Text(
            text = "07:30 AM",
            color = item.mutedText,
            fontSize = 11.sp,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("S", "M", "T", "W", "T").forEachIndexed { idx, d ->
              Box(
                modifier = Modifier
                  .size(20.dp)
                  .clip(CircleShape)
                  .background(if (idx < 3) item.primary else item.mutedText.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = d,
                  color = if (idx < 3) item.background else item.mutedText,
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }
      Box(
        modifier = Modifier
          .size(36.dp)
          .clip(CircleShape)
          .background(item.primary),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Check,
          contentDescription = null,
          tint = item.background,
          modifier = Modifier.size(18.dp),
        )
      }
    }

    // Supplies checklist live preview
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(item.cardShape)
        .background(item.surface)
        .padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (isArabic) "قائمة المستلزمات" else "Supplies Checklist",
          color = item.onBackground,
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = if (isArabic) CairoFamily else item.fontFamily,
        )
        Box(
          modifier = Modifier
            .clip(item.tileShape)
            .background(item.primary.copy(alpha = 0.16f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
          Text(
            text = if (isArabic) "4 من 9 وصلت" else "4 of 9 arrived",
            color = item.primary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = PlusJakartaSansFamily,
          )
        }
      }

      HorizontalDivider(color = item.mutedText.copy(alpha = 0.18f))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (isArabic) "حبال المقاومة" else "Resistance Bands",
          color = item.onBackground,
          fontSize = 13.sp,
        )
        Box(
          modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(item.secondary.copy(alpha = 0.22f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            tint = item.secondary,
            modifier = Modifier.size(16.dp),
          )
        }
      }

      HorizontalDivider(color = item.mutedText.copy(alpha = 0.18f))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (isArabic) "أسطوانة تدليك" else "Foam Roller",
          color = item.onBackground,
          fontSize = 13.sp,
        )
        Box(
          modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(item.error.copy(alpha = 0.22f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = null,
            tint = item.error,
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }
  }
}
