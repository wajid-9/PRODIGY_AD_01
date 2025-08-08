package com.example.calculator

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import java.util.Stack

class MainActivity : AppCompatActivity() {

    private lateinit var tvDisplay: TextView
    private var currentInput = ""
    private var isResultShown = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvDisplay = findViewById(R.id.tvDisplay)

        // Number buttons
        val numberButtons = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnDot,R.id.btn00
        )

        for (id in numberButtons) {
            findViewById<AppCompatButton>(id).setOnClickListener {
                if (isResultShown) {
                    currentInput = ""
                    isResultShown = false
                }
                val value = (it as AppCompatButton).text.toString()
                currentInput += value
                tvDisplay.text = currentInput
            }
        }

        // Operator buttons
        val operatorButtons = listOf(
            R.id.btnPlus to "+",
            R.id.btnMinus to "-",
            R.id.btnMultiply to "×",
            R.id.btnDivide to "÷"
        )

        for ((id, op) in operatorButtons) {
            findViewById<AppCompatButton>(id).setOnClickListener {
                if (currentInput.isNotEmpty() && !isOperator(currentInput.last())) {
                    currentInput += op
                    tvDisplay.text = currentInput
                }
            }
        }

        // Clear
        findViewById<AppCompatButton>(R.id.btnClear).setOnClickListener {
            currentInput = ""
            tvDisplay.text = "0"
        }

        // +/- Toggle
        findViewById<AppCompatButton>(R.id.btnSign).setOnClickListener {
            if (currentInput.isNotEmpty()) {
                currentInput = if (currentInput.startsWith("-")) {
                    currentInput.substring(1)
                } else {
                    "-$currentInput"
                }
                tvDisplay.text = currentInput
            }
        }

        // Percentage
        findViewById<AppCompatButton>(R.id.btnPercent).setOnClickListener {
            try {
                val value = currentInput.toDouble() / 100
                currentInput = value.toString().removeSuffix(".0")
                tvDisplay.text = currentInput
            } catch (e: Exception) {
                // Ignore invalid percent input
            }
        }

        // Equals
        findViewById<AppCompatButton>(R.id.btnEquals).setOnClickListener {
            try {
                val result = evaluateExpression(currentInput)
                tvDisplay.text = result
                currentInput = result
                isResultShown = true
            } catch (e: Exception) {
                tvDisplay.text = "Error"
                currentInput = ""
            }
        }
    }

    private fun isOperator(c: Char): Boolean {
        return c == '+' || c == '-' || c == '×' || c == '÷'
    }

    // Expression evaluation
    private fun evaluateExpression(expr: String): String {
        if (expr.isEmpty()) return "0"

        val tokens = expr.replace("×", "*").replace("÷", "/").toCharArray()
        val values = Stack<Double>()
        val ops = Stack<Char>()
        var i = 0

        while (i < tokens.size) {
            if (tokens[i] == ' ') {
                i++
                continue
            }
            if (tokens[i].isDigit() || tokens[i] == '.') {
                val sb = StringBuilder()
                while (i < tokens.size && (tokens[i].isDigit() || tokens[i] == '.')) {
                    sb.append(tokens[i])
                    i++
                }
                values.push(sb.toString().toDouble())
                i--
            } else if (tokens[i] == '+' || tokens[i] == '-' || tokens[i] == '*' || tokens[i] == '/') {
                while (!ops.empty() && hasPrecedence(tokens[i], ops.peek())) {
                    values.push(applyOp(ops.pop(), values.pop(), values.pop()))
                }
                ops.push(tokens[i])
            }
            i++
        }

        while (!ops.empty()) {
            values.push(applyOp(ops.pop(), values.pop(), values.pop()))
        }

        val result = values.pop()
        return if (result % 1.0 == 0.0) result.toInt().toString() else result.toString()
    }

    private fun hasPrecedence(op1: Char, op2: Char): Boolean {
        if ((op1 == '*' || op1 == '/') && (op2 == '+' || op2 == '-')) return false
        return true
    }

    private fun applyOp(op: Char, b: Double, a: Double): Double {
        return when (op) {
            '+' -> a + b
            '-' -> a - b
            '*' -> a * b
            '/' -> if (b != 0.0) a / b else Double.NaN
            else -> 0.0
        }
    }
}
