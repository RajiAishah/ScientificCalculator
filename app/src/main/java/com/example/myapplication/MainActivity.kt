package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.*

class MainActivity : AppCompatActivity() {

    private lateinit var tvDisplay: TextView
    private var currentInput = ""
    private var operand1: Double? = null
    private var activeOperator: String? = null
    private var isNewOperatorInput = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvDisplay = findViewById(R.id.tvDisplay)

        // Set up number buttons
        val numberIds = listOf(R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnDot)
        for (id in numberIds) {
            findViewById<Button>(id).setOnClickListener {
                val buttonText = (it as Button).text.toString()
                appendNumber(buttonText)
            }
        }

        // Set up basic operation buttons
        findViewById<Button>(R.id.btnAdd).setOnClickListener { setOperator("+") }
        findViewById<Button>(R.id.btnSub).setOnClickListener { setOperator("-") }
        findViewById<Button>(R.id.btnMul).setOnClickListener { setOperator("*") }
        findViewById<Button>(R.id.btnDiv).setOnClickListener { setOperator("/") }
        findViewById<Button>(R.id.btnPow).setOnClickListener { setOperator("^") }

        // Scientific Operations (Runs immediately on current value)
        findViewById<Button>(R.id.btnSin).setOnClickListener { applyScientificOp { sin(Math.toRadians(it)) } }
        findViewById<Button>(R.id.btnCos).setOnClickListener { applyScientificOp { cos(Math.toRadians(it)) } }
        findViewById<Button>(R.id.btnTan).setOnClickListener { applyScientificOp { tan(Math.toRadians(it)) } }
        findViewById<Button>(R.id.btnRoot).setOnClickListener { applyScientificOp { if (it >= 0) sqrt(it) else Double.NaN } }
        findViewById<Button>(R.id.btnLog).setOnClickListener { applyScientificOp { if (it > 0) log10(it) else Double.NaN } }

        // Equal and Clear
        findViewById<Button>(R.id.btnEqual).setOnClickListener { calculateFinalResult() }
        findViewById<Button>(R.id.btnClear).setOnClickListener { clearCalculator() }
    }

    private fun appendNumber(value: String) {
        if (isNewOperatorInput) {
            currentInput = ""
            isNewOperatorInput = false
        }
        if (value == "." && currentInput.contains(".")) return // prevent duplicate dots
        currentInput += value
        tvDisplay.text = currentInput
    }

    private fun setOperator(operator: String) {
        operand1 = currentInput.toDoubleOrNull()
        if (operand1 != null) {
            activeOperator = operator
            isNewOperatorInput = true
        }
    }

    private fun applyScientificOp(operation: (Double) -> Double) {
        val value = currentInput.toDoubleOrNull()
        if (value != null) {
            val res = operation(value)
            currentInput = if (res.isNaN()) "Error" else res.toString()
            tvDisplay.text = currentInput
            isNewOperatorInput = true
        }
    }

    private fun calculateFinalResult() {
        val operand2 = currentInput.toDoubleOrNull()
        if (operand1 != null && operand2 != null && activeOperator != null) {
            val finalRes = when (activeOperator) {
                "+" -> operand1!! + operand2
                "-" -> operand1!! - operand2
                "*" -> operand1!! * operand2
                "/" -> if (operand2 != 0.0) operand1!! / operand2 else Double.NaN
                "^" -> operand1!!.pow(operand2)
                else -> 0.0
            }
            currentInput = if (finalRes.isNaN()) "Error" else finalRes.toString()
            tvDisplay.text = currentInput
            activeOperator = null
            operand1 = null
            isNewOperatorInput = true
        }
    }

    private fun clearCalculator() {
        currentInput = ""
        operand1 = null
        activeOperator = null
        isNewOperatorInput = false
        tvDisplay.text = "0"
    }

}