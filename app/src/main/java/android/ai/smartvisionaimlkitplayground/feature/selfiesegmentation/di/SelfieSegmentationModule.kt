package android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.di

import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.data.repository.SelfieSegmentationRepositoryImpl
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.repository.SelfieSegmentationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
abstract class SelfieSegmentationModule {

    @Binds
    @ViewModelScoped
    abstract fun bindSelfieSegmentationRepository(
        impl: SelfieSegmentationRepositoryImpl
    ): SelfieSegmentationRepository
}
