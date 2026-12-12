package id.my.kylix.watchnow.di

import id.my.kylix.watchnow.ui.detail.DetailViewModel
import id.my.kylix.watchnow.ui.home.HomeViewModel
import id.my.kylix.watchnow.ui.movies.MoviesViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val viewModelModule = module {
    viewModelOf(::HomeViewModel)
    viewModelOf(::MoviesViewModel)
    viewModelOf(::DetailViewModel)
}
