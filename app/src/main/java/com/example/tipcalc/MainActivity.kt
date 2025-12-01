package com.example.tipcalc

import android.animation.ArgbEvaluator
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.EditText
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button
private const val TAG = "MainActivity"
private const val INITIAL_TIP_PERCENT = 15
class MainActivity : AppCompatActivity() {
    //declare UI elements as lateinit for onCreate
    private lateinit var baseAmountEditText: EditText
    private lateinit var tipSeekBar: SeekBar
    private lateinit var tipPercentTextView: TextView
    private lateinit var tipAmountTextView: TextView
    private lateinit var totalAmountTextView: TextView
    private lateinit var tipDescriptionTextView: TextView

    private val bestTipColor by lazy {
        ContextCompat.getColor(this, R.color.color_worst_tip)
    }

    private val worstTipColor by lazy {
        ContextCompat.getColor(this, R.color.color_best_tip)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        initViews()
        setupInitialState()
        setupListeners()
    }
    private fun initViews() {
        baseAmountEditText = findViewById(R.id.tBaseAmount)
        tipSeekBar = findViewById(R.id.seekBartip)
        tipPercentTextView = findViewById(R.id.tPercentageLabel)
        tipAmountTextView = findViewById(R.id.tTipAmount)
        totalAmountTextView = findViewById(R.id.tTotalAmount)
        tipDescriptionTextView = findViewById(R.id.tTipDescription)
    }
    private fun setupInitialState() {
        tipSeekBar.progress = INITIAL_TIP_PERCENT
        tipPercentTextView.text = formatPercent(INITIAL_TIP_PERCENT)
        updateTipDescription(INITIAL_TIP_PERCENT)
        computeTipAndTotal()
    }
    private fun setupListeners() {
        tipSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(
                seekBar: SeekBar?,
                progress: Int,
                fromUser: Boolean
            ) {
                Log.i(TAG, "onProgressChanged: $progress")
                tipPercentTextView.text = formatPercent(progress)
                updateTipDescription(progress)
                computeTipAndTotal()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        baseAmountEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {
            }
            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
            }
            override fun afterTextChanged(s: Editable?) {
                Log.i(TAG, "afterTextChanged: $s")  //log text changes
                computeTipAndTotal()    //recalculate tip& total from base input
            }
        })
    }

    private fun formatPercent(percent: Int): String = "$percent%"

    private fun updateTipDescription(tipPercent: Int) {
        val tipDescription = when (tipPercent) {
            in 0..9 -> "Poor"
            in 10..14 -> "Acceptable"
            in 15..19 -> "Good"
            in 20..24 -> "Great"
            else -> "Awesome!"
        }
        tipDescriptionTextView.text = tipDescription

        val ratio = tipPercent.toFloat() / tipSeekBar.max
        val color = ArgbEvaluator().evaluate(
            ratio,
            worstTipColor,   // 0% for worst
            bestTipColor     // 100% for best
        ) as Int
        tipDescriptionTextView.setTextColor(color)
    }
    private fun computeTipAndTotal() {
        val baseText = baseAmountEditText.text.toString()
        if (baseText.isBlank()) {
            tipAmountTextView.text = ""
            totalAmountTextView.text = ""
            return
        }

        val baseAmount = baseText.toDoubleOrNull()
        if (baseAmount == null) {
            tipAmountTextView.text = ""
            totalAmountTextView.text = ""
            return
        }
        val tipPercent = tipSeekBar.progress    //get tip percent from seek bar
        val tipAmount = baseAmount * tipPercent / 100.0
        val totalAmount = baseAmount + tipAmount    //caclculate the total bill
        tipAmountTextView.text = "%.2f".format(tipAmount)
        totalAmountTextView.text = "%.2f".format(totalAmount)
        val clearButton: Button = findViewById(R.id.clearButton)

        clearButton.setOnClickListener {
            baseAmountEditText.text.clear() //clear base amount input
            tipAmountTextView.text= ""      //clear tip from display
            totalAmountTextView.text = ""   //clear total amount display
            tipSeekBar.progress = 0         //reset seekbar to 0
            tipPercentTextView.text = "0%"
            updateTipDescription(0)
        }
    }
}
