package android.ai.smartvisionaimlkitplayground.feature.objectdetection.di

import android.ai.smartvisionaimlkitplayground.feature.objectdetection.data.repository.ObjectDetectionRepositoryImpl
import android.ai.smartvisionaimlkitplayground.feature.objectdetection.domain.repository.ObjectDetectionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
abstract class ObjectDetectionModule {

    @Binds
    @ViewModelScoped
    abstract fun bindObjectDetectionRepository(
        impl: ObjectDetectionRepositoryImpl
    ): ObjectDetectionRepository
}
