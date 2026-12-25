package com.hamric.wecing.feature.auth

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

fun authFeatureModule() = module {
    single<BackendAuthGateway> { BackendAuthGatewayImpl(repository = get()) }
    viewModel { AuthViewModel(authGateway = get()) }
}
