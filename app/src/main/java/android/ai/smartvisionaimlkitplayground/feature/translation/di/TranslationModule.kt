package android.ai.smartvisionaimlkitplayground.feature.translation.di

import android.ai.smartvisionaimlkitplayground.feature.translation.data.repository.TranslationRepositoryImpl
import android.ai.smartvisionaimlkitplayground.feature.translation.domain.repository.TranslationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
abstract class TranslationModule {

    @Binds
    @ViewModelScoped
    abstract fun bindTranslationRepository(
        impl: TranslationRepositoryImpl
    ): TranslationRepository
}
