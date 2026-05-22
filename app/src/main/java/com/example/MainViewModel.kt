package com.example

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.HealthDatabase
import com.example.data.HealthRecord
import com.example.network.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.time.LocalDate

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = HealthDatabase.getDatabase(application).healthRecordDao()

    val records: StateFlow<List<HealthRecord>> = dao.getAllRecords()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isAnalyzingFood = MutableStateFlow(false)
    val isAnalyzingFood = _isAnalyzingFood.asStateFlow()

    fun analyzeFoodImage(uri: Uri, onResult: (String, Int) -> Unit, onError: () -> Unit) {
        viewModelScope.launch {
            _isAnalyzingFood.value = true
            val (name, calories) = callGeminiApi(uri)
            if (name != null) {
                onResult(name, calories)
            } else {
                onError()
            }
            _isAnalyzingFood.value = false
        }
    }

    private suspend fun callGeminiApi(uri: Uri): Pair<String?, Int> = withContext(Dispatchers.IO) {
        try {
            val app = getApplication<Application>()
            val bitmap = BitmapFactory.decodeStream(app.contentResolver.openInputStream(uri))
                ?: return@withContext Pair(null, 0)
            
            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
            val base64Data = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)

            val prompt = "Определи что за еда на фото и оцени калорийность порции. Ответь строго в формате: Название|Калории. Без лишних слов. Например: Зефир|150 или Гречка|350."
            
            val requestBody = GenerateContentRequest(
                contents = listOf(Content(
                    parts = listOf(
                        Part(text = prompt),
                        Part(inlineData = InlineData(mimeType = "image/jpeg", data = base64Data))
                    )
                ))
            )
            
            val apiKey = BuildConfig.GEMINI_API_KEY
            val response = RetrofitClient.service.generateContent(apiKey, requestBody)
            
            val text = response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
            val parts = text.split("|")
            if (parts.size >= 2) {
                Pair(parts[0].trim(), parts[1].trim().filter { it.isDigit() }.toIntOrNull() ?: 0)
            } else {
                Pair(null, 0)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Pair(null, 0)
        }
    }

    fun saveRecordFull(
        date: String,
        steps: String,
        calories: String,
        sleep: String,
        heartRate: String,
        weight: String,
        mealMorning: String,
        mealAfternoon: String,
        mealEvening: String,
        notes: String,
        photoUri: String? = null
    ) {
        viewModelScope.launch {
            val s = steps.toIntOrNull() ?: 0
            val c = calories.toIntOrNull() ?: 0
            val sl = sleep.toFloatOrNull() ?: 0f
            val hr = heartRate.toIntOrNull() ?: 0
            val w = weight.toFloatOrNull() ?: 0f
            
            // if record exists, update
            val existing = dao.getRecordByDate(date)
            val newRecord = existing?.copy(
                steps = s,
                calories = c,
                sleep = sl,
                heartRate = hr,
                weight = w,
                mealMorning = mealMorning,
                mealAfternoon = mealAfternoon,
                mealEvening = mealEvening,
                notes = notes,
                photoUri = photoUri ?: existing.photoUri
            ) ?: HealthRecord(date, s, c, sl, hr, photoUri, w, mealMorning, mealAfternoon, mealEvening, notes)

            dao.insertRecord(newRecord)
        }
    }

    fun addCaloriesFromFood(date: String, foodCals: Int, photoUri: String?) {
        viewModelScope.launch {
            val existing = dao.getRecordByDate(date)
            if (existing != null) {
                dao.insertRecord(existing.copy(calories = existing.calories + foodCals, photoUri = photoUri ?: existing.photoUri))
            } else {
                dao.insertRecord(HealthRecord(date = date, calories = foodCals, photoUri = photoUri))
            }
        }
    }

    fun deleteRecord(record: HealthRecord) {
        viewModelScope.launch {
            dao.deleteRecord(record)
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            dao.deleteAll()
        }
    }
}
