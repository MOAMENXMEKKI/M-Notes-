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
  ARMS_SHOULDERS,
  BACK,
  LEGS,
  CARDIO,
  ABS_CORE,
  CREATINE_NUTRITION,
  MEN_FEATURED,
}

object PixarMediaCatalog {
  const val PREFIX_PIXAR = "pixar:"

  private val chestItems: List<PixarPresetItem> =
    listOf(
      PixarPresetItem("pixar:real_chest_01", R.drawable.img_real_chest_01, "Barbell Bench Press (Brick Gym)", "بنش بار · نادي طوب", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:real_chest_02", R.drawable.img_real_chest_02, "Incline Dumbbell (City Skyline)", "صدر عالي دمبل · إطلالة مدينة", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:real_chest_03", R.drawable.img_real_chest_03, "Cable Crossover (Dark Gold Gym)", "تفتيح كيبل · نادي داكن", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:real_chest_04", R.drawable.img_real_chest_04, "Weighted Chest Dips (Sunset Park)", "متوازي بالأوزان · حديقة غروب", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:real_chest_05", R.drawable.img_real_chest_05, "Pec Deck Machine (White Studio)", "جهاز الفراشة · استوديو أبيض", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:real_chest_06", R.drawable.img_real_chest_06, "Diamond Push-Ups (Green Turf)", "ضغط ضيق · عشب النادي", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:real_chest_07", R.drawable.img_real_chest_07, "Incline Smith Press (Concrete Gym)", "سميث صدر عالي · نادي خرساني", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:real_chest_08", R.drawable.img_real_chest_08, "Landmine Chest Press (Wood Gym)", "لاندماين صدر · خلفية خشبية", MediaCategory.CHEST, "chest"),
      PixarPresetItem("pixar:real_chest_09", R.drawable.img_real_chest_09, "Flat Dumbbell Fly (Luxury Club)", "تفتيح دمبل · صالة حديثة", MediaCategory.CHEST, "chest"),
    )

  private val armsItems: List<PixarPresetItem> =
    listOf(
      PixarPresetItem("pixar:real_arms_01", R.drawable.img_real_arms_01, "Barbell Bicep Curl (Iron Gym)", "بايسبس بار · صالة حديد", MediaCategory.ARMS_SHOULDERS, "arms"),
      PixarPresetItem("pixar:real_arms_02", R.drawable.img_real_arms_02, "Dumbbell Shoulder Press (Window)", "كتف دمبل · صالة مشمسة", MediaCategory.ARMS_SHOULDERS, "arms"),
      PixarPresetItem("pixar:real_arms_03", R.drawable.img_real_arms_03, "Rope Tricep Pushdown (Dark Gym)", "ترايسبس حبل · صالة داكنة", MediaCategory.ARMS_SHOULDERS, "arms"),
      PixarPresetItem("pixar:real_arms_04", R.drawable.img_real_arms_04, "Hammer Curls (Brick Loft)", "هامر دمبل · نادي طوب", MediaCategory.ARMS_SHOULDERS, "arms"),
      PixarPresetItem("pixar:real_arms_05", R.drawable.img_real_arms_05, "Lateral Dumbbell Raises (Mirror)", "رفرفة جانبي كتف · مرآة", MediaCategory.ARMS_SHOULDERS, "arms"),
      PixarPresetItem("pixar:real_arms_06", R.drawable.img_real_arms_06, "Preacher EZ-Bar Curl (Power Club)", "لاري بايسبس · صالة قوة", MediaCategory.ARMS_SHOULDERS, "arms"),
      PixarPresetItem("pixar:real_arms_07", R.drawable.img_real_arms_07, "Overhead Tricep Ext (Rooftop)", "ترايسبس علوي · سطح مفتوح", MediaCategory.ARMS_SHOULDERS, "arms"),
      PixarPresetItem("pixar:real_arms_08", R.drawable.img_real_arms_08, "Rear Delt Fly (Concrete Studio)", "كتف خلفي دمبل · خرسانة", MediaCategory.ARMS_SHOULDERS, "arms"),
      PixarPresetItem("pixar:real_arms_09", R.drawable.img_real_arms_09, "Heavy Farmer Walk (Turf Lane)", "حمل الأوزان · مضمار النادي", MediaCategory.ARMS_SHOULDERS, "arms"),
    )

  private val backItems: List<PixarPresetItem> =
    listOf(
      PixarPresetItem("pixar:real_back_01", R.drawable.img_real_back_01, "Wide Lat Pulldown (Iron Gym)", "سحب عالي واسع · صالة حديد", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:real_back_02", R.drawable.img_real_back_02, "Barbell Deadlift (Power Platform)", "ديدليفت بار · منصة القوة", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:real_back_03", R.drawable.img_real_back_03, "Single-Arm Row (Sunlit Loft)", "منشار دمبل · صالة مشمسة", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:real_back_04", R.drawable.img_real_back_04, "Outdoor Pull-Ups (Golden Hour)", "عقلة خارجية · وقت الغروب", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:real_back_05", R.drawable.img_real_back_05, "Seated Cable Row (Emerald Gym)", "سحب أرضي جالس · نادي أخضر", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:real_back_06", R.drawable.img_real_back_06, "T-Bar Landmine Row (Brick Box)", "تي بار ظهر · طوب كلاسيكي", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:real_back_07", R.drawable.img_real_back_07, "Standing Face Pull (White Club)", "سحب حبل ظهر وكتف", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:real_back_08", R.drawable.img_real_back_08, "Bent-Over Barbell Row (Concrete)", "تجديف بار للظهر", MediaCategory.BACK, "back"),
      PixarPresetItem("pixar:real_back_09", R.drawable.img_real_back_09, "Heavy Dumbbell Shrugs (Mirror)", "ترابيس دمبل · أمام المرآة", MediaCategory.BACK, "back"),
    )

  private val legItems: List<PixarPresetItem> =
    listOf(
      PixarPresetItem("pixar:real_legs_01", R.drawable.img_real_legs_01, "Barbell Back Squat (Brick Gym)", "سكوات بار · نادي طوب", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:real_legs_02", R.drawable.img_real_legs_02, "45° Leg Press (City Window)", "دفع أرجل · نوافذ بانوراما", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:real_legs_03", R.drawable.img_real_legs_03, "Romanian Deadlift (Oak Platform)", "ديدليفت أرجل · منصة خشبية", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:real_legs_04", R.drawable.img_real_legs_04, "Walking Lunges (Green Turf)", "طعن دمبل · مضمار عشب", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:real_legs_05", R.drawable.img_real_legs_05, "Leg Extension (Navy Studio)", "رفرفة أمامي · صالة زرقاء", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:real_legs_06", R.drawable.img_real_legs_06, "Standing Calf Raise (Bright Hall)", "سمانة وبطات · صالة مضيئة", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:real_legs_07", R.drawable.img_real_legs_07, "Goblet Squat (Outdoor Yard)", "سكوات كيتل · ساحة خارجية", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:real_legs_08", R.drawable.img_real_legs_08, "Bulgarian Split Squat (Studio)", "سكوات بلغاري · دمبل", MediaCategory.LEGS, "legs"),
      PixarPresetItem("pixar:real_legs_09", R.drawable.img_real_legs_09, "Explosive Box Jump (Stadium)", "قفز الصندوق · ملعب مفتوح", MediaCategory.LEGS, "legs"),
    )

  private val cardioItems: List<PixarPresetItem> =
    listOf(
      PixarPresetItem("pixar:real_cardio_01", R.drawable.img_real_cardio_01, "Treadmill Sprint (Ocean Sunset)", "جري سير · غروب البحر", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:real_cardio_02", R.drawable.img_real_cardio_02, "Speed Jump Rope (Boxing Club)", "نط الحبل · نادي ملاكمة", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:real_cardio_03", R.drawable.img_real_cardio_03, "HIIT Spin Bike (Neon Studio)", "دراجة سريعة · إضاءة حيوية", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:real_cardio_04", R.drawable.img_real_cardio_04, "StairMaster Climb (Glass Atrium)", "صعود الدرج · صالة زجاجية", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:real_cardio_05", R.drawable.img_real_cardio_05, "Rowing Machine (Lake Boathouse)", "جهاز تجديف · إطلالة بحيرة", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:real_cardio_06", R.drawable.img_real_cardio_06, "Heavy Bag Boxing (Ring Spot)", "ملاكمة الكيس · حلبة إضاءة", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:real_cardio_07", R.drawable.img_real_cardio_07, "Track Sprint (Sunny Stadium)", "سباق مضمار · سماء صافية", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:real_cardio_08", R.drawable.img_real_cardio_08, "Battle Ropes (Black Turf)", "حبال القوة · صالة داكنة", MediaCategory.CARDIO, "cardio"),
      PixarPresetItem("pixar:real_cardio_09", R.drawable.img_real_cardio_09, "Kettlebell Swing (Brick Loft)", "سوينغ كيتل · صالة مشرقة", MediaCategory.CARDIO, "cardio"),
    )

  private val absItems: List<PixarPresetItem> =
    listOf(
      PixarPresetItem("pixar:real_abs_01", R.drawable.img_real_abs_01, "Forearm Plank Hold (Sunny Loft)", "بلانك معدة · صالة مشمسة", MediaCategory.ABS_CORE, "abs"),
      PixarPresetItem("pixar:real_abs_02", R.drawable.img_real_abs_02, "Hanging Leg Raises (Pull Bar)", "رفع أرجل معلق · عقلة", MediaCategory.ABS_CORE, "abs"),
      PixarPresetItem("pixar:real_abs_03", R.drawable.img_real_abs_03, "Ab Wheel Rollout (Green Turf)", "عجلة البطن · عشب النادي", MediaCategory.ABS_CORE, "abs"),
      PixarPresetItem("pixar:real_abs_04", R.drawable.img_real_abs_04, "Cable Rope Crunch (Dark Gym)", "كرانش كيبل · نادي داكن", MediaCategory.ABS_CORE, "abs"),
      PixarPresetItem("pixar:real_abs_05", R.drawable.img_real_abs_05, "Weighted Decline Sit-Ups (Brick)", "معدة مائل بوزن · طوب", MediaCategory.ABS_CORE, "abs"),
      PixarPresetItem("pixar:real_abs_06", R.drawable.img_real_abs_06, "Plate Russian Twists (Studio)", "لف خواصر بوزن · بساط", MediaCategory.ABS_CORE, "abs"),
      PixarPresetItem("pixar:real_abs_07", R.drawable.img_real_abs_07, "Captain's Chair Knee Raises", "رفع ركبتين · جهاز معدة", MediaCategory.ABS_CORE, "abs"),
      PixarPresetItem("pixar:real_abs_08", R.drawable.img_real_abs_08, "Mobility & Stretch (Rooftop)", "تمدد ومرونة · سطح مشمس", MediaCategory.ABS_CORE, "abs"),
      PixarPresetItem("pixar:real_abs_09", R.drawable.img_real_abs_09, "Medicine Ball Slam (Athletic)", "رمي كرة طبية · طاقة عالية", MediaCategory.ABS_CORE, "abs"),
    )

  private val nutritionItems: List<PixarPresetItem> =
    listOf(
      PixarPresetItem("pixar:real_nutrition_01", R.drawable.img_real_nutrition_01, "Creatine Scoop (Sunny Kitchen)", "سكوب كرياتين · مطبخ مشمس", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:real_nutrition_02", R.drawable.img_real_nutrition_02, "Protein Shaker (Locker Room)", "شيكر بروتين · غرفة التبديل", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:real_nutrition_03", R.drawable.img_real_nutrition_03, "Track Hydration (Outdoor Track)", "شرب الماء · مضمار الجري", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:real_nutrition_04", R.drawable.img_real_nutrition_04, "Chicken & Rice Bowl (Oak Table)", "وجبة دجاج وأرز · طاولة خشب", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:real_nutrition_05", R.drawable.img_real_nutrition_05, "Steak & Sweet Potato Plate", "ستيك وبطاطا · وجبة بروتين", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:real_nutrition_06", R.drawable.img_real_nutrition_06, "Banana Whey Smoothie (Marble)", "سموذي بروتين · رخام المطبخ", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:real_nutrition_07", R.drawable.img_real_nutrition_07, "Gym Water Bottle & Dumbbells", "زجاجة ماء بجانب الأوزان", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:real_nutrition_08", R.drawable.img_real_nutrition_08, "Eggs & Oats Power Breakfast", "فطور بيض وشوفان · الصباح", MediaCategory.CREATINE_NUTRITION, "creatine"),
      PixarPresetItem("pixar:real_nutrition_09", R.drawable.img_real_nutrition_09, "Creatine Tub & Meal Prep", "كرياتين وعلب الوجبات والفيتامينات", MediaCategory.CREATINE_NUTRITION, "creatine"),
    )

  private val menFeaturedItems: List<PixarPresetItem> =
    listOf(
      chestItems[0],
      chestItems[1],
      armsItems[0],
      armsItems[4],
      backItems[0],
      backItems[3],
      legItems[0],
      legItems[8],
      cardioItems[0],
      cardioItems[5],
      absItems[1],
      nutritionItems[0],
    )

  val folders: List<PixarImageFolder> =
    listOf(
      PixarImageFolder(
        id = "chest",
        titleEn = "Chest · Real Men",
        titleAr = "صدر · رجال حقيقيون",
        coverDrawableRes = R.drawable.img_real_chest_01,
        category = MediaCategory.CHEST,
        items = chestItems,
      ),
      PixarImageFolder(
        id = "arms",
        titleEn = "Arms & Shoulders · Men",
        titleAr = "ذراع وكتف · رجال",
        coverDrawableRes = R.drawable.img_real_arms_05,
        category = MediaCategory.ARMS_SHOULDERS,
        items = armsItems,
      ),
      PixarImageFolder(
        id = "back",
        titleEn = "Back · Real Men",
        titleAr = "ظهر · رجال حقيقيون",
        coverDrawableRes = R.drawable.img_real_back_01,
        category = MediaCategory.BACK,
        items = backItems,
      ),
      PixarImageFolder(
        id = "legs",
        titleEn = "Legs · Real Men",
        titleAr = "أرجل · رجال حقيقيون",
        coverDrawableRes = R.drawable.img_real_legs_01,
        category = MediaCategory.LEGS,
        items = legItems,
      ),
      PixarImageFolder(
        id = "cardio",
        titleEn = "Cardio & Boxing · Men",
        titleAr = "كارديو وملاكمة · رجال",
        coverDrawableRes = R.drawable.img_real_cardio_06,
        category = MediaCategory.CARDIO,
        items = cardioItems,
      ),
      PixarImageFolder(
        id = "abs",
        titleEn = "Abs & Core · Real Men",
        titleAr = "معدة ولياقة · رجال",
        coverDrawableRes = R.drawable.img_real_abs_02,
        category = MediaCategory.ABS_CORE,
        items = absItems,
      ),
      PixarImageFolder(
        id = "creatine",
        titleEn = "Creatine, Meals & Water",
        titleAr = "كرياتين ووجبات وماء",
        coverDrawableRes = R.drawable.img_real_nutrition_01,
        category = MediaCategory.CREATINE_NUTRITION,
        items = nutritionItems,
      ),
      PixarImageFolder(
        id = "men_featured",
        titleEn = "For Men Only · Best 12",
        titleAr = "للرجال فقط · مختارات",
        coverDrawableRes = R.drawable.img_real_chest_02,
        category = MediaCategory.MEN_FEATURED,
        items = menFeaturedItems,
      ),
    )

  val allPixarImages: List<PixarPresetItem> by lazy {
    chestItems + armsItems + backItems + legItems + cardioItems + absItems + nutritionItems
  }

  private val lookupByKey: Map<String, PixarPresetItem> by lazy {
    allPixarImages.associateBy { it.key }
  }

  fun findPixar(key: String?): PixarPresetItem? {
    if (key.isNullOrBlank()) return null
    lookupByKey[key]?.let { return it }
    return when {
      key.startsWith("pixar:men_chest_") || key.startsWith("pixar:chest_") || key == "pixar:chest_front" || key.contains(":front:") -> {
        val num = key.substringAfterLast("_").toIntOrNull()?.let { ((it - 1) % chestItems.size) } ?: 0
        chestItems[num]
      }
      key.startsWith("pixar:men_arms_") || key == "pixar:men_arms" -> {
        val num = key.substringAfterLast("_").toIntOrNull()?.let { ((it - 1) % armsItems.size) } ?: 0
        armsItems[num]
      }
      key.startsWith("pixar:men_back_") || key.startsWith("pixar:back_") || key == "pixar:back_workout" || key == "pixar:pullup_lat" || key.contains(":back:") -> {
        val num = key.substringAfterLast("_").toIntOrNull()?.let { ((it - 1) % backItems.size) } ?: 0
        backItems[num]
      }
      key.startsWith("pixar:men_legs_") || key.startsWith("pixar:legs_") || key == "pixar:legs" || key.contains(":legs_cardio:") -> {
        val num = key.substringAfterLast("_").toIntOrNull()?.let { ((it - 1) % legItems.size) } ?: 0
        legItems[num]
      }
      key.startsWith("pixar:men_cardio_") || key.startsWith("pixar:cardio_") || key == "pixar:cardio" -> {
        val num = key.substringAfterLast("_").toIntOrNull()?.let { ((it - 1) % cardioItems.size) } ?: 0
        cardioItems[num]
      }
      key == "pixar:men_abs" -> absItems[1]
      key.startsWith("pixar:men_nutrition_") || key.startsWith("pixar:creatine_") || key == "pixar:creatine" || key == "pixar:preworkout" || key.contains(":creatine:") -> {
        val num = key.substringAfterLast("_").toIntOrNull()?.let { ((it - 1) % nutritionItems.size) } ?: 0
        nutritionItems[num]
      }
      key == "pixar:meal" || key.contains(":meals:") -> nutritionItems[3]
      key == "pixar:protein_shake" -> nutritionItems[1]
      key == "pixar:water" || key.contains(":water:") -> nutritionItems[2]
      key.contains(":men:") || key == "pixar:gym_hero" -> chestItems[1]
      else -> chestItems[0]
    }
  }

  fun findFolder(folderId: String?): PixarImageFolder? =
    folders.firstOrNull { it.id == folderId }
}
