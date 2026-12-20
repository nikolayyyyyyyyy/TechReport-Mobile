package com.example.techreport_mobile.ui.visitations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.techreport_mobile.data.model.Visitation
import com.example.techreport_mobile.data.repository.visitations.VisitationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class VisitationsViewModel @Inject constructor(
    private val visitationRepository: VisitationRepository
): ViewModel() {
    val visitations: Flow<PagingData<Visitation>> = visitationRepository
        .getVisitationsStream()
        .cachedIn(viewModelScope)
}