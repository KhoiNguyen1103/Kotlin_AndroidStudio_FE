package com.example.saigoneyecareapp.core.di

import com.example.saigoneyecareapp.data.repositoryImpl.BranchesRepositoryImpl
import com.example.saigoneyecareapp.data.repositoryImpl.*
import com.example.saigoneyecareapp.domain.repository.*
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

//Ánh xạ RepositoryImpl ↔ Repository interface.
//Đảm bảo Clean Architecture.

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    //Mỗi lần code yêu cầu BranchesRepository → Hilt đưa BranchesRepositoryImpl.
    @Binds
    @Singleton
    abstract fun bindBranchRepository(
        impl: BranchesRepositoryImpl
    ): BranchesRepository

    @Binds
    @Singleton
    abstract fun bindServiceRepository(
        impl: ServicesRepositoryImpl
    ): ServicesRepository

    @Binds
    @Singleton
    abstract fun bindChatRepository(
        impl: ChatRepositoryImpl
    ): ChatRepository


    @Binds
    @Singleton
    abstract fun bindNewsRepository(
        impl: NewsRepositoryImpl
    ): NewsRepository

    // Thêm UsersRepository
    @Binds
    @Singleton
    abstract fun bindUsersRepository(
        impl: UsersRepositoryImpl
    ): UsersRepository

    @Binds
    @Singleton
    abstract fun bindBookingsRepository(
        impl: BookingsRepositoryImpl
    ): BookingsRepository

    @Binds
    @Singleton
    abstract fun bindFeedbackRepository(
        impl: FeedbackRepositoryImpl
    ): FeedbackRepository

    @Binds
    @Singleton
    abstract fun bindProfileRepository(
        impl: ProfilesRepositoryImpl
    ): ProfilesRepository

    @Binds
    @Singleton
    abstract fun bindContactRepository(
        impl: ContactRepositoryImpl
    ): ContactRepository

    @Binds
    @Singleton
    abstract fun bindBookingHistoryRepository(
        impl: BookingHistoryRepositoryImpl
    ): BookingHistoryRepository

}
