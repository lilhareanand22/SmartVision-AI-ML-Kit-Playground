package android.ai.smartvisionaimlkitplayground.feature.entityextraction.di

import android.ai.smartvisionaimlkitplayground.feature.entityextraction.data.repository.EntityExtractionRepositoryImpl
import android.ai.smartvisionaimlkitplayground.feature.entityextraction.domain.repository.EntityExtractionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
abstract class EntityExtractionModule {

    @Binds
    @ViewModelScoped
    abstract fun bindEntityExtractionRepository(
        impl: EntityExtractionRepositoryImpl
    ): EntityExtractionRepository
}
