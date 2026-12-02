package io.github.naqoyqatsi.ohanyan.parent.ui.child

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import io.github.naqoyqatsi.ohanyan.parent.SchoolApp
import io.github.naqoyqatsi.ohanyan.parent.data.Cached
import io.github.naqoyqatsi.ohanyan.parent.data.model.Child
import io.github.naqoyqatsi.ohanyan.parent.data.model.ScheduleGrid
import io.github.naqoyqatsi.ohanyan.parent.data.model.TaskDto
import io.github.naqoyqatsi.ohanyan.parent.ui.AppError
import io.github.naqoyqatsi.ohanyan.parent.ui.UiState
import io.github.naqoyqatsi.ohanyan.parent.ui.toAppError
import java.time.LocalDate
import java.time.YearMonth

class ChildViewModel(app: Application, handle: SavedStateHandle) : AndroidViewModel(app) {
    private val repo = (app as SchoolApp).repository
    private val childId: String = checkNotNull(handle["childId"])

    val child: StateFlow<Child?> = repo.child(childId).stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        repo.children.value.find { it.id == childId },
    )

    val today: LocalDate = LocalDate.now()

    // Schedule: one weekly grid; the selected weekday is 1 (Mon) .. 5 (Fri).
    private val _schedule = MutableStateFlow<UiState<ScheduleGrid>>(UiState.Loading)
    val schedule = _schedule.asStateFlow()
    private val _scheduleRefreshing = MutableStateFlow(false)
    val scheduleRefreshing = _scheduleRefreshing.asStateFlow()
    private val _scheduleDay = MutableStateFlow(today.dayOfWeek.value.let { if (it > 5) 1 else it })
    val scheduleDay = _scheduleDay.asStateFlow()
    private var scheduleJob: Job? = null

    // Homework: the API serves a month at a time, so months are kept here and
    // filtered down to the selected date.
    private val _date = MutableStateFlow(today)
    val date = _date.asStateFlow()
    private val _homework = MutableStateFlow<UiState<List<TaskDto>>>(UiState.Loading)
    val homework = _homework.asStateFlow()
    private val _homeworkRefreshing = MutableStateFlow(false)
    val homeworkRefreshing = _homeworkRefreshing.asStateFlow()
    private val months = mutableMapOf<YearMonth, UiState.Success<List<TaskDto>>>()
    private var homeworkJob: Job? = null

    init {
        loadSchedule()
        loadHomework()
        // An edit that switches the child to another portal account makes everything shown stale.
        viewModelScope.launch {
            child.mapNotNull { it?.userName?.lowercase() }.distinctUntilChanged().drop(1).collect {
                loadSchedule()
                months.clear()
                loadHomework()
            }
        }
    }

    fun selectScheduleDay(day: Int) {
        _scheduleDay.value = day
    }

    /**
     * Shows the cached schedule at once (unless [refresh]), then fetches a fresh
     * one; the refresh indicator runs while cached data is on screen.
     */
    fun loadSchedule(refresh: Boolean = false) {
        scheduleJob?.cancel()
        scheduleJob = viewModelScope.launch {
            try {
                if (!refresh) {
                    _schedule.value = repo.cachedSchedule(childId)?.let { UiState.Success(it.data) } ?: UiState.Loading
                }
                _scheduleRefreshing.value = refresh || _schedule.value is UiState.Success
                _schedule.value = UiState.Success(repo.schedule(childId))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _schedule.value = fallback(e) { repo.cachedSchedule(childId) }
            } finally {
                // A cancelled load leaves the indicator to the load that replaced it.
                if (isActive) _scheduleRefreshing.value = false
            }
        }
    }

    fun selectDate(date: LocalDate) {
        if (date == _date.value) return
        _date.value = date
        loadHomework()
    }

    /**
     * A month already fetched this session is shown from memory. Otherwise the
     * cached copy is shown while a fresh one is fetched.
     */
    fun loadHomework(refresh: Boolean = false) {
        val month = YearMonth.from(_date.value)
        homeworkJob?.cancel()
        if (refresh) months.clear()
        val known = months[month]
        if (known != null && known.offlineSince == null) {
            _homework.value = known.onSelectedDate()
            return
        }
        homeworkJob = viewModelScope.launch {
            try {
                if (!refresh) {
                    val shown = known ?: repo.cachedTasks(childId, month)?.let { UiState.Success(it.data) }
                    _homework.value = shown?.copy(offlineSince = null)?.onSelectedDate() ?: UiState.Loading
                }
                _homeworkRefreshing.value = refresh || _homework.value is UiState.Success
                val fresh = UiState.Success(repo.tasks(childId, month))
                months[month] = fresh
                if (YearMonth.from(_date.value) == month) _homework.value = fresh.onSelectedDate()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val state = fallback(e) { repo.cachedTasks(childId, month) }
                if (state is UiState.Success) months[month] = state
                if (YearMonth.from(_date.value) == month) {
                    _homework.value = if (state is UiState.Success) state.onSelectedDate() else state
                }
            } finally {
                // A cancelled load leaves the indicator to the load that replaced it.
                if (isActive) _homeworkRefreshing.value = false
            }
        }
    }

    /**
     * After a failed fetch: the cached copy marked as offline when the network
     * or server is at fault, otherwise the error itself.
     */
    private suspend fun <T> fallback(e: Exception, cached: suspend () -> Cached<T>?): UiState<T> {
        val error = e.toAppError()
        if (error is AppError.NoNetwork || error is AppError.Server) {
            cached()?.let { return UiState.Success(it.data, offlineSince = it.savedAt) }
        }
        return UiState.Error(error)
    }

    private fun UiState.Success<List<TaskDto>>.onSelectedDate(): UiState.Success<List<TaskDto>> {
        val key = _date.value.toString()
        return copy(data = data.filter { it.date.take(10) == key })
    }

    fun remove(onDone: () -> Unit) {
        viewModelScope.launch {
            repo.removeChild(childId)
            onDone()
        }
    }
}
