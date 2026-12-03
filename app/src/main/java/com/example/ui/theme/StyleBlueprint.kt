package com.example.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.outlined.DirectionsBike
import androidx.compose.material.icons.automirrored.outlined.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocalMall
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.LocalMall
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.ShoppingBasket
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalMall
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.preferences.StyleIconMode
import com.example.data.preferences.ThemeStylePreset

enum class StyleLayoutArchetype {
  KINETIC_STACK,    // 1. Obsidian Kinetic
  NORDIC_AIRY,      // 3. Nordic Mist, 10. Sandstone Editorial
  EDITORIAL_HERO,   // 6. Velvet Plum
  EMBER_STRIPE,     // 7. Solar Ember
  BENTO_GRID,       // 8. Glacier Indigo
  BIO_RADIAL,       // 9. Jade Carbon
}

data class IconTrio(
  val rounded: ImageVector,
  val outlined: ImageVector,
  val filled: ImageVector,
) {
  fun resolve(mode: StyleIconMode): ImageVector? =
    when (mode) {
      StyleIconMode.ROUNDED -> rounded
      StyleIconMode.OUTLINED -> outlined
      StyleIconMode.FILLED -> filled
      StyleIconMode.NONE -> null
    }
}

data class StyleIconBundle(
  val workout: IconTrio,
  val supplies: IconTrio,
  val notify: IconTrio,
  val done: IconTrio,
  val pending: IconTrio,
  val settings: IconTrio,
)

data class StyleBlueprint(
  val archetype: StyleLayoutArchetype,
  val icons: StyleIconBundle,
  val usesBorderedCards: Boolean,
  val usesAccentStripe: Boolean,
  val uppercaseLabels: Boolean,
)

fun blueprintFor(preset: ThemeStylePreset): StyleBlueprint =
  when (preset) {
    ThemeStylePreset.OBSIDIAN_KINETIC ->
      StyleBlueprint(
        archetype = StyleLayoutArchetype.KINETIC_STACK,
        icons =
          StyleIconBundle(
            workout = IconTrio(Icons.Rounded.Bolt, Icons.Outlined.Bolt, Icons.Filled.Bolt),
            supplies = IconTrio(Icons.Rounded.Inventory2, Icons.Outlined.Inventory2, Icons.Filled.Inventory2),
            notify = IconTrio(Icons.Rounded.NotificationsActive, Icons.Outlined.NotificationsActive, Icons.Filled.NotificationsActive),
            done = IconTrio(Icons.Rounded.Check, Icons.Outlined.Check, Icons.Filled.Check),
            pending = IconTrio(Icons.Rounded.Close, Icons.Outlined.Close, Icons.Filled.Close),
            settings = IconTrio(Icons.Rounded.Tune, Icons.Outlined.Tune, Icons.Filled.Tune),
          ),
        usesBorderedCards = true,
        usesAccentStripe = false,
        uppercaseLabels = false,
      )
    ThemeStylePreset.NORDIC_MIST ->
      StyleBlueprint(
        archetype = StyleLayoutArchetype.NORDIC_AIRY,
        icons =
          StyleIconBundle(
            workout = IconTrio(Icons.Rounded.SelfImprovement, Icons.Outlined.SelfImprovement, Icons.Filled.SelfImprovement),
            supplies = IconTrio(Icons.Rounded.LocalMall, Icons.Outlined.LocalMall, Icons.Filled.LocalMall),
            notify = IconTrio(Icons.Rounded.Spa, Icons.Outlined.Spa, Icons.Filled.Spa),
            done = IconTrio(Icons.Rounded.CheckCircle, Icons.Outlined.CheckCircle, Icons.Filled.CheckCircle),
            pending = IconTrio(Icons.Rounded.Close, Icons.Outlined.Close, Icons.Filled.Close),
            settings = IconTrio(Icons.Rounded.Widgets, Icons.Outlined.Widgets, Icons.Filled.Widgets),
          ),
        usesBorderedCards = false,
        usesAccentStripe = false,
        uppercaseLabels = false,
      )
    ThemeStylePreset.VELVET_PLUM ->
      StyleBlueprint(
        archetype = StyleLayoutArchetype.EDITORIAL_HERO,
        icons =
          StyleIconBundle(
            workout = IconTrio(Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, Icons.Filled.AutoAwesome),
            supplies = IconTrio(Icons.Rounded.ShoppingBasket, Icons.Outlined.ShoppingBasket, Icons.Filled.ShoppingBasket),
            notify = IconTrio(Icons.Rounded.NotificationsActive, Icons.Outlined.NotificationsActive, Icons.Filled.NotificationsActive),
            done = IconTrio(Icons.Rounded.DoneAll, Icons.Outlined.DoneAll, Icons.Filled.DoneAll),
            pending = IconTrio(Icons.Rounded.Close, Icons.Outlined.Close, Icons.Filled.Close),
            settings = IconTrio(Icons.Rounded.Settings, Icons.Outlined.Settings, Icons.Filled.Settings),
          ),
        usesBorderedCards = true,
        usesAccentStripe = false,
        uppercaseLabels = false,
      )
    ThemeStylePreset.SOLAR_EMBER ->
      StyleBlueprint(
        archetype = StyleLayoutArchetype.EMBER_STRIPE,
        icons =
          StyleIconBundle(
            workout = IconTrio(Icons.Rounded.LocalFireDepartment, Icons.Outlined.LocalFireDepartment, Icons.Filled.LocalFireDepartment),
            supplies = IconTrio(Icons.Rounded.Storefront, Icons.Outlined.Storefront, Icons.Filled.Storefront),
            notify = IconTrio(Icons.AutoMirrored.Rounded.DirectionsRun, Icons.AutoMirrored.Outlined.DirectionsRun, Icons.AutoMirrored.Filled.DirectionsRun),
            done = IconTrio(Icons.Rounded.Check, Icons.Outlined.Check, Icons.Filled.Check),
            pending = IconTrio(Icons.Rounded.Close, Icons.Outlined.Close, Icons.Filled.Close),
            settings = IconTrio(Icons.Rounded.Tune, Icons.Outlined.Tune, Icons.Filled.Tune),
          ),
        usesBorderedCards = false,
        usesAccentStripe = true,
        uppercaseLabels = true,
      )
    ThemeStylePreset.GLACIER_INDIGO ->
      StyleBlueprint(
        archetype = StyleLayoutArchetype.BENTO_GRID,
        icons =
          StyleIconBundle(
            workout = IconTrio(Icons.AutoMirrored.Rounded.DirectionsBike, Icons.AutoMirrored.Outlined.DirectionsBike, Icons.AutoMirrored.Filled.DirectionsBike),
            supplies = IconTrio(Icons.Rounded.Checklist, Icons.Outlined.Checklist, Icons.Filled.Checklist),
            notify = IconTrio(Icons.Rounded.NotificationsActive, Icons.Outlined.NotificationsActive, Icons.Filled.NotificationsActive),
            done = IconTrio(Icons.Rounded.CheckCircle, Icons.Outlined.CheckCircle, Icons.Filled.CheckCircle),
            pending = IconTrio(Icons.Rounded.Close, Icons.Outlined.Close, Icons.Filled.Close),
            settings = IconTrio(Icons.Rounded.Widgets, Icons.Outlined.Widgets, Icons.Filled.Widgets),
          ),
        usesBorderedCards = true,
        usesAccentStripe = false,
        uppercaseLabels = false,
      )
    ThemeStylePreset.JADE_CARBON ->
      StyleBlueprint(
        archetype = StyleLayoutArchetype.BIO_RADIAL,
        icons =
          StyleIconBundle(
            workout = IconTrio(Icons.Rounded.MonitorHeart, Icons.Outlined.MonitorHeart, Icons.Filled.MonitorHeart),
            supplies = IconTrio(Icons.Rounded.ShoppingBag, Icons.Outlined.ShoppingBag, Icons.Filled.ShoppingBag),
            notify = IconTrio(Icons.Rounded.Bolt, Icons.Outlined.Bolt, Icons.Filled.Bolt),
            done = IconTrio(Icons.Rounded.DoneAll, Icons.Outlined.DoneAll, Icons.Filled.DoneAll),
            pending = IconTrio(Icons.Rounded.Close, Icons.Outlined.Close, Icons.Filled.Close),
            settings = IconTrio(Icons.Rounded.Tune, Icons.Outlined.Tune, Icons.Filled.Tune),
          ),
        usesBorderedCards = true,
        usesAccentStripe = false,
        uppercaseLabels = true,
      )
    ThemeStylePreset.SANDSTONE_EDITORIAL ->
      StyleBlueprint(
        archetype = StyleLayoutArchetype.NORDIC_AIRY,
        icons =
          StyleIconBundle(
            workout = IconTrio(Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter, Icons.Filled.FitnessCenter),
            supplies = IconTrio(Icons.Rounded.ShoppingBasket, Icons.Outlined.ShoppingBasket, Icons.Filled.ShoppingBasket),
            notify = IconTrio(Icons.Rounded.Spa, Icons.Outlined.Spa, Icons.Filled.Spa),
            done = IconTrio(Icons.Rounded.Check, Icons.Outlined.Check, Icons.Filled.Check),
            pending = IconTrio(Icons.Rounded.Close, Icons.Outlined.Close, Icons.Filled.Close),
            settings = IconTrio(Icons.Rounded.Settings, Icons.Outlined.Settings, Icons.Filled.Settings),
          ),
        usesBorderedCards = true,
        usesAccentStripe = false,
        uppercaseLabels = false,
      )
  }
