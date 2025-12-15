package com.example.saigoneyecareapp.utils

import com.example.saigoneyecareapp.utils.GeminiClient
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.Serializable

@Serializable
data class BookingRequestData(
    val service: String? = null,
    val branch: String? = null,
    val date: String? = null,
    val time: String? = null,
    val name: String? = null,
    val phone: String? = null,
    val email: String? = null
)

fun GeminiClient.parseBookingArgs(argsJson: String): BookingRequestData? {
    if (argsJson.isBlank()) return null
    return try {
        var elem = Json.parseToJsonElement(argsJson)
        // If it's a primitive string that itself contains JSON, try to parse inner content
        if (elem is JsonPrimitive) {
            val inner = elem.contentOrNull ?: elem.content
            try {
                val maybeObj = Json.parseToJsonElement(inner)
                if (maybeObj is JsonObject) elem = maybeObj
            } catch (_: Exception) {
                // not JSON, proceed with primitive -> treat as invalid
                return null
            }
        }

        if (elem is JsonObject) {
            // flatten to map of key->string
            val map = elem.mapValues { (_, v) ->
                when (v) {
                    is JsonPrimitive -> v.content
                    else -> v.toString()
                }
            }

            fun getFirst(vararg keys: String): String? {
                for (k in keys) {
                    if (map.containsKey(k)) return map[k]
                    val alt = k.replaceFirstChar { it.lowercaseChar() }
                    if (map.containsKey(alt)) return map[alt]
                    val snake = k.replace(Regex("([A-Z])")) { "_${it.value.lowercase()}" }
                    if (map.containsKey(snake)) return map[snake]
                }
                return null
            }

            return BookingRequestData(
                name = getFirst("customerName", "customer_name", "name", "fullName", "full_name"),
                phone = getFirst("phone", "phoneNumber", "phone_number", "mobile", "phone_number"),
                service = getFirst("service", "serviceName", "service_name", "service_id"),
                branch = getFirst("branch", "branchName", "branch_name", "branch_id"),
                date = getFirst("date", "day", "bookingDate", "booking_date"),
                time = getFirst("time", "bookingTime", "booking_time", "hour"),
                email = getFirst("email", "customerEmail", "customer_email")
            )
        } else {
            null
        }
    } catch (e: SerializationException) {
        null
    } catch (e: Exception) {
        null
    }
}
