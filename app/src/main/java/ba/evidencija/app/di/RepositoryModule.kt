package ba.evidencija.app.di


import ba.evidencija.app.data.local.dao.WorkerDao
import ba.evidencija.app.data.repository.WorkerRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import ba.evidencija.app.data.local.dao.*
import ba.evidencija.app.data.repository.*


@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {



    @Provides
    @Singleton
    fun provideWorkerRepository(
        dao: WorkerDao
    ): WorkerRepository {


        return WorkerRepository(
            dao
        )

    }



    @Provides
    @Singleton
    fun provideWorkEntryRepository(
        dao: WorkEntryDao
    ): WorkEntryRepository {


        return WorkEntryRepository(
            dao
        )

    }




    @Provides
    @Singleton
    fun provideMonthReportRepository(
        dao: MonthReportDao
    ): MonthReportRepository {


        return MonthReportRepository(
            dao
        )

    }





    @Provides
    @Singleton
    fun provideMonthlyWorkerRepository(
        dao: MonthlyWorkerDao
    ): MonthlyWorkerRepository {


        return MonthlyWorkerRepository(
            dao
        )

    }


}