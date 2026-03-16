package com.example.calculatorapp

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView

class MainActivity : AppCompatActivity() {

    private lateinit var tvDisplay: TextView
    private lateinit var tvExpression: TextView

    private var currentInput: StringBuilder = StringBuilder()
    private var firstOperand: Double? = null
    private var pendingOperator: String? = null
    private var isResultDisplayed: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvDisplay    = findViewById(R.id.tvDisplay)
        tvExpression = findViewById(R.id.tvExpression)

        // ── Number buttons ──
        val numberMap = mapOf(
            R.id.btn0 to "0", R.id.btn1 to "1", R.id.btn2 to "2",
            R.id.btn3 to "3", R.id.btn4 to "4", R.id.btn5 to "5",
            R.id.btn6 to "6", R.id.btn7 to "7", R.id.btn8 to "8",
            R.id.btn9 to "9"
        )
        for ((id, value) in numberMap) {
            findViewById<Button>(id).setOnClickListener { onNumberClicked(value) }
        }

        // ── Operator buttons ──
        val operatorMap = mapOf(
            R.id.btnAdd      to "+",
            R.id.btnSubtract to "−",
            R.id.btnMultiply to "×",
            R.id.btnDivide   to "÷"
        )
        for ((id, op) in operatorMap) {
            findViewById<Button>(id).setOnClickListener { onOperatorClicked(op) }
        }

        // ── Action buttons ──
        findViewById<Button>(R.id.btnEquals).setOnClickListener     { onEqualsClicked() }
        findViewById<Button>(R.id.btnClear).setOnClickListener      { onClearClicked() }
        findViewById<Button>(R.id.btnDot).setOnClickListener        { onDotClicked() }
        findViewById<Button>(R.id.btnToggleSign).setOnClickListener { onToggleSign() }
        findViewById<Button>(R.id.btnPercent).setOnClickListener    { onPercent() }
    }

    // ── Input handling ────────────────────────────────────────────────

    private fun onNumberClicked(value: String) {
        if (isResultDisplayed) {
            currentInput.clear()
            isResultDisplayed = false
        }
        if (currentInput.toString() == "0") currentInput.clear()
        currentInput.append(value)
        tvDisplay.text = currentInput.toString()
    }

    private fun onDotClicked() {
        if (isResultDisplayed) { currentInput.clear(); isResultDisplayed = false }
        if (!currentInput.contains(".")) {
            if (currentInput.isEmpty()) currentInput.append("0")
            currentInput.append(".")
        }
        tvDisplay.text = currentInput.toString()
    }

    // ── Operators ─────────────────────────────────────────────────────

    private fun onOperatorClicked(operator: String) {
        if (currentInput.isNotEmpty() && firstOperand != null && !isResultDisplayed) {
            // Chain: evaluate pending operation first
            val result = calculate(firstOperand!!, currentInput.toString().toDouble(), pendingOperator!!)
            if (result == null) { showError(); return }
            firstOperand = result
            tvDisplay.text = formatResult(result)
            currentInput.clear()
        } else if (currentInput.isNotEmpty()) {
            firstOperand = currentInput.toString().toDoubleOrNull()
            currentInput.clear()
        }
        pendingOperator  = operator
        isResultDisplayed = false
        tvExpression.text = "${formatResult(firstOperand ?: 0.0)} $operator"
    }

    private fun onEqualsClicked() {
        if (firstOperand == null || pendingOperator == null || currentInput.isEmpty()) return

        val second = currentInput.toString().toDoubleOrNull() ?: return
        tvExpression.text = "${formatResult(firstOperand!!)} $pendingOperator ${formatResult(second)} ="

        val result = calculate(firstOperand!!, second, pendingOperator!!)
        if (result == null) {
            showError()
        } else {
            tvDisplay.text    = formatResult(result)
            currentInput.clear()
            currentInput.append(formatResult(result))
            firstOperand      = null
            pendingOperator   = null
            isResultDisplayed = true
        }
    }

    // ── Arithmetic ────────────────────────────────────────────────────

    private fun calculate(a: Double, b: Double, operator: String): Double? {
        return when (operator) {
            "+"  -> a + b
            "−"  -> a - b
            "×"  -> a * b
            "÷"  -> if (b == 0.0) null else a / b
            else -> null
        }
    }

    // ── Utility actions ───────────────────────────────────────────────

    private fun onClearClicked() {
        resetState()
        tvDisplay.text    = "0"
        tvExpression.text = ""
    }

    private fun onToggleSign() {
        val v = currentInput.toString().toDoubleOrNull() ?: return
        val toggled = v * -1
        currentInput.clear()
        currentInput.append(formatResult(toggled))
        tvDisplay.text = currentInput.toString()
    }

    private fun onPercent() {
        val v = currentInput.toString().toDoubleOrNull() ?: return
        val pct = v / 100
        currentInput.clear()
        currentInput.append(formatResult(pct))
        tvDisplay.text = currentInput.toString()
    }

    // ── Helpers ───────────────────────────────────────────────────────

    private fun resetState() {
        currentInput.clear()
        firstOperand      = null
        pendingOperator   = null
        isResultDisplayed = false
    }

    private fun showError() {
        tvDisplay.text    = "Error"
        tvExpression.text = "Cannot divide by zero"
        resetState()
    }

    /** Display whole numbers without ".0", trim trailing zeros on decimals. */
    private fun formatResult(value: Double): String {
        return if (value == value.toLong().toDouble() && !value.isInfinite()) {
            value.toLong().toString()
        } else {
            value.toBigDecimal().stripTrailingZeros().toPlainString()
        }
    }
}