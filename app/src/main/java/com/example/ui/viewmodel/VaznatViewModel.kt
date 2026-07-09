package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.api.Content
import com.example.data.api.GeminiRetrofitClient
import com.example.data.api.GenerateContentRequest
import com.example.data.api.Part
import com.example.data.model.*
import com.example.data.repository.AppRepository
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class VaznatViewModel(private val repository: AppRepository) : ViewModel() {

    // Current Date tracking (yyyy-MM-dd)
    private val _selectedDate = MutableStateFlow(getTodayDateString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    // Observe User Profile
    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Observe Weight Logs
    val allWeightLogs: StateFlow<List<WeightLog>> = repository.allWeightLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Observe Food Logs for Selected Date
    @OptIn(ExperimentalCoroutinesApi::class)
    val foodLogs: StateFlow<List<FoodLog>> = _selectedDate
        .flatMapLatest { date -> repository.getFoodLogsByDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Observe Water Logs for Selected Date
    @OptIn(ExperimentalCoroutinesApi::class)
    val waterLog: StateFlow<WaterLog?> = _selectedDate
        .flatMapLatest { date -> repository.getWaterLogByDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Observe Exercise Logs for Selected Date
    @OptIn(ExperimentalCoroutinesApi::class)
    val exerciseLogs: StateFlow<List<ExerciseLog>> = _selectedDate
        .flatMapLatest { date -> repository.getExerciseLogsByDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Chat History for Diet AI Coach
    private val _chatHistory = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatHistory: StateFlow<List<ChatMessage>> = _chatHistory.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    // Search queries
    val foodSearchQuery = MutableStateFlow("")
    val exerciseSearchQuery = MutableStateFlow("")

    // Prepopulated Foods list representing Iranian cuisine
    val predefinedFoods = listOf(
        PredefinedFood("f1", "قورمه سبزی با برنج", "Ghormeh Sabzi with Rice", 650, "بشقاب"),
        PredefinedFood("f2", "قیمه با برنج", "Gheimeh with Rice", 680, "بشقاب"),
        PredefinedFood("f3", "فسنجان با مرغ و برنج", "Fesenjan with Chicken and Rice", 750, "بشقاب"),
        PredefinedFood("f4", "کرفس خورش با برنج", "Karafsh Stew with Rice", 580, "بشقاب"),
        PredefinedFood("f5", "کباب کوبیده", "Kebab Koobideh", 270, "سیخ"),
        PredefinedFood("f6", "جوجه کباب", "Grilled Chicken", 250, "سیخ"),
        PredefinedFood("f7", "برنج کته ساده با کره", "Plain Buttered Rice", 380, "بشقاب"),
        PredefinedFood("f8", "برنج چلو آبکش ساده", "Plain Steamed Rice", 320, "بشقاب"),
        PredefinedFood("f9", "نان سنگک", "Sangak Bread", 80, "کف دست (۳۰ گرم)"),
        PredefinedFood("f10", "نان بربری", "Barbari Bread", 75, "کف دست (۳۰ گرم)"),
        PredefinedFood("f11", "نان لواش", "Lavash Bread", 80, "ورق کامل"),
        PredefinedFood("f12", "نان تافتون", "Taftoon Bread", 35, "کف دست"),
        PredefinedFood("f13", "تخم‌مرغ آب‌پز", "Boiled Egg", 70, "عدد"),
        PredefinedFood("f14", "تخم‌مرغ نیمرو با روغن", "Fried Egg", 120, "عدد"),
        PredefinedFood("f15", "خرما مضافتی", "Mazafati Date", 20, "عدد"),
        PredefinedFood("f16", "سیب درختی", "Apple", 80, "عدد متوسط"),
        PredefinedFood("f17", "موز", "Banana", 105, "عدد متوسط"),
        PredefinedFood("f18", "خیار سبز", "Cucumber", 15, "عدد متوسط"),
        PredefinedFood("f19", "گوجه فرنگی", "Tomato", 20, "عدد متوسط"),
        PredefinedFood("f20", "سالاد شیرازی با آبغوره", "Shirazi Salad", 50, "پیاله"),
        PredefinedFood("f21", "چای سیاه ساده", "Black Tea", 2, "استکان"),
        PredefinedFood("f22", "حبه قند", "Sugar Cube", 15, "عدد"),
        PredefinedFood("f23", "ماست کم‌چرب", "Low-fat Yogurt", 80, "پیاله متوسط"),
        PredefinedFood("f24", "پنیر سفید ایرانی (لیقوان)", "Feta Cheese", 75, "قوطی کبریت (۳۰ گرم)"),
        PredefinedFood("f25", "گردو", "Walnut", 30, "عدد کامل"),
        PredefinedFood("f26", "عدسی ساده خانگی", "Lentil Soup", 180, "کاسه"),
        PredefinedFood("f27", "حلیم گندم با شکر و روغن", "Halim with Sugar", 380, "بشقاب"),
        PredefinedFood("f28", "شیر کم چرب ۱.۵٪", "Low-fat Milk", 90, "لیوان"),
        PredefinedFood("f29", "آجیل مخلوط شور", "Mixed Nuts", 150, "مشت کوچک (۳۰ گرم)"),
        PredefinedFood("f30", "زیتون سبز", "Green Olives", 10, "عدد")
    )

    // Prepopulated Exercise list
    val predefinedExercises = listOf(
        PredefinedExercise("e1", "پیاده‌روی آرام", 4.0),
        PredefinedExercise("e2", "پیاده‌روی تند", 6.5),
        PredefinedExercise("e3", "دویدن معمولی", 11.0),
        PredefinedExercise("e4", "دوچرخه‌سواری", 8.0),
        PredefinedExercise("e5", "شنا کردن تفریحی", 9.5),
        PredefinedExercise("e6", "بدن‌سازی و وزنه سبک", 5.0),
        PredefinedExercise("e7", "کارهای خانه و تمیزکاری", 3.5),
        PredefinedExercise("e8", "طناب‌زدن تند", 12.0),
        PredefinedExercise("e9", "ورزش ایروبیک / فیتنس", 7.0),
        PredefinedExercise("e10", "رقصیدن شاد", 5.5)
    )

    init {
        // Initialize AI Welcome Message
        _chatHistory.value = listOf(
            ChatMessage(
                text = "سلام! من مشاور هوشمند تغذیه و تناسب اندام «وزنت» هستم. خوشحالم که اینجا هستی! چطور می‌توانم در مسیر سلامتی، تغذیه و کاهش یا افزایش وزن به تو کمک کنم؟ هر سوالی درباره کالری غذاهای ایرانی، رژیم غذایی یا برنامه‌های ورزشی داری بپرس.",
                isUser = false
            )
        )
    }

    // Set active date
    fun selectDate(date: String) {
        _selectedDate.value = date
    }

    // Create / Update User Profile & Calculate Target Calories
    fun saveUserProfile(
        gender: String,
        age: Int,
        height: Double,
        weight: Double,
        activityLevel: String,
        goal: String,
        targetWeight: Double
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            // Calculate BMR using Mifflin-St Jeor Formula
            val bmr = if (gender == "male") {
                10 * weight + 6.25 * height - 5 * age + 5
            } else {
                10 * weight + 6.25 * height - 5 * age - 161
            }

            // Calculate TDEE based on activity multiplier
            val multiplier = when (activityLevel) {
                "sedentary" -> 1.2
                "light" -> 1.375
                "moderate" -> 1.55
                "active" -> 1.725
                else -> 1.2
            }
            val tdee = bmr * multiplier

            // Calorie budget calculation
            val targetCal = when (goal) {
                "lose" -> (tdee - 500).coerceAtLeast(if (gender == "male") 1500.0 else 1200.0)
                "gain" -> tdee + 400
                else -> tdee // maintain
            }

            val finalTarget = targetCal.toInt()

            val profile = UserProfile(
                gender = gender,
                age = age,
                height = height,
                weight = weight,
                activityLevel = activityLevel,
                goal = goal,
                targetWeight = targetWeight,
                dailyCalorieTarget = finalTarget
            )

            repository.saveProfile(profile)

            // Log initial weight automatically for today
            repository.insertWeightLog(
                WeightLog(
                    date = getTodayDateString(),
                    weight = weight
                )
            )
        }
    }

    // Food logging
    fun addFoodLog(mealType: String, foodName: String, calories: Int, portion: Double, unit: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val log = FoodLog(
                date = _selectedDate.value,
                mealType = mealType,
                foodName = foodName,
                calories = (calories * portion).toInt(),
                portionSize = portion,
                portionUnit = unit
            )
            repository.insertFoodLog(log)
        }
    }

    fun deleteFoodLog(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteFoodLog(id)
        }
    }

    // Water logging
    fun addWaterGlass() {
        viewModelScope.launch(Dispatchers.IO) {
            val currentCount = waterLog.value?.glassesCount ?: 0
            repository.saveWaterLog(
                WaterLog(
                    date = _selectedDate.value,
                    glassesCount = currentCount + 1
                )
            )
        }
    }

    fun removeWaterGlass() {
        viewModelScope.launch(Dispatchers.IO) {
            val currentCount = waterLog.value?.glassesCount ?: 0
            if (currentCount > 0) {
                repository.saveWaterLog(
                    WaterLog(
                        date = _selectedDate.value,
                        glassesCount = currentCount - 1
                    )
                )
            }
        }
    }

    // Exercise logging
    fun addExerciseLog(exerciseName: String, durationMinutes: Int, burnedCalories: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val log = ExerciseLog(
                date = _selectedDate.value,
                exerciseName = exerciseName,
                durationMinutes = durationMinutes,
                burnedCalories = burnedCalories
            )
            repository.insertExerciseLog(log)
        }
    }

    fun deleteExerciseLog(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteExerciseLog(id)
        }
    }

    // Weight logging
    fun addWeightLog(weight: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            val log = WeightLog(
                date = _selectedDate.value,
                weight = weight
            )
            repository.insertWeightLog(log)

            // Update weight in the primary profile as well, to recalculate targets
            val profile = userProfile.value
            if (profile != null) {
                saveUserProfile(
                    gender = profile.gender,
                    age = profile.age,
                    height = profile.height,
                    weight = weight, // updated weight
                    activityLevel = profile.activityLevel,
                    goal = profile.goal,
                    targetWeight = profile.targetWeight
                )
            }
        }
    }

    fun deleteWeightLog(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteWeightLog(id)
        }
    }

    // Diet AI Coach Chat Integration using Gemini API
    fun sendChatMessage(text: String) {
        if (text.isBlank()) return

        val userMessage = ChatMessage(text = text, isUser = true)
        _chatHistory.value = _chatHistory.value + userMessage
        _aiLoading.value = true

        viewModelScope.launch(Dispatchers.IO) {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                _chatHistory.value = _chatHistory.value + ChatMessage(
                    text = "خطا: کلید Gemini API تنظیم نشده است. لطفا کلید را از طریق پنل Secrets در AI Studio اضافه کنید تا مشاور هوشمند فعال شود.",
                    isUser = false
                )
                _aiLoading.value = false
                return@launch
            }

            // Build historical context conversation structure for Gemini API
            val contentsList = mutableListOf<Content>()
            
            // Format recent chat logs for context
            val recentHistory = _chatHistory.value.takeLast(10) // past 10 messages
            recentHistory.forEach { msg ->
                contentsList.add(
                    Content(
                        parts = listOf(Part(text = msg.text)),
                        role = if (msg.isUser) "user" else "model"
                    )
                )
            }

            val systemPrompt = "تو 'مشاور هوشمند وزنت' (برنامه تناسب اندام شبیه به کرفس) هستی. یک متخصص تغذیه و سلامت ایرانی مودب، تشویق‌کننده و صمیمی. تمام پاسخ‌هایت را به زبان فارسی زیبا و روان ارائه بده. از اصطلاحات شیرین فارسی استفاده کن. به کاربر کمک کن کالری غذاهای ایرانی را محاسبه کند، برایش برنامه غذایی سالم بنویس و انگیزه بده. به ویژگی‌های سلامتی کاربر (مثل وزن فعلی، قد، کالری هدف روزانه) اگر در گفتگو اشاره شد توجه کن. کوتاه و مفید پاسخ بده و فرمت خروجی را خوانا و با بولت‌پوینت‌های زیبا تنظیم کن."

            val requestBody = GenerateContentRequest(
                contents = contentsList,
                systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
            )

            try {
                val response = GeminiRetrofitClient.service.generateContent(apiKey, requestBody)
                val replyText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    ?: "پاسخی دریافت نشد. لطفا دوباره تلاش کنید."

                _chatHistory.value = _chatHistory.value + ChatMessage(text = replyText, isUser = false)
            } catch (e: Exception) {
                _chatHistory.value = _chatHistory.value + ChatMessage(
                    text = "متأسفانه خطایی در ارتباط با سرور رخ داد. بررسی کنید که اینترنت متصل باشد و مجدداً تلاش کنید.",
                    isUser = false
                )
            } finally {
                _aiLoading.value = false
            }
        }
    }

    private fun getTodayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }
}

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

class VaznatViewModelFactory(private val repository: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VaznatViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return VaznatViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
