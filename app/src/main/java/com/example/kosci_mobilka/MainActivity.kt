package com.example.kosci_mobilka

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private var totalScore = 0

    private val diceDrawables = intArrayOf(
        R.drawable.k1,
        R.drawable.k2,
        R.drawable.k3,
        R.drawable.k4,
        R.drawable.k5,
        R.drawable.k6,
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnRoll = findViewById<Button>(R.id.btnRoll)
        val btnReset = findViewById<Button>(R.id.btnReset)
        val tvRollResult = findViewById<TextView>(R.id.tvRollResult)
        val tvGameResult = findViewById<TextView>(R.id.tvGameResult)

        val diceImageViews: Array<ImageView> = arrayOf(
            findViewById(R.id.ivDice1),
            findViewById(R.id.ivDice2),
            findViewById(R.id.ivDice3),
            findViewById(R.id.ivDice4),
            findViewById(R.id.ivDice5),
        )

        btnRoll.setOnClickListener {
            val rolledValues = IntArray(5) { Random.nextInt(1, 7) }

            for (i in 0 until 5) {
                val value = rolledValues[i]
                diceImageViews[i].setImageResource(diceDrawables[value - 1])
            }

            val rollScore = calculateRollScore(rolledValues)
            totalScore += rollScore

            tvRollResult.text = getString(R.string.roll_result_format, rollScore)
            tvGameResult.text = getString(R.string.game_result_format, totalScore)
        }

        btnReset.setOnClickListener {
            for (imageView in diceImageViews) {
                imageView.setImageResource(R.drawable.question)
            }

            totalScore = 0
            tvRollResult.text = getString(R.string.initial_roll_result)
            tvGameResult.text = getString(R.string.initial_game_result)
        }
    }

    /**
     * Oblicza wynik pojedynczego rzutu kośćmi.
     * Punkty przyznawane są tylko za te oczka, które wypadły co najmniej 2 razy.
     */
    fun calculateRollScore(diceValues: IntArray): Int {
        return DiceGameEvaluator.calculateRollScore(diceValues)
    }
}

object DiceGameEvaluator {
    fun calculateRollScore(diceValues: IntArray): Int {
        val counts = IntArray(7)
        for (value in diceValues) {
            if (value in 1..6) {
                counts[value]++
            }
        }

        var score = 0
        for (value in 1..6) {
            if (counts[value] >= 2) {
                score += value * counts[value]
            }
        }
        return score
    }
}