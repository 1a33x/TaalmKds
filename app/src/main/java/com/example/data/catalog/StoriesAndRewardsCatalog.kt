package com.example.data.catalog

import com.example.R
import com.example.data.model.BadgeDefinition
import com.example.data.model.GameDefinition
import com.example.data.model.StickerItem
import com.example.data.model.StoryItem
import com.example.data.model.StoryPage
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BerryPurpleLight
import com.example.ui.theme.CandyPink
import com.example.ui.theme.CandyPinkLight
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.HoneyGoldLight
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowGreenLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.SunOrange
import com.example.ui.theme.SunOrangeLight
import com.example.ui.theme.TealSpark
import com.example.ui.theme.TealSparkLight

object StoriesAndRewardsCatalog {

    val stories: List<StoryItem> = listOf(
        StoryItem(
            id = "story_rabbit_bird",
            titleAr = "الأرنب والعصفور والتفاح",
            titleEn = "The Rabbit & The Bird",
            summaryAr = "قصة جميلة عن المشاركة والصداقة في الغابة الخضراء",
            moralAr = "المشاركة تجعلنا سعداء جميعاً!",
            durationLabel = "٣ دقائق",
            emoji = "🐰",
            coverRes = R.drawable.img_story_forest,
            accentColor = MeadowGreen,
            containerColor = MeadowGreenLight,
            pages = listOf(
                StoryPage(
                    emoji = "🌳",
                    textAr = "في صباحٍ مشمس، خرج الأرنب الأبيض الصغير يبحث عن طعامٍ لذيذ تحت شجرة التفاح الكبيرة.",
                    textEn = "One sunny morning, the little white rabbit went looking for yummy apples under a big magic tree.",
                    bgTint = MeadowGreenLight,
                    imageRes = R.drawable.img_story_forest
                ),
                StoryPage(
                    emoji = "🍎",
                    textAr = "وجد الأرنب سلةً مليئة بالتفاح الأحمر اللامع! قال الأرنب بفرح: ما أجمل هذه التفاحات!",
                    textEn = "He found a basket full of shiny red apples! The rabbit smiled and said: What lovely apples!",
                    bgTint = SunOrangeLight,
                    imageRes = R.drawable.img_story_forest
                ),
                StoryPage(
                    emoji = "🐦",
                    textAr = "جاء العصفور الأصفر الصغير يغرد: صباح الخير يا صديقي! هل أستطيع أن آكل معك؟",
                    textEn = "A cute yellow bird sang: Good morning, friend! May I share an apple with you?",
                    bgTint = HoneyGoldLight,
                    imageRes = R.drawable.img_story_forest
                ),
                StoryPage(
                    emoji = "💛",
                    textAr = "ابتسم الأرنب وأعطاه تفاحة حمراء كبيرة، وأكلا معاً تحت الفراشات الملونة بسعادة!",
                    textEn = "The rabbit happily shared a big red apple. They ate together under the colorful butterflies!",
                    bgTint = SkyBlueLight,
                    imageRes = R.drawable.img_home_banner
                )
            )
        ),
        StoryItem(
            id = "story_space_cat",
            titleAr = "القطة رائدة الفضاء",
            titleEn = "Space Cat's Journey",
            summaryAr = "رحلة خيالية بين النجوم والكواكب لتعلم الألوان والأرقام",
            moralAr = "الفضول وحب المعرفة يفتحان لنا أبواب السماء!",
                    durationLabel = "٤ دقائق",
            emoji = "🚀",
            coverRes = R.drawable.img_story_space,
            accentColor = BerryPurple,
            containerColor = BerryPurpleLight,
            pages = listOf(
                StoryPage(
                    emoji = "🐱",
                    textAr = "ارتدت القطة المشمشية بدلة الفضاء اللامعة وركبت صاروخها الأحمر الصغير.",
                    textEn = "The cute orange kitten put on her shiny space suit and stepped into her little red rocket.",
                    bgTint = BerryPurpleLight,
                    imageRes = R.drawable.img_story_space
                ),
                StoryPage(
                    emoji = "🌙",
                    textAr = "انطلق الصاروخ: واحد، اثنان، ثلاثة! طارت القطة بجانب القمر الهلال المبتسم.",
                    textEn = "Blast off: One, two, three! She floated gently right next to the smiling crescent moon.",
                    bgTint = SkyBlueLight,
                    imageRes = R.drawable.img_story_space
                ),
                StoryPage(
                    emoji = "🪐",
                    textAr = "رأت كوكباً أخضر وكوكباً وردياً بحلقات جميلة، وعدّت خمس نجوم ذهبية لامعة!",
                    textEn = "She saw a green planet and a pink ringed planet, and counted five sparkling golden stars!",
                    bgTint = BerryPurpleLight,
                    imageRes = R.drawable.img_story_space
                ),
                StoryPage(
                    emoji = "🏠",
                    textAr = "لوّحت القطة للقمر قائلة: تصبح على خير يا صديقي! ثم عادت سالمة إلى بيتها الدافئ.",
                    textEn = "She waved at the moon and whispered: Goodnight, friend! Then flew safely back home.",
                    bgTint = SunOrangeLight,
                    imageRes = R.drawable.img_welcome_mascot
                )
            )
        ),
        StoryItem(
            id = "story_leo_boo",
            titleAr = "مغامرة ليو وبو",
            titleEn = "Leo & Boo's Adventure",
            summaryAr = "تعلم الكلمات السحرية: من فضلك، شكراً، ومرحباً!",
            moralAr = "الكلمات اللطيفة تنشر الفرح في قلوب الجميع.",
            durationLabel = "٣ دقائق",
            emoji = "🦁",
            coverRes = R.drawable.img_welcome_mascot,
            accentColor = SunOrange,
            containerColor = SunOrangeLight,
            pages = listOf(
                StoryPage(
                    emoji = "👋",
                    textAr = "التقى الأسد الصغير ليو بالبومة اللطيفة بو في الحديقة وقالا معاً: أهلاً ومرحباً!",
                    textEn = "Little lion Leo met friendly owl Boo in the garden and both shouted: Hello and welcome!",
                    bgTint = SunOrangeLight,
                    imageRes = R.drawable.img_welcome_mascot
                ),
                StoryPage(
                    emoji = "📖",
                    textAr = "وجد الصديقان كتاباً سحرياً مفتوحاً يخرج منه قوس قزح وحروف عربية وإنجليزية!",
                    textEn = "The two friends discovered a magical open book glowing with rainbows and alphabet letters!",
                    bgTint = SkyBlueLight,
                    imageRes = R.drawable.img_home_banner
                ),
                StoryPage(
                    emoji = "🙏",
                    textAr = "قالت بو: من فضلك يا ليو، اقرأ لي هذا الحرف! قال ليو: بكل سرور، شكراً لاهتمامك!",
                    textEn = "Boo asked: Please Leo, read this letter with me! Leo smiled: Of course! Thank you for asking!",
                    bgTint = MeadowGreenLight,
                    imageRes = R.drawable.img_welcome_mascot
                ),
                StoryPage(
                    emoji = "⭐",
                    textAr = "تعلم ليو وبو الكثير من الكلمات السحرية واحتفلا بالنجوم الذهبية مع الأطفال الأبطال!",
                    textEn = "Leo and Boo learned many magical words and celebrated with golden stars and confetti!",
                    bgTint = HoneyGoldLight,
                    imageRes = R.drawable.img_home_banner
                )
            )
        ),
        StoryItem(
            id = "story_rainbow_book",
            titleAr = "سر الكتاب الملوّن",
            titleEn = "The Rainbow Book",
            summaryAr = "اكتشف ألوان قوس قزح السبعة باللغتين العربية والإنجليزية",
            moralAr = "كل لون فريد وجميل مثل كل طفل في العالم!",
            durationLabel = "٣ دقائق",
            emoji = "🌈",
            coverRes = R.drawable.img_home_banner,
            accentColor = SkyBlue,
            containerColor = SkyBlueLight,
            pages = listOf(
                StoryPage(
                    emoji = "☁️",
                    textAr = "بعد المطر اللطيف، ظهرت غيمة مبتسمة وفتحت كتاب الألوان في وسط الحقل الأخضر.",
                    textEn = "After the gentle rain, a smiling cloud appeared and opened the book of colors in the meadow.",
                    bgTint = SkyBlueLight,
                    imageRes = R.drawable.img_home_banner
                ),
                StoryPage(
                    emoji = "❤️",
                    textAr = "خرج اللون الأحمر كالتفاحة، والبرتقالي كالبرتقالة، والأصفر كالشمس المشرقة!",
                    textEn = "Out jumped Red like an apple, Orange like citrus, and Yellow like the warm sunshine!",
                    bgTint = SunOrangeLight,
                    imageRes = R.drawable.img_home_banner
                ),
                StoryPage(
                    emoji = "💙",
                    textAr = "ثم انضم الأخضر والأزرق والبنفسجي ليصنعوا معاً قوس قزح مدهشاً في السماء!",
                    textEn = "Then Green, Blue, and Purple joined in to paint a breathtaking rainbow across the sky!",
                    bgTint = BerryPurpleLight,
                    imageRes = R.drawable.img_home_banner
                )
            )
        )
    )

    val games: List<GameDefinition> = listOf(
        GameDefinition(
            id = "game_memory",
            titleAr = "لعبة الذاكرة",
            titleEn = "Memory Match",
            descAr = "اقلب البطاقات وطابق الكلمة مع صورتها!",
            emoji = "🧠",
            accentColor = BerryPurple,
            containerColor = BerryPurpleLight
        ),
        GameDefinition(
            id = "game_sound_quiz",
            titleAr = "اختبار الصوت",
            titleEn = "Sound Quiz",
            descAr = "استمع للنطق واختر الصورة الصحيحة",
            emoji = "🔊",
            accentColor = SkyBlue,
            containerColor = SkyBlueLight
        ),
        GameDefinition(
            id = "game_counting",
            titleAr = "عدّ النجوم والأشياء",
            titleEn = "Fun Counting",
            descAr = "عدّ العناصر الجميلة واختر الرقم",
            emoji = "🔢",
            accentColor = MeadowGreen,
            containerColor = MeadowGreenLight
        ),
        GameDefinition(
            id = "game_colors",
            titleAr = "بطل الألوان",
            titleEn = "Color Match",
            descAr = "طابق اسم اللون بالعربية والإنجليزية",
            emoji = "🎨",
            accentColor = CandyPink,
            containerColor = CandyPinkLight
        ),
        GameDefinition(
            id = "game_missing_letter",
            titleAr = "أكمل الحرف",
            titleEn = "Letter Builder",
            descAr = "اختر الحرف الناقص لإكمال الكلمة",
            emoji = "✏️",
            accentColor = SunOrange,
            containerColor = SunOrangeLight
        )
    )

    val stickers: List<StickerItem> = listOf(
        StickerItem("stk_star", "🌟", "نجمة ذهبية", "Gold Star", 10, HoneyGold),
        StickerItem("stk_lion", "🦁", "ليو الشجاع", "Brave Leo", 20, SunOrange),
        StickerItem("stk_owl", "🦉", "بو الحكيمة", "Wise Boo", 25, SkyBlue),
        StickerItem("stk_rocket", "🚀", "صاروخ الفضاء", "Space Rocket", 30, BerryPurple),
        StickerItem("stk_rainbow", "🌈", "قوس قزح", "Rainbow", 35, TealSpark),
        StickerItem("stk_crown", "👑", "تاج البطل", "Hero Crown", 50, HoneyGold),
        StickerItem("stk_trophy", "🏆", "كأس الذكاء", "Smart Trophy", 60, SunOrange),
        StickerItem("stk_unicorn", "🦄", "الحصان السحري", "Magic Unicorn", 75, CandyPink)
    )

    val badges: List<BadgeDefinition> = listOf(
        BadgeDefinition(
            id = "badge_first_step",
            emoji = "🌱",
            titleAr = "الخطوة الأولى",
            descAr = "تعلّم أول بطاقة تعليمية",
            accentColor = MeadowGreen,
            target = 1,
            progressProvider = { it.totalLearnedItems }
        ),
        BadgeDefinition(
            id = "badge_ar_explorer",
            emoji = "أ",
            titleAr = "مستكشف العربية",
            descAr = "تعلّم 10 حروف عربية",
            accentColor = SunOrange,
            target = 10,
            progressProvider = { it.learnedArabicLetters }
        ),
        BadgeDefinition(
            id = "badge_en_explorer",
            emoji = "A",
            titleAr = "بطل الإنجليزية",
            descAr = "تعلّم 10 حروف إنجليزية",
            accentColor = SkyBlue,
            target = 10,
            progressProvider = { it.learnedEnglishLetters }
        ),
        BadgeDefinition(
            id = "badge_word_master",
            emoji = "📚",
            titleAr = "جامع الكلمات",
            descAr = "تعلّم 15 كلمة جديدة",
            accentColor = BerryPurple,
            target = 15,
            progressProvider = { it.learnedWords }
        ),
        BadgeDefinition(
            id = "badge_number_whiz",
            emoji = "🔢",
            titleAr = "عبقري الأرقام",
            descAr = "تعلّم 6 أرقام على الأقل",
            accentColor = TealSpark,
            target = 6,
            progressProvider = { it.learnedNumbers }
        ),
        BadgeDefinition(
            id = "badge_story_lover",
            emoji = "📖",
            titleAr = "عاشق القصص",
            descAr = "أنهِ قراءة قصتين كاملتين",
            accentColor = CandyPink,
            target = 2,
            progressProvider = { it.completedStories }
        ),
        BadgeDefinition(
            id = "badge_gamer",
            emoji = "🎮",
            titleAr = "لاعب ذكي",
            descAr = "العب 5 جولات تعليمية",
            accentColor = BerryPurple,
            target = 5,
            progressProvider = { it.totalGamesPlayed }
        ),
        BadgeDefinition(
            id = "badge_stars_50",
            emoji = "⭐",
            titleAr = "نجم لامع",
            descAr = "اجمع 50 نقطة نجمية",
            accentColor = HoneyGold,
            target = 50,
            progressProvider = { it.totalEarnedStars }
        ),
        BadgeDefinition(
            id = "badge_stars_150",
            emoji = "👑",
            titleAr = "أسطورة المعرفة",
            descAr = "اجمع 150 نقطة نجمية",
            accentColor = SunOrange,
            target = 150,
            progressProvider = { it.totalEarnedStars }
        ),
        BadgeDefinition(
            id = "badge_sticker_fan",
            emoji = "🎁",
            titleAr = "هاوي الملصقات",
            descAr = "افتح 3 ملصقات من المتجر",
            accentColor = CandyPink,
            target = 3,
            progressProvider = { it.unlockedStickers }
        )
    )
}
