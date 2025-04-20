package com.example.malvoyantapp.di

import com.example.malvoyantapp.data.repository.NavigationRepository
import com.example.malvoyantapp.data.network.SocketManager
import com.example.malvoyantapp.viewModels.NavigationViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    // Socket Manager as a singleton
    single { SocketManager() }
    
    // Repository
    single { NavigationRepository(get()) }
    
    // ViewModels
    viewModel { NavigationViewModel(get()) }
}