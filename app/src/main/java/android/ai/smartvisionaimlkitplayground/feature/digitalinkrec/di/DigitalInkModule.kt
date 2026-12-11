package android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.di

import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.data.repository.DigitalInkRepositoryImpl
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.domain.repository.DigitalInkRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
abstract class DigitalInkModule {

    @Binds
    @ViewModelScoped
    abstract fun bindDigitalInkRepository(
        impl: DigitalInkRepositoryImpl
    ): DigitalInkRepository
}
