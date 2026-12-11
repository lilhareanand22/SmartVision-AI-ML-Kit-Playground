package android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.di

import android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.data.repository.SubjectSegmentationRepositoryImpl
import android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.domain.repository.SubjectSegmentationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
abstract class SubjectSegmentationModule {

    @Binds
    @ViewModelScoped
    abstract fun bindSubjectSegmentationRepository(
        impl: SubjectSegmentationRepositoryImpl
    ): SubjectSegmentationRepository
}
