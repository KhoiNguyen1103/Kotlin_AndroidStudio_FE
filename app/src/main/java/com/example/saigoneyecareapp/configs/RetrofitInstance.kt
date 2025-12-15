package com.example.saigoneyecareapp.configs

import com.example.saigoneyecareapp.core.network.BranchesApi
import com.example.saigoneyecareapp.core.network.ServicesApi
import com.example.saigoneyecareapp.core.network.FeedbacksApi
import com.example.saigoneyecareapp.core.network.ProfileApi
import com.example.saigoneyecareapp.core.network.NewsApi
import com.example.saigoneyecareapp.core.network.UsersApi
import com.example.saigoneyecareapp.core.network.ContactsApi
import com.example.saigoneyecareapp.core.network.BookingHistoryApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

//Nơi cấu hình Retrofit.
//Retrofit dùng để gọi API (HTTP request) đến server Ktor.
object RetrofitInstance {
    private val client = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
        .build()

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            //10.0.2.2 là địa chỉ để Android truy cập localhost của PC.
            .baseUrl("http://10.0.2.2:8080/")  // localhost trên Android Emulator
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
//    Mỗi API tương ứng với một nhóm endpoint backend.
    val branchApi: BranchesApi by lazy {
        retrofit.create(BranchesApi::class.java)
    }

    val serviceApi: ServicesApi by lazy {
        retrofit.create(ServicesApi::class.java)
    }

    val userApi: UsersApi by lazy {
        retrofit.create(UsersApi::class.java)
    }

    val feedbacksApi: FeedbacksApi by lazy {
        retrofit.create(FeedbacksApi::class.java)
    }

    val profileApi: ProfileApi by lazy {
        retrofit.create(ProfileApi::class.java)
    }

    val newsApi: NewsApi by lazy{
        retrofit.create(NewsApi::class.java)
    }
    val contactsApi: ContactsApi by lazy{
        retrofit.create(ContactsApi::class.java)
    }

    val bookingHistoryApi: BookingHistoryApi by lazy{
        retrofit.create(BookingHistoryApi::class.java)
    }
}
