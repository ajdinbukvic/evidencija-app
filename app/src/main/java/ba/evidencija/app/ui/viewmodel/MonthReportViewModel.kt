package ba.evidencija.app.ui.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ba.evidencija.app.data.local.entity.MonthReportEntity
import ba.evidencija.app.data.repository.MonthReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject



@HiltViewModel
class MonthReportViewModel @Inject constructor(

    private val repository: MonthReportRepository

) : ViewModel() {



    val reports = repository
        .getAllReports()
        .stateIn(

            viewModelScope,

            SharingStarted.WhileSubscribed(5000),

            emptyList()

        )





    fun createReport(
        year:Int,
        month:Int,
        onCreated:(Long)->Unit
    ){

        viewModelScope.launch {


            val report = MonthReportEntity(

                year = year,

                month = month

            )


            val id = repository.insertReport(
                report
            )


            onCreated(id)


        }

    }



    suspend fun getReport(
        year:Int,
        month:Int
    ):MonthReportEntity? {


        return repository.getReport(

            year,

            month

        )


    }

    suspend fun getReportForMonth(
        year:Int,
        month:Int
    ) = repository.getReport(
        year,
        month
    )

    suspend fun createReportAndGetId(
        year:Int,
        month:Int
    ):Long {


        val report = MonthReportEntity(

            year = year,

            month = month

        )


        return repository.insertReport(report)


    }

}