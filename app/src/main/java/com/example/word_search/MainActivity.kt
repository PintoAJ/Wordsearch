package com.example.word_search

import android.content.Context
import android.graphics.Paint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.word_search.ui.theme.Word_SearchTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.word_search.GridItem
import android.util.Log
import androidx.activity.viewModels
import androidx.collection.mutableIntListOf
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import java.io.File
import com.example.word_search.Direction
import com.example.word_search.WordBankItem
import androidx.compose.runtime.toMutableStateList
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Spacer

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Word_SearchTheme {
                val wordMap: MutableMap<Int, MutableList<String>> =
                    remember { loadWords(this, "wordbank.txt") }
//                Log.d("wordbank", "Length: " + wordMap.size)
//
//                for ((num, list) in wordMap) {
//                    Log.d("wordbank", "$num: " + list[0] + ", " + list[list.size - 1])
//                }

                InitGrid(wordMap)
            }
        }
    }
}

/**
 * Loads words from the word bank and sorts them into a dictionary by length
 */
fun loadWords(context: Context, filename: String): MutableMap<Int, MutableList<String>> {
    var wordList = listOf<String>()
    val wordMap = mutableMapOf<Int, MutableList<String>>()

    // read text file for list of words
    try {
        context.assets.open(filename).bufferedReader().useLines { lines ->
            wordList = lines.toList() // Converts each line of the file into a list element
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }

    // organize words by length
    for (word in wordList) {

        // words must be 3 to 10 letters long
        if (word.length in 3..10) {

            if (word.length in wordMap) {
                wordMap[word.length]?.add(word)
            } else {
                wordMap[word.length] = mutableListOf(word)
            }
        }
    }

    return wordMap
}

@Composable
fun InitGrid(wordMap: MutableMap<Int, MutableList<String>>) {
    val gridLength = 10
    val targetWords = 10
    val bgColor = Color.Green

    var gameId by remember { mutableIntStateOf(0) }
    var id by remember(gameId) { mutableIntStateOf(-1) }
    val wordsFound = remember(gameId) { mutableIntStateOf(0) }
    val found = remember(gameId) { List(targetWords) {false}.toMutableStateList() }
    val (gridData, pairs, words) = remember(gameId) { getLetters(wordMap, gridLength, targetWords) }

    // Introduction dialog
    if (gameId == 0) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Welcome To The Word Search!") },
            text = { Text("Your goal is to find all the hidden words in the grid.\nClick on the first and last letters of a word to find it ") },
            confirmButton = {
                Button(
                    onClick = { gameId++ }
                ) {
                    Text("I'm ready!")
                }
            }
        )
    }

    // GameOver dialog
    if (wordsFound.intValue >= targetWords) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Congratulations!") },
            text = { Text("You found all the words.\nCurrent win streak: $gameId") },
            confirmButton = {
                Button(
                    onClick = { gameId++ }
                ) {
                    Text("New Game")
                }
            }
        )
    }

    // Background green square
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(color = bgColor)
            .safeDrawingPadding()
    ) {

        Spacer(modifier = Modifier.weight(2f))

        Box (
            modifier = Modifier
                //.align(Alignment.CenterHorizontally)
                //.padding(top = 100.dp)
                .background(Color.White)
        ) {
            // Grid of letters
            LazyVerticalGrid(
                columns = GridCells.Fixed(gridLength),
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Buttons record where they were pressed
                items(gridData, key = { item -> item.id }) { data ->
                    GridItem(
                        item = data,
                        onClick = {
                            if (id == -1) {
                                id = data.id
                            } else {
                                val first = id
                                val second = data.id

                                Log.d("test", "First, second: $first, $second")

                                // check for valid pair
                                val index = pairs.indexOfFirst {
                                    (it.first == first && it.second == second) ||
                                            (it.first == second && it.second == first)
                                }

                                Log.d("test", "Index: $index")

                                // acknowledge found words
                                if (index != -1 && !found[index]) {
                                    found[index] = true
                                    wordsFound.intValue++
                                }
                                id = -1

                                Log.d("test", "Found: $found")
                                Log.d("test", "Words found: $wordsFound")
                            }

                        }
                    )
                }
            }

            // Lines for found words
            Canvas(
                modifier = Modifier.matchParentSize()
            ) {
                val cell = size.width / gridLength
                fun center(id: Int): Offset {
                    val row = (id - 1) / gridLength
                    val col = (id - 1) % gridLength
                    return Offset(col * cell + cell / 2, row * cell + cell / 2)
                }
                pairs.forEachIndexed { index, pair ->
                    if (found[index]) {
                        drawLine(
                            color = Color.Black.copy(alpha = 0.32f),
                            start = center(pair.first),
                            end = center(pair.second),
                            strokeWidth = cell * 0.7f,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Word Bank
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                //.align(Alignment.CenterHorizontally)
                .padding(start = 27.dp, end = 27.dp)//, bottom = 100.dp)
                .background(Color.White)
        ) {
            itemsIndexed(words) {index, word ->
                WordBankItem(
                    text = word,
                    checked = found[index],
                    modifier = Modifier.border(
                        width = 1.dp,
                        color = Color.Black.copy(0.32f)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}

/**
 * Uses word bank to populate grid of letters
 */
fun getLetters(wordMap: MutableMap<Int, MutableList<String>>, gridLength: Int, targetWords: Int): Triple<List<GridData>, MutableList<Pair<Int, Int>>, List<String>> {
    val rows = mutableListOf<StringBuilder>()
    val items = mutableListOf<GridData>()
    val letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    val pairs = mutableListOf<Pair<Int, Int>>()
    val words = mutableListOf<String>()

    // initialize empty grid
    for (i in 1..gridLength) {
        rows.add(StringBuilder(".".repeat(gridLength)))
    }

    // add words into the empty grid
    var count = 0

    while (count < targetWords) {
        val row = (0..<gridLength).random()
        val col = (0..<gridLength).random()
        var wordFound = false

        Log.d("grid", rows.toString())
        Log.d("grid", "Point: ($row,$col)")

        // determine direction
        val directions = Direction.getDirection(gridLength, row, col).shuffled()
        Log.d("grid", directions.toString())

        for ((dir, len) in directions) {
            val constraints = mutableMapOf<Int, String>()

            // calculate letter constraints
            for (i in (0..<len)) {
                val r2 = row + (dir.dy * i)
                val c2 = col + (dir.dx * i)

                //Log.d("constraints", "i: $i")
                //Log.d("constraints", "r2,c2: ($r2,$c2)")

                val letter = rows[r2][c2].toString()

                if (letter != ".") {
                    constraints[i] = letter
                }
            }

            Log.d("constraints", constraints.toString())

            // check all words of that length
            val potentialWords = wordMap[len]?.shuffled()

            if (potentialWords != null) {
                for (word in potentialWords) {
                    if (constraints.isEmpty() || (verifyWord(constraints.toMap(), word) && noSubstrings(word, words))) {

                        for (i in (0..<len)) {
                            val r2 = row + (dir.dy * i)
                            val c2 = col + (dir.dx * i)

                            rows[r2][c2] = word[i].uppercaseChar()
                        }

                        // store coordinate points
                        val p1 = (row * gridLength) + col + 1   // Note: Grid coordinates converted from 0-based string to 1-based grid system Ex. [0][0] --> index 1
                        val dy = dir.dy * (len - 1)
                        val dx = dir.dx * (len - 1)
                        val p2 = ((row + dy) * gridLength) + (col + dx) + 1

                        Log.d("pairs", "row,col: ($row,$col)")
                        Log.d("pairs", "p1,p2: ($p1,$p2)")
                        Log.d("pairs", "word: $word")

                        pairs.add(Pair(p1, p2))
                        words.add(word.replaceFirstChar { it.uppercaseChar() })

                        wordFound = true
                        count++
                    }

                    if (wordFound) {
                        break
                    }
                }
            }

            if (wordFound) {
                break
            }
        }
    }

    Log.d("grid", "pairs: $pairs")

    // converts list of StringBuilder's to GridData
    var index = 1

    for (row in rows) {
        for (char in row) {
            var c = char.toString()

            if (c == ".") {
                c = letters.random().toString()
            }

            items.add(GridData(index, c))
            index++
        }
    }

    return Triple(items, pairs, words)
}

/**
 * Checks if a potential word fits the required letter constraints
 */
fun verifyWord(constraints: Map<Int, String>, word: String): Boolean {
    for ((index, letter) in constraints) {
        if (word[index].toString() != letter) {
            return false
        }
    }

    return true
}

/**
 * Checks if a potential word is a substring of another word already placed in the grid
 */
fun noSubstrings(word: String, placedWords: List<String>): Boolean {
    for (placedWord in placedWords) {
        if (
            // checks that the potential word is not a substring of a placed word
            // Ex. "land" is potential, "farmland" is placed
            placedWords.contains(word)
            || placedWords.reversed().contains(word)
            || placedWords.contains(word.reversed())
            || placedWords.reversed().contains(word.reversed())

            // checks that the potential word does not overlap a placed word
            // Ex. "farmland" is potential, "land" is placed
            || word.contains(placedWord)
            || word.contains(placedWord.reversed())
            || word.reversed().contains(placedWord)
            || word.reversed().contains(placedWord.reversed())) {
            return false
        }
    }

    return true
}

/**
 * For testing purposes
 */
fun randomLetters(gridLength: Int): List<GridData> {
    val items = mutableListOf<GridData>()
    val gridSize = gridLength * gridLength
    val letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"

    for (i in 1..gridSize){
        items.add(GridData(i, letters[(0..25).random()].toString()))
    }

    return items
}

@Preview
@Composable
fun Preview() {
    //val wordMap: MutableMap<Int, MutableList<String>> = loadWords(this, "wordbank.txt")
    //InitGrid(wordMap)
}