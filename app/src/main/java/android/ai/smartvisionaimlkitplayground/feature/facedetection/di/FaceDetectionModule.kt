package android.ai.smartvisionaimlkitplayground.feature.facedetection.di

import android.ai.smartvisionaimlkitplayground.feature.facedetection.data.repository.FaceDetectionRepositoryImpl
import android.ai.smartvisionaimlkitplayground.feature.facedetection.domain.repository.FaceDetectionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
abstract class FaceDetectionModule {

    @Binds
    @ViewModelScoped
    abstract fun bindFaceDetectionRepository(
        impl: FaceDetectionRepositoryImpl
    ): FaceDetectionRepository
}
