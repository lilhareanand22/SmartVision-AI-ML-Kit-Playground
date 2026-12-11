package android.ai.smartvisionaimlkitplayground.feature.facemesh.di

import android.ai.smartvisionaimlkitplayground.feature.facemesh.data.repository.FaceMeshRepositoryImpl
import android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.repository.FaceMeshRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
abstract class FaceMeshModule {

    @Binds
    @ViewModelScoped
    abstract fun bindFaceMeshRepository(
        impl: FaceMeshRepositoryImpl
    ): FaceMeshRepository
}
