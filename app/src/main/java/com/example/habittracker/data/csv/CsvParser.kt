package com.example.habittracker.data.csv

import java.io.InputStream
import javax.inject.Inject

class CsvParser @Inject constructor() {
    fun parse(inputStream: InputStream): List<List<String>> {
        val result = mutableListOf<List<String>>()
        val reader = inputStream.bufferedReader()
        val text = reader.readText()
        
        val currentRow = mutableListOf<String>()
        var currentToken = StringBuilder()
        var insideQuotes = false
        
        var i = 0
        while (i < text.length) {
            val c = text[i]
            if (insideQuotes) {
                if (c == '"') {
                    if (i + 1 < text.length && text[i + 1] == '"') {
                        // Escaped quote
                        currentToken.append('"')
                        i++
                    } else {
                        insideQuotes = false
                    }
                } else {
                    currentToken.append(c)
                }
            } else {
                when (c) {
                    '"' -> insideQuotes = true
                    ',' -> {
                        currentRow.add(currentToken.toString())
                        currentToken.clear()
                    }
                    '\n', '\r' -> {
                        // Handle line break
                        // If following char is also line break (\r\n), skip it (handled by logic below implicitly or loop)
                        // Actually standard CSV treats \r\n as one break.
                        // We add the token, add the row to result, clear row.
                        
                        // Check if it's \r\n
                        if (c == '\r' && i + 1 < text.length && text[i+1] == '\n') {
                            i++
                        }
                        
                        currentRow.add(currentToken.toString())
                        currentToken.clear()
                        if (currentRow.isNotEmpty() && (currentRow.size > 1 || currentRow[0].isNotEmpty())) {
                             result.add(ArrayList(currentRow))
                        }
                        currentRow.clear()
                    }
                    else -> currentToken.append(c)
                }
            }
            i++
        }
        
        // Add last row if exists
        if (currentToken.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(currentToken.toString())
            result.add(currentRow)
        }
        
        return result
    }
}
