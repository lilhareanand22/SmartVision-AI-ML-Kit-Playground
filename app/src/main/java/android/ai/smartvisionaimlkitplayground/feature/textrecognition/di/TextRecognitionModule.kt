package android.ai.smartvisionaimlkitplayground.feature.textrecognition.di

import android.ai.smartvisionaimlkitplayground.feature.textrecognition.data.repository.TextRecognitionRepositoryImpl
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.domain.repository.TextRecognitionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
abstract class TextRecognitionModule {

    @Binds
    @ViewModelScoped
    abstract fun bindTextRecognitionRepository(
        impl: TextRecognitionRepositoryImpl
    ): TextRecognitionRepository
}
