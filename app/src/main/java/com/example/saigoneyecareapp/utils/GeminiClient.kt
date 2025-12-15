package com.example.saigoneyecareapp.utils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.Locale
import java.util.concurrent.TimeUnit

class GeminiClient(
    private val apiKey: String = System.getenv("GEMINI_API_KEY") ?: "AIzaSyBKJZH7o29Jt6tSnyRDC-Jycjnvx_97nPw"
) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }
    private val geminiModel = "gemini-2.5-flash"
    private val geminiUrl = "https://generativelanguage.googleapis.com/v1beta/models"

    // ===== Dữ liệu cứng =====
    private val servicesData = listOf(
        mapOf(
            "id" to "018391f1-8f08-4d2f-b60e-d5a6df2e5e87",
            "name" to "Phẫu thuật LASIK",
            "price" to "20.000.000 - 35.000.000 VNĐ",
            "duration" to "25-45 phút"
        ),
        mapOf(
            "id" to "2275de32-cfaf-44cd-938e-230f7518c556",
            "name" to "Khám mắt tổng quát",
            "price" to "200.000 - 500.000 VNĐ",
            "duration" to "30-45 phút"
        ),
        mapOf(
            "id" to "4639c452-856b-4d16-b50f-ade8bccbed27",
            "name" to "Điều trị khô mắt",
            "price" to "150.000 - 400.000 VNĐ",
            "duration" to "15-30 phút"
        )
    )

    private val branchesData = listOf(
        mapOf(
            "id" to "526443af-941a-45b9-8dae-84c00d7087bf",
            "name" to "Sài Gòn EyeCare Quận 7",
            "address" to "45 Nguyễn Thị Thập, Quận 7, TP.HCM",
            "phone" to "028 9876 5432",
            "working_hours" to "Thứ 2 - Chủ nhật: 8:00 - 18:00"
        ),
        mapOf(
            "id" to "8202fb14-5c19-4b23-9276-a88491e12e7b",
            "name" to "Sài Gòn EyeCare Quận 1",
            "address" to "123 Nguyễn Huệ, Quận 1, TP.HCM",
            "phone" to "028 1234 5678",
            "working_hours" to "Thứ 2 - Thứ 7: 8:00 - 20:00, Chủ nhật: 9:00 - 17:00"
        )
    )

    // ===== Gửi chat và function calling =====
    suspend fun sendChat(messages: List<AIMessage>): GeminiAIResponse {
        return withContext(Dispatchers.IO) {
            val prompt = buildPrompt(messages)
            val requestJson = json.encodeToString(
                GeminiRequest.serializer(),
                GeminiRequest(contents = listOf(Content(parts = listOf(Part(prompt)))))
            )

            val body = requestJson.toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url("$geminiUrl/$geminiModel:generateContent?key=$apiKey")
                .post(body)
                .build()

            val response = client.newCall(request).execute()
            val text = response.body?.string() ?: ""
            json.decodeFromString(GeminiAIResponse.serializer(), text)
        }
    }

    // ===== Tạo prompt từ messages =====
    private fun buildPrompt(messages: List<AIMessage>): String {
        val systemPrompt = """
            Bạn là trợ lý ảo của ứng dụng SaiGonEyeCare.
            
            Dữ liệu dịch vụ:
            ${servicesData.joinToString("\n") { "- ${it["name"]}, giá: ${it["price"]}, thời gian: ${it["duration"]}" }}
            
            Dữ liệu chi nhánh:
            ${branchesData.joinToString("\n") { "- ${it["name"]}, địa chỉ: ${it["address"]}, điện thoại: ${it["phone"]}, giờ làm việc: ${it["working_hours"]}" }}
            
            Quy tắc trả lời:
            1. Khi người dùng hỏi về dịch vụ, trả lời gọn: tên, giá, thời gian.
            2. Khi người dùng hỏi về chi nhánh, trả lời gọn: tên, địa chỉ, số điện thoại, giờ làm việc.
            3. Khi người dùng muốn đặt lịch:
               - Nếu thiếu thông tin: tên khách hàng, số điện thoại, dịch vụ, chi nhánh, ngày, giờ → yêu cầu bổ sung.
               - Nếu đầy đủ thông tin → trả về JSON functionCall: {"name":"create_booking","args":{...}}.
            4. Chỉ trả lời văn bản thuần, KHÔNG dùng Markdown.
        """.trimIndent()

        val conversation = messages.joinToString("\n") { "${it.role}: ${it.content}" }
        return "$systemPrompt\n$conversation\nAssistant:"
    }

    // ===== Helper: phân tích function call args để tạo booking =====
    /**
     * Đại diện dữ liệu booking đã phân tích được. Các field đều nullable để hỗ trợ kiểm tra thiếu.
     */
    @Serializable
    data class BookingArgs(
        val customerName: String? = null,
        val phone: String? = null,
        val serviceId: String? = null,
        val serviceName: String? = null,
        val branchId: String? = null,
        val branchName: String? = null,
        val date: String? = null, // yyyy-MM-dd hoặc dạng tự do
        val time: String? = null, // HH:mm hoặc dạng tự do
        val note: String? = null
    )

    data class BookingParseResult(
        val booking: BookingArgs? = null,
        val missingFields: List<String> = emptyList()
    )

    /**
     * Lấy function call đầu tiên (nếu có) từ response
     */
    fun extractFunctionCall(response: GeminiAIResponse): FunctionCall? {
        val candidates = response.candidates ?: return null
        for (c in candidates) {
            if (c.functionCall != null) return c.functionCall
        }
        return null
    }

    /**
     * Phân tích args JSON (chuỗi) từ functionCall và trả về BookingParseResult.
     * Hỗ trợ nhiều tên trường phổ biến (snake_case, camelCase, name, full_name...).
     */
    fun parseBookingFromResponse(response: GeminiAIResponse): BookingParseResult {
        val fn = extractFunctionCall(response) ?: return BookingParseResult(null, emptyList())
        val rawArgs = fn.args ?: return BookingParseResult(null, emptyList())
        val trimmed = rawArgs.trim()
        if (trimmed.isEmpty()) return BookingParseResult(null, emptyList())

        // Thử decode linh hoạt: đầu tiên cố parse thành map
        val map: Map<String, String> = try {
            json.decodeFromString(trimmed)
        } catch (e: Exception) {
            // Nếu decode Map<String,String> thất bại, thử parse JSON object thủ công
            try {
                val elem = json.parseToJsonElement(trimmed)
                if (elem is JsonObject) {
                    elem.mapValues { (_, v) ->
                        when (v) {
                            is JsonPrimitive -> v.content
                            else -> v.toString()
                        }
                    }
                } else emptyMap()
            } catch (e2: Exception) {
                emptyMap()
            }
        }

        // Helper tìm giá trị theo nhiều tên khóa
        fun getFirst(vararg keys: String): String? {
            for (k in keys) {
                val low = k
                if (map.containsKey(k)) return map[k]
                if (map.containsKey(low)) return map[low]
                // thử các biến thể khác
                val alt = k.replaceFirstChar { it.lowercaseChar() }
                if (map.containsKey(alt)) return map[alt]
                val snake = k.replace(Regex("([A-Z])")) { "_${it.value.lowercase()}" }
                if (map.containsKey(snake)) return map[snake]
            }
            return null
        }

        val booking = BookingArgs(
            customerName = getFirst("customerName", "customer_name", "name", "fullName", "full_name"),
            phone = getFirst("phone", "phoneNumber", "phone_number", "mobile", "phone_number"),
            serviceId = getFirst("serviceId", "service_id", "serviceId"),
            serviceName = getFirst("serviceName", "service_name", "service"),
            branchId = getFirst("branchId", "branch_id", "branchId"),
            branchName = getFirst("branchName", "branch_name", "branch"),
            date = getFirst("date", "day", "bookingDate", "booking_date"),
            time = getFirst("time", "bookingTime", "booking_time", "hour"),
            note = getFirst("note", "notes", "message")
        )

        val missing = mutableListOf<String>()
        if (booking.customerName.isNullOrBlank()) missing.add("customerName")
        if (booking.phone.isNullOrBlank()) missing.add("phone")
        if (booking.serviceId.isNullOrBlank() && booking.serviceName.isNullOrBlank()) missing.add("service")
        if (booking.branchId.isNullOrBlank() && booking.branchName.isNullOrBlank()) missing.add("branch")
        if (booking.date.isNullOrBlank()) missing.add("date")
        if (booking.time.isNullOrBlank()) missing.add("time")

        return BookingParseResult(booking = booking, missingFields = missing)
    }

    // ===== Helpers to resolve names to ids and prepare booking for save =====

    @Serializable
    data class BookingEntity(
        val customerName: String,
        val phone: String,
        val serviceId: String,
        val serviceName: String,
        val branchId: String,
        val branchName: String,
        val date: String,
        val time: String,
        val note: String? = null
    )

    // cố gắng tìm service id/name từ dữ liệu cứng
    private fun resolveService(serviceId: String?, serviceName: String?): Pair<String?, String?> {
        if (!serviceId.isNullOrBlank()) {
            // tìm theo id
            val found = servicesData.find { it["id"] == serviceId }
            if (found != null) return Pair(found["id"], found["name"])
        }
        if (!serviceName.isNullOrBlank()) {
            val low = serviceName.lowercase(Locale.getDefault())
            val found = servicesData.find { (it["name"] ?: "").lowercase(Locale.getDefault()).contains(low) }
            if (found != null) return Pair(found["id"], found["name"])
        }
        return Pair(null, null)
    }

    // cố gắng tìm branch id/name từ dữ liệu cứng
    private fun resolveBranch(branchId: String?, branchName: String?): Pair<String?, String?> {
        if (!branchId.isNullOrBlank()) {
            val found = branchesData.find { it["id"] == branchId }
            if (found != null) return Pair(found["id"], found["name"])
        }
        if (!branchName.isNullOrBlank()) {
            val low = branchName.lowercase(Locale.getDefault())
            val found = branchesData.find { (it["name"] ?: "").lowercase(Locale.getDefault()).contains(low) }
            if (found != null) return Pair(found["id"], found["name"])
        }
        return Pair(null, null)
    }

    /**
     * Chuẩn bị BookingEntity để lưu vào DB: parse response -> resolve service/branch -> trả về entity hoặc danh sách missing fields.
     * Trả về Pair(BookingEntity?, List<String>)
     * - Nếu bookingEntity != null => có thể lưu
     * - Nếu bookingEntity == null => missingFields chứa các trường cần yêu cầu user bổ sung
     */
    fun prepareBookingForSave(response: GeminiAIResponse): Pair<BookingEntity?, List<String>> {
        val parsed = parseBookingFromResponse(response)
        val booking = parsed.booking ?: return Pair(null, listOf("no_function_call"))

        val (srvId, srvName) = resolveService(booking.serviceId, booking.serviceName)
        val (brId, brName) = resolveBranch(booking.branchId, booking.branchName)

        val missing = mutableListOf<String>()
        if (booking.customerName.isNullOrBlank()) missing.add("customerName")
        if (booking.phone.isNullOrBlank()) missing.add("phone")
        if (srvId.isNullOrBlank() && booking.serviceName.isNullOrBlank()) missing.add("service")
        if (brId.isNullOrBlank() && booking.branchName.isNullOrBlank()) missing.add("branch")
        if (booking.date.isNullOrBlank()) missing.add("date")
        if (booking.time.isNullOrBlank()) missing.add("time")

        if (missing.isNotEmpty()) return Pair(null, missing)

        val entity = BookingEntity(
            customerName = booking.customerName!!.trim(),
            phone = booking.phone!!.trim(),
            serviceId = srvId ?: booking.serviceId!!,
            serviceName = srvName ?: booking.serviceName!!,
            branchId = brId ?: booking.branchId!!,
            branchName = brName ?: booking.branchName!!,
            date = booking.date!!,
            time = booking.time!!,
            note = booking.note
        )

        return Pair(entity, emptyList())
    }

}

// ===== DTOs =====
@Serializable
data class AIMessage(val role: String, val content: String)

@Serializable
data class GeminiRequest(val contents: List<Content>)

@Serializable
data class Content(val parts: List<Part>)

@Serializable
data class Part(val text: String)

@Serializable
data class GeminiAIResponse(val candidates: List<Candidate>? = null)

@Serializable
data class Candidate(val content: Content? = null, val functionCall: FunctionCall? = null)

@Serializable
data class FunctionCall(val name: String? = null, val args: String? = null)
