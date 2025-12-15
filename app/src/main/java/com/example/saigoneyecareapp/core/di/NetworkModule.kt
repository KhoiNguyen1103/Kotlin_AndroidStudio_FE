package com.example.saigoneyecareapp.core.di

import com.example.saigoneyecareapp.core.network.*
import com.example.saigoneyecareapp.configs.RetrofitInstance
import com.example.saigoneyecareapp.utils.GeminiClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit = RetrofitInstance.retrofit

    @Provides
    @Singleton
    fun provideBranchesApi(retrofit: Retrofit): BranchesApi =
        retrofit.create(BranchesApi::class.java)

    @Provides
    @Singleton
    fun provideServicesApi(retrofit: Retrofit): ServicesApi =
        retrofit.create(ServicesApi::class.java)

    @Provides
    @Singleton
    fun provideUsersApi(retrofit: Retrofit): UsersApi =
        retrofit.create(UsersApi::class.java)

    @Provides
    @Singleton
    fun provideBookingsApi(retrofit: Retrofit): BookingsApi =
        retrofit.create(BookingsApi::class.java)

    @Provides
    @Singleton
    fun provideFeedbackApi(retrofit: Retrofit): FeedbacksApi =
        retrofit.create(FeedbacksApi::class.java)

    @Provides
    @Singleton
    fun provideProfileApi(retrofit: Retrofit): ProfileApi =
        retrofit.create(ProfileApi::class.java)

    @Provides
    @Singleton
    fun provideNewsApi(retrofit: Retrofit): NewsApi =
        retrofit.create(NewsApi::class.java)

    @Provides
    @Singleton
    fun provideContactsApi(retrofit: Retrofit): ContactsApi =
        retrofit.create(ContactsApi::class.java)

    @Provides
    @Singleton
    fun provideBookingHistoryApi(retrofit: Retrofit): BookingHistoryApi =
        retrofit.create(BookingHistoryApi::class.java)

    @Provides
    @Singleton
    fun provideGeminiClient(): GeminiClient = GeminiClient()
}
