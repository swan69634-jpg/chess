package com.example.chess.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.logic.ChessEngine
import com.example.chess.model.PieceColor
import com.example.chess.model.Position

@Composable
fun ChessBoardScreen() {
    val engine = remember { ChessEngine() }
    var boardVersion by remember { mutableIntStateOf(0) }
    var selectedPos by remember { mutableStateOf<Position?>(null) }
    var validMoves by remember { mutableStateOf<List<Position>>(emptyList()) }

    val lightSquare = Color(0xFFEEEED2)
    val darkSquare = Color(0xFF769656)
    val selectedColor = Color(0xFFBACA44)
    val hintColor = Color(0x88F6F669)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val statusText = engine.gameOverMessage
            ?: "Ход: ${if (engine.currentTurn == PieceColor.WHITE) "Белые" else "Чёрные"}"

        Text(
            text = statusText,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        key(boardVersion) {
            Column(modifier = Modifier.aspectRatio(1f).fillMaxWidth()) {
                for (row in 0..7) {
                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        for (col in 0..7) {
                            val pos = Position(row, col)
                            val piece = engine.board[row][col]
                            val isSelected = selectedPos == pos
                            val isValidMove = pos in validMoves

                            val baseColor = if ((row + col) % 2 == 0) lightSquare else darkSquare
                            val cellColor = when {
                                isSelected -> selectedColor
                                isValidMove -> hintColor
                                else -> baseColor
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(cellColor)
                                    .clickable {
                                        if (selectedPos != null && pos in validMoves) {
                                            engine.makeMove(selectedPos!!, pos)
                                            selectedPos = null
                                            validMoves = emptyList()
                                            boardVersion++
                                        } else if (piece != null && piece.color == engine.currentTurn) {
                                            selectedPos = pos
                                            validMoves = engine.getValidMoves(pos)
                                        } else {
                                            selectedPos = null
                                            validMoves = emptyList()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (piece != null) {
                                    Text(
                                        text = piece.symbol,
                                        fontSize = 32.sp,
                                        color = Color.Black
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = {
            engine.resetGame()
            selectedPos = null
            validMoves = emptyList()
            boardVersion++
        }) {
            Text("Новая игра")
        }
    }
}
