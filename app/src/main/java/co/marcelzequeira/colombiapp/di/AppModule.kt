package co.marcelzequeira.colombiapp.di

import androidx.room.Room
import co.marcelzequeira.colombiapp.data.local.AppDatabase
import co.marcelzequeira.colombiapp.data.repository.AuthRepository
import co.marcelzequeira.colombiapp.data.repository.PlaceRepository
import co.marcelzequeira.colombiapp.ui.viewmodel.AuthViewModel
import co.marcelzequeira.colombiapp.ui.viewmodel.PlacesViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single { Firebase.auth }
    single { Firebase.firestore }

    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "colombiapp_db"
        ).build()
    }
    single { get<AppDatabase>().placeDao() }

    singleOf(::AuthRepository)
    singleOf(::PlaceRepository)

    viewModelOf(::AuthViewModel)
    viewModelOf(::PlacesViewModel)
}
