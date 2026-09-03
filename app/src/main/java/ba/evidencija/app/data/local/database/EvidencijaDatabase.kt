package ba.evidencija.app.data.local.database


import androidx.room.Database
import androidx.room.RoomDatabase
import ba.evidencija.app.data.local.dao.MonthReportDao
import ba.evidencija.app.data.local.dao.MonthlyWorkerDao
import ba.evidencija.app.data.local.dao.WorkEntryDao
import ba.evidencija.app.data.local.dao.WorkerDao
import ba.evidencija.app.data.local.entity.MonthReportEntity
import ba.evidencija.app.data.local.entity.MonthlyWorkerEntity
import ba.evidencija.app.data.local.entity.WorkEntryEntity
import ba.evidencija.app.data.local.entity.WorkerEntity


@Database(

    entities = [

        WorkerEntity::class,

        MonthReportEntity::class,

        MonthlyWorkerEntity::class,

        WorkEntryEntity::class

    ],

    version = 4,

    exportSchema = false

)
abstract class EvidencijaDatabase : RoomDatabase() {


    abstract fun workerDao(): WorkerDao


    abstract fun monthReportDao(): MonthReportDao


    abstract fun monthlyWorkerDao(): MonthlyWorkerDao


    abstract fun workEntryDao(): WorkEntryDao


}