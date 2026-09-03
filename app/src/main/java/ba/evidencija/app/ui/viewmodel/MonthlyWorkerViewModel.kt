package ba.evidencija.app.ui.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ba.evidencija.app.data.local.entity.MonthlyWorkerEntity
import ba.evidencija.app.data.repository.MonthlyWorkerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject



@HiltViewModel
class MonthlyWorkerViewModel @Inject constructor(

    private val repository: MonthlyWorkerRepository

) : ViewModel() {



    fun getWorkersForMonth(
        reportId:Long
    ) = repository.getWorkersForMonth(reportId)





    fun addWorkerToMonth(
        worker:MonthlyWorkerEntity
    ){

        viewModelScope.launch {


            repository.insert(
                worker
            )


        }

    }





    fun addWorkersToMonth(
        workers:List<MonthlyWorkerEntity>,
        onInserted:(List<Long>)->Unit
    ){

        viewModelScope.launch {


            val ids =
                repository.insertAll(
                    workers
                )


            onInserted(ids)


        }

    }

    fun getWorkersForMonthWithNames(
        reportId:Long
    )= repository.getWorkersForMonthWithNames(reportId)

    fun getWorkersForReport(
        reportId:Long
    )=
        repository.getWorkersForReport(
            reportId
        )

    fun deleteMonthlyWorker(
        monthlyWorker: MonthlyWorkerEntity
    ) {
        viewModelScope.launch {
            repository.deleteMonthlyWorker(monthlyWorker)
        }
    }


}