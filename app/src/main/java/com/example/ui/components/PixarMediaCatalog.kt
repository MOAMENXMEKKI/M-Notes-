package com.example.ui.components

import androidx.annotation.DrawableRes
import com.example.R

data class PixarPresetItem(
  val key: String,
  @param:DrawableRes val drawableRes: Int,
  val titleEn: String,
  val titleAr: String,
  val category: MediaCategory,
  val folderId: String,
)

data class PixarImageFolder(
  val id: String,
  val titleEn: String,
  val titleAr: String,
  @param:DrawableRes val coverDrawableRes: Int,
  val category: MediaCategory,
  val items: List<PixarPresetItem>,
)

enum class MediaCategory {
  CHEST,
  BACK,
  LEGS,
  CARDIO,
  CREATINE_NUTRITION,
  CHARACTERS_MIX,
}

object PixarMediaCatalog {
  const val PREFIX_PIXAR = "pixar:"

  private val chestItems: List<PixarPresetItem> =
    listOf(
      PixarPresetItem("pixar:chest_01", R.drawable.img_px_chest_01, "Flat Bench Press (Bald)", "بنش بار مستوي", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:chest_02", R.drawable.img_px_chest_02, "Incline Dumbbell (Woman)", "صدر عالي دمبل", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:chest_03", R.drawable.img_px_chest_03, "Decline Bench (Beard)", "بنش سفلي بار", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:chest_04", R.drawable.img_px_chest_04, "Cable Crossover (Man)", "تفتيح كيبل للصدر", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:chest_05", R.drawable.img_px_chest_05, "Pec Deck Machine (Bald)", "جهاز الفراشة للصدر", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:chest_06", R.drawable.img_px_chest_06, "Weighted Dips (Woman)", "متوازي بالأوزان", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:chest_07", R.drawable.img_px_chest_07, "Push-Ups (Bearded Man)", "ضغط أرضي", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:chest_08", R.drawable.img_px_chest_08, "Diamond Push-Ups (Man)", "ضغط ضيق دايموند", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:chest_09", R.drawable.img_px_chest_09, "Dumbbell Pullover (Bald)", "بول أوفر دمبل", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:chest_10", R.drawable.img_px_chest_10, "Chest Squeeze (Woman)", "ضغط وتجميع دمبل", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:chest_11", R.drawable.img_px_chest_11, "Smith Incline Press (Beard)", "سميث صدر عالي", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:chest_12", R.drawable.img_px_chest_12, "Landmine Chest Press (Man)", "لاندماين للصدر", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:chest_13", R.drawable.img_px_chest_13, "Low Cable Fly (Bald)", "كيبل سفلي للصدر", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:chest_14", R.drawable.img_px_chest_14, "High Cable Fly (Woman)", "كيبل علوي للصدر", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:chest_15", R.drawable.img_px_chest_15, "Floor Dumbbell Press (Beard)", "ضغط دمبل أرضي", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:chest_16", R.drawable.img_px_chest_16, "Guillotine Chest Press (Man)", "بنش بار للصدر العلوي", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:chest_17", R.drawable.img_px_chest_17, "Plate Pinch Press (Bald)", "ضغط طارة للصدر", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:chest_18", R.drawable.img_px_chest_18, "Isometric Chest Flex (Woman)", "شد واستعراض الصدر", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:chest_19", R.drawable.img_px_chest_19, "Explosive Push-Ups (Beard)", "ضغط متفجر للصدر", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:chest_20", R.drawable.img_px_chest_20, "Incline Dumbbell Fly (Man)", "تفتيح دمبل عالي", MediaCategory.CHEST, "chest"),
    )

  private val backItems: List<PixarPresetItem> =
    listOf(
      PixarPresetItem("pixar:back_01", R.drawable.img_px_back_01, "Wide Lat Pulldown (Bald)", "سحب عالي واسع", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:back_02", R.drawable.img_px_back_02, "Barbell Deadlift (Beard)", "ديدليفت بار للظهر", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:back_03", R.drawable.img_px_back_03, "Bent-Over Row (Woman)", "تجديف بار للظهر", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:back_04", R.drawable.img_px_back_04, "Single-Arm DB Row (Man)", "منشار دمبل فردي", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:back_05", R.drawable.img_px_back_05, "Wide Pull-Ups (Bald)", "عقلة ظهر واسعة", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:back_06", R.drawable.img_px_back_06, "Seated Cable Row (Man)", "سحب أرضي جالس", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:back_07", R.drawable.img_px_back_07, "T-Bar Row (Woman)", "تي بار للظهر", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:back_08", R.drawable.img_px_back_08, "V-Bar Pulldown (Beard)", "سحب مثلث ضيق", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:back_09", R.drawable.img_px_back_09, "Straight-Arm Pushdown (Man)", "سحب ذراع مستقيم", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:back_10", R.drawable.img_px_back_10, "Face Pull Rear Delt (Woman)", "سحب للوجه وكتف خلفي", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:back_11", R.drawable.img_px_back_11, "Chest-Supported Row (Beard)", "تجديف مسنود الصدر", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:back_12", R.drawable.img_px_back_12, "Pendlay Row (Bald)", "بيندلي بار للظهر", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:back_13", R.drawable.img_px_back_13, "Dumbbell Shrugs (Woman)", "ترابيس دمبل", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:back_14", R.drawable.img_px_back_14, "Rack Pull (Man)", "راك بول ظهر", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:back_15", R.drawable.img_px_back_15, "Back Extension (Bald)", "قطنية وأسفل الظهر", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:back_16", R.drawable.img_px_back_16, "Reverse Chin-Ups (Beard)", "عقلة قبضة معكوسة", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:back_17", R.drawable.img_px_back_17, "Meadows Row (Woman)", "تجديف دمبل مائل", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:back_18", R.drawable.img_px_back_18, "Rear-Delt Flyes (Bald)", "كتف خلفي دمبل", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:back_19", R.drawable.img_px_back_19, "Kettlebell Row (Man)", "تجديف كيتل بيل", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:back_20", R.drawable.img_px_back_20, "Inverted Row (Beard)", "عقلة أفقية للظهر", MediaCategory.BACK, "back"),
    )

  private val legItems: List<PixarPresetItem> =
    listOf(
      PixarPresetItem("pixar:legs_01", R.drawable.img_px_legs_01, "Barbell Back Squat (Bald)", "سكوات بار للأرجل", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:legs_02", R.drawable.img_px_legs_02, "Bodyweight Squat (Woman)", "سكوات بدون وزن", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:legs_03", R.drawable.img_px_legs_03, "45° Leg Press (Man)", "دفع أرجل 45 درجة", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:legs_04", R.drawable.img_px_legs_04, "Romanian Deadlift (Beard)", "ديدليفت أرجل خلفي", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:legs_05", R.drawable.img_px_legs_05, "Walking Lunges (Woman)", "طعن دمبل للأرجل", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:legs_06", R.drawable.img_px_legs_06, "Leg Extension (Man)", "رفرفة أمامي أرجل", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:legs_07", R.drawable.img_px_legs_07, "Leg Press Stretch (Man)", "جهاز أرجل مائل", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:legs_08", R.drawable.img_px_legs_08, "Standing Dumbbell Calf (Beard)", "بطات وسمانة واقف", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:legs_09", R.drawable.img_px_legs_09, "Goblet Kettle Squat (Woman)", "سكوات كيتل بيل", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:legs_10", R.drawable.img_px_legs_10, "Split Lunge (Man)", "طعن ثابت دمبل", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:legs_11", R.drawable.img_px_legs_11, "Hack Squat (Bald)", "هاك سكوات", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:legs_12", R.drawable.img_px_legs_12, "Sumo Dumbbell Squat (Woman)", "سومو سكوات دمبل", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:legs_13", R.drawable.img_px_legs_13, "Barbell Hip Thrust (Man)", "دفع حوض بالبار", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:legs_14", R.drawable.img_px_legs_14, "Box Jump (Woman)", "قفز الصندوق للأرجل", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:legs_15", R.drawable.img_px_legs_15, "Bench Step-Up (Man)", "صعود البنش للأرجل", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:legs_16", R.drawable.img_px_legs_16, "Seated Leg Curl (Woman)", "ثني أرجل جالس", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:legs_17", R.drawable.img_px_legs_17, "Adductor Machine (Beard)", "ضغط داخلي للأرجل", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:legs_18", R.drawable.img_px_legs_18, "Seated Calf Press (Bald)", "بطات جالس", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:legs_19", R.drawable.img_px_legs_19, "Lying Hamstring Curl (Man)", "أرجل خلفي نائم", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:legs_20", R.drawable.img_px_legs_20, "Wall Sit Hold (Woman)", "ثبات الجدار للأرجل", MediaCategory.LEGS, "legs"),
    )

  private val cardioItems: List<PixarPresetItem> =
    listOf(
      PixarPresetItem("pixar:cardio_01", R.drawable.img_px_cardio_01, "Treadmill Sprint (Woman)", "جري سريع على السير", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:cardio_02", R.drawable.img_px_cardio_02, "Jump Rope (Bald Boy)", "نط الحبل للولد الأصلع", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:cardio_03", R.drawable.img_px_cardio_03, "Spin Bike (Man)", "دراجة كارديو سريعة", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:cardio_04", R.drawable.img_px_cardio_04, "StairMaster Climb (Beard)", "صعود الدرج الرياضي", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:cardio_05", R.drawable.img_px_cardio_05, "Rowing Machine (Woman)", "جهاز التجديف", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:cardio_06", R.drawable.img_px_cardio_06, "Heavy Boxing Bag (Bald)", "ملاكمة الكيس الثقيل", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:cardio_07", R.drawable.img_px_cardio_07, "Track Run (Boy With Hair)", "جري في المضمار", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:cardio_08", R.drawable.img_px_cardio_08, "Battle Ropes (Woman)", "حبال القوة والكارديو", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:cardio_09", R.drawable.img_px_cardio_09, "Kettlebell Swing (Beard)", "سوينغ كيتل بيل", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:cardio_10", R.drawable.img_px_cardio_10, "Tuck Jump (Boy)", "قفز لياقة عالي", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:cardio_11", R.drawable.img_px_cardio_11, "Shadow Boxing (Man)", "ملاكمة حرة سريعة", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:cardio_12", R.drawable.img_px_cardio_12, "Indoor Cycle (Woman)", "تمرين دراجة داخلي", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:cardio_13", R.drawable.img_px_cardio_13, "Assault Air Bike (Beard)", "دراجة هوائية HIIT", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:cardio_14", R.drawable.img_px_cardio_14, "Sled Push (Woman)", "دفع الزلاجة القتالية", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:cardio_15", R.drawable.img_px_cardio_15, "Sprint Start (Boy)", "انطلاقة سرعة أرضية", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:cardio_16", R.drawable.img_px_cardio_16, "Jumping Jacks (Man)", "قفز حرق دهون", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:cardio_17", R.drawable.img_px_cardio_17, "Agility Ladder (Woman)", "سلم الرشاقة والسرعة", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:cardio_18", R.drawable.img_px_cardio_18, "SkiErg Cardio (Beard)", "جهاز سحب التزلج", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:cardio_19", R.drawable.img_px_cardio_19, "Treadmill Jog (Boy)", "مشي وجري خفيف", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:cardio_20", R.drawable.img_px_cardio_20, "Cooldown Stretch (Man)", "إطالة وتهدئة بعد الجري", MediaCategory.CARDIO, "cardio"),
    )

  private val creatineNutritionItems: List<PixarPresetItem> =
    listOf(
      PixarPresetItem("pixar:creatine_01", R.drawable.img_px_creatine_01, "Scoop Creatine (Bald Boy)", "الولد الأصلع والكرياتين", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:creatine_02", R.drawable.img_px_creatine_02, "5g Creatine Scoop (Man)", "رجل بشعر مع سكوب الكرياتين", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:creatine_03", R.drawable.img_px_creatine_03, "Creatine Shaker (Beard)", "شيكر الكرياتين والماء", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:creatine_04", R.drawable.img_px_creatine_04, "Drink Gym Water (Woman)", "شرب الماء البارد بالنادي", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:creatine_05", R.drawable.img_px_creatine_05, "Lemon Water (Bald Boy)", "ماء بالليمون صباحاً", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:creatine_06", R.drawable.img_px_creatine_06, "Chicken & Rice (Man)", "وجبة دجاج وأرز", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:creatine_07", R.drawable.img_px_creatine_07, "Steak & Potato (Beard)", "وجبة ستيك وبطاطا", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:creatine_08", R.drawable.img_px_creatine_08, "Salmon & Avocado (Woman)", "سلمون وأفوكادو صحي", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:creatine_09", R.drawable.img_px_creatine_09, "Banana Smoothie (Bald Boy)", "سموذي موز وبروتين", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:creatine_10", R.drawable.img_px_creatine_10, "Whey & Chocolate (Man)", "واي بروتين وشوكولاتة", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:creatine_11", R.drawable.img_px_creatine_11, "Egg Breakfast (Beard)", "فطور بيض وتوست", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:creatine_12", R.drawable.img_px_creatine_12, "Oats & Berries (Woman)", "شوفان وتوت صحي", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:creatine_13", R.drawable.img_px_creatine_13, "Energy Pre-Workout (Bald Boy)", "طاقة قبل التمرين", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:creatine_14", R.drawable.img_px_creatine_14, "BCAA Drink (Man)", "مشروب BCAA استشفاء", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:creatine_15", R.drawable.img_px_creatine_15, "Omega-3 & Vitamins (Beard)", "فيتامينات وأوميغا 3", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:creatine_16", R.drawable.img_px_creatine_16, "Meal Prep Boxes (Woman)", "تجهيز علب الوجبات", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:creatine_17", R.drawable.img_px_creatine_17, "Drink Water Bottle (Bald Boy)", "الولد الأصلع يشرب الماء", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:creatine_18", R.drawable.img_px_creatine_18, "Post-Gym Shake (Man)", "شيك بعد التمرين", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:creatine_19", R.drawable.img_px_creatine_19, "Sports Water Jug (Beard)", "جالون ماء الرياضيين", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:creatine_20", R.drawable.img_px_creatine_20, "Healthy Meal Flex (Woman)", "نشاط ووجبة صحية", MediaCategory.CREATINE_NUTRITION, "creatine"),
    )

  private val charactersMixItems: List<PixarPresetItem> =
    listOf(
      chestItems[0],
      chestItems[3],
      chestItems[1],
      chestItems[2],
      backItems[0],
      backItems[4],
      backItems[2],
      backItems[3],
      legItems[0],
      legItems[1],
      legItems[2],
      legItems[3],
      cardioItems[1],
      cardioItems[6],
      cardioItems[2],
      cardioItems[0],
      creatineNutritionItems[0],
      creatineNutritionItems[1],
      creatineNutritionItems[5],
      creatineNutritionItems[16],
    )

  val folders: List<PixarImageFolder> =
    listOf(
      PixarImageFolder(
        id = "chest",
        titleEn = "Chest Exercises",
        titleAr = "تمارين الصدر",
        coverDrawableRes = R.drawable.img_px_chest_01,
        category = MediaCategory.CHEST,
        items = chestItems,
      ),
      PixarImageFolder(
        id = "back",
        titleEn = "Back Exercises",
        titleAr = "تمارين الظهر",
        coverDrawableRes = R.drawable.img_px_back_01,
        category = MediaCategory.BACK,
        items = backItems,
      ),
      PixarImageFolder(
        id = "legs",
        titleEn = "Leg Exercises",
        titleAr = "تمارين الأرجل",
        coverDrawableRes = R.drawable.img_px_legs_01,
        category = MediaCategory.LEGS,
        items = legItems,
      ),
      PixarImageFolder(
        id = "cardio",
        titleEn = "Cardio Exercises",
        titleAr = "تمارين الكارديو",
        coverDrawableRes = R.drawable.img_px_cardio_02,
        category = MediaCategory.CARDIO,
        items = cardioItems,
      ),
      PixarImageFolder(
        id = "creatine",
        titleEn = "Creatine, Meals & Water",
        titleAr = "الكرياتين والوجبات والماء",
        coverDrawableRes = R.drawable.img_px_creatine_01,
        category = MediaCategory.CREATINE_NUTRITION,
        items = creatineNutritionItems,
      ),
      PixarImageFolder(
        id = "characters",
        titleEn = "Bald Boy, Men & Women",
        titleAr = "شخصيات متنوعة للجميع",
        coverDrawableRes = R.drawable.img_px_chest_04,
        category = MediaCategory.CHARACTERS_MIX,
        items = charactersMixItems,
      ),
    )

  val allPixarImages: List<PixarPresetItem> by lazy {
    chestItems + backItems + legItems + cardioItems + creatineNutritionItems
  }

  private val lookupByKey: Map<String, PixarPresetItem> by lazy {
    allPixarImages.associateBy { it.key }
  }

  fun findPixar(key: String?): PixarPresetItem? {
    if (key.isNullOrBlank()) return null
    lookupByKey[key]?.let { return it }
    // Map legacy pre-redesign keys cleanly onto the crisp full-bleed Pixar character images
    return when {
      key == "pixar:chest_front" || key.contains(":front:") -> lookupByKey["pixar:chest_01"]
      key == "pixar:back_workout" || key == "pixar:pullup_lat" || key.contains(":back:") -> lookupByKey["pixar:back_01"]
      key == "pixar:legs" || key.contains(":legs_cardio:") -> lookupByKey["pixar:legs_01"]
      key == "pixar:cardio" -> lookupByKey["pixar:cardio_02"]
      key == "pixar:creatine" || key == "pixar:preworkout" || key.contains(":creatine:") -> lookupByKey["pixar:creatine_01"]
      key == "pixar:meal" || key.contains(":meals:") -> lookupByKey["pixar:creatine_06"]
      key == "pixar:protein_shake" -> lookupByKey["pixar:creatine_10"]
      key == "pixar:water" || key.contains(":water:") -> lookupByKey["pixar:creatine_04"]
      key == "pixar:men_arms" || key.contains(":men:") -> lookupByKey["pixar:chest_07"]
      key == "pixar:men_abs" -> lookupByKey["pixar:chest_08"]
      key == "pixar:women_fitness" || key.contains(":all_people:") -> lookupByKey["pixar:chest_02"]
      key == "pixar:gym_gear" -> lookupByKey["pixar:creatine_03"]
      key == "pixar:gym_hero" || key.startsWith("pxicon:") -> lookupByKey["pixar:chest_04"]
      else -> null
    }
  }

  fun findFolder(folderId: String?): PixarImageFolder? =
    folders.firstOrNull { it.id == folderId }
}
