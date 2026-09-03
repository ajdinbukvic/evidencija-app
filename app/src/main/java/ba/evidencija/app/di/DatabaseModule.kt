package ba.evidencija.app.di


import android.content.Context
import androidx.room.Room
import ba.evidencija.app.data.local.dao.MonthReportDao
import ba.evidencija.app.data.local.dao.MonthlyWorkerDao
import ba.evidencija.app.data.local.dao.WorkEntryDao
import ba.evidencija.app.data.local.database.EvidencijaDatabase
import ba.evidencija.app.data.local.dao.WorkerDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {



    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): EvidencijaDatabase {


        return Room.databaseBuilder(

            context,

            EvidencijaDatabase::class.java,

            "evidencija_database"

        )
            .fallbackToDestructiveMigration()
            .build()

    }



    @Provides
    fun provideWorkerDao(
        database:EvidencijaDatabase
    ):WorkerDao{

        return database.workerDao()

    }

    @Provides
    fun provideWorkEntryDao(
        database: EvidencijaDatabase
    ): WorkEntryDao {

        return database.workEntryDao()

    }


    @Provides
    fun provideMonthReportDao(
        database: EvidencijaDatabase
    ): MonthReportDao {

        return database.monthReportDao()

    }


    @Provides
    fun provideMonthlyWorkerDao(
        database: EvidencijaDatabase
    ): MonthlyWorkerDao {

        return database.monthlyWorkerDao()

    }

}