package com.example.data.curriculum

import androidx.compose.ui.graphics.Color
import com.example.domain.model.AlphabetCard
import com.example.domain.model.BodyPartItem
import com.example.domain.model.DailyActivityHabitItem
import com.example.domain.model.EmotionItem
import com.example.domain.model.FamilyMemberItem
import com.example.domain.model.HindiGroup
import com.example.domain.model.HindiVarnamalaCard
import com.example.domain.model.LearningCategory
import com.example.domain.model.MultiplicationTableConfig
import com.example.domain.model.NumberCard
import com.example.domain.model.PhonicsSoundItem
import com.example.domain.model.TopicCard
import com.example.domain.model.TopicSubGroup
import com.example.domain.model.VehicleItem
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
        listOf("अः", "aha", "अः (खाली)", "Empty / Visarga", "aha")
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
            spokenHindi = if (word.contains("खाली")) "$ch! $ch खाली अक्षर है।" else "$ch! $ch से $word!",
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
        listOf("ङ", "nga", "ङ (खाली)", "Nga (Empty)", "star_badge"),
        listOf("च", "cha", "चम्मच", "Spoon", "spoon"),
        listOf("छ", "chha", "छतरी", "Umbrella", "umbrella"),
        listOf("ज", "ja", "जहाज", "Ship", "ship"),
        listOf("झ", "jha", "झंडा", "Flag", "flag"),
        listOf("ञ", "nya", "ञ (खाली)", "Nya (Empty)", "star_badge"),
        listOf("ट", "ta", "टमाटर", "Tomato", "tomato"),
        listOf("ठ", "tha", "ठठेरा", "Coppersmith", "pot"),
        listOf("ड", "da", "डमरू", "Damru Drum", "damru"),
        listOf("ढ", "dha", "ढोलक", "Dholak", "dholak"),
        listOf("ण", "na", "ण (खाली)", "Na (Empty)", "star_badge"),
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
        listOf("य", "ya", "यज्ञ", "Sacred Fire (Yajna)", "sun"),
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
            spokenHindi = if (word.contains("खाली")) "$ch! $ch खाली अक्षर है।" else "$ch! $ch से $word!",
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
        TopicCard("fv_apple", LearningCategory.FRUITS_VEGGIES, TopicSubGroup.FRUIT, "Apple", "सेब", "Apple! Crunchy red apple!", "सेब! मीठा और कुरकुरा लाल सेब!", "Sweet & Crunchy", null, "apple", null, CoralContainer, CoralBerry),
        TopicCard("fv_mango", LearningCategory.FRUITS_VEGGIES, TopicSubGroup.FRUIT, "Mango", "आम", "Mango! Yummy yellow mango!", "आम! फलों का राजा मीठा आम!", "King of Fruits", null, "mango", null, SunnyContainer, SunnyGold),
        TopicCard("fv_banana", LearningCategory.FRUITS_VEGGIES, TopicSubGroup.FRUIT, "Banana", "केला", "Banana! Soft yellow banana!", "केला! मीठा पीला केला!", "Peel & Eat", null, "banana", null, SunnyContainer, PeachApricot),
        TopicCard("fv_orange", LearningCategory.FRUITS_VEGGIES, TopicSubGroup.FRUIT, "Orange", "संतरा", "Orange! Juicy orange!", "संतरा! रसीला और मीठा संतरा!", "Juicy & Tangy", null, "orange", null, PeachContainer, PeachApricot),
        TopicCard("fv_grapes", LearningCategory.FRUITS_VEGGIES, TopicSubGroup.FRUIT, "Grapes", "अंगूर", "Grapes! Sweet purple grapes!", "अंगूर! मीठे रसीले अंगूर!", "Little Bunch", null, "grapes", null, BerryContainer, BerryPurple),
        TopicCard("fv_watermelon", LearningCategory.FRUITS_VEGGIES, TopicSubGroup.FRUIT, "Watermelon", "तरबूज", "Watermelon! Big green watermelon!", "तरबूज! ठंडा और रसीला तरबूज!", "Cool & Juicy", null, "watermelon", null, MintContainer, LeafGreen),
        TopicCard("fv_carrot", LearningCategory.FRUITS_VEGGIES, TopicSubGroup.VEGETABLE, "Carrot", "गाजर", "Carrot! Bunny loves carrots!", "गाजर! खरगोश की पसंदीदा लाल गाजर!", "Crunchy Veggie", null, "carrot", null, PeachContainer, PeachApricot),
        TopicCard("fv_tomato", LearningCategory.FRUITS_VEGGIES, TopicSubGroup.VEGETABLE, "Tomato", "टमाटर", "Tomato! Bright red tomato!", "टमाटर! गोल और लाल टमाटर!", "Round & Juicy", null, "tomato", null, CoralContainer, CoralBerry),
        TopicCard("fv_peas", LearningCategory.FRUITS_VEGGIES, TopicSubGroup.VEGETABLE, "Green Peas", "मटर", "Green Peas! Little green peas!", "मटर! हरे-भरे छोटे मटर के दाने!", "Pod of Peas", null, "peas", null, LeafContainer, LeafGreen),
        TopicCard("fv_potato", LearningCategory.FRUITS_VEGGIES, TopicSubGroup.VEGETABLE, "Potato", "आलू", "Potato! Round brown potato!", "आलू! गोल और स्वादिष्ट आलू!", "Yummy Veggie", null, "potato", null, SunnyContainer, PeachApricot)
    )

    val animalsAndBirds: List<TopicCard> = listOf(
        TopicCard("ab_lion", LearningCategory.ANIMALS_BIRDS, TopicSubGroup.ANIMAL, "Lion", "शेर", "Lion! The lion says Roar!", "शेर! जंगल का राजा शेर!", "Roar!", "lion", "lion", null, SunnyContainer, PeachApricot),
        TopicCard("ab_elephant", LearningCategory.ANIMALS_BIRDS, TopicSubGroup.ANIMAL, "Elephant", "हाथी", "Elephant! Big gentle elephant!", "हाथी! बड़ा और प्यारा हाथी!", "Trumpet!", "elephant", "elephant", null, SkyBlueContainer, SkyBlue),
        TopicCard("ab_tiger", LearningCategory.ANIMALS_BIRDS, TopicSubGroup.ANIMAL, "Tiger", "बाघ", "Tiger! Striped jungle tiger!", "बाघ! जंगल का तेज़ बाघ!", "Grrr!", "tiger", "tiger", null, PeachContainer, PeachApricot),
        TopicCard("ab_cat", LearningCategory.ANIMALS_BIRDS, TopicSubGroup.ANIMAL, "Cat", "बिल्ली", "Cat! The cute cat says Meow!", "बिल्ली! प्यारी बिल्ली म्याऊँ बोलती है!", "Meow!", "cat", "cat", null, CoralContainer, CoralBerry),
        TopicCard("ab_dog", LearningCategory.ANIMALS_BIRDS, TopicSubGroup.ANIMAL, "Dog", "कुत्ता", "Dog! The happy dog says Woof!", "कुत्ता! प्यारा कुत्ता भौं-भौं करता है!", "Woof Woof!", "dog", "dog", null, PeriwinkleContainer, PeriwinklePrimary),
        TopicCard("ab_cow", LearningCategory.ANIMALS_BIRDS, TopicSubGroup.ANIMAL, "Cow", "गाय", "Cow! The friendly cow says Moo!", "गाय! हमारी प्यारी गाय दूध देती है!", "Moooo!", "cow", "cow", null, MintContainer, MintMeadow),
        TopicCard("ab_monkey", LearningCategory.ANIMALS_BIRDS, TopicSubGroup.ANIMAL, "Monkey", "बंदर", "Monkey! Playful monkey says Ooh Ooh!", "बंदर! नटखट बंदर पेड़ पर कूदता है!", "Ooh Ooh Aah!", "monkey", "monkey", null, SunnyContainer, SunnyGold),
        TopicCard("ab_rabbit", LearningCategory.ANIMALS_BIRDS, TopicSubGroup.ANIMAL, "Rabbit", "खरगोश", "Rabbit! Hop hop little bunny!", "खरगोश! प्यारा खरगोश उछल-कूद करता है!", "Hop Hop!", "rabbit", "rabbit", null, BerryContainer, BerryPurple),
        TopicCard("ab_parrot", LearningCategory.ANIMALS_BIRDS, TopicSubGroup.BIRD, "Parrot", "तोता", "Parrot! Green parrot says Squawk!", "तोता! हरा तोता मीठू-मीठू बोलता है!", "Squawk!", "parrot", "parrot", null, LeafContainer, LeafGreen),
        TopicCard("ab_peacock", LearningCategory.ANIMALS_BIRDS, TopicSubGroup.BIRD, "Peacock", "मोर", "Peacock! Colorful dancing peacock!", "मोर! सुंदर रंग-बिरंगा नाचता हुआ मोर!", "Mayur!", "peacock", "peacock", null, SkyBlueContainer, PeriwinklePrimary),
        TopicCard("ab_duck", LearningCategory.ANIMALS_BIRDS, TopicSubGroup.BIRD, "Duck", "बतख", "Duck! The yellow duck says Quack!", "बतख! पानी में तैरती पीली बतख!", "Quack Quack!", "duck", "duck", null, SunnyContainer, SunnyGold),
        TopicCard("ab_owl", LearningCategory.ANIMALS_BIRDS, TopicSubGroup.BIRD, "Owl", "उल्लू", "Owl! Wise owl says Hoot Hoot!", "उल्लू! रात को जागने वाला समझदार उल्लू!", "Hoot Hoot!", "owl", "owl", null, BerryContainer, BerryPurple)
    )

    val colors: List<TopicCard> = listOf(
        TopicCard("col_red", LearningCategory.COLORS_SHAPES, TopicSubGroup.COLOR, "Red", "लाल", "Red! Bright red like an apple!", "लाल रंग! सेब जैसा चमकीला लाल रंग!", "Warm & Bright", null, "color_splash", SwatchRed, CoralContainer, SwatchRed),
        TopicCard("col_blue", LearningCategory.COLORS_SHAPES, TopicSubGroup.COLOR, "Blue", "नीला", "Blue! Sky blue like the ocean!", "नीला रंग! आसमान और समुद्र जैसा नीला रंग!", "Cool & Calm", null, "color_splash", SwatchBlue, SkyBlueContainer, SwatchBlue),
        TopicCard("col_green", LearningCategory.COLORS_SHAPES, TopicSubGroup.COLOR, "Green", "हरा", "Green! Fresh green like a leaf!", "हरा रंग! पत्तों और पेड़ों जैसा हरा रंग!", "Leafy Fresh", null, "color_splash", SwatchGreen, LeafContainer, SwatchGreen),
        TopicCard("col_yellow", LearningCategory.COLORS_SHAPES, TopicSubGroup.COLOR, "Yellow", "पीला", "Yellow! Sunny bright yellow!", "पीला रंग! सूरज जैसा चमकता पीला रंग!", "Sunny Happy", null, "color_splash", SwatchYellow, SunnyContainer, SunnyGold),
        TopicCard("col_pink", LearningCategory.COLORS_SHAPES, TopicSubGroup.COLOR, "Pink", "गुलाबी", "Pink! Sweet rosy pink!", "गुलाबी रंग! गुलाब के फूल जैसा गुलाबी रंग!", "Soft & Rosy", null, "color_splash", SwatchPink, CoralContainer, SwatchPink),
        TopicCard("col_orange", LearningCategory.COLORS_SHAPES, TopicSubGroup.COLOR, "Orange", "नारंगी", "Orange! Fun fruity orange!", "नारंगी रंग! संतरे जैसा चमकीला नारंगी रंग!", "Zesty Bright", null, "color_splash", SwatchOrange, PeachContainer, SwatchOrange),
        TopicCard("col_black", LearningCategory.COLORS_SHAPES, TopicSubGroup.COLOR, "Black", "काला", "Black! Night sky black!", "काला रंग! रात के आसमान जैसा काला रंग!", "Deep Night", null, "color_splash", SwatchBlack, PeriwinkleContainer, SwatchBlack),
        TopicCard("col_white", LearningCategory.COLORS_SHAPES, TopicSubGroup.COLOR, "White", "सफेद", "White! Fluffy cloud white!", "सफेद रंग! रुई और बादल जैसा सफेद रंग!", "Fluffy Cloud", null, "color_splash", SwatchWhite, SkyBlueContainer, PeriwinklePrimary)
    )

    val shapes: List<TopicCard> = listOf(
        TopicCard("shp_circle", LearningCategory.COLORS_SHAPES, TopicSubGroup.SHAPE, "Circle", "गोला", "Circle! Round and round like a ball!", "गोला! गेंद जैसा गोल आकार!", "Round Shape", null, "shape_circle", CoralBerry, CoralContainer, CoralBerry),
        TopicCard("shp_square", LearningCategory.COLORS_SHAPES, TopicSubGroup.SHAPE, "Square", "वर्ग", "Square! Four equal sides!", "वर्ग! चार बराबर भुजाओं वाला आकार!", "4 Equal Sides", null, "shape_square", SkyBlue, SkyBlueContainer, SkyBlue),
        TopicCard("shp_triangle", LearningCategory.COLORS_SHAPES, TopicSubGroup.SHAPE, "Triangle", "त्रिभुज", "Triangle! Three pointy corners!", "त्रिभुज! तीन कोनों वाला आकार!", "3 Sides", null, "shape_triangle", LeafGreen, LeafContainer, LeafGreen),
        TopicCard("shp_rectangle", LearningCategory.COLORS_SHAPES, TopicSubGroup.SHAPE, "Rectangle", "आयत", "Rectangle! Like a tall door!", "आयत! दरवाज़े जैसा चार भुजाओं वाला आकार!", "2 Long, 2 Short", null, "shape_rectangle", PeriwinklePrimary, PeriwinkleContainer, PeriwinklePrimary),
        TopicCard("shp_star", LearningCategory.COLORS_SHAPES, TopicSubGroup.SHAPE, "Star", "तारा", "Star! Twinkle twinkle little star!", "तारा! आसमान में चमकता हुआ तारा!", "5 Twinkle Points", null, "shape_star", SunnyGold, SunnyContainer, SunnyGold)
    )

    val colorsAndShapes: List<TopicCard> = colors + shapes

    const val DEFAULT_MAX_MULTIPLICATION_TABLE = 10
    const val MAX_SUPPORTED_MULTIPLICATION_TABLE = 20

    val allBodyParts: List<BodyPartItem> = listOf(
        BodyPartItem(
            id = "body_head",
            englishName = "Head",
            hindiName = "सिर",
            funActionPrompt = "Nod your head gently!",
            spokenEnglish = "Head! Tap your head!",
            spokenHindi = "सिर! धीरे से अपना सिर हिलाओ!",
            touchPrompt = "Touch your Head!",
            inExternalBody = true,
            inFaceParts = false,
            bodyAnchorX = 0.500f,
            bodyAnchorY = 0.142f,
            faceAnchorX = 0.500f,
            faceAnchorY = 0.295f,
            cardColor = CoralContainer,
            accentColor = CoralBerry
        ),
        BodyPartItem(
            id = "body_hair",
            englishName = "Hair",
            hindiName = "बाल",
            funActionPrompt = "Soft and shiny hair on top!",
            spokenEnglish = "Hair! Brush your hair!",
            spokenHindi = "बाल! अपने मुलायम बालों में कंघी करो!",
            touchPrompt = "Touch your Hair!",
            inExternalBody = true,
            inFaceParts = false,
            bodyAnchorX = 0.500f,
            bodyAnchorY = 0.085f,
            faceAnchorX = 0.500f,
            faceAnchorY = 0.140f,
            cardColor = SunnyContainer,
            accentColor = SunnyGold
        ),
        BodyPartItem(
            id = "body_eyes",
            englishName = "Eyes",
            hindiName = "आँखें",
            funActionPrompt = "Blink, blink! Eyes help us see!",
            spokenEnglish = "Eyes! Blink your eyes!",
            spokenHindi = "आँखें! आँखों से हम देखते हैं, अपनी आँखें झपकाओ!",
            touchPrompt = "Touch your Eyes!",
            inExternalBody = true,
            inFaceParts = true,
            bodyAnchorX = 0.462f,
            bodyAnchorY = 0.184f,
            faceAnchorX = 0.388f,
            faceAnchorY = 0.428f,
            cardColor = SkyBlueContainer,
            accentColor = SkyBlue
        ),
        BodyPartItem(
            id = "body_eyebrows",
            englishName = "Eyebrows",
            hindiName = "भौंहें",
            funActionPrompt = "Wiggle your eyebrows up and down!",
            spokenEnglish = "Eyebrows! Above our eyes!",
            spokenHindi = "भौंहें! आँखों के ऊपर प्यारी भौंहें हिलाओ!",
            touchPrompt = "Touch your Eyebrows!",
            inExternalBody = false,
            inFaceParts = true,
            bodyAnchorX = 0.460f,
            bodyAnchorY = 0.166f,
            faceAnchorX = 0.378f,
            faceAnchorY = 0.358f,
            cardColor = PeriwinkleContainer,
            accentColor = PeriwinklePrimary
        ),
        BodyPartItem(
            id = "body_ears",
            englishName = "Ears",
            hindiName = "कान",
            funActionPrompt = "Listen! Ears hear happy songs!",
            spokenEnglish = "Ears! Ears help us hear!",
            spokenHindi = "कान! कान से हम मीठे गाने और बातें सुनते हैं!",
            touchPrompt = "Touch your Ears!",
            inExternalBody = true,
            inFaceParts = true,
            bodyAnchorX = 0.415f,
            bodyAnchorY = 0.205f,
            faceAnchorX = 0.255f,
            faceAnchorY = 0.505f,
            cardColor = MintContainer,
            accentColor = MintMeadow
        ),
        BodyPartItem(
            id = "body_nose",
            englishName = "Nose",
            hindiName = "नाक",
            funActionPrompt = "Beep beep! Nose smells yummy flowers!",
            spokenEnglish = "Nose! Touch your nose!",
            spokenHindi = "नाक! अपनी नाक छुओ, इससे हम फूल सूँघते हैं!",
            touchPrompt = "Touch your Nose!",
            inExternalBody = true,
            inFaceParts = true,
            bodyAnchorX = 0.498f,
            bodyAnchorY = 0.204f,
            faceAnchorX = 0.500f,
            faceAnchorY = 0.495f,
            cardColor = PeachContainer,
            accentColor = PeachApricot
        ),
        BodyPartItem(
            id = "body_cheeks",
            englishName = "Cheeks",
            hindiName = "गाल",
            funActionPrompt = "Soft rosy cheeks when we smile!",
            spokenEnglish = "Cheeks! Soft rosy cheeks!",
            spokenHindi = "गाल! मुस्कुराने पर प्यारे गुलाबी गाल!",
            touchPrompt = "Touch your Cheeks!",
            inExternalBody = false,
            inFaceParts = true,
            bodyAnchorX = 0.450f,
            bodyAnchorY = 0.222f,
            faceAnchorX = 0.345f,
            faceAnchorY = 0.565f,
            cardColor = CoralContainer,
            accentColor = CoralBerry
        ),
        BodyPartItem(
            id = "body_mouth",
            englishName = "Mouth",
            hindiName = "मुँह",
            funActionPrompt = "Big happy smile and sing!",
            spokenEnglish = "Mouth! Give a big smile!",
            spokenHindi = "मुँह! प्यारी सी मुस्कान दो और गाना गाओ!",
            touchPrompt = "Touch your Mouth!",
            inExternalBody = true,
            inFaceParts = true,
            bodyAnchorX = 0.464f,
            bodyAnchorY = 0.238f,
            faceAnchorX = 0.408f,
            faceAnchorY = 0.625f,
            cardColor = BerryContainer,
            accentColor = BerryPurple
        ),
        BodyPartItem(
            id = "body_lips",
            englishName = "Lips",
            hindiName = "होंठ",
            funActionPrompt = "Say Mmmm and blow a kiss!",
            spokenEnglish = "Lips! Smile with your lips!",
            spokenHindi = "होंठ! अपने होंठों से प्यारी मुस्कान दो!",
            touchPrompt = "Touch your Lips!",
            inExternalBody = false,
            inFaceParts = true,
            bodyAnchorX = 0.498f,
            bodyAnchorY = 0.224f,
            faceAnchorX = 0.500f,
            faceAnchorY = 0.684f,
            cardColor = CoralContainer,
            accentColor = CoralBerry
        ),
        BodyPartItem(
            id = "body_teeth",
            englishName = "Teeth",
            hindiName = "दाँत",
            funActionPrompt = "Sparkly clean teeth help us chew!",
            spokenEnglish = "Teeth! Brush your shiny teeth!",
            spokenHindi = "दाँत! रोज़ ब्रश करके अपने चमकते दाँत साफ रखो!",
            touchPrompt = "Point to Teeth!",
            inExternalBody = true,
            inFaceParts = true,
            bodyAnchorX = 0.498f,
            bodyAnchorY = 0.230f,
            faceAnchorX = 0.500f,
            faceAnchorY = 0.594f,
            cardColor = SkyBlueContainer,
            accentColor = SkyBlue
        ),
        BodyPartItem(
            id = "body_tongue",
            englishName = "Tongue",
            hindiName = "जीभ",
            funActionPrompt = "Yum yum! Tongue tastes sweet fruit!",
            spokenEnglish = "Tongue! Tongue helps us taste!",
            spokenHindi = "जीभ! जीभ हमें मीठे फल का स्वाद चखने में मदद करती है!",
            touchPrompt = "Point to Tongue!",
            inExternalBody = true,
            inFaceParts = true,
            bodyAnchorX = 0.498f,
            bodyAnchorY = 0.254f,
            faceAnchorX = 0.500f,
            faceAnchorY = 0.638f,
            cardColor = PeachContainer,
            accentColor = PeachApricot
        ),
        BodyPartItem(
            id = "body_chin",
            englishName = "Chin",
            hindiName = "ठुड्डी",
            funActionPrompt = "Tap your cute little chin!",
            spokenEnglish = "Chin! Tap your chin!",
            spokenHindi = "ठुड्डी! अपनी प्यारी सी छोटी ठुड्डी को छुओ!",
            touchPrompt = "Touch your Chin!",
            inExternalBody = false,
            inFaceParts = true,
            bodyAnchorX = 0.498f,
            bodyAnchorY = 0.268f,
            faceAnchorX = 0.500f,
            faceAnchorY = 0.752f,
            cardColor = SunnyContainer,
            accentColor = SunnyGold
        ),
        BodyPartItem(
            id = "body_neck",
            englishName = "Neck",
            hindiName = "गर्दन",
            funActionPrompt = "Look left and right with your neck!",
            spokenEnglish = "Neck! Turn your head gently!",
            spokenHindi = "गर्दन! अपनी गर्दन धीरे से दाएँ और बाएँ घुमाओ!",
            touchPrompt = "Touch your Neck!",
            inExternalBody = true,
            inFaceParts = false,
            bodyAnchorX = 0.498f,
            bodyAnchorY = 0.279f,
            faceAnchorX = 0.500f,
            faceAnchorY = 0.840f,
            cardColor = MintContainer,
            accentColor = MintMeadow
        ),
        BodyPartItem(
            id = "body_shoulders",
            englishName = "Shoulders",
            hindiName = "कंधे",
            funActionPrompt = "Shrug your shoulders up and down!",
            spokenEnglish = "Shoulders! Shrug your shoulders!",
            spokenHindi = "कंधे! अपने कंधे ऊपर और नीचे हिलाओ!",
            touchPrompt = "Touch your Shoulders!",
            inExternalBody = true,
            inFaceParts = false,
            bodyAnchorX = 0.382f,
            bodyAnchorY = 0.305f,
            faceAnchorX = 0.500f,
            faceAnchorY = 0.920f,
            cardColor = PeriwinkleContainer,
            accentColor = PeriwinklePrimary
        ),
        BodyPartItem(
            id = "body_chest",
            englishName = "Chest",
            hindiName = "सीना",
            funActionPrompt = "Take a big deep breath!",
            spokenEnglish = "Chest! Take a happy breath!",
            spokenHindi = "सीना! एक गहरी और खुशहाल साँस लो!",
            touchPrompt = "Touch your Chest!",
            inExternalBody = true,
            inFaceParts = false,
            bodyAnchorX = 0.498f,
            bodyAnchorY = 0.365f,
            faceAnchorX = 0.500f,
            faceAnchorY = 0.950f,
            cardColor = SkyBlueContainer,
            accentColor = SkyBlue
        ),
        BodyPartItem(
            id = "body_arms",
            englishName = "Arms",
            hindiName = "बाँहें",
            funActionPrompt = "Stretch your arms wide for a hug!",
            spokenEnglish = "Arms! Give a big hug!",
            spokenHindi = "बाँहें! प्यारी झप्पी देने के लिए अपनी बाँहें फैलाओ!",
            touchPrompt = "Touch your Arms!",
            inExternalBody = true,
            inFaceParts = false,
            bodyAnchorX = 0.342f,
            bodyAnchorY = 0.440f,
            faceAnchorX = 0.500f,
            faceAnchorY = 0.950f,
            cardColor = LeafContainer,
            accentColor = LeafGreen
        ),
        BodyPartItem(
            id = "body_elbows",
            englishName = "Elbows",
            hindiName = "कोहनी",
            funActionPrompt = "Bend your elbows like chicken wings!",
            spokenEnglish = "Elbows! Bend your elbows!",
            spokenHindi = "कोहनी! अपनी कोहनी धीरे से मोड़कर दिखाओ!",
            touchPrompt = "Touch your Elbows!",
            inExternalBody = true,
            inFaceParts = false,
            bodyAnchorX = 0.312f,
            bodyAnchorY = 0.482f,
            faceAnchorX = 0.500f,
            faceAnchorY = 0.950f,
            cardColor = SunnyContainer,
            accentColor = SunnyGold
        ),
        BodyPartItem(
            id = "body_stomach",
            englishName = "Stomach",
            hindiName = "पेट",
            funActionPrompt = "Rub your tummy after yummy food!",
            spokenEnglish = "Stomach! Rub your tummy!",
            spokenHindi = "पेट! स्वादिष्ट खाना खाने के बाद अपना पेट सहलाओ!",
            touchPrompt = "Touch your Stomach!",
            inExternalBody = true,
            inFaceParts = false,
            bodyAnchorX = 0.498f,
            bodyAnchorY = 0.492f,
            faceAnchorX = 0.500f,
            faceAnchorY = 0.950f,
            cardColor = PeachContainer,
            accentColor = PeachApricot
        ),
        BodyPartItem(
            id = "body_hands",
            englishName = "Hands",
            hindiName = "हाथ",
            funActionPrompt = "Clap your hands! Clap, clap, clap!",
            spokenEnglish = "Hands! Clap your hands!",
            spokenHindi = "हाथ! अपने दोनों हाथों से ज़ोर से ताली बजाओ!",
            touchPrompt = "Touch your Hands!",
            inExternalBody = true,
            inFaceParts = false,
            bodyAnchorX = 0.276f,
            bodyAnchorY = 0.530f,
            faceAnchorX = 0.500f,
            faceAnchorY = 0.950f,
            cardColor = CoralContainer,
            accentColor = CoralBerry
        ),
        BodyPartItem(
            id = "body_fingers",
            englishName = "Fingers",
            hindiName = "उँगलियाँ",
            funActionPrompt = "Wiggle all ten little fingers!",
            spokenEnglish = "Fingers! Wiggle your fingers!",
            spokenHindi = "उँगलियाँ! अपनी दसों छोटी उँगलियाँ हिलाओ!",
            touchPrompt = "Touch the Fingers!",
            inExternalBody = true,
            inFaceParts = false,
            bodyAnchorX = 0.246f,
            bodyAnchorY = 0.566f,
            faceAnchorX = 0.500f,
            faceAnchorY = 0.950f,
            cardColor = BerryContainer,
            accentColor = BerryPurple
        ),
        BodyPartItem(
            id = "body_legs",
            englishName = "Legs",
            hindiName = "टाँगें",
            funActionPrompt = "Jump and run with strong legs!",
            spokenEnglish = "Legs! Jump with your legs!",
            spokenHindi = "टाँगें! अपनी मज़बूत टाँगों से कूदो और दौड़ो!",
            touchPrompt = "Touch the Legs!",
            inExternalBody = true,
            inFaceParts = false,
            bodyAnchorX = 0.422f,
            bodyAnchorY = 0.772f,
            faceAnchorX = 0.500f,
            faceAnchorY = 0.950f,
            cardColor = MintContainer,
            accentColor = MintMeadow
        ),
        BodyPartItem(
            id = "body_knees",
            englishName = "Knees",
            hindiName = "घुटने",
            funActionPrompt = "Bend your knees and bounce!",
            spokenEnglish = "Knees! Bend your knees!",
            spokenHindi = "घुटने! अपने घुटने मोड़कर हल्की छलाँग लगाओ!",
            touchPrompt = "Touch the Knees!",
            inExternalBody = true,
            inFaceParts = false,
            bodyAnchorX = 0.420f,
            bodyAnchorY = 0.822f,
            faceAnchorX = 0.500f,
            faceAnchorY = 0.950f,
            cardColor = PeriwinkleContainer,
            accentColor = PeriwinklePrimary
        ),
        BodyPartItem(
            id = "body_feet",
            englishName = "Feet",
            hindiName = "पैर",
            funActionPrompt = "Stomp your feet! Thump, thump!",
            spokenEnglish = "Feet! Stomp your feet!",
            spokenHindi = "पैर! अपने पैरों से धप-धप आवाज़ करो!",
            touchPrompt = "Touch the Feet!",
            inExternalBody = true,
            inFaceParts = false,
            bodyAnchorX = 0.415f,
            bodyAnchorY = 0.908f,
            faceAnchorX = 0.500f,
            faceAnchorY = 0.950f,
            cardColor = SkyBlueContainer,
            accentColor = SkyBlue
        ),
        BodyPartItem(
            id = "body_toes",
            englishName = "Toes",
            hindiName = "पैर की उँगलियाँ",
            funActionPrompt = "Wiggle your ten little toes!",
            spokenEnglish = "Toes! Wiggle your toes!",
            spokenHindi = "पैर की उँगलियाँ! अपने पैर की छोटी उँगलियाँ हिलाओ!",
            touchPrompt = "Touch the Toes!",
            inExternalBody = true,
            inFaceParts = false,
            bodyAnchorX = 0.392f,
            bodyAnchorY = 0.946f,
            faceAnchorX = 0.500f,
            faceAnchorY = 0.950f,
            cardColor = LeafContainer,
            accentColor = LeafGreen
        )
    )

    val externalBodyParts: List<BodyPartItem> = allBodyParts.filter { it.inExternalBody }
    val faceParts: List<BodyPartItem> = allBodyParts.filter { it.inFaceParts }

    fun multiplicationTables(
        range: IntRange = 1..DEFAULT_MAX_MULTIPLICATION_TABLE,
        maxMultiplicand: Int = 10
    ): List<MultiplicationTableConfig> {
        val objectThemes = listOf(
            "Apple" to "Apples" to "apple",
            "Star" to "Stars" to "star",
            "Ball" to "Balls" to "ball",
            "Butterfly" to "Butterflies" to "butterfly",
            "Flower" to "Flowers" to "flower",
            "Mango" to "Mangoes" to "mango",
            "Ice Cream" to "Ice Creams" to "ice_cream",
            "Kite" to "Kites" to "kite"
        )
        return range
            .filter { it in 1..MAX_SUPPORTED_MULTIPLICATION_TABLE }
            .mapIndexed { idx, tableNum ->
                val (bg, accent) = cardColors(idx)
                val theme = objectThemes[idx % objectThemes.size]
                MultiplicationTableConfig(
                    tableNumber = tableNum,
                    maxMultiplicand = maxMultiplicand,
                    visualIllustrationKey = theme.second,
                    objectSingular = theme.first.first,
                    objectPlural = theme.first.second,
                    cardColor = bg,
                    accentColor = accent
                )
            }
    }

    val defaultMultiplicationTables: List<MultiplicationTableConfig> = multiplicationTables()

    val familyMembers: List<FamilyMemberItem> get() = ExtendedCurriculumCatalog.familyMembers
    val vehicles: List<VehicleItem> get() = ExtendedCurriculumCatalog.vehicles
    val dailyActivitiesAndHabits: List<DailyActivityHabitItem> get() = ExtendedCurriculumCatalog.dailyActivitiesAndHabits
    val dailyActivitiesOnly: List<DailyActivityHabitItem> get() = ExtendedCurriculumCatalog.dailyActivitiesOnly
    val goodHabitsOnly: List<DailyActivityHabitItem> get() = ExtendedCurriculumCatalog.goodHabitsOnly
    val emotions: List<EmotionItem> get() = ExtendedCurriculumCatalog.emotions
    val phonicsSounds: List<PhonicsSoundItem> get() = ExtendedCurriculumCatalog.phonicsSounds

    val traceTemplates get() = AdvancedCurriculumCatalog.allTraceTemplates
    val mathsProblems get() = AdvancedCurriculumCatalog.mathsOperationProblems
    val stories get() = AdvancedCurriculumCatalog.stories
    val firstWords get() = AdvancedCurriculumCatalog.firstWords
    val simpleSentences get() = AdvancedCurriculumCatalog.simpleSentences
    val gardenRewards get() = AdvancedCurriculumCatalog.gardenRewards

    val bodySafetyZones get() = BodySafetyCatalog.bodySafetyZones
    val bodySafetyRules get() = BodySafetyCatalog.bodySafetyRules
    val safeTouchScenarios get() = BodySafetyCatalog.safeTouchScenarios
}
