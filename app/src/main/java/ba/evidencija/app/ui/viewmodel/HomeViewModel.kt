package ba.evidencija.app.ui.viewmodel


import androidx.lifecycle.ViewModel
import ba.evidencija.app.data.repository.MonthReportRepository
import ba.evidencija.app.data.repository.WorkEntryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject


@HiltViewModel
class HomeViewModel @Inject constructor(

    private val monthReportRepository: MonthReportRepository,

    private val workEntryRepository: WorkEntryRepository

):ViewModel(){



}