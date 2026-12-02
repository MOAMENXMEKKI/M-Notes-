package com.example.ui.localization

import com.example.data.preferences.AppLanguage
import com.example.data.preferences.CardShapeStyle
import com.example.data.preferences.ColorSurfaceMode
import com.example.data.preferences.ProgressColorOption
import com.example.data.preferences.StyleIconMode
import com.example.data.preferences.TaskFillLineStyle
import com.example.data.preferences.TaskIconShape
import com.example.data.preferences.ThemeStylePreset

data class AppStrings(
  val appTitle: String,
  val exercisesTab: String,
  val suppliesTab: String,
  val swipeHint: String,
  val exercisesPageSubtitle: String,
  val todayWorkoutsTitle: String,
  val doneCountSuffix: String,
  val emptyExercisesTitle: String,
  val emptyExercisesSubtitle: String,
  val suppliesPageSubtitle: String,
  val arrivedSuffix: String,
  val emptySuppliesTitle: String,
  val emptySuppliesSubtitle: String,
  val tapCircleImageHint: String,
  val addExerciseTitle: String,
  val editExerciseTitle: String,
  val exerciseNameLabel: String,
  val timeLabel: String,
  val repeatDaysLabel: String,
  val daysCountSuffix: String,
  val repeatDaysPickerTitle: String,
  val numberOfDaysLabel: String,
  val quickDaysDaily: String,
  val quickDaysWeekdays: String,
  val testNotificationLabel: String,
  val addSupplyTitle: String,
  val editSupplyTitle: String,
  val supplyNameLabel: String,
  val supplyNoteLabel: String,
  val pickImageLabel: String,
  val removeImageLabel: String,
  val mediaPickerTitle: String,
  val mediaTabPixar: String,
  val mediaTabBadges: String,
  val mediaTabIcons: String,
  val searchIconsHint: String,
  val backToFoldersLabel: String,
  val iconsCountUnit: String,
  val pickFromDeviceLabel: String,
  val saveLabel: String,
  val cancelLabel: String,
  val deleteLabel: String,
  val enableNotificationsTitle: String,
  val enableNotificationsAction: String,
  val settingsTitle: String,
  val settingsSubtitle: String,
  val applyAndViewApp: String,
  val liveStylePreviewLabel: String,
  val languageLabel: String,
  val languageDescription: String,
  val surfaceModeLabel: String,
  val stylePresetLabel: String,
  val iconModeLabel: String,
  val browseMoreStylesButton: String,
  val shapeStyleLabel: String,
  val accentColorLabel: String,
  val progressAndFillSectionTitle: String,
  val headerCircleSizeLabel: String,
  val taskCircleSizeLabel: String,
  val taskIconShapeLabel: String,
  val topSizeShortLabel: String,
  val taskSizeShortLabel: String,
  val filterAllLabel: String,
  val filterChestLabel: String,
  val filterBackLabel: String,
  val filterLegsLabel: String,
  val filterCardioLabel: String,
  val filterCreatineLabel: String,
  val dragGreenRingHint: String,
  val progressRingColorLabel: String,
  val bottomFillLineStyleLabel: String,
  val bottomFillLineColorLabel: String,
  val exercisesHeaderImageLabel: String,
  val suppliesHeaderImageLabel: String,
  val backContentDescription: String,
  val settingsContentDescription: String,
  val removeStyleDescription: String,
  val shapeNameSquircle: String,
  val shapeNameLeaf: String,
  val shapeNamePebble: String,
  val navigationSoundLabel: String,
  val navigationSoundDescription: String,
  val dragAndDropLabel: String,
  val dragAndDropDescription: String,
  val dragHandleHint: String,
  val dayLabels: List<String>,
)

private val EnglishStrings =
  AppStrings(
    appTitle = "M Notes",
    exercisesTab = "Exercises",
    suppliesTab = "Supplies",
    swipeHint = "Swipe left or right to switch pages · Tap any circle to change its image",
    exercisesPageSubtitle = "Tap circle for art/photo · Drag green ring to resize task icons",
    todayWorkoutsTitle = "Today Workouts",
    doneCountSuffix = "done",
    emptyExercisesTitle = "No exercises yet",
    emptyExercisesSubtitle = "Tap + to add your first workout reminder",
    suppliesPageSubtitle = "Tap circle for art/photo · Drag ring to resize item circles",
    arrivedSuffix = "arrived",
    emptySuppliesTitle = "Supplies list is empty",
    emptySuppliesSubtitle = "Tap + to add items you need to buy or restock",
    tapCircleImageHint = "Tap circle to choose art, icon or photo",
    addExerciseTitle = "New Exercise",
    editExerciseTitle = "Edit Exercise",
    exerciseNameLabel = "Exercise name",
    timeLabel = "Reminder time (notifies 10m before)",
    repeatDaysLabel = "Repeat days",
    daysCountSuffix = "days",
    repeatDaysPickerTitle = "Repeat Days Schedule",
    numberOfDaysLabel = "Number of days per week",
    quickDaysDaily = "Daily (7)",
    quickDaysWeekdays = "5 Days",
    testNotificationLabel = "Test Push Notification",
    addSupplyTitle = "New Supply Item",
    editSupplyTitle = "Edit Supply Item",
    supplyNameLabel = "Item name",
    supplyNoteLabel = "Quantity or note (optional)",
    pickImageLabel = "Choose Image or Icon",
    removeImageLabel = "Reset Default",
    mediaPickerTitle = "Choose Exercise Image or Photo",
    mediaTabPixar = "Folders (6)",
    mediaTabBadges = "All Images (100)",
    mediaTabIcons = "Quick Icons",
    searchIconsHint = "Search chest, back, leg, creatine...",
    backToFoldersLabel = "All Folders",
    iconsCountUnit = "images",
    pickFromDeviceLabel = "From Device Gallery",
    saveLabel = "Save",
    cancelLabel = "Cancel",
    deleteLabel = "Delete",
    enableNotificationsTitle = "Allow push notifications for workout reminders",
    enableNotificationsAction = "Enable",
    settingsTitle = "Settings",
    settingsSubtitle = "Each style transforms layout, icons, fonts & colors",
    applyAndViewApp = "Apply & Open App",
    liveStylePreviewLabel = "Active Style Preview",
    languageLabel = "Language",
    languageDescription = "Switch instantly between English and Arabic",
    surfaceModeLabel = "Color Mode (Dark / Light White)",
    stylePresetLabel = "Installed App Styles",
    iconModeLabel = "Icons for Active Style",
    browseMoreStylesButton = "Browse Style Gallery (1, 3, 6, 7–10)",
    shapeStyleLabel = "Card & Button Shapes",
    accentColorLabel = "Accent Color",
    progressAndFillSectionTitle = "Top Circle, Icon Shape & Sizes",
    headerCircleSizeLabel = "Top Image Size",
    taskCircleSizeLabel = "Task Images Size (or drag green ring)",
    taskIconShapeLabel = "Task & Top Icon Shape",
    topSizeShortLabel = "Top",
    taskSizeShortLabel = "Tasks",
    filterAllLabel = "All",
    filterChestLabel = "Chest",
    filterBackLabel = "Back",
    filterLegsLabel = "Legs",
    filterCardioLabel = "Cardio",
    filterCreatineLabel = "Creatine & Food",
    dragGreenRingHint = "Drag green ring for task size",
    progressRingColorLabel = "Top Circle Ring Color",
    bottomFillLineStyleLabel = "Bottom Task Fill Line Style",
    bottomFillLineColorLabel = "Bottom Task Fill Line Color",
    exercisesHeaderImageLabel = "Workouts Top Circle",
    suppliesHeaderImageLabel = "Supplies Top Circle",
    backContentDescription = "Back",
    settingsContentDescription = "Open Settings",
    removeStyleDescription = "Remove style",
    shapeNameSquircle = "Organic Squircle",
    shapeNameLeaf = "Asymmetric Leaf",
    shapeNamePebble = "Soft Pebble",
    navigationSoundLabel = "Navigation Sound",
    navigationSoundDescription = "Play a crisp chime when switching pages, settings, or reordering",
    dragAndDropLabel = "Drag & Drop Reordering",
    dragAndDropDescription = "Hold or drag the handle on any exercise or supply item to reorder",
    dragHandleHint = "Drag to reorder",
    dayLabels = listOf("S", "M", "T", "W", "T", "F", "S"),
  )

private val ArabicStrings =
  AppStrings(
    appTitle = "M Notes",
    exercisesTab = "التمارين",
    suppliesTab = "المستلزمات",
    swipeHint = "اسحب للتبديل بين الصفحات · اضغط على أي دائرة لتغيير صورتها",
    exercisesPageSubtitle = "اضغط الدائرة للصورة · اسحب الحلقة الخضراء لتغيير حجم صور المهام",
    todayWorkoutsTitle = "تمارين اليوم",
    doneCountSuffix = "مكتمل",
    emptyExercisesTitle = "لا توجد تمارين بعد",
    emptyExercisesSubtitle = "اضغط + لإضافة أول تمرين وتذكير",
    suppliesPageSubtitle = "اضغط الدائرة للصورة · اسحب الحلقة لتغيير حجم الدوائر",
    arrivedSuffix = "وصلت",
    emptySuppliesTitle = "قائمة المستلزمات فارغة",
    emptySuppliesSubtitle = "اضغط + لإضافة الأغراض التي تحتاجها",
    tapCircleImageHint = "اضغط الدائرة لاختيار تصميم بيكسار أو أيقونة أو صورة",
    addExerciseTitle = "تمرين جديد",
    editExerciseTitle = "تعديل التمرين",
    exerciseNameLabel = "اسم التمرين",
    timeLabel = "وقت التمرين (تنبيه قبل 10 دقائق)",
    repeatDaysLabel = "أيام التكرار",
    daysCountSuffix = "أيام",
    repeatDaysPickerTitle = "تحديد عدد وأيام الأسبوع",
    numberOfDaysLabel = "عدد الأيام في الأسبوع",
    quickDaysDaily = "يومي (7)",
    quickDaysWeekdays = "5 أيام",
    testNotificationLabel = "تجربة الإشعار الآن",
    addSupplyTitle = "غرض جديد",
    editSupplyTitle = "تعديل الغرض",
    supplyNameLabel = "اسم الغرض",
    supplyNoteLabel = "الكمية أو ملاحظة (اختياري)",
    pickImageLabel = "اختر صورة أو أيقونة",
    removeImageLabel = "استعادة الافتراضي",
    mediaPickerTitle = "اختر صورة التمرين أو من الجهاز",
    mediaTabPixar = "ملفات التمارين (6)",
    mediaTabBadges = "كل الصور (100)",
    mediaTabIcons = "أيقونات سريعة",
    searchIconsHint = "ابحث: صدر، ظهر، أرجل، كرياتين...",
    backToFoldersLabel = "كل الملفات",
    iconsCountUnit = "صورة",
    pickFromDeviceLabel = "اختيار صورة من الجهاز",
    saveLabel = "حفظ",
    cancelLabel = "إلغاء",
    deleteLabel = "حذف",
    enableNotificationsTitle = "فعّل الإشعارات لاستلام تنبيهات التمارين",
    enableNotificationsAction = "تفعيل",
    settingsTitle = "الإعدادات",
    settingsSubtitle = "كل ستايل يغيّر التصميم والأيقونات والخطوط والألوان بالكامل",
    applyAndViewApp = "تطبيق وفتح البرنامج",
    liveStylePreviewLabel = "معاينة الستايل الحالي",
    languageLabel = "اللغة",
    languageDescription = "تبديل فوري بين العربية والإنجليزية",
    surfaceModeLabel = "نمط الألوان (داكن / أبيض فاتح)",
    stylePresetLabel = "الستايلات المثبتة",
    iconModeLabel = "الأيقونات للستايل الحالي",
    browseMoreStylesButton = "معرض الستايلات (1، 3، 6، 7–10)",
    shapeStyleLabel = "أشكال البطاقات والأزرار",
    accentColorLabel = "لون التمييز",
    progressAndFillSectionTitle = "الصورة العلوية، شكل الأيقونات والأحجام",
    headerCircleSizeLabel = "حجم الصورة العلوية",
    taskCircleSizeLabel = "حجم صور المهام (أو اسحب الحلقة الخضراء)",
    taskIconShapeLabel = "شكل أيقونة المهمة والدائرة",
    topSizeShortLabel = "العلوية",
    taskSizeShortLabel = "المهام",
    filterAllLabel = "الكل",
    filterChestLabel = "صدر",
    filterBackLabel = "ظهر",
    filterLegsLabel = "أرجل",
    filterCardioLabel = "كارديو",
    filterCreatineLabel = "كرياتين وطعام",
    dragGreenRingHint = "اسحب الحلقة الخضراء لحجم المهام",
    progressRingColorLabel = "لون حلقة الدائرة العلوية",
    bottomFillLineStyleLabel = "شكل خط التعبئة أسفل المهمة",
    bottomFillLineColorLabel = "لون خط التعبئة أسفل المهمة",
    exercisesHeaderImageLabel = "صورة دائرة التمارين",
    suppliesHeaderImageLabel = "صورة دائرة المستلزمات",
    backContentDescription = "رجوع",
    settingsContentDescription = "فتح الإعدادات",
    removeStyleDescription = "حذف الستايل",
    shapeNameSquircle = "مربع عضوي ناعم",
    shapeNameLeaf = "ورقة غير متماثلة",
    shapeNamePebble = "حصاة ناعمة",
    navigationSoundLabel = "صوت التنقل",
    navigationSoundDescription = "تشغيل صوت ناعم عند التنقل بين الصفحات والإعدادات والترتيب",
    dragAndDropLabel = "السحب والإفلات للترتيب",
    dragAndDropDescription = "اسحب أي تمرين أو غرض من مقبض الترتيب لتغيير مكانه",
    dragHandleHint = "اسحب لإعادة الترتيب",
    dayLabels = listOf("ح", "ن", "ث", "ر", "خ", "ج", "س"),
  )

fun stringsFor(language: AppLanguage): AppStrings =
  when (language) {
    AppLanguage.EN -> EnglishStrings
    AppLanguage.AR -> ArabicStrings
  }

fun ThemeStylePreset.displayName(language: AppLanguage): String =
  if (language == AppLanguage.AR) {
    when (this) {
      ThemeStylePreset.OBSIDIAN_KINETIC -> "1 · أوبسيديان الحركي"
      ThemeStylePreset.NORDIC_MIST -> "3 · ضباب الشمال"
      ThemeStylePreset.VELVET_PLUM -> "6 · البرقوق المخملي"
      ThemeStylePreset.SOLAR_EMBER -> "7 · جمر الشمس"
      ThemeStylePreset.GLACIER_INDIGO -> "8 · نيلي الجليد"
      ThemeStylePreset.JADE_CARBON -> "9 · كربون اليشم"
      ThemeStylePreset.SANDSTONE_EDITORIAL -> "10 · الحجر الرملي"
    }
  } else {
    when (this) {
      ThemeStylePreset.OBSIDIAN_KINETIC -> "1 · Obsidian Kinetic"
      ThemeStylePreset.NORDIC_MIST -> "3 · Nordic Mist"
      ThemeStylePreset.VELVET_PLUM -> "6 · Velvet Plum"
      ThemeStylePreset.SOLAR_EMBER -> "7 · Solar Ember"
      ThemeStylePreset.GLACIER_INDIGO -> "8 · Glacier Indigo"
      ThemeStylePreset.JADE_CARBON -> "9 · Jade Carbon"
      ThemeStylePreset.SANDSTONE_EDITORIAL -> "10 · Sandstone Editorial"
    }
  }

fun ColorSurfaceMode.displayName(language: AppLanguage): String =
  if (language == AppLanguage.AR) {
    when (this) {
      ColorSurfaceMode.AUTO -> "افتراضي"
      ColorSurfaceMode.DARK -> "داكن"
      ColorSurfaceMode.LIGHT_WHITE -> "أبيض فاتح"
    }
  } else {
    when (this) {
      ColorSurfaceMode.AUTO -> "Default"
      ColorSurfaceMode.DARK -> "Dark"
      ColorSurfaceMode.LIGHT_WHITE -> "Light White"
    }
  }

fun StyleIconMode.displayName(language: AppLanguage): String =
  if (language == AppLanguage.AR) {
    when (this) {
      StyleIconMode.ROUNDED -> "دائري ناعم"
      StyleIconMode.OUTLINED -> "مفرّغ"
      StyleIconMode.FILLED -> "ممتلئ"
      StyleIconMode.NONE -> "حذف الأيقونات"
    }
  } else {
    when (this) {
      StyleIconMode.ROUNDED -> "Rounded"
      StyleIconMode.OUTLINED -> "Outlined"
      StyleIconMode.FILLED -> "Filled"
      StyleIconMode.NONE -> "No Icons"
    }
  }

fun CardShapeStyle.displayName(strings: AppStrings): String =
  when (this) {
    CardShapeStyle.ORGANIC_SQUIRCLE -> strings.shapeNameSquircle
    CardShapeStyle.ASYMMETRIC_LEAF -> strings.shapeNameLeaf
    CardShapeStyle.SOFT_PEBBLE -> strings.shapeNamePebble
  }

fun TaskFillLineStyle.displayName(language: AppLanguage): String =
  if (language == AppLanguage.AR) {
    when (this) {
      TaskFillLineStyle.SMOOTH -> "ناعم (Smooth)"
      TaskFillLineStyle.RAISED -> "بارز 3D (Raised)"
    }
  } else {
    when (this) {
      TaskFillLineStyle.SMOOTH -> "Smooth"
      TaskFillLineStyle.RAISED -> "Raised 3D"
    }
  }

fun ProgressColorOption.displayName(language: AppLanguage): String =
  if (language == AppLanguage.AR) {
    when (this) {
      ProgressColorOption.EMERALD_GREEN -> "أخضر"
      ProgressColorOption.STYLE_ACCENT -> "لون الستايل"
      ProgressColorOption.CHARTREUSE -> "فسفوري"
      ProgressColorOption.SKY_CYAN -> "سماوي"
      ProgressColorOption.SOLAR_GOLD -> "ذهبي"
      ProgressColorOption.CORAL -> "مرجاني"
      ProgressColorOption.ROSE_PINK -> "وردي"
    }
  } else {
    when (this) {
      ProgressColorOption.EMERALD_GREEN -> "Green"
      ProgressColorOption.STYLE_ACCENT -> "Style Accent"
      ProgressColorOption.CHARTREUSE -> "Lime"
      ProgressColorOption.SKY_CYAN -> "Cyan"
      ProgressColorOption.SOLAR_GOLD -> "Gold"
      ProgressColorOption.CORAL -> "Coral"
      ProgressColorOption.ROSE_PINK -> "Rose"
    }
  }

fun TaskIconShape.displayName(language: AppLanguage): String =
  if (language == AppLanguage.AR) {
    when (this) {
      TaskIconShape.CIRCLE -> "دائرة"
      TaskIconShape.IRREGULAR_CIRCLE -> "دائرة غير منتظمة"
      TaskIconShape.SQUIRCLE -> "مربع ناعم"
      TaskIconShape.LEAF -> "ورقة عضوية"
      TaskIconShape.ROUNDED_SQUARE -> "مربع مستدير"
    }
  } else {
    when (this) {
      TaskIconShape.CIRCLE -> "Circle"
      TaskIconShape.IRREGULAR_CIRCLE -> "Irregular Circle"
      TaskIconShape.SQUIRCLE -> "Squircle"
      TaskIconShape.LEAF -> "Leaf"
      TaskIconShape.ROUNDED_SQUARE -> "Rounded Box"
    }
  }
