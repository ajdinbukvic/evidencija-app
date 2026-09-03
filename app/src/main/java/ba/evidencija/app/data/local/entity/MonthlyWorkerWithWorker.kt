package ba.evidencija.app.data.local.entity


import androidx.room.Embedded
import androidx.room.Relation


data class MonthlyWorkerWithWorker(


    @Embedded
    val monthlyWorker: MonthlyWorkerEntity,


    @Relation(

        parentColumn = "workerId",

        entityColumn = "id"

    )
    val worker: WorkerEntity


)