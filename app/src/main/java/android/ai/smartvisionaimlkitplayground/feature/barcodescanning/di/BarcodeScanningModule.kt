package android.ai.smartvisionaimlkitplayground.feature.barcodescanning.di

import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.data.repository.BarcodeScanningRepositoryImpl
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.repository.BarcodeScanningRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
abstract class BarcodeScanningModule {

    @Binds
    @ViewModelScoped
    abstract fun bindBarcodeScanningRepository(
        impl: BarcodeScanningRepositoryImpl
    ): BarcodeScanningRepository
}
