package com.example.data.catalog

import androidx.compose.ui.graphics.Color
import com.example.data.model.FlashcardCategory
import com.example.data.model.FlashcardItem
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BerryPurpleLight
import com.example.ui.theme.CandyPink
import com.example.ui.theme.CandyPinkLight
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.HoneyGoldLight
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowGreenLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.TealSpark
import com.example.ui.theme.TealSparkLight

object WordsAndNumbersCatalog {

    val numbersCategory = FlashcardCategory(
        id = "cat_numbers",
        titleAr = "الأرقام والعد",
        titleEn = "Numbers 1-12",
        emoji = "١٢٣",
        accentColor = MeadowGreen,
        containerColor = MeadowGreenLight,
        itemType = "number",
        items = listOf(
            numCard(1, "١", "وَاحِد", "One", "⭐"),
            numCard(2, "٢", "اِثْنَان", "Two", "🍎"),
            numCard(3, "٣", "ثَلَاثَة", "Three", "🎈"),
            numCard(4, "٤", "أَرْبَعَة", "Four", "🌼"),
            numCard(5, "٥", "خَمْسَة", "Five", "🦋"),
            numCard(6, "٦", "سِتَّة", "Six", "🍓"),
            numCard(7, "٧", "سَبْعَة", "Seven", "🌈"),
            numCard(8, "٨", "ثَمَانِيَة", "Eight", "🐝"),
            numCard(9, "٩", "تِسْعَة", "Nine", "🍪"),
            numCard(10, "١٠", "عَشَرَة", "Ten", "💎"),
            numCard(11, "١١", "أَحَدَ عَشَر", "Eleven", "🐥"),
            numCard(12, "١٢", "اِثْنَا عَشَر", "Twelve", "🚀")
        )
    )

    val animalsCategory = FlashcardCategory(
        id = "cat_animals",
        titleAr = "الحيوانات",
        titleEn = "Animals",
        emoji = "🦁",
        accentColor = BerryPurple,
        containerColor = BerryPurpleLight,
        itemType = "word",
        items = listOf(
            wordCard("ani_lion", "🦁", "أَسَد", "Lion", "Asad", "الأسد ملك الغابة القوي", "The lion is strong"),
            wordCard("ani_cat", "🐱", "قِطَّة", "Cat", "Qitta", "القطة تحب اللعب", "The cat loves to play"),
            wordCard("ani_dog", "🐶", "كَلْب", "Dog", "Kalb", "الكلب صديق وفي", "The dog is a loyal friend"),
            wordCard("ani_rabbit", "🐰", "أَرْنَب", "Rabbit", "Arnab", "الأرنب يقفز بسرعة", "The rabbit jumps fast"),
            wordCard("ani_elephant", "🐘", "فِيل", "Elephant", "Feel", "الفيل كبير وذكي", "The elephant is big and smart"),
            wordCard("ani_giraffe", "🦒", "زَرَافَة", "Giraffe", "Zarafa", "الزرافة تأكل أوراق الشجر", "The giraffe eats leaves"),
            wordCard("ani_dolphin", "🐬", "دُولْفِين", "Dolphin", "Dolphin", "الدولفين يسبح بمرح", "The dolphin swims happily"),
            wordCard("ani_owl", "🦉", "بُومَة", "Owl", "Booma", "البومة حكيمة وتسهر ليلاً", "The owl is wise at night"),
            wordCard("ani_bird", "🐦", "عُصْفُور", "Bird", "Usfoor", "العصفور يغرد فوق الشجرة", "The bird sings in the tree"),
            wordCard("ani_turtle", "🐢", "سُلَحْفَاة", "Turtle", "Sulahfat", "السلحفاة تمشي بهدوء", "The turtle walks slowly")
        )
    )

    val fruitsCategory = FlashcardCategory(
        id = "cat_fruits",
        titleAr = "الفواكه والخضار",
        titleEn = "Fruits & Veggies",
        emoji = "🍓",
        accentColor = CandyPink,
        containerColor = CandyPinkLight,
        itemType = "word",
        items = listOf(
            wordCard("fr_apple", "🍎", "تُفَّاحَة", "Apple", "Tuffaha", "تفاحة مقرمشة وصحية", "A crunchy healthy apple"),
            wordCard("fr_banana", "🍌", "مَوْز", "Banana", "Mawz", "الموز يعطينا الطاقة", "Bananas give us energy"),
            wordCard("fr_straw", "🍓", "فَرَاوْلَة", "Strawberry", "Farawla", "فراولة حمراء حلوة", "A sweet red strawberry"),
            wordCard("fr_orange", "🍊", "بُرْتُقَالَة", "Orange", "Burtuqala", "برتقالة غنية بالفيتامين", "An orange full of vitamin C"),
            wordCard("fr_water", "🍉", "بِطِّيخ", "Watermelon", "Bateekh", "بطيخ منعش في الصيف", "Fresh watermelon in summer"),
            wordCard("fr_grapes", "🍇", "عِنَب", "Grapes", "Enab", "عنقود عنب لذيذ", "A yummy bunch of grapes"),
            wordCard("fr_carrot", "🥕", "جَزَر", "Carrot", "Jazar", "الجزر يقوي البصر", "Carrots are good for eyes"),
            wordCard("fr_broccoli", "🥦", "بْرُوكْلِي", "Broccoli", "Broccoli", "بروكلي أخضر مفيد", "Green broccoli is healthy")
        )
    )

    val colorsCategory = FlashcardCategory(
        id = "cat_colors",
        titleAr = "الألوان",
        titleEn = "Colors",
        emoji = "🎨",
        accentColor = HoneyGold,
        containerColor = HoneyGoldLight,
        itemType = "word",
        items = listOf(
            colorCard("col_red", "❤️", "أَحْمَر", "Red", "Ahmar", Color(0xFFEF4444)),
            colorCard("col_blue", "💙", "أَزْرَق", "Blue", "Azraq", SkyBlue),
            colorCard("col_green", "💚", "أَخْضَر", "Green", "Akhdar", MeadowGreen),
            colorCard("col_yellow", "💛", "أَصْفَر", "Yellow", "Asfar", Color(0xFFFACC15)),
            colorCard("col_orange", "🧡", "بُرْتُقَالِي", "Orange", "Burtuqali", Color(0xFFFF7C2C)),
            colorCard("col_purple", "💜", "بَنَفْسَجِي", "Purple", "Banafsaji", BerryPurple),
            colorCard("col_pink", "💗", "وَرْدِي", "Pink", "Wardi", CandyPink),
            colorCard("col_brown", "🤎", "بُنِّي", "Brown", "Bunni", Color(0xFF8D5B4C))
        )
    )

    val shapesAndTransportCategory = FlashcardCategory(
        id = "cat_shapes_vehicles",
        titleAr = "الأشكال والمواصلات",
        titleEn = "Shapes & Vehicles",
        emoji = "🚀",
        accentColor = TealSpark,
        containerColor = TealSparkLight,
        itemType = "word",
        items = listOf(
            wordCard("sh_circle", "⭕", "دَائِرَة", "Circle", "Da'ira", "مثل الكرة والشمس", "Like a ball and the sun"),
            wordCard("sh_square", "🟦", "مُرَبَّع", "Square", "Murabba", "له أربعة أضلاع متساوية", "Has four equal sides"),
            wordCard("sh_triangle", "🔺", "مُثَلَّث", "Triangle", "Muthallath", "له ثلاثة أضلاع", "Has three sides"),
            wordCard("sh_star", "⭐", "نَجْمَة", "Star", "Najma", "تلمع في السماء", "Shines in the sky"),
            wordCard("sh_heart", "❤️", "قَلْب", "Heart", "Qalb", "رمز الحب واللطف", "A symbol of kindness"),
            wordCard("veh_car", "🚗", "سَيَّارَة", "Car", "Sayyara", "تسير على الطريق", "Drives on the road"),
            wordCard("veh_bus", "🚌", "حَافِلَة", "Bus", "Hafila", "تأخذنا إلى المدرسة", "Takes us to school"),
            wordCard("veh_rocket", "🚀", "صَارُوخ", "Rocket", "Sarookh", "يطير نحو الفضاء", "Flies to outer space"),
            wordCard("veh_ship", "🚢", "سَفِينَة", "Ship", "Safeena", "تبحر فوق الأمواج", "Sails across the waves")
        )
    )

    val allCategories: List<FlashcardCategory> = listOf(
        AlphabetCatalog.arabicAlphabet,
        AlphabetCatalog.englishAlphabet,
        numbersCategory,
        animalsCategory,
        fruitsCategory,
        colorsCategory,
        shapesAndTransportCategory
    )

    val allItems: List<FlashcardItem>
        get() = allCategories.flatMap { it.items }

    private fun numCard(value: Int, symbolAr: String, wordAr: String, wordEn: String, emoji: String) =
        FlashcardItem(
            id = "num_$value",
            symbol = "$symbolAr / $value",
            emoji = emoji,
            titleAr = wordAr,
            titleEn = wordEn,
            pronunciationAr = wordAr,
            pronunciationEn = wordEn,
            exampleAr = "هيا نعد حتى $wordAr!",
            exampleEn = "Let's count to $wordEn!",
            speakAr = "الرقم $wordAr",
            speakEn = "Number $wordEn",
            countValue = value
        )

    private fun wordCard(
        id: String,
        emoji: String,
        wordAr: String,
        wordEn: String,
        pronAr: String,
        exampleAr: String,
        exampleEn: String
    ) = FlashcardItem(
        id = id,
        symbol = emoji,
        emoji = emoji,
        titleAr = wordAr,
        titleEn = wordEn,
        pronunciationAr = pronAr,
        pronunciationEn = wordEn,
        exampleAr = exampleAr,
        exampleEn = exampleEn,
        speakAr = "$wordAr. $exampleAr",
        speakEn = "$wordEn. $exampleEn"
    )

    private fun colorCard(
        id: String,
        emoji: String,
        wordAr: String,
        wordEn: String,
        pronAr: String,
        color: Color
    ) = FlashcardItem(
        id = id,
        symbol = emoji,
        emoji = emoji,
        titleAr = "اللون $wordAr",
        titleEn = wordEn,
        pronunciationAr = pronAr,
        pronunciationEn = wordEn,
        exampleAr = "هذا هو اللون $wordAr الجميل",
        exampleEn = "This is the lovely color $wordEn",
        speakAr = "اللون $wordAr",
        speakEn = "The color $wordEn",
        colorSwatch = color
    )
}
