package android.ai.smartvisionaimlkitplayground.feature.posedetection.di

import android.ai.smartvisionaimlkitplayground.feature.posedetection.data.repository.PoseDetectionRepositoryImpl
import android.ai.smartvisionaimlkitplayground.feature.posedetection.domain.repository.PoseDetectionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
abstract class PoseDetectionModule {

    @Binds
    @ViewModelScoped
    abstract fun bindPoseDetectionRepository(
        impl: PoseDetectionRepositoryImpl
    ): PoseDetectionRepository
}
