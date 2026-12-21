package com.example.techreport_mobile.di

import com.example.techreport_mobile.data.repository.auth.AuthRepository
import com.example.techreport_mobile.data.repository.auth.AuthRepositoryImpl
import com.example.techreport_mobile.data.repository.city.CityRepository
import com.example.techreport_mobile.data.repository.city.CityRepositoryImpl
import com.example.techreport_mobile.data.repository.condition.ConditionRepository
import com.example.techreport_mobile.data.repository.condition.ConditionRepositoryImpl
import com.example.techreport_mobile.data.repository.place.PlaceRepository
import com.example.techreport_mobile.data.repository.place.PlaceRepositoryImpl
import com.example.techreport_mobile.data.repository.visitations.VisitationRepository
import com.example.techreport_mobile.data.repository.visitations.VisitationRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindVisitationRepository(impl: VisitationRepositoryImpl): VisitationRepository

    @Binds
    @Singleton
    abstract fun bindConditionRepository(impl: ConditionRepositoryImpl): ConditionRepository

    @Binds
    @Singleton
    abstract fun bindPlaceRepository(impl: PlaceRepositoryImpl): PlaceRepository

    @Binds
    @Singleton
    abstract fun bindCityRepository(impl: CityRepositoryImpl): CityRepository
}
