package android.ai.smartvisionaimlkitplayground.feature.smartreply.di

import android.ai.smartvisionaimlkitplayground.feature.smartreply.data.repository.SmartReplyRepositoryImpl
import android.ai.smartvisionaimlkitplayground.feature.smartreply.domain.repository.SmartReplyRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
abstract class SmartReplyModule {

    @Binds
    @ViewModelScoped
    abstract fun bindSmartReplyRepository(
        impl: SmartReplyRepositoryImpl
    ): SmartReplyRepository
}
