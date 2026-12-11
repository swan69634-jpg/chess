package com.example.chess.logic

import com.example.chess.model.Piece
import com.example.chess.model.PieceColor
import com.example.chess.model.PieceType
import com.example.chess.model.Position
import kotlin.math.abs

class ChessEngine {
    var board: Array<Array<Piece?>> = Array(8) { arrayOfNulls(8) }
        private set

    var currentTurn: PieceColor = PieceColor.WHITE
        private set

    var gameOverMessage: String? = null
        private set

    init {
        resetGame()
    }

    fun resetGame() {
        board = Array(8) { arrayOfNulls(8) }
        currentTurn = PieceColor.WHITE
        gameOverMessage = null

        val backRow = listOf(
            PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP, PieceType.QUEEN,
            PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK
        )

        for (col in 0..7) {
            board[0][col] = Piece(backRow[col], PieceColor.BLACK)
            board[1][col] = Piece(PieceType.PAWN, PieceColor.BLACK)
            board[6][col] = Piece(PieceType.PAWN, PieceColor.WHITE)
            board[7][col] = Piece(backRow[col], PieceColor.WHITE)
        }
    }

    fun getValidMoves(from: Position): List<Position> {
        val piece = board[from.row][from.col] ?: return emptyList()
        if (piece.color != currentTurn || gameOverMessage != null) return emptyList()

        val moves = mutableListOf<Position>()
        for (r in 0..7) {
            for (c in 0..7) {
                val to = Position(r, c)
                if (isPseudoLegalMove(from, to, piece)) {
                    moves.add(to)
                }
            }
        }
        return moves
    }

    fun makeMove(from: Position, to: Position): Boolean {
        if (to !in getValidMoves(from)) return false

        val movingPiece = board[from.row][from.col] ?: return false
        val targetPiece = board[to.row][to.col]

        if (targetPiece?.type == PieceType.KING) {
            gameOverMessage = "Победа: ${if (currentTurn == PieceColor.WHITE) "Белые" else "Чёрные"}!"
        }

        val finalPiece = if (movingPiece.type == PieceType.PAWN && (to.row == 0 || to.row == 7)) {
            movingPiece.copy(type = PieceType.QUEEN, hasMoved = true)
        } else {
            movingPiece.copy(hasMoved = true)
        }

        board[to.row][to.col] = finalPiece
        board[from.row][from.col] = null
        currentTurn = currentTurn.opposite()
        return true
    }

    private fun isPseudoLegalMove(from: Position, to: Position, piece: Piece): Boolean {
        if (from == to) return false
        val target = board[to.row][to.col]
        if (target != null && target.color == piece.color) return false

        val dRow = to.row - from.row
        val dCol = to.col - from.col
        val absRow = abs(dRow)
        val absCol = abs(dCol)

        return when (piece.type) {
            PieceType.PAWN -> {
                val direction = if (piece.color == PieceColor.WHITE) -1 else 1
                val startRow = if (piece.color == PieceColor.WHITE) 6 else 1
                when {
                    dCol == 0 && dRow == direction && target == null -> true
                    dCol == 0 && dRow == 2 * direction && from.row == startRow &&
                            target == null && board[from.row + direction][from.col] == null -> true
                    absCol == 1 && dRow == direction && target != null -> true
                    else -> false
                }
            }
            PieceType.ROOK -> (dRow == 0 || dCol == 0) && isPathClear(from, to)
            PieceType.BISHOP -> (absRow == absCol) && isPathClear(from, to)
            PieceType.QUEEN -> (dRow == 0 || dCol == 0 || absRow == absCol) && isPathClear(from, to)
            PieceType.KNIGHT -> (absRow == 2 && absCol == 1) || (absRow == 1 && absCol == 2)
            PieceType.KING -> absRow <= 1 && absCol <= 1
        }
    }

    private fun isPathClear(from: Position, to: Position): Boolean {
        val stepRow = (to.row - from.row).coerceIn(-1, 1)
        val stepCol = (to.col - from.col).coerceIn(-1, 1)

        var currRow = from.row + stepRow
        var currCol = from.col + stepCol

        while (currRow != to.row || currCol != to.col) {
            if (board[currRow][currCol] != null) return false
            currRow += stepRow
            currCol += stepCol
        }
        return true
    }
}
