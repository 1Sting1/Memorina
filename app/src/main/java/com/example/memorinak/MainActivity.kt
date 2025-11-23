package com.example.memorinak

import android.view.Gravity
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private val openedCards = mutableListOf<ImageView>()
    private val shirtImage = R.drawable.c_cat
    private var matchedPairsCount = 0
    private val cardFaces = mutableListOf(
        R.drawable.ca, R.drawable.ck, R.drawable.da, R.drawable.dk,
        R.drawable.ha, R.drawable.hk, R.drawable.sa, R.drawable.sk
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val rootLayout = LinearLayout(applicationContext).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            gravity = Gravity.CENTER
        }
        val cardGridContainer = LinearLayout(applicationContext).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(8, 8, 8, 8)
        }
        val fullDeck = (cardFaces + cardFaces).shuffled()
        val params = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            weight = 1.0f
            setMargins(8, 8, 8, 8)
        }
        val cardViews = ArrayList<ImageView>()
        for (i in 0..15) {
            cardViews.add(
                ImageView(applicationContext).apply {
                    setImageResource(shirtImage)
                    layoutParams = params
                    adjustViewBounds = true
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    tag = fullDeck[i]
                    setOnClickListener(cardClickListener)
                })
        }

        val rows = Array(4) { LinearLayout(applicationContext) }
        var count = 0
        for (view in cardViews) {
            val row = count / 4
            rows[row].addView(view)
            count++
        }
        for (row in rows) {
            cardGridContainer.addView(row)
        }
        rootLayout.addView(cardGridContainer)
        setContentView(rootLayout)
    }

    private val cardClickListener = View.OnClickListener { view ->
        val clickedCard = view as? ImageView ?: return@OnClickListener
        if (clickedCard in openedCards || openedCards.size >= 2) {
            return@OnClickListener
        }
        flipCard(clickedCard, clickedCard.tag as Int)
        openedCards.add(clickedCard)
        if (openedCards.size == 2) {
            checkForMatch()
        }
    }

    private fun flipCard(card: ImageView, faceId: Int) {
        card.setImageResource(faceId)
    }

    private fun checkForMatch() {
        val card1 = openedCards[0]
        val card2 = openedCards[1]

        lifecycleScope.launch {
            delay(1000)

            if (card1.tag == card2.tag) {
                card1.visibility = View.INVISIBLE
                card2.visibility = View.INVISIBLE
                card1.isClickable = false
                card2.isClickable = false

                matchedPairsCount++
                if (matchedPairsCount == cardFaces.size) {
                    showGameWin()
                }
            } else {
                flipCard(card1, shirtImage)
                flipCard(card2, shirtImage)
            }
            openedCards.clear()
        }
    }

    private fun showGameWin() {
        val builder = androidx.appcompat.app.AlertDialog.Builder(this)
        builder.setTitle("Поздравляем, вы выиграли!")
        builder.setMessage("Хотите сыграть снова?")
        builder.setPositiveButton("Перезапустить") { _, _ -> recreate() }
        builder.setNegativeButton("Выйти") { _, _ -> finish() }
        builder.setCancelable(false)
        builder.create().show()
    }
}