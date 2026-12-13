package com.example.data.curriculum

import androidx.compose.ui.graphics.Color
import com.example.domain.model.AlphabetCard
import com.example.domain.model.HindiGroup
import com.example.domain.model.HindiVarnamalaCard
import com.example.domain.model.LearningCategory
import com.example.domain.model.NumberCard
import com.example.domain.model.TopicCard
import com.example.domain.model.TopicSubGroup
import com.example.ui.theme.*

object CurriculumCatalog {

    private val pastelCardPairs = listOf(
        CoralContainer to CoralBerry,
        SkyBlueContainer to SkyBlue,
        SunnyContainer to SunnyGold,
        MintContainer to MintMeadow,
        PeriwinkleContainer to PeriwinklePrimary,
        PeachContainer to PeachApricot,
        LeafContainer to LeafGreen,
        BerryContainer to BerryPurple
    )

    private fun cardColors(index: Int): Pair<Color, Color> =
        pastelCardPairs[index % pastelCardPairs.size]

    val englishAlphabets: List<AlphabetCard> = listOf(
        Triple("A", "Apple", "ah for Apple"),
        Triple("B", "Ball", "buh for Ball"),
        Triple("C", "Cat", "kuh for Cat"),
        Triple("D", "Dog", "duh for Dog"),
        Triple("E", "Elephant", "eh for Elephant"),
        Triple("F", "Fish", "fuh for Fish"),
        Triple("G", "Grapes", "guh for Grapes"),
        Triple("H", "House", "huh for House"),
        Triple("I", "Ice Cream", "eye for Ice Cream"),
        Triple("J", "Jug", "juh for Jug"),
        Triple("K", "Kite", "kuh for Kite"),
        Triple("L", "Lion", "luh for Lion"),
        Triple("M", "Mango", "muh for Mango"),
        Triple("N", "Nest", "nuh for Nest"),
        Triple("O", "Orange", "aw for Orange"),
        Triple("P", "Parrot", "puh for Parrot"),
        Triple("Q", "Queen", "kwuh for Queen"),
        Triple("R", "Rabbit", "ruh for Rabbit"),
        Triple("S", "Sun", "suh for Sun"),
        Triple("T", "Tiger", "tuh for Tiger"),
        Triple("U", "Umbrella", "uh for Umbrella"),
        Triple("V", "Van", "vuh for Van"),
        Triple("W", "Watch", "wuh for Watch"),
        Triple("X", "Xylophone", "zy for Xylophone"),
        Triple("Y", "Yak", "yuh for Yak"),
        Triple("Z", "Zebra", "zuh for Zebra")
    ).mapIndexed { index, (letter, word, hint) ->
        val (bg, accent) = cardColors(index)
        AlphabetCard(
            id = "alpha_${letter.lowercase()}",
            uppercase = letter,
            lowercase = letter.lowercase(),
            word = word,
            phoneticHint = hint,
            spokenPhrase = "$letter! $letter for $word!",
            illustrationKey = word.lowercase().replace(" ", "_"),
            cardColor = bg,
            accentColor = accent
        )
    }

    val hindiSwar: List<HindiVarnamalaCard> = listOf(
        listOf("अ", "a", "अनार", "Pomegranate", "anar"),
        listOf("आ", "aa", "आम", "Mango", "mango"),
        listOf("इ", "i", "इमली", "Tamarind", "imli"),
        listOf("ई", "ee", "ईख", "Sugarcane", "eekh"),
        listOf("उ", "u", "उल्लू", "Owl", "owl"),
        listOf("ऊ", "oo", "ऊन", "Wool", "oon"),
        listOf("ऋ", "ri", "ऋषि", "Sage", "rishi"),
        listOf("ए", "e", "एड़ी", "Heel", "edi"),
        listOf("ऐ", "ai", "ऐनक", "Glasses", "ainak"),
        listOf("ओ", "o", "ओखली", "Mortar", "okhli"),
        listOf("औ", "au", "औरत", "Woman", "aurat"),
        listOf("अं", "am", "अंगूर", "Grapes", "grapes"),
        listOf("अः", "aha", "अः", "Aha", "aha")
    ).mapIndexed { idx, item ->
        val (bg, accent) = cardColors(idx)
        val ch = item[0]
        val word = item[2]
        HindiVarnamalaCard(
            id = "swar_$idx",
            character = ch,
            group = HindiGroup.SWAR,
            transliteration = item[1],
            word = word,
            wordEnglish = item[3],
            spokenHindi = if (ch == word) ch else "$ch से $word",
            illustrationKey = item[4],
            cardColor = bg,
            accentColor = accent
        )
    }

    val hindiVyanjan: List<HindiVarnamalaCard> = listOf(
        listOf("क", "ka", "कबूतर", "Pigeon", "bird"),
        listOf("ख", "kha", "खरगोश", "Rabbit", "rabbit"),
        listOf("ग", "ga", "गमला", "Flower Pot", "gamla"),
        listOf("घ", "gha", "घर", "House", "house"),
        listOf("ङ", "nga", "ङ", "Nga", "star_badge"),
        listOf("च", "cha", "चम्मच", "Spoon", "spoon"),
        listOf("छ", "chha", "छतरी", "Umbrella", "umbrella"),
        listOf("ज", "ja", "जहाज", "Ship", "ship"),
        listOf("झ", "jha", "झंडा", "Flag", "flag"),
        listOf("ञ", "nya", "ञ", "Nya", "star_badge"),
        listOf("ट", "ta", "टमाटर", "Tomato", "tomato"),
        listOf("ठ", "tha", "ठठेरा", "Coppersmith", "pot"),
        listOf("ड", "da", "डमरू", "Damru Drum", "damru"),
        listOf("ढ", "dha", "ढोलक", "Dholak", "dholak"),
        listOf("ण", "na", "ण", "Na", "star_badge"),
        listOf("त", "ta", "तरबूज", "Watermelon", "watermelon"),
        listOf("थ", "tha", "थर्मस", "Thermos", "jug"),
        listOf("द", "da", "दवात", "Inkpot", "inkpot"),
        listOf("ध", "dha", "धनुष", "Bow", "bow"),
        listOf("न", "na", "नल", "Water Tap", "tap"),
        listOf("प", "pa", "पतंग", "Kite", "kite"),
        listOf("फ", "pha", "फल", "Fruits", "apple"),
        listOf("ब", "ba", "बकरी", "Goat", "goat"),
        listOf("भ", "bha", "भालू", "Bear", "bear"),
        listOf("म", "ma", "मछली", "Fish", "fish"),
        listOf("य", "ya", "यज्ञ", "Yajna", "sun"),
        listOf("र", "ra", "रथ", "Chariot", "van"),
        listOf("ल", "la", "लट्टू", "Spinning Top", "top"),
        listOf("व", "va", "वन", "Forest", "tree"),
        listOf("श", "sha", "शलजम", "Turnip", "carrot"),
        listOf("ष", "shha", "षट्कोण", "Hexagon", "hexagon"),
        listOf("स", "sa", "सेब", "Apple", "apple"),
        listOf("ह", "ha", "हाथी", "Elephant", "elephant"),
        listOf("क्ष", "ksha", "क्षत्रिय", "Warrior", "crown"),
        listOf("त्र", "tra", "त्रिशूल", "Trident", "trident"),
        listOf("ज्ञ", "gya", "ज्ञानी", "Wise", "book")
    ).mapIndexed { idx, item ->
        val (bg, accent) = cardColors(idx + 2)
        val ch = item[0]
        val word = item[2]
        HindiVarnamalaCard(
            id = "vyanjan_$idx",
            character = ch,
            group = HindiGroup.VYANJAN,
            transliteration = item[1],
            word = word,
            wordEnglish = item[3],
            spokenHindi = if (ch == word) ch else "$ch से $word",
            illustrationKey = item[4],
            cardColor = bg,
            accentColor = accent
        )
    }

    val numbers: List<NumberCard> = listOf(
        Triple(1, "One", "१" to "एक"),
        Triple(2, "Two", "२" to "दो"),
        Triple(3, "Three", "३" to "तीन"),
        Triple(4, "Four", "४" to "चार"),
        Triple(5, "Five", "५" to "पाँच"),
        Triple(6, "Six", "६" to "छह"),
        Triple(7, "Seven", "७" to "सात"),
        Triple(8, "Eight", "८" to "आठ"),
        Triple(9, "Nine", "९" to "नौ"),
        Triple(10, "Ten", "१०" to "दस"),
        Triple(11, "Eleven", "११" to "ग्यारह"),
        Triple(12, "Twelve", "१२" to "बारह"),
        Triple(13, "Thirteen", "१३" to "तेरह"),
        Triple(14, "Fourteen", "१४" to "चौदह"),
        Triple(15, "Fifteen", "१५" to "पंद्रह"),
        Triple(16, "Sixteen", "१६" to "सोलह"),
        Triple(17, "Seventeen", "१७" to "सत्रह"),
        Triple(18, "Eighteen", "१८" to "अठारह"),
        Triple(19, "Nineteen", "१९" to "उन्नीस"),
        Triple(20, "Twenty", "२०" to "बीस")
    ).mapIndexed { idx, (value, eng, hindiPair) ->
        val (bg, accent) = cardColors(idx)
        val countingThemes = listOf(
            "Apple" to "Apples" to "apple",
            "Star" to "Stars" to "star",
            "Ball" to "Balls" to "ball",
            "Butterfly" to "Butterflies" to "butterfly",
            "Flower" to "Flowers" to "flower"
        )
        val theme = countingThemes[idx % countingThemes.size]
        NumberCard(
            id = "num_$value",
            value = value,
            englishWord = eng,
            hindiNumeral = hindiPair.first,
            hindiWord = hindiPair.second,
            objectName = theme.first.first,
            objectPlural = if (value == 1) theme.first.first else theme.first.second,
            illustrationKey = theme.second,
            cardColor = bg,
            accentColor = accent
        )
    }

    val fruitsAndVeggies: List<TopicCard> = listOf(
        TopicCard("fv_apple", LearningCategory.FRUITS_VEGGIES, TopicSubGroup.FRUIT, "Apple", "सेब", "Apple! Crunchy red apple!", "सेब", "Sweet & Crunchy", null, "apple", null, CoralContainer, CoralBerry),
        TopicCard("fv_mango", LearningCategory.FRUITS_VEGGIES, TopicSubGroup.FRUIT, "Mango", "आम", "Mango! Yummy yellow mango!", "आम", "King of Fruits", null, "mango", null, SunnyContainer, SunnyGold),
        TopicCard("fv_banana", LearningCategory.FRUITS_VEGGIES, TopicSubGroup.FRUIT, "Banana", "केला", "Banana! Soft yellow banana!", "केला", "Peel & Eat", null, "banana", null, SunnyContainer, PeachApricot),
        TopicCard("fv_orange", LearningCategory.FRUITS_VEGGIES, TopicSubGroup.FRUIT, "Orange", "संतरा", "Orange! Juicy orange!", "संतरा", "Juicy & Tangy", null, "orange", null, PeachContainer, PeachApricot),
        TopicCard("fv_grapes", LearningCategory.FRUITS_VEGGIES, TopicSubGroup.FRUIT, "Grapes", "अंगूर", "Grapes! Sweet purple grapes!", "अंगूर", "Little Bunch", null, "grapes", null, BerryContainer, BerryPurple),
        TopicCard("fv_watermelon", LearningCategory.FRUITS_VEGGIES, TopicSubGroup.FRUIT, "Watermelon", "तरबूज", "Watermelon! Big green watermelon!", "तरबूज", "Cool & Juicy", null, "watermelon", null, MintContainer, LeafGreen),
        TopicCard("fv_carrot", LearningCategory.FRUITS_VEGGIES, TopicSubGroup.VEGETABLE, "Carrot", "गाजर", "Carrot! Bunny loves carrots!", "गाजर", "Crunchy Veggie", null, "carrot", null, PeachContainer, PeachApricot),
        TopicCard("fv_tomato", LearningCategory.FRUITS_VEGGIES, TopicSubGroup.VEGETABLE, "Tomato", "टमाटर", "Tomato! Bright red tomato!", "टमाटर", "Round & Juicy", null, "tomato", null, CoralContainer, CoralBerry),
        TopicCard("fv_peas", LearningCategory.FRUITS_VEGGIES, TopicSubGroup.VEGETABLE, "Green Peas", "मटर", "Green Peas! Little green peas!", "मटर", "Pod of Peas", null, "peas", null, LeafContainer, LeafGreen),
        TopicCard("fv_potato", LearningCategory.FRUITS_VEGGIES, TopicSubGroup.VEGETABLE, "Potato", "आलू", "Potato! Round brown potato!", "आलू", "Yummy Veggie", null, "potato", null, SunnyContainer, PeachApricot)
    )

    val animalsAndBirds: List<TopicCard> = listOf(
        TopicCard("ab_lion", LearningCategory.ANIMALS_BIRDS, TopicSubGroup.ANIMAL, "Lion", "शेर", "Lion! The lion says Roar!", "शेर", "Roar!", "lion", "lion", null, SunnyContainer, PeachApricot),
        TopicCard("ab_elephant", LearningCategory.ANIMALS_BIRDS, TopicSubGroup.ANIMAL, "Elephant", "हाथी", "Elephant! Big gentle elephant!", "हाथी", "Trumpet!", "elephant", "elephant", null, SkyBlueContainer, SkyBlue),
        TopicCard("ab_tiger", LearningCategory.ANIMALS_BIRDS, TopicSubGroup.ANIMAL, "Tiger", "बाघ", "Tiger! Striped jungle tiger!", "बाघ", "Grrr!", "tiger", "tiger", null, PeachContainer, PeachApricot),
        TopicCard("ab_cat", LearningCategory.ANIMALS_BIRDS, TopicSubGroup.ANIMAL, "Cat", "बिल्ली", "Cat! The cute cat says Meow!", "बिल्ली", "Meow!", "cat", "cat", null, CoralContainer, CoralBerry),
        TopicCard("ab_dog", LearningCategory.ANIMALS_BIRDS, TopicSubGroup.ANIMAL, "Dog", "कुत्ता", "Dog! The happy dog says Woof!", "कुत्ता", "Woof Woof!", "dog", "dog", null, PeriwinkleContainer, PeriwinklePrimary),
        TopicCard("ab_cow", LearningCategory.ANIMALS_BIRDS, TopicSubGroup.ANIMAL, "Cow", "गाय", "Cow! The friendly cow says Moo!", "गाय", "Moooo!", "cow", "cow", null, MintContainer, MintMeadow),
        TopicCard("ab_monkey", LearningCategory.ANIMALS_BIRDS, TopicSubGroup.ANIMAL, "Monkey", "बंदर", "Monkey! Playful monkey says Ooh Ooh!", "बंदर", "Ooh Ooh Aah!", "monkey", "monkey", null, SunnyContainer, SunnyGold),
        TopicCard("ab_rabbit", LearningCategory.ANIMALS_BIRDS, TopicSubGroup.ANIMAL, "Rabbit", "खरगोश", "Rabbit! Hop hop little bunny!", "खरगोश", "Hop Hop!", "rabbit", "rabbit", null, BerryContainer, BerryPurple),
        TopicCard("ab_parrot", LearningCategory.ANIMALS_BIRDS, TopicSubGroup.BIRD, "Parrot", "तोता", "Parrot! Green parrot says Squawk!", "तोता", "Squawk!", "parrot", "parrot", null, LeafContainer, LeafGreen),
        TopicCard("ab_peacock", LearningCategory.ANIMALS_BIRDS, TopicSubGroup.BIRD, "Peacock", "मोर", "Peacock! Colorful dancing peacock!", "मोर", "Mayur!", "peacock", "peacock", null, SkyBlueContainer, PeriwinklePrimary),
        TopicCard("ab_duck", LearningCategory.ANIMALS_BIRDS, TopicSubGroup.BIRD, "Duck", "बतख", "Duck! The yellow duck says Quack!", "बतख", "Quack Quack!", "duck", "duck", null, SunnyContainer, SunnyGold),
        TopicCard("ab_owl", LearningCategory.ANIMALS_BIRDS, TopicSubGroup.BIRD, "Owl", "उल्लू", "Owl! Wise owl says Hoot Hoot!", "उल्लू", "Hoot Hoot!", "owl", "owl", null, BerryContainer, BerryPurple)
    )

    val colors: List<TopicCard> = listOf(
        TopicCard("col_red", LearningCategory.COLORS_SHAPES, TopicSubGroup.COLOR, "Red", "लाल", "Red! Bright red like an apple!", "लाल रंग", "Warm & Bright", null, "color_splash", SwatchRed, CoralContainer, SwatchRed),
        TopicCard("col_blue", LearningCategory.COLORS_SHAPES, TopicSubGroup.COLOR, "Blue", "नीला", "Blue! Sky blue like the ocean!", "नीला रंग", "Cool & Calm", null, "color_splash", SwatchBlue, SkyBlueContainer, SwatchBlue),
        TopicCard("col_green", LearningCategory.COLORS_SHAPES, TopicSubGroup.COLOR, "Green", "हरा", "Green! Fresh green like a leaf!", "हरा रंग", "Leafy Fresh", null, "color_splash", SwatchGreen, LeafContainer, SwatchGreen),
        TopicCard("col_yellow", LearningCategory.COLORS_SHAPES, TopicSubGroup.COLOR, "Yellow", "पीला", "Yellow! Sunny bright yellow!", "पीला रंग", "Sunny Happy", null, "color_splash", SwatchYellow, SunnyContainer, SunnyGold),
        TopicCard("col_pink", LearningCategory.COLORS_SHAPES, TopicSubGroup.COLOR, "Pink", "गुलाबी", "Pink! Sweet rosy pink!", "गुलाबी रंग", "Soft & Rosy", null, "color_splash", SwatchPink, CoralContainer, SwatchPink),
        TopicCard("col_orange", LearningCategory.COLORS_SHAPES, TopicSubGroup.COLOR, "Orange", "नारंगी", "Orange! Fun fruity orange!", "नारंगी रंग", "Zesty Bright", null, "color_splash", SwatchOrange, PeachContainer, SwatchOrange),
        TopicCard("col_black", LearningCategory.COLORS_SHAPES, TopicSubGroup.COLOR, "Black", "काला", "Black! Night sky black!", "काला रंग", "Deep Night", null, "color_splash", SwatchBlack, PeriwinkleContainer, SwatchBlack),
        TopicCard("col_white", LearningCategory.COLORS_SHAPES, TopicSubGroup.COLOR, "White", "सफेद", "White! Fluffy cloud white!", "सफेद रंग", "Fluffy Cloud", null, "color_splash", SwatchWhite, SkyBlueContainer, PeriwinklePrimary)
    )

    val shapes: List<TopicCard> = listOf(
        TopicCard("shp_circle", LearningCategory.COLORS_SHAPES, TopicSubGroup.SHAPE, "Circle", "गोला", "Circle! Round and round like a ball!", "गोला", "Round Shape", null, "shape_circle", CoralBerry, CoralContainer, CoralBerry),
        TopicCard("shp_square", LearningCategory.COLORS_SHAPES, TopicSubGroup.SHAPE, "Square", "वर्ग", "Square! Four equal sides!", "वर्ग", "4 Equal Sides", null, "shape_square", SkyBlue, SkyBlueContainer, SkyBlue),
        TopicCard("shp_triangle", LearningCategory.COLORS_SHAPES, TopicSubGroup.SHAPE, "Triangle", "त्रिभुज", "Triangle! Three pointy corners!", "त्रिभुज", "3 Sides", null, "shape_triangle", LeafGreen, LeafContainer, LeafGreen),
        TopicCard("shp_rectangle", LearningCategory.COLORS_SHAPES, TopicSubGroup.SHAPE, "Rectangle", "आयत", "Rectangle! Like a tall door!", "आयत", "2 Long, 2 Short", null, "shape_rectangle", PeriwinklePrimary, PeriwinkleContainer, PeriwinklePrimary),
        TopicCard("shp_star", LearningCategory.COLORS_SHAPES, TopicSubGroup.SHAPE, "Star", "तारा", "Star! Twinkle twinkle little star!", "तारा", "5 Twinkle Points", null, "shape_star", SunnyGold, SunnyContainer, SunnyGold)
    )

    val colorsAndShapes: List<TopicCard> = colors + shapes
}
