package ba.evidencija.app.ui.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ba.evidencija.app.data.local.entity.WorkEntryEntity
import ba.evidencija.app.data.repository.WorkEntryRepository
import ba.evidencija.app.util.parseWorkValue
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import javax.inject.Inject



@HiltViewModel
class WorkEntryViewModel @Inject constructor(

    private val repository: WorkEntryRepository

) : ViewModel() {


    private val refreshTrigger =
        MutableStateFlow(0)

    val refresh =
        refreshTrigger.asStateFlow()

    val entries = repository
        .getAllEntries()
        .stateIn(

            viewModelScope,

            SharingStarted.WhileSubscribed(5000),

            emptyList()

        )






    fun getEntriesByMonth(
        month:String
    ) = repository.getEntriesByMonth(month)






    fun addEntry(
        entry:WorkEntryEntity
    ){

        viewModelScope.launch {

            repository.insert(entry)

        }

    }






    fun updateEntry(
        entry:WorkEntryEntity
    ){

        viewModelScope.launch {

            repository.update(entry)

        }

    }






    fun deleteEntry(
        entry:WorkEntryEntity
    ){

        viewModelScope.launch {

            repository.delete(entry)

        }

    }






    fun deleteAll(){

        viewModelScope.launch {

            repository.deleteAll()

        }

    }






    suspend fun getEntryByDate(
        date:String
    ):WorkEntryEntity? {


        return repository.getEntryByDate(date)


    }

    fun addEntries(
        entries: List<WorkEntryEntity>
    ){

        viewModelScope.launch {

            repository.insertAll(entries)

        }

    }

    fun getEntriesForWorker(
        monthlyWorkerId: Long
    ): Flow<List<WorkEntryEntity>> =
        refreshTrigger.flatMapLatest {

            repository.getEntriesForWorker(
                monthlyWorkerId
            )

        }

    suspend fun getEntry(
        monthlyWorkerId:Long,
        date:String
    ):WorkEntryEntity? {


        return repository.getEntry(
            monthlyWorkerId,
            date
        )

    }

    fun getEntriesForWorkers(
        ids: List<Long>
    ): Flow<List<WorkEntryEntity>> =
        refreshTrigger.flatMapLatest {

            repository.getEntriesForWorkers(ids)

        }

    fun fillAllWorkers(
        date:String,
        value:String
    ){
        viewModelScope.launch {

            val result =
                parseWorkValue(value)


            val entries =
                repository
                    .getEntriesForDate(date)


            entries.forEach { entry ->

                repository.update(

                    entry.copy(

                        value = value,

                        type = result.type,

                        hours = result.hours

                    )

                )

            }

            refreshTrigger.value++

        }
    }

}