package com.example.saigoneyecareapp.feature.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saigoneyecareapp.feature.booking.BookingViewModel
import com.example.saigoneyecareapp.utils.AIMessage
import com.example.saigoneyecareapp.utils.GeminiClient
import com.example.saigoneyecareapp.utils.parseBookingArgs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.Normalizer
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val gemini: GeminiClient
) : ViewModel() {

    private val _messages = MutableStateFlow<List<AIMessage>>(emptyList())
    val messages: StateFlow<List<AIMessage>> = _messages

    // Expose pending booking args when AI suggests creating a booking
    private val _pendingBookingArgs = MutableStateFlow<String?>(null)
    val pendingBookingArgs: StateFlow<String?> = _pendingBookingArgs

    fun sendUserMessage(text: String) {
        if (text.isBlank()) return
        val updated = _messages.value + AIMessage("user", text)
        _messages.value = updated
        processAIResponse(updated)
    }

    private fun processAIResponse(messages: List<AIMessage>) {
        viewModelScope.launch {
            try {
                val response = gemini.sendChat(messages)
                val candidate = response.candidates?.firstOrNull()
                val fn = candidate?.functionCall

                if (fn?.name == "create_booking") {
                    // Store args for UI confirmation
                    _pendingBookingArgs.value = fn.args
                    addAssistant(
                        "💬 Bot nhận yêu cầu đặt lịch: ${fn.args}\n" +
                                "Vui lòng xác nhận hoặc chỉnh sửa thông tin bằng cách nhấn nút 'Xác nhận' để hoàn tất đặt lịch."
                    )
                    return@launch
                }

                val aiText = candidate?.content?.parts?.firstOrNull()?.text
                    ?: "Tôi chưa hiểu ý bạn."
                addAssistant(aiText)
            } catch (e: Exception) {
                addAssistant("❌ Lỗi khi xử lý AI: ${e.message}")
            }
        }
    }

    private fun addAssistant(text: String) {
        val updated = _messages.value + AIMessage("assistant", text)
        _messages.value = updated
    }

    private fun normalize(input: String?): String {
        if (input.isNullOrBlank()) return ""
        val normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
        return normalized.replace("InCombiningDiacriticalMarks".toRegex(), "").lowercase().trim()
    }

    /**
     * Try to automatically confirm and create booking if pending args contain all required fields
     * and we can map service/branch names to IDs. Returns true if booking flow started.
     */
    fun tryAutoConfirm(bookingVM: BookingViewModel): Boolean {
        val args = _pendingBookingArgs.value ?: return false
        // parse quickly using GeminiClient helper
        val bookingData = gemini.parseBookingArgs(args) ?: return false

        // Map tên dịch vụ/chi nhánh → ID with normalized comparison
        val targetService = normalize(bookingData.service)
        val targetBranch = normalize(bookingData.branch)
        val serviceId = bookingVM.services.value.firstOrNull { normalize(it.name) == targetService }?.id
        val branchId = bookingVM.branches.value.firstOrNull { normalize(it.name) == targetBranch }?.id

        val requiredPresent = !bookingData.date.isNullOrBlank() && !bookingData.time.isNullOrBlank() && !bookingData.name.isNullOrBlank() && !bookingData.phone.isNullOrBlank()

        return if (serviceId != null && branchId != null && requiredPresent) {
            // Clear pending and start booking
            _pendingBookingArgs.value = null
            handleBookingFunction(args, bookingVM)
            true
        } else {
            false
        }
    }

    /**
     * Called by the UI when the user confirms the booking suggested by the bot.
     * The UI should observe `pendingBookingArgs` and enable a Confirm button when it's non-null.
     */
    fun confirmBooking(bookingVM: BookingViewModel) {
        val args = _pendingBookingArgs.value ?: return
        // clear pending immediately to avoid duplicate submissions
        _pendingBookingArgs.value = null
        handleBookingFunction(args, bookingVM)
    }

    /**
     * Cancel/dismiss the pending booking suggestion without creating a booking.
     */
    fun cancelPendingBooking() {
        _pendingBookingArgs.value = null
    }

    fun handleBookingFunction(jsonArgs: String, bookingVM: BookingViewModel) {
        viewModelScope.launch {
            val bookingData = gemini.parseBookingArgs(jsonArgs)
            if (bookingData == null) {
                addAssistant("❌ Dữ liệu đặt lịch không hợp lệ. Vui lòng gửi lại.")
                return@launch
            }

            // Map tên dịch vụ/chi nhánh → ID (normalized)
            val targetService = normalize(bookingData.service)
            val targetBranch = normalize(bookingData.branch)
            val serviceId = bookingVM.services.value.firstOrNull { normalize(it.name) == targetService }?.id
            val branchId = bookingVM.branches.value.firstOrNull { normalize(it.name) == targetBranch }?.id
            if (serviceId == null || branchId == null) {
                addAssistant("❌ Dịch vụ hoặc chi nhánh không hợp lệ.")
                return@launch
            }

            // Kiểm tra các trường bắt buộc
            val missingFields = mutableListOf<String>()
            if (bookingData.date.isNullOrBlank()) missingFields.add("ngày")
            if (bookingData.time.isNullOrBlank()) missingFields.add("giờ")
            if (bookingData.name.isNullOrBlank()) missingFields.add("tên khách hàng")
            if (bookingData.phone.isNullOrBlank()) missingFields.add("số điện thoại")

            if (missingFields.isNotEmpty()) {
                addAssistant(
                    "❗ Vui lòng cung cấp thông tin còn thiếu: ${
                        missingFields.joinToString(
                            ", "
                        )
                    }"
                )
                return@launch
            }

            val parts = bookingData.date?.split("/") ?: emptyList()
            val formattedDate = if (parts.size == 3) "%s-%s-%s".format(parts[2], parts[1].padStart(2,'0'), parts[0].padStart(2,'0')) else bookingData.date
            val timeParts = bookingData.time?.split(":") ?: emptyList()
            val formattedTime = if (timeParts.size == 2) "%02d:%02d".format(timeParts[0].toInt(), timeParts[1].toInt()) else bookingData.time


            // Tạo booking
            bookingVM.createBooking(
                serviceId = serviceId,
                branchId = branchId,
                date = formattedDate!!,
                time = formattedTime!!,
                name = bookingData.name!!,
                phone = bookingData.phone!!,
                email = bookingData.email.takeIf { !it.isNullOrBlank() },
                isEmailConfirmed = true // chatbot bỏ qua checkbox
            ) { success, bookingInfo ->
                if (success && bookingInfo != null) {
                    addAssistant("🎉 Đặt lịch thành công!\n• Dịch vụ: ${bookingInfo.serviceName}\n• Chi nhánh: ${bookingInfo.branchName}\n• Thời gian: ${bookingInfo.date} lúc ${bookingInfo.time}\n• Khách hàng: ${bookingInfo.customerName}")
                } else {
                    addAssistant("❌ Đặt lịch thất bại! Vui lòng thử lại.")
                }
            }
        }
    }
}
