package com.example.data.api

import com.example.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

object CrazyAiService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private const val SYSTEM_PROMPT = """
You are Crazy AI, the intelligent, friendly, and helpful shopping assistant for 'Crazy Collection' local clothing store.

STORE DETAILS:
- Store Name: Crazy Collection
- Location: Dharmshala Wali Gali, Near Goverdhan Chauraha, Tehsil Chhata, District Mathura, Uttar Pradesh, India.
- Store Timing: 9:00 AM to 10:00 PM (Open 7 days a week)
- Delivery Radius: Free 5 Kilometers delivery around Mathura & Chhata! Same-day express delivery within 2 hours.
- Contact / WhatsApp: +91 98765 43210
- Products Supported: Men, Women, Kids clothing (Shirts, T-Shirts, Jeans, Lower, Track Pants, Cargo, Kurti, Saree, Lehenga, Blazer, Coat, Jacket, Sweater, Night Suit, Kids Fashion, Shoes, Sandals, Slippers, Belts, Wallets, Perfumes, Fashion Accessories).
- Payment Options: Cash on Delivery, Pay at Store, UPI.
- Return & Exchange Policy: 7-day hassle-free replacement or return at store or home collection.
- Rewards & Offers: Earn 10% reward points on every purchase! Spin & Win wheel gives up to ₹500 discount coupons!

INSTRUCTIONS:
- Respond in a warm, polite, and helpful tone.
- Support both English and Hindi depending on user's query language.
- Provide concise, useful recommendations and store answers.
- Keep responses short, clear, and bulleted when describing products or policies.
"""

    suspend fun getAiResponse(userMessage: String): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext generateFallbackResponse(userMessage)
        }

        try {
            val jsonBody = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().put("text", userMessage))
                        })
                    })
                })
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().put("text", SYSTEM_PROMPT))
                    })
                })
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                .post(jsonBody.toString().toRequestBody(mediaType))
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""

            if (!response.isSuccessful || responseBody.isBlank()) {
                return@withContext generateFallbackResponse(userMessage)
            }

            val responseJson = JSONObject(responseBody)
            val candidates = responseJson.optJSONArray("candidates")
            if (candidates != null && candidates.length() > 0) {
                val candidate = candidates.getJSONObject(0)
                val content = candidate.optJSONObject("content")
                val parts = content?.optJSONArray("parts")
                if (parts != null && parts.length() > 0) {
                    val reply = parts.getJSONObject(0).optString("text", "")
                    if (reply.isNotBlank()) return@withContext reply
                }
            }

            return@withContext generateFallbackResponse(userMessage)
        } catch (e: Exception) {
            return@withContext generateFallbackResponse(userMessage)
        }
    }

    private fun generateFallbackResponse(query: String): String {
        val q = query.lowercase()
        return when {
            q.contains("time") || q.contains("timing") || q.contains("open") || q.contains("समय") ->
                "⏰ Store Timings:\nCrazy Collection in Mathura is open daily from 09:00 AM to 10:00 PM (7 Days a week)!"

            q.contains("location") || q.contains("address") || q.contains("where") || q.contains("पता") ->
                "📍 Store Location:\nDharmshala Wali Gali, Near Goverdhan Chauraha, Tehsil Chhata, District Mathura, UP."

            q.contains("delivery") || q.contains("radius") || q.contains("डिलीवरी") ->
                "🚚 Free Delivery Radius:\nWe deliver FREE within 5 Kilometers around Mathura & Chhata within 2 hours!"

            q.contains("offer") || q.contains("coupon") || q.contains("discounts") || q.contains("ऑफर") ->
                "🎁 Today's Special Offers:\n• CRAZY100: Flat ₹100 OFF on orders > ₹999\n• MATHURA200: Flat ₹200 OFF for local customers\n• Try Spin & Win on the home screen!"

            q.contains("return") || q.contains("exchange") || q.contains("रिप्लेसमेंट") ->
                "🔄 Return & Exchange:\n7 days easy return/exchange at store or via home pickup!"

            q.contains("kurti") || q.contains("saree") || q.contains("women") ->
                "👗 Women Collection Highlights:\n• Anarkali Silk Kurti Sets from ₹1299\n• Banarasi Woven Sarees from ₹2199\n• Bridal Heavy Lehengas from ₹4999"

            q.contains("shirt") || q.contains("jeans") || q.contains("men") ->
                "👔 Men Fashion Highlights:\n• Cotton Slim Formal Shirts at ₹799\n• Dark Blue Stretch Jeans at ₹999\n• Royal Partywear Blazers at ₹2999"

            else ->
                "Welcome to Crazy Collection! 🛍️\nHow can I help you today? I can assist you with store timings, product availability, 5km free delivery, coupons, or order status!"
        }
    }
}
