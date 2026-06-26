package com.theophilus.t_scientificcalculator2
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog

class MainActivity : AppCompatActivity() {

    private lateinit var tvExpression: TextView
    private lateinit var tvResult: TextView
    private val expression = StringBuilder()
    private val history = mutableListOf<String>()
    private var isScientific = false
    private var resultShown = false
    private var lastResult = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvExpression = findViewById(R.id.tvExpression)
        tvResult = findViewById(R.id.tvResult)

        setupButtons()
    }

    private fun setupButtons() {
        findViewById<View>(R.id.btnHistory).setOnClickListener { showHistory() }

        val btnToggle = findViewById<Button>(R.id.btnToggle)
        btnToggle.setOnClickListener {
            isScientific = !isScientific
            btnToggle.text = if (isScientific) "Basic" else "Scientific"
            val sciPad = findViewById<View>(R.id.sciPad)
            sciPad.visibility = if (isScientific) View.VISIBLE else View.GONE
        }

        val numIds = intArrayOf(R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3,
            R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9)
        val nums = arrayOf("0","1","2","3","4","5","6","7","8","9")
        for (i in numIds.indices) {
            val n = nums[i]
            findViewById<View>(numIds[i]).setOnClickListener { appendToExpression(n) }
        }

        findViewById<View>(R.id.btnDot).setOnClickListener { appendToExpression(".") }
        findViewById<View>(R.id.btnAdd).setOnClickListener { appendOperator("+") }
        findViewById<View>(R.id.btnSub).setOnClickListener { appendOperator("-") }
        findViewById<View>(R.id.btnMul).setOnClickListener { appendOperator("×") }
        findViewById<View>(R.id.btnDiv).setOnClickListener { appendOperator("÷") }
        findViewById<View>(R.id.btnPercent).setOnClickListener { appendOperator("%") }
        findViewById<View>(R.id.btnPlusMinus).setOnClickListener { toggleSign() }
        findViewById<View>(R.id.btnClear).setOnClickListener { clear() }
        findViewById<View>(R.id.btnBackspace).setOnClickListener { backspace() }
        findViewById<View>(R.id.btnEquals).setOnClickListener { calculate() }

        setupSciButton(R.id.btnSin, "sin(")
        setupSciButton(R.id.btnCos, "cos(")
        setupSciButton(R.id.btnTan, "tan(")
        setupSciButton(R.id.btnSinh, "sinh(")
        setupSciButton(R.id.btnCosh, "cosh(")
        setupSciButton(R.id.btnTanh, "tanh(")
        setupSciButton(R.id.btnLog, "log(")
        setupSciButton(R.id.btnLn, "ln(")
        setupSciButton(R.id.btnSqrt, "√(")
        setupSciButton(R.id.btnPow, "^")
        setupSciButton(R.id.btnPi, "π")
        setupSciButton(R.id.btnE, "e")
        setupSciButton(R.id.btnOpenParen, "(")
        setupSciButton(R.id.btnCloseParen, ")")
        setupSciButton(R.id.btnFact, "!")
        setupSciButton(R.id.btnInv, "1/(")

        // Set sci button labels
        findViewById<Button>(R.id.btnSin).text = "sin"
        findViewById<Button>(R.id.btnCos).text = "cos"
        findViewById<Button>(R.id.btnTan).text = "tan"
        findViewById<Button>(R.id.btnLog).text = "log"
        findViewById<Button>(R.id.btnSinh).text = "sinh"
        findViewById<Button>(R.id.btnCosh).text = "cosh"
        findViewById<Button>(R.id.btnTanh).text = "tanh"
        findViewById<Button>(R.id.btnLn).text = "ln"
        findViewById<Button>(R.id.btnSqrt).text = "√"
        findViewById<Button>(R.id.btnPow).text = "xʸ"
        findViewById<Button>(R.id.btnPi).text = "π"
        findViewById<Button>(R.id.btnE).text = "e"
        findViewById<Button>(R.id.btnOpenParen).text = "("
        findViewById<Button>(R.id.btnCloseParen).text = ")"
        findViewById<Button>(R.id.btnFact).text = "n!"
        findViewById<Button>(R.id.btnInv).text = "1/x"
    }

    private fun setupSciButton(id: Int, token: String) {
        findViewById<View>(id)?.setOnClickListener { appendToExpression(token) }
    }

    private fun appendToExpression(s: String) {
        if (resultShown) {
            if (s.matches(Regex("[0-9.]"))) {
                expression.clear()
            } else {
                expression.clear()
                expression.append(lastResult)
            }
            resultShown = false
        }
        expression.append(s)
        tvExpression.text = expression.toString()
        updateLiveResult()
    }

    private fun appendOperator(op: String) {
        if (resultShown) {
            expression.clear()
            expression.append(lastResult)
            resultShown = false
        }
        if (expression.isNotEmpty()) {
            val last = expression.last()
            if ("+-×÷%".contains(last)) expression.deleteCharAt(expression.length - 1)
        }
        expression.append(op)
        tvExpression.text = expression.toString()
        tvResult.text = ""
    }

    private fun toggleSign() {
        if (expression.startsWith("-")) {
            expression.deleteCharAt(0)
        } else {
            expression.insert(0, "-")
        }
        tvExpression.text = expression.toString()
    }

    private fun backspace() {
        if (expression.isNotEmpty()) {
            expression.deleteCharAt(expression.length - 1)
            tvExpression.text = expression.toString()
            updateLiveResult()
        }
    }

    private fun clear() {
        expression.clear()
        tvExpression.text = ""
        tvResult.text = "0"
        resultShown = false
        lastResult = ""
    }

    private fun updateLiveResult() {
        try {
            val expr = expression.toString()
            if (expr.isEmpty()) { tvResult.text = ""; return }
            val v = evaluate(expr)
            tvResult.text = formatResult(v)
        } catch (e: Exception) {
            tvResult.text = ""
        }
    }

    private fun calculate() {
        val expr = expression.toString()
        if (expr.isEmpty()) return
        try {
            val result = evaluate(expr)
            val resultStr = formatResult(result)
            history.add(0, "$expr = $resultStr")
            tvExpression.text = "$expr ="
            tvResult.text = resultStr
            lastResult = resultStr
            resultShown = true
            expression.clear()
        } catch (e: Exception) {
            tvResult.text = "Error"
        }
    }

    private fun formatResult(value: Double): String {
        if (value.isNaN()) return "Error"
        if (value.isInfinite()) return if (value > 0) "∞" else "-∞"
        if (value == Math.floor(value) && Math.abs(value) < 1e15) return value.toLong().toString()
        var s = "%.10g".format(value)
        if (s.contains(".") && !s.contains("e")) {
            s = s.trimEnd('0').trimEnd('.')
        }
        return s
    }

    private fun showHistory() {
        val dialog = BottomSheetDialog(this)
        val sheetView = layoutInflater.inflate(R.layout.bottom_sheet_history, null)
        val rv = sheetView.findViewById<RecyclerView>(R.id.rvHistory)
        rv.layoutManager = LinearLayoutManager(this)
        val adapter = HistoryAdapter(history) { item ->
            val result = item.substring(item.lastIndexOf("= ") + 2)
            expression.clear()
            expression.append(result)
            tvExpression.text = expression.toString()
            tvResult.text = ""
            resultShown = false
            dialog.dismiss()
        }
        rv.adapter = adapter
        sheetView.findViewById<Button>(R.id.btnClearHistory).setOnClickListener {
            history.clear()
            adapter.notifyDataSetChanged()
        }
        dialog.setContentView(sheetView)
        dialog.show()
    }

    private fun evaluate(expr: String): Double {
        val cleaned = expr.replace("×", "*").replace("÷", "/")
            .replace("π", Math.PI.toString())
            .replace("e", Math.E.toString())
        return ExpressionParser(cleaned).parse()
    }

    class ExpressionParser(expr: String) {
        private val expr = expr.replace("\\s+".toRegex(), "")
        private var pos = 0

        fun parse(): Double {
            val v = parseExpr()
            if (pos != this.expr.length) throw RuntimeException("Unexpected char at $pos")
            return v
        }

        private fun parseExpr(): Double {
            var v = parseTerm()
            while (pos < expr.length) {
                when (expr[pos]) {
                    '+' -> { pos++; v += parseTerm() }
                    '-' -> if (pos > 0 && expr[pos-1] != '(') { pos++; v -= parseTerm() } else break
                    else -> break
                }
            }
            return v
        }

        private fun parseTerm(): Double {
            var v = parsePower()
            while (pos < expr.length) {
                when (expr[pos]) {
                    '*' -> { pos++; v *= parsePower() }
                    '/' -> { pos++; val d = parsePower(); v = if (d == 0.0) Double.NaN else v / d }
                    '%' -> { pos++; v /= 100.0 }
                    else -> break
                }
            }
            return v
        }

        private fun parsePower(): Double {
            var v = parseUnary()
            if (pos < expr.length && expr[pos] == '^') { pos++; v = Math.pow(v, parseUnary()) }
            return v
        }

        private fun parseUnary(): Double {
            if (pos < expr.length && expr[pos] == '-') { pos++; return -parseUnary() }
            if (pos < expr.length && expr[pos] == '+') { pos++; return parseUnary() }
            return parsePostfix()
        }

        private fun parsePostfix(): Double {
            var v = parsePrimary()
            while (pos < expr.length && expr[pos] == '!') { pos++; v = factorial(v.toInt()) }
            return v
        }

        private fun parsePrimary(): Double {
            if (pos < expr.length && expr[pos] == '(') {
                pos++
                val v = parseExpr()
                if (pos < expr.length && expr[pos] == ')') pos++
                return v
            }
            val funcs = listOf("sinh","cosh","tanh","sin","cos","tan","log","ln","√","asin","acos","atan")
            for (fn in funcs) {
                if (expr.startsWith(fn, pos)) {
                    pos += fn.length
                    if (pos < expr.length && expr[pos] == '(') pos++
                    val arg = parseExpr()
                    if (pos < expr.length && expr[pos] == ')') pos++
                    return applyFunc(fn, arg)
                }
            }
            val start = pos
            while (pos < expr.length && (expr[pos].isDigit() || expr[pos] == '.')) pos++
            if (pos == start) throw RuntimeException("Expected number at $pos")
            return expr.substring(start, pos).toDouble()
        }

        private fun applyFunc(fn: String, arg: Double) = when (fn) {
            "sin" -> Math.sin(Math.toRadians(arg))
            "cos" -> Math.cos(Math.toRadians(arg))
            "tan" -> Math.tan(Math.toRadians(arg))
            "sinh" -> Math.sinh(arg)
            "cosh" -> Math.cosh(arg)
            "tanh" -> Math.tanh(arg)
            "log" -> Math.log10(arg)
            "ln" -> Math.log(arg)
            "√" -> Math.sqrt(arg)
            "asin" -> Math.toDegrees(Math.asin(arg))
            "acos" -> Math.toDegrees(Math.acos(arg))
            "atan" -> Math.toDegrees(Math.atan(arg))
            else -> arg
        }

        private fun factorial(n: Int): Double {
            if (n < 0) return Double.NaN
            if (n > 20) return Double.POSITIVE_INFINITY
            var r = 1.0
            for (i in 2..n) r *= i
            return r
        }
    }
}