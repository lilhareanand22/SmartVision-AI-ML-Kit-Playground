package android.ai.smartvisionaimlkitplayground.feature.imagelabeling.di

import android.ai.smartvisionaimlkitplayground.feature.imagelabeling.data.repository.ImageLabelingRepositoryImpl
import android.ai.smartvisionaimlkitplayground.feature.imagelabeling.domain.repository.ImageLabelingRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
abstract class ImageLabelingModule {

    @Binds
    @ViewModelScoped
    abstract fun bindImageLabelingRepository(
        impl: ImageLabelingRepositoryImpl
    ): ImageLabelingRepository
}
