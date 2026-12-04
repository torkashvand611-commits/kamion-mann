package com.example.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ExpenseEntity
import com.example.data.local.FuelLogEntity
import com.example.data.local.IncomeEntity
import com.example.data.local.OdometerHistoryEntity
import com.example.data.local.ServiceRecordEntity
import com.example.data.local.TruckProfileEntity
import com.example.data.repository.TruckRepository
import com.example.domain.ExpenseCategory
import com.example.domain.FuelEntryWithConsumption
import com.example.domain.TruckCalculators
import com.example.util.JalaliCalendar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class FinanceTab(val label: String) {
    OVERVIEW("حساب‌وکتاب کل"),
    SERVICES("هزینه سرویس‌ها")
}

enum class LedgerFilter(val label: String) {
    ALL("همه"),
    INCOME("درآمدها"),
    SALARY("حقوق"),
    FUEL("سوخت"),
    OTHER("سایر")
}

data class CategorySpendItem(
    val category: ExpenseCategory,
    val totalToman: Long,
    val fractionOfMax: Float
)

data class MonthlyFinancePoint(
    val monthLabel: String,
    val incomeToman: Long,
    val expenseToman: Long
)

data class FinanceUiState(
    val selectedTab: FinanceTab = FinanceTab.OVERVIEW,
    val selectedFilter: LedgerFilter = LedgerFilter.ALL,
    val currentOdometerKm: Long = 0L,
    val expenses: List<ExpenseEntity> = emptyList(),
    val serviceExpenses: List<ExpenseEntity> = emptyList(),
    val serviceRecords: List<ServiceRecordEntity> = emptyList(),
    val fuelEntries: List<FuelEntryWithConsumption> = emptyList(),
    val incomes: List<IncomeEntity> = emptyList(),
    val totalIncomeToman: Long = 0L,
    val totalExpenseToman: Long = 0L,
    val netBalanceToman: Long = 0L,
    val salaryExpenseToman: Long = 0L,
    val serviceExpenseToman: Long = 0L,
    val fuelExpenseToman: Long = 0L,
    val otherExpenseToman: Long = 0L,
    val monthExpenseToman: Long = 0L,
    val yearExpenseToman: Long = 0L,
    val monthIncomeToman: Long = 0L,
    val monthNetProfitToman: Long = 0L,
    val avgFuelLitersPer100Km: Double? = null,
    val hasRecentFuelSpike: Boolean = false,
    val costPerKmToman: Long? = null,
    val serviceCostPerKmToman: Long? = null,
    val serviceCategoryBreakdown: List<CategorySpendItem> = emptyList(),
    val monthlyPoints: List<MonthlyFinancePoint> = emptyList()
)

class FinanceViewModel(
    private val repository: TruckRepository
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(FinanceTab.OVERVIEW)
    private val _selectedFilter = MutableStateFlow(LedgerFilter.ALL)

    private val baseFlow = combine(
        repository.observeTruckProfile(),
        repository.observeExpenses(),
        repository.observeFuelLogs(),
        repository.observeIncomes(),
        repository.observeOdometerHistory()
    ) { profile, expenses, fuels, incomes, odoHistory ->
        FinDataTuple(profile, expenses, fuels, incomes, odoHistory)
    }

    val uiState: StateFlow<FinanceUiState> = combine(
        baseFlow,
        repository.observeServiceRecords(),
        _selectedTab,
        _selectedFilter
    ) { data, records, tab, filter ->
        val today = JalaliCalendar.today()
        val totalIncome = data.incomes.sumOf { it.amount }
        val totalExpense = data.expenses.sumOf { it.amount }

        val salaryExpense = data.expenses
            .filter { it.category == ExpenseCategory.SALARY.name }
            .sumOf { it.amount }
        val serviceExpenses = data.expenses.filter { it.category in SERVICE_CATEGORY_NAMES }
        val serviceExpense = serviceExpenses.sumOf { it.amount }
        val fuelExpense = data.expenses
            .filter { it.category == ExpenseCategory.FUEL.name }
            .sumOf { it.amount }
        val otherExpense = data.expenses
            .filter { it.category == ExpenseCategory.OTHER.name }
            .sumOf { it.amount }

        val monthExpense = data.expenses
            .filter { TruckCalculators.isSameJalaliMonth(it.dateMillis, today) }
            .sumOf { it.amount }
        val yearExpense = data.expenses
            .filter { TruckCalculators.isSameJalaliYear(it.dateMillis, today.year) }
            .sumOf { it.amount }
        val monthIncome = data.incomes
            .filter { TruckCalculators.isSameJalaliMonth(it.dateMillis, today) }
            .sumOf { it.amount }

        val (evaluatedFuel, avgFuel) = TruckCalculators.evaluateFuelLogs(data.fuels)
        val hasSpike = evaluatedFuel.firstOrNull()?.isSpike == true

        val costPerKm = computeCostPerKm(data.expenses, data.odoHistory, data.profile)
        val serviceCostPerKm = computeCostPerKm(serviceExpenses, data.odoHistory, data.profile)

        val svcCategorySums = SERVICE_CATEGORIES.map { cat ->
            cat to serviceExpenses.filter { it.category == cat.name }.sumOf { it.amount }
        }.filter { it.second > 0L }.sortedByDescending { it.second }
        val maxSvcCat = (svcCategorySums.maxOfOrNull { it.second } ?: 1L).coerceAtLeast(1L)
        val svcBreakdown = svcCategorySums.map { (cat, sum) ->
            CategorySpendItem(cat, sum, sum.toFloat() / maxSvcCat.toFloat())
        }

        // Last 6 Jalali months income vs expense comparison
        val monthlyPoints = buildLastSixMonthsPoints(today.year, today.month, data.incomes, data.expenses)

        FinanceUiState(
            selectedTab = tab,
            selectedFilter = filter,
            currentOdometerKm = data.profile?.currentOdometerKm ?: 0L,
            expenses = data.expenses,
            serviceExpenses = serviceExpenses,
            serviceRecords = records,
            fuelEntries = evaluatedFuel,
            incomes = data.incomes,
            totalIncomeToman = totalIncome,
            totalExpenseToman = totalExpense,
            netBalanceToman = totalIncome - totalExpense,
            salaryExpenseToman = salaryExpense,
            serviceExpenseToman = serviceExpense,
            fuelExpenseToman = fuelExpense,
            otherExpenseToman = otherExpense,
            monthExpenseToman = monthExpense,
            yearExpenseToman = yearExpense,
            monthIncomeToman = monthIncome,
            monthNetProfitToman = monthIncome - monthExpense,
            avgFuelLitersPer100Km = avgFuel,
            hasRecentFuelSpike = hasSpike,
            costPerKmToman = costPerKm,
            serviceCostPerKmToman = serviceCostPerKm,
            serviceCategoryBreakdown = svcBreakdown,
            monthlyPoints = monthlyPoints
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FinanceUiState()
    )

    fun selectTab(tab: FinanceTab) {
        _selectedTab.value = tab
    }

    fun selectFilter(filter: LedgerFilter) {
        _selectedFilter.value = filter
    }

    fun addExpense(
        title: String,
        category: ExpenseCategory,
        amount: Long,
        dateMillis: Long,
        odometerKm: Long?
    ) {
        viewModelScope.launch {
            repository.addExpense(title, category, amount, dateMillis, odometerKm)
        }
    }

    fun deleteExpense(id: Long) {
        viewModelScope.launch { repository.deleteExpense(id) }
    }

    fun addFuel(liters: Double, amount: Long, odometerKm: Long, dateMillis: Long) {
        viewModelScope.launch {
            repository.addFuelLog(liters, amount, odometerKm, dateMillis, alsoLogExpense = true)
        }
    }

    fun deleteFuel(id: Long) {
        viewModelScope.launch { repository.deleteFuelLog(id) }
    }

    fun addIncome(amount: Long, dateMillis: Long, origin: String, destination: String) {
        viewModelScope.launch {
            repository.addIncome(amount, dateMillis, origin, destination)
        }
    }

    fun deleteIncome(id: Long) {
        viewModelScope.launch { repository.deleteIncome(id) }
    }

    fun deleteServiceRecord(id: Long) {
        viewModelScope.launch { repository.deleteServiceRecord(id) }
    }

    private fun buildLastSixMonthsPoints(
        currentYear: Int,
        currentMonth: Int,
        incomes: List<IncomeEntity>,
        expenses: List<ExpenseEntity>
    ): List<MonthlyFinancePoint> {
        val monthPairs = mutableListOf<Pair<Int, Int>>()
        var y = currentYear
        var m = currentMonth
        repeat(6) {
            monthPairs.add(y to m)
            if (m == 1) {
                y -= 1
                m = 12
            } else {
                m -= 1
            }
        }
        return monthPairs.reversed().map { (yr, mo) ->
            val monthInc = incomes.filter {
                val j = JalaliCalendar.fromMillis(it.dateMillis)
                j.year == yr && j.month == mo
            }.sumOf { it.amount }
            val monthExp = expenses.filter {
                val j = JalaliCalendar.fromMillis(it.dateMillis)
                j.year == yr && j.month == mo
            }.sumOf { it.amount }
            MonthlyFinancePoint(
                monthLabel = JalaliCalendar.monthName(mo),
                incomeToman = monthInc,
                expenseToman = monthExp
            )
        }
    }

    private fun computeCostPerKm(
        expenses: List<ExpenseEntity>,
        history: List<OdometerHistoryEntity>,
        profile: TruckProfileEntity?
    ): Long? {
        if (expenses.isEmpty()) return null
        val totalExpenses = expenses.sumOf { it.amount }
        val minOdo = history.minOfOrNull { it.odometerKm } ?: profile?.currentOdometerKm ?: return null
        val maxOdo = maxOf(history.maxOfOrNull { it.odometerKm } ?: 0L, profile?.currentOdometerKm ?: 0L)
        val span = maxOdo - minOdo
        if (span < 100L) return null
        return totalExpenses / span
    }

    private data class FinDataTuple(
        val profile: TruckProfileEntity?,
        val expenses: List<ExpenseEntity>,
        val fuels: List<FuelLogEntity>,
        val incomes: List<IncomeEntity>,
        val odoHistory: List<OdometerHistoryEntity>
    )

    companion object {
        val SERVICE_CATEGORIES = listOf(
            ExpenseCategory.PARTS,
            ExpenseCategory.LABOR,
            ExpenseCategory.SERVICE,
            ExpenseCategory.REPAIR,
            ExpenseCategory.OIL_FILTER,
            ExpenseCategory.TIRES
        )
        private val SERVICE_CATEGORY_NAMES = SERVICE_CATEGORIES.map { it.name }.toSet()

        fun factory(repository: TruckRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return FinanceViewModel(repository) as T
                }
            }
    }
}
