package com.example.data.catalog

import com.example.data.model.FlashcardCategory
import com.example.data.model.FlashcardItem
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.SunOrange
import com.example.ui.theme.SunOrangeLight

object AlphabetCatalog {

    val arabicAlphabet: FlashcardCategory = FlashcardCategory(
        id = "cat_ar_alpha",
        titleAr = "الحروف العربية",
        titleEn = "Arabic Letters",
        emoji = "أ",
        accentColor = SunOrange,
        containerColor = SunOrangeLight,
        itemType = "arabic_letter",
        items = listOf(
            arLetter("alif", "أ", "🦁", "أَسَد", "Lion", "أَلِف", "أسدٌ شجاع في الغابة", "A brave lion in the forest"),
            arLetter("ba", "ب", "🦆", "بَطَّة", "Duck", "بَاء", "بطةٌ تسبح في البحيرة", "A duck swimming in the lake"),
            arLetter("ta", "ت", "🍎", "تُفَّاحَة", "Apple", "تَاء", "تفاحةٌ حمراء لذيذة", "A tasty red apple"),
            arLetter("tha", "ث", "🦊", "ثَعْلَب", "Fox", "ثَاء", "ثعلبٌ ذكي وجميل", "A clever little fox"),
            arLetter("jim", "ج", "🐫", "جَمَل", "Camel", "جِيم", "جملٌ يمشي في الصحراء", "A camel walks in the desert"),
            arLetter("ha", "ح", "🐴", "حِصَان", "Horse", "حَاء", "حصانٌ يجري بسرعة", "A horse runs very fast"),
            arLetter("kha", "خ", "🐑", "خَرُوف", "Sheep", "خَاء", "خروفٌ أبيض لطيف", "A cute white sheep"),
            arLetter("dal", "د", "🐻", "دُبّ", "Bear", "دَال", "دبٌّ يحب العسل", "A bear loves honey"),
            arLetter("dhal", "ذ", "🌽", "ذُرَة", "Corn", "ذَال", "ذرةٌ صفراء طازجة", "Fresh yellow corn"),
            arLetter("ra", "ر", "🪶", "رِيشَة", "Feather", "رَاء", "ريشةٌ ناعمة خفيفة", "A soft light feather"),
            arLetter("zay", "ز", "🦒", "زَرَافَة", "Giraffe", "زَاي", "زرافةٌ طويلة العنق", "A tall giraffe"),
            arLetter("sin", "س", "🐟", "سَمَكَة", "Fish", "سِين", "سمكةٌ ملونة في البحر", "A colorful fish in the sea"),
            arLetter("shin", "ش", "☀️", "شَمْس", "Sun", "شِين", "شمسٌ مشرقة دافئة", "A warm bright sun"),
            arLetter("sad", "ص", "🦅", "صَقْر", "Falcon", "صَاد", "صقرٌ يطير عالياً", "A falcon flies high"),
            arLetter("dad", "ض", "🐸", "ضِفْدَع", "Frog", "ضَاد", "ضفدعٌ أخضر يقفز", "A green frog jumps"),
            arLetter("taa", "ط", "✈️", "طَائِرَة", "Airplane", "طَاء", "طائرةٌ في السماء", "An airplane in the sky"),
            arLetter("zha", "ظ", "✉️", "ظَرْف", "Envelope", "ظَاء", "ظرفٌ فيه رسالة", "An envelope with a letter"),
            arLetter("ayn", "ع", "🍇", "عِنَب", "Grapes", "عَيْن", "عنبٌ حلو المذاق", "Sweet tasty grapes"),
            arLetter("ghayn", "غ", "☁️", "غَيْمَة", "Cloud", "غَيْن", "غيمةٌ بيضاء في السماء", "A white cloud in the sky"),
            arLetter("fa", "ف", "🦋", "فَرَاشَة", "Butterfly", "فَاء", "فراشةٌ جميلة تطير", "A pretty butterfly flies"),
            arLetter("qaf", "ق", "🌙", "قَمَر", "Moon", "قَاف", "قمرٌ منير في الليل", "A glowing moon at night"),
            arLetter("kaf", "ك", "📚", "كِتَاب", "Book", "كَاف", "كتابٌ ممتع ومفيد", "A fun useful book"),
            arLetter("lam", "ل", "🍋", "لَيْمُون", "Lemon", "لَام", "ليمونٌ أصفر حامض", "A sour yellow lemon"),
            arLetter("mim", "م", "🍌", "مَوْز", "Banana", "مِيم", "موزٌ لذيذ وصحي", "A yummy healthy banana"),
            arLetter("nun", "ن", "🐝", "نَحْلَة", "Bee", "نُون", "نحلةٌ تصنع العسل", "A bee makes honey"),
            arLetter("haa", "هـ", "🎁", "هَدِيَّة", "Gift", "هَاء", "هديةٌ جميلة للأبطال", "A nice gift for heroes"),
            arLetter("waw", "و", "🌹", "وَرْدَة", "Rose", "وَاو", "وردةٌ عطرة جميلة", "A fragrant pretty rose"),
            arLetter("ya", "ي", "✋", "يَد", "Hand", "يَاء", "يدٌ تساعد الآخرين", "A helping hand")
        )
    )

    val englishAlphabet: FlashcardCategory = FlashcardCategory(
        id = "cat_en_alpha",
        titleAr = "الحروف الإنجليزية",
        titleEn = "English Letters",
        emoji = "A",
        accentColor = SkyBlue,
        containerColor = SkyBlueLight,
        itemType = "english_letter",
        items = listOf(
            enLetter("a", "A", "🍎", "تفاحة", "Apple", "إيه", "A is for Apple — أ تفاحة", "A is for Apple"),
            enLetter("b", "B", "⚽", "كرة", "Ball", "بي", "B is for Ball — ب كرة", "B is for Ball"),
            enLetter("c", "C", "🐱", "قطة", "Cat", "سي", "C is for Cat — قطة لطيفة", "C is for Cat"),
            enLetter("d", "D", "🐶", "كلب", "Dog", "دي", "D is for Dog — كلب وفي", "D is for Dog"),
            enLetter("e", "E", "🐘", "فيل", "Elephant", "إي", "E is for Elephant — فيل كبير", "E is for Elephant"),
            enLetter("f", "F", "🐟", "سمكة", "Fish", "إف", "F is for Fish — سمكة سريعة", "F is for Fish"),
            enLetter("g", "G", "🦒", "زرافة", "Giraffe", "جي", "G is for Giraffe — زرافة طويلة", "G is for Giraffe"),
            enLetter("h", "H", "🏠", "منزل", "House", "إتش", "H is for House — بيت جميل", "H is for House"),
            enLetter("i", "I", "🍦", "مثلجات", "Ice Cream", "آي", "I is for Ice Cream — مثلجات لذيذة", "I is for Ice Cream"),
            enLetter("j", "J", "🧃", "عصير", "Juice", "جيه", "J is for Juice — عصير طازج", "J is for Juice"),
            enLetter("k", "K", "🪁", "طائرة ورقية", "Kite", "كيه", "K is for Kite — طائرة ورقية", "K is for Kite"),
            enLetter("l", "L", "🦁", "أسد", "Lion", "إل", "L is for Lion — أسد شجاع", "L is for Lion"),
            enLetter("m", "M", "🌙", "قمر", "Moon", "إم", "M is for Moon — قمر مضيء", "M is for Moon"),
            enLetter("n", "N", "🪹", "عش", "Nest", "إن", "N is for Nest — عش صغير", "N is for Nest"),
            enLetter("o", "O", "🍊", "برتقالة", "Orange", "أو", "O is for Orange — برتقالة حلوة", "O is for Orange"),
            enLetter("p", "P", "🐧", "بطريق", "Penguin", "بي", "P is for Penguin — بطريق مرح", "P is for Penguin"),
            enLetter("q", "Q", "👑", "ملكة", "Queen", "كيو", "Q is for Queen — ملكة طيبة", "Q is for Queen"),
            enLetter("r", "R", "🌈", "قوس قزح", "Rainbow", "آر", "R is for Rainbow — قوس قزح", "R is for Rainbow"),
            enLetter("s", "S", "⭐", "نجمة", "Star", "إس", "S is for Star — نجمة لامعة", "S is for Star"),
            enLetter("t", "T", "🌳", "شجرة", "Tree", "تي", "T is for Tree — شجرة خضراء", "T is for Tree"),
            enLetter("u", "U", "☂️", "مظلة", "Umbrella", "يو", "U is for Umbrella — مظلة ملونة", "U is for Umbrella"),
            enLetter("v", "V", "🎻", "كمان", "Violin", "في", "V is for Violin — كمان جميل", "V is for Violin"),
            enLetter("w", "W", "🐋", "حوت", "Whale", "دبليو", "W is for Whale — حوت لطيف", "W is for Whale"),
            enLetter("x", "X", "🎼", "إكسيليفون", "Xylophone", "إكس", "X is for Xylophone — آلة موسيقية", "X is for Xylophone"),
            enLetter("y", "Y", "🪀", "يويو", "Yo-yo", "واي", "Y is for Yo-yo — لعبة يويو", "Y is for Yo-yo"),
            enLetter("z", "Z", "🦓", "حمار وحشي", "Zebra", "زيد", "Z is for Zebra — حمار وحشي", "Z is for Zebra")
        )
    )

    private fun arLetter(
        key: String,
        letter: String,
        emoji: String,
        wordAr: String,
        wordEn: String,
        nameAr: String,
        exampleAr: String,
        exampleEn: String
    ) = FlashcardItem(
        id = "ar_$key",
        symbol = letter,
        emoji = emoji,
        titleAr = "$letter — $wordAr",
        titleEn = wordEn,
        pronunciationAr = nameAr,
        pronunciationEn = wordEn,
        exampleAr = exampleAr,
        exampleEn = exampleEn,
        speakAr = "$nameAr. $wordAr. $exampleAr",
        speakEn = "$wordEn. $exampleEn"
    )

    private fun enLetter(
        key: String,
        letter: String,
        emoji: String,
        wordAr: String,
        wordEn: String,
        pronAr: String,
        exampleAr: String,
        exampleEn: String
    ) = FlashcardItem(
        id = "en_$key",
        symbol = "$letter ${letter.lowercase()}",
        emoji = emoji,
        titleAr = "$wordAr ($pronAr)",
        titleEn = wordEn,
        pronunciationAr = pronAr,
        pronunciationEn = "$letter for $wordEn",
        exampleAr = exampleAr,
        exampleEn = exampleEn,
        speakAr = "$pronAr، $wordAr",
        speakEn = "$letter! $letter is for $wordEn!"
    )
}
