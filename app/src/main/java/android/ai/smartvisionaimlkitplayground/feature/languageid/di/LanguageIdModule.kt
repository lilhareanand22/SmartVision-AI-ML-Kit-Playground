package android.ai.smartvisionaimlkitplayground.feature.languageid.di

import android.ai.smartvisionaimlkitplayground.feature.languageid.data.repository.LanguageIdRepositoryImpl
import android.ai.smartvisionaimlkitplayground.feature.languageid.domain.repository.LanguageIdRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
abstract class LanguageIdModule {

    @Binds
    @ViewModelScoped
    abstract fun bindLanguageIdRepository(
        impl: LanguageIdRepositoryImpl
    ): LanguageIdRepository
}
