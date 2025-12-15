package com.example.saigoneyecareapp.data.repositoryImpl

import com.example.saigoneyecareapp.domain.model.ChatMessage
import com.example.saigoneyecareapp.domain.model.FAQ
import com.example.saigoneyecareapp.domain.model.MessageType
import com.example.saigoneyecareapp.domain.repository.ChatRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.runBlocking
import java.text.Normalizer
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepositoryImpl @Inject constructor() : ChatRepository {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())

    private val faqList = listOf(
        FAQ(
            id = "1",
            question = "Làm thế nào để đặt lịch khám?",
            answer = "Bạn có thể đặt lịch khám qua: \n1. Ứng dụng Saigon Eye Care\n2. Gọi hotline: 1900 xxxx\n3. Truy cập website: www.saigoneyecare.com\n4. Đến trực tiếp chi nhánh",
            category = "Đặt lịch",
            keywords = listOf("đặt lịch", "booking", "hẹn khám", "appointment")
        ),
        FAQ(
            id = "2",
            question = "Chi nhánh nào gần tôi nhất?",
            answer = "Saigon Eye Care có 5 chi nhánh:\n- Quận 1: 123 Nguyễn Huệ\n- Quận 3: 456 Lê Văn Sỹ\n- Quận 7: 789 Nguyễn Hữu Thọ\n- Bình Thạnh: 321 Xô Viết Nghệ Tĩnh\n- Thủ Đức: 654 Võ Văn Ngân\n\nVui lòng cho biết bạn ở khu vực nào để tôi tư vấn chi nhánh phù hợp.",
            category = "Chi nhánh",
            keywords = listOf("chi nhánh", "địa chỉ", "gần", "branch", "location")
        ),
        FAQ(
            id = "3",
            question = "Giá khám mắt tổng quát là bao nhiêu?",
            answer = "Giá khám mắt tổng quát:\n- Khám cơ bản: 200.000đ\n- Khám tổng quát: 350.000đ\n- Khám chuyên sâu: 500.000đ\n\nCác gói khám bao gồm: đo thị lực, đo nhãn áp, kiểm tra giác mạc, khám đáy mắt.",
            category = "Giá cả",
            keywords = listOf("giá", "phí", "chi phí", "price", "cost", "khám")
        ),
        // ... các FAQ khác
    )

    init {
        // Welcome message
        _messages.value = listOf(
            ChatMessage(
                id = "welcome",
                content = "Xin chào! Tôi là trợ lý ảo của Saigon Eye Care. Tôi có thể giúp gì cho bạn?\n\nBạn có thể hỏi về:\n• Đặt lịch khám\n• Địa chỉ chi nhánh\n• Giá dịch vụ\n• Khuyến mãi\n• Câu hỏi về mắt",
                senderId = "bot",
                senderName = "Bot",
                timestamp = System.currentTimeMillis(),
                isFromUser = false,
                messageType = MessageType.TEXT
            )
        )
    }

    override suspend fun sendMessage(message: ChatMessage): Boolean {
        // Thêm message người dùng
        val currentMessages = _messages.value.toMutableList()
        currentMessages.add(message)

        // Thêm message "Waiting..." tạm thời
        val waitingMessage = ChatMessage(
            id = "waiting_${System.currentTimeMillis()}",
            content = "Đang trả lời...",
            senderId = "bot",
            senderName = "Bot",
            timestamp = System.currentTimeMillis(),
            isFromUser = false,
            messageType = MessageType.TEXT
        )
        currentMessages.add(waitingMessage)
        _messages.value = currentMessages

        // Tạo bot reply
        val botReply = generateBotReply(message.content)

        // Xóa waiting và thêm bot reply
        val updatedMessages = _messages.value.toMutableList()
        updatedMessages.remove(waitingMessage)
        updatedMessages.add(botReply)
        _messages.value = updatedMessages

        return true
    }

    override fun getChatMessages(): Flow<List<ChatMessage>> {
        return _messages.asStateFlow()
    }

    override suspend fun getFAQs(): List<FAQ> {
        delay(200)
        return faqList
    }

    override suspend fun searchFAQ(query: String): List<FAQ> {
        delay(300)
        val normalizedQuery = normalizeText(query)
        return faqList.filter { faq ->
            normalizeText(faq.question).contains(normalizedQuery) ||
                    normalizeText(faq.answer).contains(normalizedQuery) ||
                    faq.keywords.any { normalizeText(it).contains(normalizedQuery) }
        }
    }

    private fun generateBotReply(userMessage: String): ChatMessage {
        val lowerMessage = normalizeText(userMessage)

        // Check FAQ match
        val matchedFaq = faqList.find { faq ->
            faq.keywords.any { keyword -> lowerMessage.contains(normalizeText(keyword)) }
        }

        val replyContent = when {
            matchedFaq != null -> matchedFaq.answer
            lowerMessage.contains("xin chào") || lowerMessage.contains("hello") || lowerMessage.contains("hi") ->
                "Xin chào! Rất vui được hỗ trợ bạn. Bạn cần tư vấn về vấn đề gì?"
            lowerMessage.contains("cảm ơn") || lowerMessage.contains("thank") ->
                "Không có gì! Nếu cần hỗ trợ thêm, đừng ngần ngại liên hệ với chúng tôi nhé!"
            lowerMessage.contains("tạm biệt") || lowerMessage.contains("bye") ->
                "Tạm biệt! Chúc bạn một ngày tốt lành. Hẹn gặp lại bạn!"
            else -> runBlocking { callAIBackend(userMessage) } // Gọi AI backend
        }

        return ChatMessage(
            id = "bot_${System.currentTimeMillis()}",
            content = replyContent,
            senderId = "bot",
            senderName = "Bot",
            timestamp = System.currentTimeMillis(),
            isFromUser = false,
            messageType = MessageType.TEXT
        )
    }

    // Giả lập gọi AI backend
    private suspend fun callAIBackend(question: String): String {
        delay(1000) // giả lập network
        return "Đây là câu trả lời AI cho câu hỏi: \"$question\""
    }

    // Normalize text (bỏ dấu tiếng Việt, chuyển lowercase)
    private fun normalizeText(text: String): String {
        val temp = Normalizer.normalize(text, Normalizer.Form.NFD)
        return Regex("\\p{InCombiningDiacriticalMarks}+").replace(temp, "").lowercase()
    }
}
