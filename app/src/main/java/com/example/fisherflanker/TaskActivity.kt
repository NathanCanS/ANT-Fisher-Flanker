package com.example.fisherflanker

import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.gif.GifDrawable
import com.bumptech.glide.request.target.ImageViewTarget

class TaskActivity : AppCompatActivity() {

    // UI Elements
    private lateinit var fixationCross: ImageView

    // Cue elements
    private lateinit var topAsterisk: TextView
    private lateinit var bottomAsterisk: TextView
    private lateinit var centralAsterisk: TextView

    // Top container elements
    private lateinit var flankerContainerTop: LinearLayout
    private lateinit var flanker1Top: ImageView
    private lateinit var flanker2Top: ImageView
    private lateinit var targetFishTop: ImageView
    private lateinit var flanker3Top: ImageView
    private lateinit var flanker4Top: ImageView

    // Bottom container elements
    private lateinit var flankerContainerBottom: LinearLayout
    private lateinit var flanker1Bottom: ImageView
    private lateinit var flanker2Bottom: ImageView
    private lateinit var targetFishBottom: ImageView
    private lateinit var flanker3Bottom: ImageView
    private lateinit var flanker4Bottom: ImageView

    private lateinit var leftButton: Button
    private lateinit var rightButton: Button
    private lateinit var buttonContainer: LinearLayout
    private lateinit var blockText: TextView
    private lateinit var pauseButton: Button
    private lateinit var stopButton: Button

    private lateinit var continueContainer: LinearLayout
    private lateinit var continueText: TextView
    private lateinit var continueConfirmButton: Button
    private lateinit var stopTestButton: Button
    private lateinit var readyContainer: LinearLayout
    private lateinit var readyText: TextView
    private lateinit var continueButton: Button
    private lateinit var repeatButton: Button

    private val handler = Handler(Looper.getMainLooper())
    private var taskStartTime: Long = 0
    private var targetDirection: String = "" // "left" or "right"
    private var flankerDirection: String = "" // "left", "right", or "neutral"
    private var currentCondition: String = "" // "congruente", "incongruente", or "neutral"
    private var currentLocation: String = "" // "top" or "bottom"
    private var currentCueType: String = "" // "sin_pista", "pista_central", "pista_doble", "pista_espacial"
    private var currentInitialFixationTime: Int = 0 // Duration in ms
    private var currentCueLocation: String = "" // "arriba", "abajo", or "na"
    private var slideNumber = 0
    private var currentTrial = 0
    private var actualTrialNumber = 0
    private var currentScreen = "fixation"
    private var currentBlock = ""
    private var aplicador = ""
    private var tablet = ""
    private var escuela = ""
    private var participante = ""
    private var grado = ""
    private var grupo = ""
    private var subjectNumber = ""
    private var testNumber = ""
    private var isPaused = false
    private var pauseStartTime: Long = 0
    private var totalPausedTime: Long = 0
    private var currentPhase = 0
    private var isRepeatingPractice = false

    private var correctPlayer: MediaPlayer? = null
    private var incorrectPlayer: MediaPlayer? = null
    private var instructionsPlayer: MediaPlayer? = null
    private var practicaPlayer: MediaPlayer? = null
    private var readyPlayer: MediaPlayer? = null

    private val sessionData = mutableListOf<TaskResult>()
    private val practiceSessionData = mutableListOf<TaskResult>()

    private var firstButtonPress = true
    private lateinit var rootLayout: View

    // Fish location sequence (1-168)
    private val locationSequence = listOf(
        "bottom", "bottom", "top", "top", "bottom", "top", "top", "bottom", // 1-8
        "top", "top", "top", "bottom", "bottom", "top", "bottom", "top", // 9-16
        "bottom", "bottom", "bottom", "top", "bottom", "top", "bottom", "top", // 17-24
        "top", "top", "top", "bottom", "bottom", "bottom", "bottom", "bottom", // 25-32
        "bottom", "top", "top", "bottom", "top", "top", "bottom", "top", // 33-40
        "bottom", "bottom", "bottom", "top", "top", "bottom", "bottom", "bottom", // 41-48
        "top", "top", "bottom", "top", "top", "top", "top", "top", // 49-56
        "top", "top", "bottom", "top", "bottom", "top", "bottom", "bottom", // 57-64
        "top", "top", "bottom", "top", "bottom", "bottom", "bottom", "bottom", // 65-72
        "bottom", "top", "bottom", "bottom", "bottom", "bottom", "top", "top", // 73-80
        "bottom", "bottom", "bottom", "bottom", "top", "bottom", "bottom", "top", // 81-88
        "top", "top", "bottom", "top", "bottom", "top", "top", "top", // 89-96
        "top", "bottom", "bottom", "top", "top", "bottom", "bottom", "top", // 97-104
        "top", "bottom", "top", "bottom", "top", "bottom", "top", "bottom", // 105-112
        "top", "top", "bottom", "bottom", "top", "top", "bottom", "top", // 113-120
        "bottom", "bottom", "top", "bottom", "top", "bottom", "bottom", "top", // 121-128
        "top", "bottom", "top", "top", "top", "top", "top", "bottom", // 129-136
        "top", "bottom", "top", "bottom", "top", "top", "top", "bottom", // 137-144
        "top", "top", "top", "bottom", "bottom", "bottom", "bottom", "top", // 145-152
        "bottom", "top", "top", "top", "bottom", "top", "bottom", "bottom", // 153-160
        "bottom", "top", "bottom", "bottom", "bottom", "bottom", "bottom", "top" // 161-168
    )

    // Cue type and initial fixation time sequence (1-168)
    private val cueSequence = listOf(
        Pair("pista_central", 754), Pair("pista_central", 1295), Pair("pista_espacial", 676), Pair("pista_espacial", 1538), // 1-4
        Pair("pista_central", 1150), Pair("pista_central", 1258), Pair("pista_espacial", 1304), Pair("pista_espacial", 976), // 5-8
        Pair("pista_central", 660), Pair("pista_central", 1523), Pair("pista_espacial", 538), Pair("pista_espacial", 1277), // 9-12
        Pair("pista_central", 428), Pair("pista_central", 1050), Pair("pista_espacial", 1209), Pair("pista_espacial", 628), // 13-16
        Pair("pista_central", 424), Pair("pista_central", 738), Pair("pista_espacial", 1221), Pair("pista_espacial", 1342), // 17-20
        Pair("pista_central", 700), Pair("pista_central", 956), Pair("pista_espacial", 1121), Pair("pista_espacial", 466), // 21-24
        Pair("pista_central", 835), Pair("sin_pista", 513), Pair("pista_central", 696), Pair("pista_central", 1598), // 25-28
        Pair("sin_pista", 524), Pair("pista_doble", 944), Pair("pista_doble", 708), Pair("pista_central", 1349), // 29-32
        Pair("pista_doble", 478), Pair("sin_pista", 1217), Pair("sin_pista", 555), Pair("pista_central", 711), // 33-36
        Pair("pista_espacial", 838), Pair("pista_espacial", 937), Pair("sin_pista", 1073), Pair("pista_doble", 1067), // 37-40
        Pair("sin_pista", 1473), Pair("pista_doble", 1131), Pair("pista_espacial", 816), Pair("sin_pista", 461), // 41-44
        Pair("sin_pista", 1361), Pair("pista_doble", 404), Pair("sin_pista", 533), Pair("pista_espacial", 1170), // 45-48
        Pair("sin_pista", 1462), Pair("pista_espacial", 1474), Pair("pista_espacial", 463), Pair("pista_doble", 488), // 49-52
        Pair("pista_central", 1414), Pair("pista_central", 502), Pair("sin_pista", 749), Pair("pista_doble", 1281), // 53-56
        Pair("pista_doble", 1407), Pair("pista_central", 945), Pair("pista_doble", 929), Pair("pista_central", 1563), // 57-60
        Pair("pista_espacial", 1260), Pair("sin_pista", 1413), Pair("pista_central", 909), Pair("pista_espacial", 1155), // 61-64
        Pair("pista_central", 973), Pair("pista_espacial", 750), Pair("pista_doble", 619), Pair("pista_espacial", 1085), // 65-68
        Pair("pista_central", 991), Pair("pista_espacial", 457), Pair("pista_doble", 497), Pair("pista_espacial", 856), // 69-72
        Pair("pista_central", 747), Pair("sin_pista", 524), Pair("pista_central", 1302), Pair("pista_central", 1469), // 73-76
        Pair("sin_pista", 1370), Pair("pista_doble", 1048), Pair("pista_doble", 1426), Pair("pista_central", 460), // 77-80
        Pair("pista_doble", 744), Pair("sin_pista", 527), Pair("sin_pista", 1484), Pair("pista_central", 888), // 81-84
        Pair("pista_espacial", 1058), Pair("pista_espacial", 685), Pair("sin_pista", 737), Pair("pista_doble", 487), // 85-88
        Pair("sin_pista", 776), Pair("pista_doble", 1595), Pair("pista_espacial", 510), Pair("sin_pista", 1528), // 89-92
        Pair("sin_pista", 545), Pair("pista_doble", 1174), Pair("sin_pista", 998), Pair("pista_espacial", 965), // 93-96
        Pair("sin_pista", 908), Pair("pista_espacial", 737), Pair("pista_espacial", 890), Pair("pista_doble", 821), // 97-100
        Pair("pista_central", 495), Pair("pista_central", 890), Pair("sin_pista", 1274), Pair("pista_doble", 887), // 101-104
        Pair("pista_doble", 863), Pair("pista_central", 552), Pair("pista_doble", 1341), Pair("pista_central", 657), // 105-108
        Pair("pista_espacial", 546), Pair("sin_pista", 1418), Pair("pista_central", 1214), Pair("pista_espacial", 1588), // 109-112
        Pair("pista_central", 1088), Pair("pista_espacial", 1524), Pair("pista_doble", 905), Pair("pista_espacial", 701), // 113-116
        Pair("pista_central", 1212), Pair("pista_espacial", 1277), Pair("pista_doble", 913), Pair("pista_espacial", 1092), // 117-120
        Pair("pista_central", 1152), Pair("sin_pista", 1276), Pair("pista_central", 1466), Pair("pista_central", 1563), // 121-124
        Pair("sin_pista", 790), Pair("pista_doble", 403), Pair("pista_doble", 716), Pair("pista_central", 1248), // 125-128
        Pair("pista_doble", 1572), Pair("sin_pista", 552), Pair("sin_pista", 899), Pair("pista_central", 498), // 129-132
        Pair("pista_espacial", 494), Pair("pista_espacial", 530), Pair("sin_pista", 1220), Pair("pista_doble", 481), // 133-136
        Pair("sin_pista", 548), Pair("pista_doble", 1344), Pair("pista_espacial", 1218), Pair("sin_pista", 1566), // 137-140
        Pair("sin_pista", 630), Pair("pista_doble", 877), Pair("sin_pista", 1281), Pair("pista_espacial", 1090), // 141-144
        Pair("sin_pista", 1513), Pair("pista_espacial", 1536), Pair("pista_espacial", 952), Pair("pista_doble", 660), // 145-148
        Pair("pista_central", 1003), Pair("pista_central", 913), Pair("sin_pista", 1398), Pair("pista_doble", 1258), // 149-152
        Pair("pista_doble", 651), Pair("pista_central", 486), Pair("pista_doble", 457), Pair("pista_central", 885), // 153-156
        Pair("pista_espacial", 1522), Pair("sin_pista", 1293), Pair("pista_central", 1047), Pair("pista_espacial", 401), // 157-160
        Pair("pista_central", 1538), Pair("pista_espacial", 824), Pair("pista_doble", 990), Pair("pista_espacial", 678), // 161-164
        Pair("pista_central", 488), Pair("pista_espacial", 1033), Pair("pista_doble", 1469), Pair("pista_espacial", 859) // 165-168
    )

    // Complete trial configurations - 168 trials total
    // Format: Triple(targetDirection, flankerDirection, condition)
    // For neutral condition, flankerDirection is ignored (no flankers shown)
    private val trialConfigs = listOf(
        // Bloque de práctica (1-24)
        Triple("left", "left", "congruente"),      // 1
        Triple("right", "right", "congruente"),    // 2
        Triple("left", "left", "congruente"),      // 3
        Triple("right", "right", "congruente"),    // 4
        Triple("left", "right", "incongruente"),   // 5
        Triple("right", "left", "incongruente"),   // 6
        Triple("left", "right", "incongruente"),   // 7
        Triple("right", "left", "incongruente"),   // 8
        Triple("left", "left", "neutral"),         // 9 - flankerDirection ignored
        Triple("right", "right", "neutral"),       // 10 - flankerDirection ignored
        Triple("left", "left", "neutral"),         // 11 - flankerDirection ignored
        Triple("right", "right", "neutral"),       // 12 - flankerDirection ignored
        Triple("left", "left", "congruente"),      // 13
        Triple("right", "right", "congruente"),    // 14
        Triple("left", "left", "congruente"),      // 15
        Triple("right", "right", "congruente"),    // 16
        Triple("left", "right", "incongruente"),   // 17
        Triple("right", "left", "incongruente"),   // 18
        Triple("left", "right", "incongruente"),   // 19
        Triple("right", "left", "incongruente"),   // 20
        Triple("left", "left", "neutral"),         // 21 - flankerDirection ignored
        Triple("right", "right", "neutral"),       // 22 - flankerDirection ignored
        Triple("left", "left", "neutral"),         // 23 - flankerDirection ignored
        Triple("right", "right", "neutral"),       // 24 - flankerDirection ignored

        // Bloque 1 (25-72)
        Triple("right", "right", "congruente"),    // 25
        Triple("left", "left", "neutral"),         // 26 - flankerDirection ignored
        Triple("left", "left", "congruente"),      // 27
        Triple("right", "right", "neutral"),       // 28 - flankerDirection ignored
        Triple("left", "left", "congruente"),      // 29
        Triple("right", "left", "incongruente"),   // 30
        Triple("left", "right", "incongruente"),   // 31
        Triple("right", "right", "neutral"),       // 32 - flankerDirection ignored
        Triple("left", "left", "congruente"),      // 33
        Triple("right", "right", "congruente"),    // 34
        Triple("left", "right", "incongruente"),   // 35
        Triple("right", "right", "congruente"),    // 36
        Triple("left", "left", "congruente"),      // 37
        Triple("right", "left", "incongruente"),   // 38
        Triple("right", "left", "incongruente"),   // 39
        Triple("right", "left", "incongruente"),   // 40
        Triple("right", "right", "neutral"),       // 41 - flankerDirection ignored
        Triple("right", "right", "neutral"),       // 42 - flankerDirection ignored
        Triple("right", "left", "incongruente"),   // 43
        Triple("right", "left", "incongruente"),   // 44
        Triple("left", "left", "neutral"),         // 45 - flankerDirection ignored
        Triple("right", "right", "congruente"),    // 46
        Triple("left", "right", "incongruente"),   // 47
        Triple("left", "left", "neutral"),         // 48 - flankerDirection ignored
        Triple("left", "left", "congruente"),      // 49
        Triple("right", "right", "congruente"),    // 50
        Triple("left", "left", "congruente"),      // 51
        Triple("right", "right", "congruente"),    // 52
        Triple("right", "left", "incongruente"),   // 53
        Triple("left", "right", "incongruente"),   // 54
        Triple("right", "right", "congruente"),    // 55
        Triple("left", "left", "neutral"),         // 56 - flankerDirection ignored
        Triple("right", "right", "neutral"),       // 57 - flankerDirection ignored
        Triple("left", "left", "congruente"),      // 58
        Triple("left", "right", "incongruente"),   // 59
        Triple("right", "left", "incongruente"),   // 60
        Triple("right", "right", "neutral"),       // 61 - flankerDirection ignored
        Triple("right", "right", "neutral"),       // 62 - flankerDirection ignored
        Triple("left", "right", "incongruente"),   // 63
        Triple("left", "left", "neutral"),         // 64 - flankerDirection ignored
        Triple("left", "left", "neutral"),         // 65 - flankerDirection ignored
        Triple("right", "right", "neutral"),       // 66 - flankerDirection ignored
        Triple("left", "left", "neutral"),         // 67 - flankerDirection ignored
        Triple("right", "right", "congruente"),    // 68
        Triple("left", "left", "neutral"),         // 69 - flankerDirection ignored
        Triple("left", "right", "incongruente"),   // 70
        Triple("left", "left", "congruente"),      // 71

        // Bloque 2 (73-120)
        Triple("right", "right", "congruente"),    // 73
        Triple("left", "left", "neutral"),         // 74 - flankerDirection ignored
        Triple("left", "left", "congruente"),      // 75
        Triple("right", "right", "neutral"),       // 76 - flankerDirection ignored
        Triple("left", "left", "congruente"),      // 77
        Triple("right", "left", "incongruente"),   // 78
        Triple("left", "right", "incongruente"),   // 79
        Triple("right", "right", "neutral"),       // 80 - flankerDirection ignored
        Triple("left", "left", "congruente"),      // 81
        Triple("right", "right", "congruente"),    // 82
        Triple("left", "right", "incongruente"),   // 83
        Triple("right", "right", "congruente"),    // 84
        Triple("left", "left", "congruente"),      // 85
        Triple("right", "left", "incongruente"),   // 86
        Triple("right", "left", "incongruente"),   // 87
        Triple("right", "left", "incongruente"),   // 88
        Triple("right", "right", "neutral"),       // 89 - flankerDirection ignored
        Triple("right", "right", "neutral"),       // 90 - flankerDirection ignored
        Triple("right", "left", "incongruente"),   // 91
        Triple("right", "left", "incongruente"),   // 92
        Triple("left", "left", "neutral"),         // 93 - flankerDirection ignored
        Triple("right", "right", "congruente"),    // 94
        Triple("left", "right", "incongruente"),   // 95
        Triple("left", "left", "neutral"),         // 96 - flankerDirection ignored
        Triple("left", "left", "congruente"),      // 97
        Triple("right", "right", "congruente"),    // 98
        Triple("left", "left", "congruente"),      // 99
        Triple("right", "right", "congruente"),    // 100
        Triple("right", "left", "incongruente"),   // 101
        Triple("left", "right", "incongruente"),   // 102
        Triple("right", "right", "congruente"),    // 103
        Triple("left", "left", "neutral"),         // 104 - flankerDirection ignored
        Triple("right", "right", "neutral"),       // 105 - flankerDirection ignored
        Triple("left", "left", "congruente"),      // 106
        Triple("left", "right", "incongruente"),   // 107
        Triple("right", "left", "incongruente"),   // 108
        Triple("right", "right", "neutral"),       // 109 - flankerDirection ignored
        Triple("right", "right", "neutral"),       // 110 - flankerDirection ignored
        Triple("left", "right", "incongruente"),   // 111
        Triple("left", "left", "neutral"),         // 112 - flankerDirection ignored
        Triple("left", "left", "neutral"),         // 113 - flankerDirection ignored
        Triple("right", "right", "neutral"),       // 114 - flankerDirection ignored
        Triple("left", "left", "neutral"),         // 115 - flankerDirection ignored
        Triple("right", "right", "congruente"),    // 116
        Triple("left", "left", "neutral"),         // 117 - flankerDirection ignored
        Triple("left", "right", "incongruente"),   // 118
        Triple("left", "left", "congruente"),      // 119
        Triple("left", "right", "incongruente"),   // 120
        Triple("right", "right", "congruente"),    // 73
        Triple("left", "left", "neutral"),         // 74 - flankerDirection ignored
        Triple("left", "left", "congruente"),      // 75
        Triple("right", "right", "neutral"),       // 76 - flankerDirection ignored
        Triple("left", "left", "congruente"),      // 77
        Triple("right", "left", "incongruente"),   // 78
        Triple("left", "right", "incongruente"),   // 79
        Triple("right", "right", "neutral"),       // 80 - flankerDirection ignored
        Triple("left", "left", "congruente"),      // 81
        Triple("right", "right", "congruente"),    // 82
        Triple("left", "right", "incongruente"),   // 83
        Triple("right", "right", "congruente"),    // 84
        Triple("left", "left", "congruente"),      // 85
        Triple("right", "left", "incongruente"),   // 86
        Triple("right", "left", "incongruente"),   // 87
        Triple("right", "left", "incongruente"),   // 88
        Triple("right", "right", "neutral"),       // 89 - flankerDirection ignored
        Triple("right", "right", "neutral"),       // 90 - flankerDirection ignored
        Triple("right", "left", "incongruente"),   // 91
        Triple("right", "left", "incongruente"),   // 92
        Triple("left", "left", "neutral"),         // 93 - flankerDirection ignored
        Triple("right", "right", "congruente"),    // 94
        Triple("left", "right", "incongruente"),   // 95
        Triple("left", "left", "neutral"),         // 96 - flankerDirection ignored
        Triple("left", "left", "congruente"),      // 97
        Triple("right", "right", "congruente"),    // 98
        Triple("left", "left", "congruente"),      // 99
        Triple("right", "right", "congruente"),    // 100
        Triple("right", "left", "incongruente"),   // 101
        Triple("left", "right", "incongruente"),   // 102
        Triple("right", "right", "congruente"),    // 103
        Triple("left", "left", "neutral"),         // 104 - flankerDirection ignored
        Triple("right", "right", "neutral"),       // 105 - flankerDirection ignored
        Triple("left", "left", "congruente"),      // 106
        Triple("left", "right", "incongruente"),   // 107
        Triple("right", "left", "incongruente"),   // 108
        Triple("right", "right", "neutral"),       // 109 - flankerDirection ignored
        Triple("right", "right", "neutral"),       // 110 - flankerDirection ignored
        Triple("left", "right", "incongruente"),   // 111
        Triple("left", "left", "neutral"),         // 112 - flankerDirection ignored
        Triple("left", "left", "neutral"),         // 113 - flankerDirection ignored
        Triple("right", "right", "neutral"),       // 114 - flankerDirection ignored
        Triple("left", "left", "neutral"),         // 115 - flankerDirection ignored
        Triple("right", "right", "congruente"),    // 116
        Triple("left", "left", "neutral"),         // 117 - flankerDirection ignored
        Triple("left", "right", "incongruente"),   // 118
        Triple("left", "left", "congruente"),      // 119
        Triple("left", "right", "incongruente"),   // 120

        // Bloque 3 (121-168)
        Triple("right", "right", "congruente"),    // 121
        Triple("left", "left", "neutral"),         // 122 - flankerDirection ignored
        Triple("left", "left", "congruente"),      // 123
        Triple("right", "right", "neutral"),       // 124 - flankerDirection ignored
        Triple("left", "left", "congruente"),      // 125
        Triple("right", "left", "incongruente"),   // 126
        Triple("left", "right", "incongruente"),   // 127
        Triple("right", "right", "neutral"),       // 128 - flankerDirection ignored
        Triple("left", "left", "congruente"),      // 129
        Triple("right", "right", "congruente"),    // 130
        Triple("left", "right", "incongruente"),   // 131
        Triple("right", "right", "congruente"),    // 132
        Triple("left", "left", "congruente"),      // 133
        Triple("right", "left", "incongruente"),   // 134
        Triple("right", "left", "incongruente"),   // 135
        Triple("right", "left", "incongruente"),   // 136
        Triple("right", "right", "neutral"),       // 137 - flankerDirection ignored
        Triple("right", "right", "neutral"),       // 138 - flankerDirection ignored
        Triple("right", "left", "incongruente"),   // 139
        Triple("right", "left", "incongruente"),   // 140
        Triple("left", "left", "neutral"),         // 141 - flankerDirection ignored
        Triple("right", "right", "congruente"),    // 142
        Triple("left", "right", "incongruente"),   // 143
        Triple("left", "left", "neutral"),         // 144 - flankerDirection ignored
        Triple("left", "left", "congruente"),      // 145
        Triple("right", "right", "congruente"),    // 146
        Triple("left", "left", "congruente"),      // 147
        Triple("right", "right", "congruente"),    // 148
        Triple("right", "left", "incongruente"),   // 149
        Triple("left", "right", "incongruente"),   // 150
        Triple("right", "right", "congruente"),    // 151
        Triple("left", "left", "neutral"),         // 152 - flankerDirection ignored
        Triple("right", "right", "neutral"),       // 153 - flankerDirection ignored
        Triple("left", "left", "congruente"),      // 154
        Triple("left", "right", "incongruente"),   // 155
        Triple("right", "left", "incongruente"),   // 156
        Triple("right", "right", "neutral"),       // 157 - flankerDirection ignored
        Triple("right", "right", "neutral"),       // 158 - flankerDirection ignored
        Triple("left", "right", "incongruente"),   // 159
        Triple("left", "left", "neutral"),         // 160 - flankerDirection ignored
        Triple("left", "left", "neutral"),         // 161 - flankerDirection ignored
        Triple("right", "right", "neutral"),       // 162 - flankerDirection ignored
        Triple("left", "left", "neutral"),         // 163 - flankerDirection ignored
        Triple("right", "right", "congruente"),    // 164
        Triple("left", "left", "neutral"),         // 165 - flankerDirection ignored
        Triple("left", "right", "incongruente"),   // 166
        Triple("left", "left", "congruente"),      // 167
        Triple("left", "right", "incongruente")    // 168
    )

    // Define the flow structure - Simplified with 1 practice block and 3 main blocks
    private data class PhaseInfo(
        val blockText: String,
        val trialRange: IntRange,
        val blockName: String,
        val showReadyScreen: Boolean = false,
        val showContinueScreen: Boolean = false,
        val showInstructionsScreen: Boolean = false
    )

    private val phases = listOf(
        PhaseInfo("Instrucciones", 0..0, "Instrucciones", showInstructionsScreen = true),
        PhaseInfo("Bloque de Práctica", 1..24, "Bloque de Práctica", showReadyScreen = true),
        PhaseInfo("Bloque 1", 25..72, "Bloque 1"),
        PhaseInfo("Continuar", 0..0, "Continuar", showContinueScreen = true),
        PhaseInfo("Bloque 2", 73..120, "Bloque 2"),
        PhaseInfo("Continuar 2", 0..0, "Continuar 2", showContinueScreen = true),
        PhaseInfo("Bloque 3", 121..168, "Bloque 3")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task)

        // Get all form data from intent
        aplicador = intent.getStringExtra("APLICADOR") ?: ""
        tablet = intent.getStringExtra("TABLET") ?: ""
        escuela = intent.getStringExtra("ESCUELA") ?: ""
        participante = intent.getStringExtra("PARTICIPANTE") ?: ""
        grado = intent.getStringExtra("GRADO") ?: ""
        grupo = intent.getStringExtra("GRUPO") ?: "GC"
        subjectNumber = intent.getStringExtra("SUBJECT_NUMBER") ?: "000"
        testNumber = intent.getStringExtra("TEST_NUMBER") ?: "0"

        val startingPhase = intent.getIntExtra("STARTING_PHASE", 0)

        initViews()
        startTestSequence(startingPhase)
    }

    private fun initViews() {
        rootLayout = findViewById(R.id.rootLayout)
        fixationCross = findViewById(R.id.fixationCross)

        // Cue elements
        topAsterisk = findViewById(R.id.topAsterisk)
        bottomAsterisk = findViewById(R.id.bottomAsterisk)
        centralAsterisk = findViewById(R.id.centralAsterisk)

        // Top container elements
        flankerContainerTop = findViewById(R.id.flankerContainerTop)
        flanker1Top = findViewById(R.id.flanker1Top)
        flanker2Top = findViewById(R.id.flanker2Top)
        targetFishTop = findViewById(R.id.targetFishTop)
        flanker3Top = findViewById(R.id.flanker3Top)
        flanker4Top = findViewById(R.id.flanker4Top)

        // Bottom container elements
        flankerContainerBottom = findViewById(R.id.flankerContainerBottom)
        flanker1Bottom = findViewById(R.id.flanker1Bottom)
        flanker2Bottom = findViewById(R.id.flanker2Bottom)
        targetFishBottom = findViewById(R.id.targetFishBottom)
        flanker3Bottom = findViewById(R.id.flanker3Bottom)
        flanker4Bottom = findViewById(R.id.flanker4Bottom)

        leftButton = findViewById(R.id.leftButton)
        rightButton = findViewById(R.id.rightButton)
        buttonContainer = findViewById(R.id.buttonContainer)
        blockText = findViewById(R.id.blockText)
        pauseButton = findViewById(R.id.pauseButton)
        stopButton = findViewById(R.id.stopButton)

        // Initialize ready screen elements
        readyContainer = findViewById(R.id.readyContainer)
        readyText = findViewById(R.id.readyText)
        continueButton = findViewById(R.id.continueButton)
        repeatButton = findViewById(R.id.repeatButton)

        // Initialize continue screen elements
        continueContainer = findViewById(R.id.continueContainer)
        continueText = findViewById(R.id.continueText)
        continueConfirmButton = findViewById(R.id.continueConfirmButton)
        stopTestButton = findViewById(R.id.stopTestButton)

        // Set button arrows
        leftButton.text = "←"
        rightButton.text = "→"

        setupButtonListeners()
        setupControlButtons()
        setupReadyButtons()
        setupContinueButtons()
        setupAudioPlayers()
    }

    private fun setupButtonListeners() {
        leftButton.setOnClickListener { handleButtonPress("left") }
        rightButton.setOnClickListener { handleButtonPress("right") }
    }

    private fun setupControlButtons() {
        // Show control buttons during tasks
        pauseButton.visibility = View.VISIBLE
        stopButton.visibility = View.VISIBLE

        // Force white background colors programmatically
        pauseButton.backgroundTintList = null
        stopButton.backgroundTintList = null
        pauseButton.setBackgroundResource(R.drawable.hidden_button)
        stopButton.setBackgroundResource(R.drawable.hidden_button)

        pauseButton.setOnClickListener {
            togglePause()
        }

        stopButton.setOnClickListener {
            stopTest()
        }
    }

    private fun setupReadyButtons() {
        continueButton.setOnClickListener {
            // Hide ready screen
            readyContainer.visibility = View.GONE

            // Clear practice data if we're continuing (not repeating)
            if (isRepeatingPractice) {
                // Add practice data to main session data only when continuing
                sessionData.addAll(practiceSessionData)
                practiceSessionData.clear()
                isRepeatingPractice = false
            }

            // Move to next phase
            currentPhase++
            if (currentPhase < phases.size) {
                showBlockTransition(phases[currentPhase].blockText)
            }
        }

        repeatButton.setOnClickListener {
            // Hide ready screen
            readyContainer.visibility = View.GONE

            // Clear practice data for new attempt
            practiceSessionData.clear()

            // Mark that we're repeating practice
            isRepeatingPractice = true

            // Go back to instructions phase (phase 0), then practice (phase 1)
            currentPhase = 0
            showBlockTransition(phases[currentPhase].blockText)
        }
    }

    private fun setupContinueButtons() {
        continueConfirmButton.setOnClickListener {
            // Hide continue screen
            continueContainer.visibility = View.GONE

            // Move to next phase
            currentPhase++
            if (currentPhase < phases.size) {
                showBlockTransition(phases[currentPhase].blockText)
            }
        }

        stopTestButton.setOnClickListener {
            // Stop test and go to results
            stopTest()
        }
    }

    private fun setupAudioPlayers() {
        try {
            // Initialize audio players
            correctPlayer = MediaPlayer.create(this, R.raw.correcto)
            incorrectPlayer = MediaPlayer.create(this, R.raw.incorrecto)
            instructionsPlayer = MediaPlayer.create(this, R.raw.instrucciones_flanker)
            practicaPlayer = MediaPlayer.create(this, R.raw.practica)
            readyPlayer = MediaPlayer.create(this, R.raw.ready)

            correctPlayer?.setVolume(0.8f, 0.8f)
            incorrectPlayer?.setVolume(0.8f, 0.8f)
            instructionsPlayer?.setVolume(1.0f, 1.0f)
            practicaPlayer?.setVolume(1.0f, 1.0f)
            readyPlayer?.setVolume(0.9f, 0.9f)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun startTestSequence(startingPhase: Int = 0) {
        // Clear any existing handlers
        handler.removeCallbacksAndMessages(null)

        // Initialize counters
        currentPhase = startingPhase
        currentTrial = 0
        actualTrialNumber = 0
        slideNumber = 0
        isRepeatingPractice = false

        // Start with the specified phase
        showBlockTransition(phases[currentPhase].blockText)
    }

    private fun showBlockTransition(text: String) {
        currentScreen = "block_transition"

        // Keep white background for transitions
        rootLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.experiment_background))

        // If it's a continue screen, go directly
        if (text == "Continuar" || text == "Continuar 2") {
            showContinueScreen()
            return
        }

        // If it's instructions screen, show special instructions screen
        if (text == "Instrucciones") {
            showInstructionsScreen()
            return
        }

        // Hide all elements except block text
        fixationCross.visibility = View.GONE
        flankerContainerTop.visibility = View.GONE
        flankerContainerBottom.visibility = View.GONE
        buttonContainer.visibility = View.GONE
        readyContainer.visibility = View.GONE
        continueContainer.visibility = View.GONE

        // Show block text
        blockText.text = text
        blockText.visibility = View.VISIBLE

        // Handle specific blocks with audio
        when (text) {
            "Bloque de Práctica" -> {
                playInstructionsAudioWithCallback(practicaPlayer)
            }
            "Bloque 1" -> {
                playInstructionsAudioWithCallback(readyPlayer)
            }
            else -> {
                // For other blocks (Bloque 2, Bloque 3), use normal timing without audio
                handler.postDelayed({
                    if (!isPaused && currentScreen == "block_transition") {
                        blockText.visibility = View.GONE
                        proceedToNextPhase()
                    }
                }, 2000)
            }
        }
    }

    private fun showInstructionsScreen() {
        currentScreen = "instructions"

        // Keep white background for instructions
        rootLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.experiment_background))

            // Hide all elements except what we need for demonstration
            fixationCross.visibility = View.VISIBLE  // Keep fixation cross visible
            flankerContainerTop.visibility = View.GONE
            flankerContainerBottom.visibility = View.VISIBLE // Show bottom container for demonstration
            buttonContainer.visibility = View.VISIBLE
            readyContainer.visibility = View.GONE
            continueContainer.visibility = View.GONE
            blockText.visibility = View.GONE

            // Initially show only the target fish (center fish) - hide all flankers
            flanker1Bottom.visibility = View.GONE
            flanker2Bottom.visibility = View.GONE

            targetFishBottom.visibility = View.VISIBLE
            targetFishBottom.setImageResource(R.drawable.ic_fish_right)

            flanker3Bottom.visibility = View.GONE
            flanker4Bottom.visibility = View.GONE

            // Show buttons for demonstration (but don't record responses)
            resetButtons()

            // Temporarily set button listeners for instructions screen
            leftButton.setOnClickListener {
                // Visual feedback only - no data recording
                playInstructionButtonSound(false) // Incorrect for this example
            }
            rightButton.setOnClickListener {
                // Visual feedback only - no data recording
                playInstructionButtonSound(true) // Correct for this example
            }

            // After 16 seconds, show the flanker fish
            handler.postDelayed({
                if (!isPaused && currentScreen == "instructions") {
                    // Show all flanker fish with same direction as target
                    flanker1Bottom.visibility = View.VISIBLE
                    flanker1Bottom.setImageResource(R.drawable.ic_fish_right)

                    flanker2Bottom.visibility = View.VISIBLE
                    flanker2Bottom.setImageResource(R.drawable.ic_fish_right)

                    flanker3Bottom.visibility = View.VISIBLE
                    flanker3Bottom.setImageResource(R.drawable.ic_fish_right)

                    flanker4Bottom.visibility = View.VISIBLE
                    flanker4Bottom.setImageResource(R.drawable.ic_fish_right)
                }
            }, 17500) // 16 seconds

            // Play instructions audio
            try {
                instructionsPlayer?.let { player ->
                    if (player.isPlaying) {
                        player.stop()
                        player.prepare()
                    }

                    player.setOnCompletionListener {
                        // Once audio finishes, hide the fish and buttons, then proceed
                        handler.postDelayed({
                            if (!isPaused && currentScreen == "instructions") {
                                // Hide all fish
                                flankerContainerBottom.visibility = View.GONE
                                flanker1Bottom.visibility = View.GONE
                                flanker2Bottom.visibility = View.GONE
                                targetFishBottom.visibility = View.GONE
                                flanker3Bottom.visibility = View.GONE
                                flanker4Bottom.visibility = View.GONE
                                buttonContainer.visibility = View.GONE
                                fixationCross.visibility = View.GONE

                                // Restore normal button listeners
                                setupButtonListeners()

                                proceedToNextPhase()
                            }
                        }, 1000)
                    }

                    player.start()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                // On error, continue after delay
                handler.postDelayed({
                    if (!isPaused && currentScreen == "instructions") {
                        // Hide all fish
                        flankerContainerBottom.visibility = View.GONE
                        flanker1Bottom.visibility = View.GONE
                        flanker2Bottom.visibility = View.GONE
                        targetFishBottom.visibility = View.GONE
                        flanker3Bottom.visibility = View.GONE
                        flanker4Bottom.visibility = View.GONE
                        buttonContainer.visibility = View.GONE
                        fixationCross.visibility = View.GONE

                        // Restore normal button listeners
                        setupButtonListeners()

                        proceedToNextPhase()
                    }
                }, 3000)
            }
        }

    private fun playInstructionButtonSound(isCorrect: Boolean) {
        // Play sound for demonstration purposes during instructions
        // This simulates what will happen during practice, but doesn't record data
        try {
            if (isCorrect) {
                correctPlayer?.let { player ->
                    if (player.isPlaying) {
                        player.stop()
                        player.prepare()
                    }
                    player.start()
                }
            } else {
                incorrectPlayer?.let { player ->
                    if (player.isPlaying) {
                        player.stop()
                        player.prepare()
                    }
                    player.start()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun playInstructionsAudioWithCallback(player: MediaPlayer?) {
        try {
            player?.let { audioPlayer ->
                if (audioPlayer.isPlaying) {
                    audioPlayer.stop()
                    audioPlayer.prepare()
                }

                // Set listener for when audio finishes
                audioPlayer.setOnCompletionListener {
                    // Once audio finishes, wait 2000ms and continue
                    handler.postDelayed({
                        if (!isPaused && currentScreen == "block_transition") {
                            blockText.visibility = View.GONE
                            proceedToNextPhase()
                        }
                    }, 2000)
                }

                // Start playback
                audioPlayer.start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // On error, use normal timing as fallback
            handler.postDelayed({
                if (!isPaused && currentScreen == "block_transition") {
                    blockText.visibility = View.GONE
                    proceedToNextPhase()
                }
            }, 2000)
        }
    }

    private fun proceedToNextPhase() {
        if (currentPhase < phases.size) {
            val phase = phases[currentPhase]

            // Check if this is the instructions phase
            if (phase.showInstructionsScreen) {
                // Move to next phase (practice block)
                currentPhase++
                if (currentPhase < phases.size) {
                    showBlockTransition(phases[currentPhase].blockText)
                }
                return
            }

            // Set up the trial range for this phase
            val trialList = phase.trialRange.toList()
            currentTrial = 0
            currentBlock = phase.blockName
            startTrialsForPhase(trialList)
        } else {
            // All phases completed
            showFinalScreen()
        }
    }

    private fun startTrialsForPhase(trialList: List<Int>) {
        // Check if it's the continue phase that has no trials
        val currentPhaseInfo = phases[currentPhase]
        if (currentPhaseInfo.showContinueScreen) {
            // For continue screen, show it directly without processing trials
            showContinueScreen()
            return
        }

        if (currentTrial < trialList.size && trialList.isNotEmpty()) {
            actualTrialNumber = trialList[currentTrial]
            slideNumber = actualTrialNumber

            // Get configuration for this trial from the complete list
            val (target, flanker, condition) = trialConfigs[actualTrialNumber - 1]
            targetDirection = target
            flankerDirection = flanker
            currentCondition = condition

            // Get location for this trial (top or bottom)
            currentLocation = locationSequence[actualTrialNumber - 1]

            // Get cue type and initial fixation time
            val (cueType, fixationTime) = cueSequence[actualTrialNumber - 1]
            currentCueType = cueType
            currentInitialFixationTime = fixationTime

            // Determine cue location
            currentCueLocation = when (currentCueType) {
                "pista_espacial" -> if (currentLocation == "top") "arriba" else "abajo"
                else -> "na"
            }

            // Screen 1: Initial fixation (variable duration)
            showInitialFixationScreen()

            handler.postDelayed({
                // Screen 2: Cue (150ms)
                showCueScreen()

                handler.postDelayed({
                    // Screen 3: Final fixation (450ms)
                    showFinalFixationScreen()

                    handler.postDelayed({
                        // Screen 4: Task screen
                        showTaskScreen()
                    }, 450)
                }, 150)
            }, currentInitialFixationTime.toLong())
        } else {
            // Phase completed, check what type of screen to show next
            when {
                currentPhaseInfo.showReadyScreen -> {
                    // Show ready screen after practice block
                    showReadyScreen()
                }
                currentPhaseInfo.showContinueScreen -> {
                    // Show continue screen
                    showContinueScreen()
                }
                else -> {
                    // Move to next phase
                    currentPhase++
                    if (currentPhase < phases.size) {
                        // Show next block transition
                        showBlockTransition(phases[currentPhase].blockText)
                    } else {
                        // All phases completed
                        showFinalScreen()
                    }
                }
            }
        }
    }

    private fun showInitialFixationScreen() {
        currentScreen = "initial_fixation"

        // Set background color to #58FFFC
        rootLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.experiment_background))

        // Reset pause variables for new trial
        totalPausedTime = 0

        // Fixation cross is always visible
        fixationCross.visibility = View.VISIBLE

        // Hide all other elements
        flankerContainerTop.visibility = View.GONE
        flankerContainerBottom.visibility = View.GONE
        buttonContainer.visibility = View.GONE
        blockText.visibility = View.GONE
        readyContainer.visibility = View.GONE

        // Hide any cue asterisks
        hideCueAsterisks()
    }

    private fun showCueScreen() {
        currentScreen = "cue"

        // Set background color to #58FFFC
        rootLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.experiment_background))

        // Keep fixation cross visible unless it's central cue
        fixationCross.visibility = if (currentCueType == "pista_central") View.GONE else View.VISIBLE

        // Hide all asterisks first
        hideCueAsterisks()

        // Show appropriate cue
        when (currentCueType) {
            "sin_pista" -> {
                // Just show fixation cross (already visible)
            }
            "pista_central" -> {
                // Show asterisk in center instead of fixation cross
                centralAsterisk.visibility = View.VISIBLE
            }
            "pista_doble" -> {
                // Show asterisks above and below fixation cross
                topAsterisk.visibility = View.VISIBLE
                bottomAsterisk.visibility = View.VISIBLE
            }
            "pista_espacial" -> {
                // Show asterisk in the location where fish will appear
                if (currentLocation == "top") {
                    topAsterisk.visibility = View.VISIBLE
                } else {
                    bottomAsterisk.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun showFinalFixationScreen() {
        currentScreen = "final_fixation"

        // Set background color to #58FFFC
        rootLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.experiment_background))

        // Show fixation cross
        fixationCross.visibility = View.VISIBLE

        // Hide all cue asterisks
        hideCueAsterisks()
    }

    private fun hideCueAsterisks() {
        topAsterisk.visibility = View.GONE
        bottomAsterisk.visibility = View.GONE
        centralAsterisk.visibility = View.GONE
    }

    private fun showTaskScreen() {
        currentScreen = "task"

        // Set background color to #58FFFC
        rootLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.experiment_background))

        taskStartTime = System.currentTimeMillis()
        firstButtonPress = true

        // Fixation cross remains visible
        fixationCross.visibility = View.VISIBLE

        // Show buttons
        buttonContainer.visibility = View.VISIBLE
        stopButton.visibility = View.VISIBLE
        pauseButton.visibility = View.VISIBLE

        // Reset buttons
        resetButtons()

        // Display the flanker stimuli in appropriate location
        displayFlankerStimuli()

        // Auto-advance after 4000ms (total trial time)
        handler.postDelayed({
            if (currentScreen == "task" && !isPaused) {
                handleTimeout()
            }
        }, 1700)
    }

    private fun displayFlankerStimuli() {
        // Hide both containers first
        flankerContainerTop.visibility = View.GONE
        flankerContainerBottom.visibility = View.GONE

        // Clear all fish
        hideAllFish()

        // Determine which container to use based on current location
        if (currentLocation == "top") {
            // Show fish in top container
            flankerContainerTop.visibility = View.VISIBLE

            // Set target fish (always visible) - use normal fish image
            targetFishTop.visibility = View.VISIBLE
            resetFishToNormal(targetFishTop, targetDirection)

            // Only show flankers if NOT neutral condition
            if (currentCondition != "neutral") {
                // Set flanker fish direction with normal images
                val flankerResource = when (flankerDirection) {
                    "left" -> R.drawable.ic_fish_left
                    "right" -> R.drawable.ic_fish_right
                    else -> R.drawable.ic_fish_right // Default fallback
                }

                // Show all flankers with the same direction
                flanker1Top.apply {
                    setImageResource(flankerResource)
                    visibility = View.VISIBLE
                }
                flanker2Top.apply {
                    setImageResource(flankerResource)
                    visibility = View.VISIBLE
                }
                flanker3Top.apply {
                    setImageResource(flankerResource)
                    visibility = View.VISIBLE
                }
                flanker4Top.apply {
                    setImageResource(flankerResource)
                    visibility = View.VISIBLE
                }
            }

        } else {
            // Show fish in bottom container
            flankerContainerBottom.visibility = View.VISIBLE

            // Set target fish (always visible) - use normal fish image
            targetFishBottom.visibility = View.VISIBLE
            resetFishToNormal(targetFishBottom, targetDirection)

            // Only show flankers if NOT neutral condition
            if (currentCondition != "neutral") {
                // Set flanker fish direction with normal images
                val flankerResource = when (flankerDirection) {
                    "left" -> R.drawable.ic_fish_left
                    "right" -> R.drawable.ic_fish_right
                    else -> R.drawable.ic_fish_right // Default fallback
                }

                // Show all flankers with the same direction
                flanker1Bottom.apply {
                    setImageResource(flankerResource)
                    visibility = View.VISIBLE
                }
                flanker2Bottom.apply {
                    setImageResource(flankerResource)
                    visibility = View.VISIBLE
                }
                flanker3Bottom.apply {
                    setImageResource(flankerResource)
                    visibility = View.VISIBLE
                }
                flanker4Bottom.apply {
                    setImageResource(flankerResource)
                    visibility = View.VISIBLE
                }
            }
        }
    }

    private fun hideAllFish() {
        // Hide all top fish
        flanker1Top.visibility = View.GONE
        flanker2Top.visibility = View.GONE
        targetFishTop.visibility = View.GONE
        flanker3Top.visibility = View.GONE
        flanker4Top.visibility = View.GONE

        // Hide all bottom fish
        flanker1Bottom.visibility = View.GONE
        flanker2Bottom.visibility = View.GONE
        targetFishBottom.visibility = View.GONE
        flanker3Bottom.visibility = View.GONE
        flanker4Bottom.visibility = View.GONE
    }

    private fun handleButtonPress(buttonSide: String) {
        if (currentScreen != "task" || isPaused) return

        // Only process first button press
        if (!firstButtonPress) return
        firstButtonPress = false

        // Clear pending handlers
        handler.removeCallbacksAndMessages(null)

        // Calculate response time
        val responseTime = System.currentTimeMillis() - taskStartTime - totalPausedTime

        // Determine if response is correct
        val targetDirectionSpanish = if (targetDirection == "left") "izquierda" else "derecha"

        // For neutral condition, flankerDirection should be "na" in the output
        val flankerDirectionSpanish = when {
            currentCondition == "neutral" -> "na"
            flankerDirection == "left" -> "izquierda"
            flankerDirection == "right" -> "derecha"
            else -> "na"
        }

        val buttonPressedSpanish = if (buttonSide == "left") "izquierda" else "derecha"
        val fishLocationSpanish = if (currentLocation == "top") "arriba" else "abajo"

        // Format cue type for Spanish
        val cueTypeSpanish = when (currentCueType) {
            "sin_pista" -> "Sin pista"
            "pista_central" -> "Pista central"
            "pista_doble" -> "Pista doble"
            "pista_espacial" -> "Pista espacial"
            else -> currentCueType
        }

        val isCorrect = buttonSide == targetDirection

        // Visual and audio feedback for all blocks
        if (isCorrect) {
            // Replace target fish with bubble version for correct responses
            showFishWithBubblesForCorrectResponse()
            playCorrectSound()
        } else {
            playIncorrectSound()
        }

        // Save result
        val result = TaskResult(
            aplicador = aplicador,
            tablet = tablet,
            escuela = escuela,
            participante = participante,
            grado = grado,
            grupo = grupo,
            trialNumber = slideNumber,
            block = currentBlock,
            flankerType = currentCondition,
            targetDirection = targetDirectionSpanish,
            flankerDirection = flankerDirectionSpanish,
            fishLocation = fishLocationSpanish,
            cueType = cueTypeSpanish,
            cueLocation = currentCueLocation,
            initialFixationTime = currentInitialFixationTime,
            buttonPressed = buttonPressedSpanish,
            result = if (isCorrect) "Correcto" else "Incorrecto",
            responseTime = responseTime
        )

        // Add to appropriate data list
        if (isRepeatingPractice && currentPhase == 1) {  // Phase 1 is now practice block
            practiceSessionData.add(result)
        } else {
            sessionData.add(result)
        }

        // Delay based on block type
        val delayTime = 1000L

        // Proceed to POST TASK FIXATION screen
        handler.postDelayed({
            showPostTaskFixationScreen()
        }, delayTime)
    }

    private fun handleTimeout() {
        if (currentScreen != "task") return

        val responseTime = 4000L // Total trial time

        val targetDirectionSpanish = if (targetDirection == "left") "izquierda" else "derecha"
        val flankerDirectionSpanish = when (flankerDirection) {
            "left" -> "izquierda"
            "right" -> "derecha"
            else -> "neutral"
        }
        val fishLocationSpanish = if (currentLocation == "top") "arriba" else "abajo"

        // Format cue type for Spanish
        val cueTypeSpanish = when (currentCueType) {
            "sin_pista" -> "Sin pista"
            "pista_central" -> "Pista central"
            "pista_doble" -> "Pista doble"
            "pista_espacial" -> "Pista espacial"
            else -> currentCueType
        }

        val result = TaskResult(
            aplicador = aplicador,
            tablet = tablet,
            escuela = escuela,
            participante = participante,
            grado = grado,
            grupo = grupo,
            trialNumber = slideNumber,
            block = currentBlock,
            flankerType = currentCondition,
            targetDirection = targetDirectionSpanish,
            flankerDirection = flankerDirectionSpanish,
            fishLocation = fishLocationSpanish,
            cueType = cueTypeSpanish,
            cueLocation = currentCueLocation,
            initialFixationTime = currentInitialFixationTime,
            buttonPressed = "NA",
            result = "Tiempo agotado",
            responseTime = responseTime
        )

        // Add to appropriate data list
        if (isRepeatingPractice && currentPhase == 1) {  // Phase 1 is now practice block
            practiceSessionData.add(result)
        } else {
            sessionData.add(result)
        }

        showPostTaskFixationScreen()
    }

    private fun showFishWithBubblesForCorrectResponse() {
        // Determine which target fish to replace based on location and direction
        if (currentLocation == "top") {
            // Replace top target fish with animated bubble version
            when (targetDirection) {
                "left" -> {
                    loadAnimatedFishGif(targetFishTop, R.drawable.ic_fish_left_bubbles)
                }
                "right" -> {
                    loadAnimatedFishGif(targetFishTop, R.drawable.ic_fish_right_bubbles)
                }
            }
        } else {
            // Replace bottom target fish with animated bubble version
            when (targetDirection) {
                "left" -> {
                    loadAnimatedFishGif(targetFishBottom, R.drawable.ic_fish_left_bubbles)
                }
                "right" -> {
                    loadAnimatedFishGif(targetFishBottom, R.drawable.ic_fish_right_bubbles)
                }
            }
        }
    }

    // Method to load and play animated GIFs
    private fun loadAnimatedFishGif(imageView: ImageView, gifResource: Int) {
        // Store original margin values
        val layoutParams = imageView.layoutParams as? LinearLayout.LayoutParams
        val originalLeftMargin = layoutParams?.leftMargin ?: 0
        val originalTopMargin = layoutParams?.topMargin ?: 0
        val originalRightMargin = layoutParams?.rightMargin ?: 0
        val originalBottomMargin = layoutParams?.bottomMargin ?: 0

        // Increase all margins to accommodate 3x scaling (adjust value as needed)
        val expandedMarginHorizontal = originalLeftMargin + 8 // Add extra space horizontally
        val expandedMarginVertical = originalTopMargin + 28     // Add extra space vertically

        layoutParams?.setMargins(
            expandedMarginHorizontal,
            expandedMarginVertical,
            expandedMarginHorizontal,
            expandedMarginVertical
        )
        imageView.layoutParams = layoutParams

        Glide.with(this)
            .asGif()
            .load(gifResource)
            .diskCacheStrategy(DiskCacheStrategy.NONE) // Disable caching for fresh animations
            .skipMemoryCache(true)
            .into(object : ImageViewTarget<GifDrawable>(imageView) {
                override fun setResource(resource: GifDrawable?) {
                    imageView.setImageDrawable(resource)
                    // Scale up the image 3x times (always from normal 1.0 scale)
                    imageView.scaleX = 2f
                    imageView.scaleY = 2f
                    // Start the animation
                    resource?.start()
                }
            })
    }
    // Method to stop animation and return to normal fish
    private fun resetFishToNormal(imageView: ImageView, direction: String) {
        // Stop any ongoing Glide loading
        Glide.with(this).clear(imageView)

        // Always reset scale to normal size (1.0)
        imageView.scaleX = 1f
        imageView.scaleY = 1f

        // Reset margins to original values (4dp as defined in XML)
        val layoutParams = imageView.layoutParams as? LinearLayout.LayoutParams
        val originalMarginInPx = (4 * resources.displayMetrics.density).toInt() // Convert 4dp to pixels
        layoutParams?.setMargins(originalMarginInPx, originalMarginInPx, originalMarginInPx, originalMarginInPx)
        imageView.layoutParams = layoutParams

        // Set back to normal fish image
        when (direction) {
            "left" -> imageView.setImageResource(R.drawable.ic_fish_left)
            "right" -> imageView.setImageResource(R.drawable.ic_fish_right)
        }
    }



    private fun showPostTaskFixationScreen() {
        currentScreen = "post_task_fixation"

        // Set background color to #58FFFC (same as other experiment screens)
        rootLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.experiment_background))

        // Show only fixation cross in center
        fixationCross.visibility = View.VISIBLE

        // Hide all other elements
        flankerContainerTop.visibility = View.GONE
        flankerContainerBottom.visibility = View.GONE
        buttonContainer.visibility = View.GONE
        blockText.visibility = View.GONE
        readyContainer.visibility = View.GONE
        continueContainer.visibility = View.GONE

        // Hide all asterisks
        hideCueAsterisks()

        // Show post task fixation for 1000ms then proceed to blank screen
        handler.postDelayed({
            if (currentScreen == "post_task_fixation" && !isPaused) {
                startNextTrial()
            }
        }, 1000)
    }

    private fun showBlankScreen() {
        currentScreen = "blank"

        // Reset background to white for blank screen
        rootLayout.setBackgroundColor(ContextCompat.getColor(this, android.R.color.white))

        // Hide all elements including fixation cross
        fixationCross.visibility = View.GONE
        flankerContainerTop.visibility = View.GONE
        flankerContainerBottom.visibility = View.GONE
        buttonContainer.visibility = View.GONE
        blockText.visibility = View.GONE
        readyContainer.visibility = View.GONE
        pauseButton.visibility = View.GONE
        stopButton.visibility = View.GONE

        // Hide all asterisks
        hideCueAsterisks()

        // Show blank screen for 500ms then proceed to next trial
        handler.postDelayed({
            startNextTrial()
        }, 500)
    }

    private fun startNextTrial() {
        val phase = phases[currentPhase]
        val trialList = phase.trialRange.toList()
        currentTrial++
        startTrialsForPhase(trialList)
    }

    private fun showReadyScreen() {
        currentScreen = "ready"

        // Keep white background for ready screen
        rootLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.experiment_background))

        // Hide all other elements
        fixationCross.visibility = View.GONE
        flankerContainerTop.visibility = View.GONE
        flankerContainerBottom.visibility = View.GONE
        buttonContainer.visibility = View.GONE
        blockText.visibility = View.GONE

        // Show ready screen elements
        readyContainer.visibility = View.VISIBLE
        readyText.text = "¿Listo?"
        continueButton.text = "Continuar"
        repeatButton.text = "Repetir instrucciones"

        // Ready screen waits for user input, no auto-advance
    }

    private fun showContinueScreen() {
        currentScreen = "continue"

        // Keep white background for continue screen
        rootLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.experiment_background))

        // Clear all pending handlers to avoid auto-advance
        handler.removeCallbacksAndMessages(null)

        // Hide all other elements
        fixationCross.visibility = View.GONE
        flankerContainerTop.visibility = View.GONE
        flankerContainerBottom.visibility = View.GONE
        buttonContainer.visibility = View.GONE
        blockText.visibility = View.GONE
        readyContainer.visibility = View.GONE

        // Show continue screen elements
        continueContainer.visibility = View.VISIBLE
        continueText.text = "¿Continuar?"
        continueConfirmButton.text = "Continuar"
        stopTestButton.text = "Parar"
    }

    private fun showFinalScreen() {
        currentScreen = "block_transition"

        rootLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.experiment_background))

        // Hide all elements except block text
        fixationCross.visibility = View.GONE
        flankerContainerTop.visibility = View.GONE
        flankerContainerBottom.visibility = View.GONE
        buttonContainer.visibility = View.GONE
        readyContainer.visibility = View.GONE

        // Show final message
        blockText.text = "Gracias por su participación"
        blockText.visibility = View.VISIBLE

        // Show final message for 2000ms then show blank and return to menu
        handler.postDelayed({
            blockText.visibility = View.GONE
            showFinalBlankScreen()
        }, 2000)
    }

    private fun showFinalBlankScreen() {
        currentScreen = "blank"

        // Hide all elements
        fixationCross.visibility = View.GONE
        flankerContainerTop.visibility = View.GONE
        flankerContainerBottom.visibility = View.GONE
        buttonContainer.visibility = View.GONE
        blockText.visibility = View.GONE
        readyContainer.visibility = View.GONE
        pauseButton.visibility = View.GONE
        stopButton.visibility = View.GONE

        // Show final blank screen for 500ms then return to main menu
        handler.postDelayed({
            returnToMainMenu()
        }, 500)
    }

    private fun returnToMainMenu() {
        // Combine all data before saving
        val allData = mutableListOf<TaskResult>()
        allData.addAll(sessionData)
        if (isRepeatingPractice) {
            allData.addAll(practiceSessionData)
        }

        // Save results to shared preferences
        TaskDataManager.saveResults(this, allData, subjectNumber, testNumber)

        // Go directly to results screen instead of main menu
        val intent = Intent(this, ResultsActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
        finish()
    }

    private fun togglePause() {
        if (isPaused) {
            // Resume
            isPaused = false
            totalPausedTime += System.currentTimeMillis() - pauseStartTime
            pauseButton.text = "Pausa"

            // Continue with current screen logic
            continueCurrentScreen()
        } else {
            // Pause
            isPaused = true
            pauseStartTime = System.currentTimeMillis()
            pauseButton.text = "Continuar"

            // Remove all pending callbacks
            handler.removeCallbacksAndMessages(null)

            // Pause instructions audio if playing
            pauseInstructionsAudio()
        }
    }

    private fun pauseInstructionsAudio() {
        try {
            instructionsPlayer?.let { if (it.isPlaying) it.pause() }
            practicaPlayer?.let { if (it.isPlaying) it.pause() }
            readyPlayer?.let { if (it.isPlaying) it.pause() }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun resumeInstructionsAudio() {
        try {
            instructionsPlayer?.let { if (!it.isPlaying) it.start() }
            practicaPlayer?.let { if (!it.isPlaying) it.start() }
            readyPlayer?.let { if (!it.isPlaying) it.start() }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun continueCurrentScreen() {
        when (currentScreen) {
            "initial_fixation" -> {
                // Continue with remaining initial fixation time
                // This is complex to calculate, better to restart the sequence
                handler.postDelayed({
                    if (!isPaused) {
                        showCueScreen()
                        handler.postDelayed({
                            if (!isPaused) {
                                showFinalFixationScreen()
                                handler.postDelayed({
                                    if (!isPaused) showTaskScreen()
                                }, 450)
                            }
                        }, 150)
                    }
                }, 100)
            }
            "cue" -> {
                // Continue cue screen
                handler.postDelayed({
                    if (!isPaused) {
                        showFinalFixationScreen()
                        handler.postDelayed({
                            if (!isPaused) showTaskScreen()
                        }, 450)
                    }
                }, 50)
            }
            "final_fixation" -> {
                // Continue final fixation
                handler.postDelayed({
                    if (!isPaused) showTaskScreen()
                }, 50)
            }
            "task" -> {
                // Continue task screen - calculate remaining time
                val currentTime = System.currentTimeMillis()
                val elapsedSinceTaskStart = currentTime - taskStartTime - totalPausedTime

                // Handle total trial timeout
                val remainingTotalTime = 4000 - elapsedSinceTaskStart
                if (remainingTotalTime > 0) {
                    handler.postDelayed({
                        if (currentScreen == "task" && !isPaused) {
                            handleTimeout()
                        }
                    }, remainingTotalTime)
                } else {
                    // Time has already passed - timeout immediately
                    handleTimeout()
                }
            }
            "post_task_fixation" -> {
                // Continue post task fixation screen
                handler.postDelayed({
                    if (!isPaused) {
                        startNextTrial()
                    }
                }, 100)
            }
            "block_transition" -> {
                // Resume audio for blocks with audio
                when (blockText.text.toString()) {
                    "Bloque de Práctica", "Bloque 1" -> {
                        resumeInstructionsAudio()
                    }
                    else -> {
                        // Continue block transition for other blocks
                        handler.postDelayed({
                            if (!isPaused) {
                                blockText.visibility = View.GONE
                                proceedToNextPhase()
                            }
                        }, 100)
                    }
                }
            }
            "instructions" -> {
                // Resume instructions audio
                resumeInstructionsAudio()
                // Note: buttons remain visible but don't record data
            }
            "blank" -> {
                // Continue blank screen
                handler.postDelayed({
                    if (!isPaused) {
                        startNextTrial()
                    }
                }, 100)
            }
            "ready", "continue" -> {
                // These screens don't auto-advance, wait for user input
            }
        }
    }

    private fun stopTest() {
        // Stop all handlers
        handler.removeCallbacksAndMessages(null)

        // Hide control buttons
        pauseButton.visibility = View.GONE
        stopButton.visibility = View.GONE

        // Combine all data
        val allData = mutableListOf<TaskResult>()
        allData.addAll(sessionData)
        if (isRepeatingPractice) {
            allData.addAll(practiceSessionData)
        }

        // Go directly to results with current data
        TaskDataManager.saveResults(this, allData, subjectNumber, testNumber)
        val intent = Intent(this, ResultsActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
        finish()
    }

    private fun resetButtons() {
        leftButton.text = "←"
        rightButton.text = "→"
        leftButton.setTextColor(ContextCompat.getColor(this, android.R.color.black))
        rightButton.setTextColor(ContextCompat.getColor(this, android.R.color.black))

        // Force the gray background color
        leftButton.backgroundTintList = null
        rightButton.backgroundTintList = null
        leftButton.setBackgroundResource(R.drawable.gray_button)
        rightButton.setBackgroundResource(R.drawable.gray_button)

        // Buttons are always enabled
        leftButton.alpha = 1.0f
        rightButton.alpha = 1.0f
        leftButton.isEnabled = true
        rightButton.isEnabled = true
    }

    private fun playCorrectSound() {
        try {
            correctPlayer?.let { player ->
                if (player.isPlaying) {
                    player.stop()
                    player.prepare()
                }
                player.start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun playIncorrectSound() {
        try {
            incorrectPlayer?.let { player ->
                if (player.isPlaying) {
                    player.stop()
                    player.prepare()
                }
                player.start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
        correctPlayer?.release()
        incorrectPlayer?.release()
        instructionsPlayer?.release()
        practicaPlayer?.release()
        readyPlayer?.release()
    }
}