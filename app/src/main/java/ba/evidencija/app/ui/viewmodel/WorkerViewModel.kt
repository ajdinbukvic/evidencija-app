package ba.evidencija.app.ui.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ba.evidencija.app.data.local.entity.WorkerEntity
import ba.evidencija.app.data.repository.WorkerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject



@HiltViewModel
class WorkerViewModel @Inject constructor(

    private val repository: WorkerRepository

) : ViewModel() {



    val workers = repository
        .getAllWorkers()
        .stateIn(

            viewModelScope,

            SharingStarted.WhileSubscribed(5000),

            emptyList()

        )



    val activeWorkers = repository
        .getActiveWorkers()
        .stateIn(

            viewModelScope,

            SharingStarted.WhileSubscribed(5000),

            emptyList()

        )





    fun addWorker(
        worker: WorkerEntity
    ){

        viewModelScope.launch {

            repository.insertWorker(worker)

        }

    }




    fun updateWorker(
        worker: WorkerEntity
    ){

        viewModelScope.launch {

            repository.updateWorker(worker)

        }

    }





    fun setWorkerActivity(
        id:Long,
        active:Boolean
    ){

        viewModelScope.launch {

            repository.updateActivity(
                id,
                active
            )

        }

    }





    fun deleteWorker(
        id:Long
    ){

        viewModelScope.launch {

            repository.deleteWorker(id)

        }

    }


}