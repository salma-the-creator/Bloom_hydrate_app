package com.example.bloom.fragments

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.example.bloom.R
import com.example.bloom.data.local.database.DatabaseModule
import com.example.bloom.presentation.viewmodel.StatsViewModel
import com.example.bloom.presentation.viewmodel.ViewModelFactory
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.ValueFormatter
import java.util.Calendar

class StatsFragment : Fragment() {

    private lateinit var weeklyChart: BarChart
    private lateinit var averageIntakeText: TextView
    private lateinit var progressText: TextView
    private lateinit var bestDayText: TextView
    private lateinit var periodThisWeek: TextView
    private lateinit var periodThisMonth: TextView
    
    // Monthly progress views
    private lateinit var month1Container: LinearLayout
    private lateinit var month1Label: TextView
    private lateinit var progressMonth1: ProgressBar
    private lateinit var month1Percentage: TextView
    
    private lateinit var month2Container: LinearLayout
    private lateinit var month2Label: TextView
    private lateinit var progressMonth2: ProgressBar
    private lateinit var month2Percentage: TextView
    
    private lateinit var month3Container: LinearLayout
    private lateinit var month3Label: TextView
    private lateinit var progressMonth3: ProgressBar
    private lateinit var month3Percentage: TextView

    private val viewModel: StatsViewModel by viewModels {
        ViewModelFactory(DatabaseModule.getDatabase(requireContext()))
    }

    private val weekLabels = listOf("Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_stats, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initializeViews(view)
        setupClickListeners()
        observeViewModel()
    }

    private fun initializeViews(view: View) {
        weeklyChart = view.findViewById(R.id.weekly_chart)
        averageIntakeText = view.findViewById(R.id.average_intake_text)
        progressText = view.findViewById(R.id.progress_text)
        bestDayText = view.findViewById(R.id.best_day_text)
        periodThisWeek = view.findViewById(R.id.period_this_week)
        periodThisMonth = view.findViewById(R.id.period_this_month)
        
        // Monthly progress views
        month1Container = view.findViewById(R.id.month1_progress_container)
        month1Label = view.findViewById(R.id.month1_label)
        progressMonth1 = view.findViewById(R.id.progress_month1)
        month1Percentage = view.findViewById(R.id.month1_percentage)
        
        month2Container = view.findViewById(R.id.month2_progress_container)
        month2Label = view.findViewById(R.id.month2_label)
        progressMonth2 = view.findViewById(R.id.progress_month2)
        month2Percentage = view.findViewById(R.id.month2_percentage)
        
        month3Container = view.findViewById(R.id.month3_progress_container)
        month3Label = view.findViewById(R.id.month3_label)
        progressMonth3 = view.findViewById(R.id.progress_month3)
        month3Percentage = view.findViewById(R.id.month3_percentage)

        Log.d(TAG, "Views initialized successfully")
    }

    private fun setupClickListeners() {
        periodThisWeek.setOnClickListener {
            viewModel.selectWeek()
        }

        periodThisMonth.setOnClickListener {
            viewModel.selectMonth()
        }
    }

    private fun observeViewModel() {
        viewModel.isWeekSelected.observe(viewLifecycleOwner, Observer { isWeek ->
            updatePeriodSelector(isWeek)
        })

        viewModel.weeklyData.observe(viewLifecycleOwner, Observer { data ->
            setupChart(data)
        })

        viewModel.averageIntake.observe(viewLifecycleOwner, Observer { average ->
            averageIntakeText.text = "${average.toInt()}ml"
        })

        viewModel.progress.observe(viewLifecycleOwner, Observer { progress ->
            // Mise à jour automatique du progress
            if (progress > 0) {
                progressText.text = "+${progress.toInt()}%"
            } else if (progress < 0) {
                progressText.text = "${progress.toInt()}%"
            } else {
                progressText.text = "0%"
            }
        })

        viewModel.bestDay.observe(viewLifecycleOwner, Observer { bestDay ->
            if (bestDay != null && bestDay.second > 0) {
                bestDayText.text = "${bestDay.first} - ${bestDay.second}ml"
            } else {
                // Si pas de données, afficher un message par défaut
                bestDayText.text = getString(R.string.no_data_available)
            }
        })

        viewModel.monthlyProgress.observe(viewLifecycleOwner, Observer { progressMap ->
            progressMap?.let {
                updateMonthlyProgress(it)
            }
        })

        viewModel.error.observe(viewLifecycleOwner, Observer { error ->
            error?.let {
                Log.d(TAG, "Message: $it")
            }
        })
    }
    
    private fun updateMonthlyProgress(progressMap: Map<String, Int>) {
        // Map month names to their order (0-11)
        val monthOrder = mapOf(
            "Jan" to 0, "Feb" to 1, "Mar" to 2, "Apr" to 3,
            "May" to 4, "Jun" to 5, "Jul" to 6, "Aug" to 7,
            "Sep" to 8, "Oct" to 9, "Nov" to 10, "Dec" to 11
        )
        
        // Sort months chronologically
        val months = progressMap.keys.sortedBy { monthOrder[it] ?: 12 }.takeLast(3)
        
        // Update month 1 (oldest of the 3)
        if (months.isNotEmpty()) {
            val month1 = months[0]
            month1Label.text = month1
            val progress1 = progressMap[month1] ?: 0
            progressMonth1.progress = progress1
            month1Percentage.text = "$progress1%"
            month1Container.visibility = View.VISIBLE
        } else {
            month1Container.visibility = View.GONE
        }
        
        // Update month 2 (middle)
        if (months.size >= 2) {
            val month2 = months[1]
            month2Label.text = month2
            val progress2 = progressMap[month2] ?: 0
            progressMonth2.progress = progress2
            month2Percentage.text = "$progress2%"
            month2Container.visibility = View.VISIBLE
        } else {
            month2Container.visibility = View.GONE
        }
        
        // Update month 3 (most recent)
        if (months.size >= 3) {
            val month3 = months[2]
            month3Label.text = month3
            val progress3 = progressMap[month3] ?: 0
            progressMonth3.progress = progress3
            month3Percentage.text = "$progress3%"
            month3Container.visibility = View.VISIBLE
        } else {
            month3Container.visibility = View.GONE
        }
    }

    private fun updatePeriodSelector(isWeekSelected: Boolean) {
        if (isWeekSelected) {
            periodThisWeek.setTextColor(Color.parseColor("#4A90E2"))
            periodThisWeek.setTypeface(null, android.graphics.Typeface.BOLD)
            
            periodThisMonth.setTextColor(Color.parseColor("#FFFFFF"))
            periodThisMonth.setTypeface(null, android.graphics.Typeface.NORMAL)
        } else {
            periodThisWeek.setTextColor(Color.parseColor("#FFFFFF"))
            periodThisWeek.setTypeface(null, android.graphics.Typeface.NORMAL)
            
            periodThisMonth.setTextColor(Color.parseColor("#4A90E2"))
            periodThisMonth.setTypeface(null, android.graphics.Typeface.BOLD)
        }
    }

    private fun setupChart(dailyTotals: List<com.example.bloom.data.local.dao.DailyTotal>) {
        val entries = ArrayList<BarEntry>()
        val labels = mutableListOf<String>()
        
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        
        for (i in 0..6) {
            val dayTimestamp = calendar.timeInMillis
            val dayTotal = dailyTotals.find { it.date == dayTimestamp }?.total ?: 0
            
            entries.add(BarEntry(i.toFloat(), dayTotal.toFloat()))
            labels.add(weekLabels[i])
            
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        val dataSet = BarDataSet(entries, "").apply {
            color = Color.WHITE
            valueTextColor = Color.WHITE
            valueTextSize = 10f
            setDrawValues(true)
            
            valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return "${value.toInt()}ml"
                }
            }
        }

        val barData = BarData(dataSet).apply {
            barWidth = 0.5f
        }

        weeklyChart.apply {
            data = barData
            description.isEnabled = false
            legend.isEnabled = false
            setTouchEnabled(true)
            setScaleEnabled(false)
            isDragEnabled = false
            setPinchZoom(false)
            setDrawGridBackground(false)
            setDrawBorders(false)

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                textColor = Color.WHITE
                textSize = 12f
                setDrawGridLines(false)
                setDrawAxisLine(false)
                granularity = 1f
                labelRotationAngle = 0f
                
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String {
                        val index = value.toInt()
                        return if (index >= 0 && index < labels.size) {
                            labels[index]
                        } else {
                            ""
                        }
                    }
                }
            }

            axisLeft.apply {
                textColor = Color.WHITE
                textSize = 12f
                setDrawGridLines(true)
                gridColor = Color.parseColor("#30FFFFFF")
                setDrawAxisLine(false)
                axisMinimum = 0f
                val maxValue = entries.maxOfOrNull { it.y } ?: 0f
                axisMaximum = if (maxValue > 0) {
                    (maxValue * 1.2f).coerceAtLeast(2400f)
                } else {
                    2400f
                }
                granularity = 600f
                labelCount = 5
                
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String {
                        return value.toInt().toString()
                    }
                }
            }

            axisRight.isEnabled = false
            animateY(1000)
            invalidate()
        }
    }

    companion object {
        private const val TAG = "StatsFragment"
    }
}

