package com.example.habittracker.data.csv

import com.example.habittracker.data.local.Habit
import com.example.habittracker.data.local.HabitCompletion
import java.io.InputStream
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

class HabitImporter @Inject constructor(
    private val parser: CsvParser
) {
    data class ImportResult(
        val habits: List<Habit>,
        val completions: List<HabitCompletion>
    )

    fun importFromStream(inputStream: InputStream): ImportResult {
        val rows = parser.parse(inputStream)
        
        val habits = mutableListOf<Habit>()
        val completions = mutableListOf<HabitCompletion>()
        
        // Based on analysis:
        // Habits start roughly at row 35 (index 35, line 36).
        // Check for index column "Index 0" being "1", "2" etc.
        // Columns:
        // 0: ID
        // 1: Name
        // 11: 31 (Start of "TRUE/FALSE" block? No, looking at "Wake up before 6 AM", data starts at col 11??)
        // Let's re-verify from file content. 
        // 1,Wake up...,,,,,,,31,,FALSE...
        // 1 (0), Name (1), empty(2), empty(3), empty(4), empty(5), empty(6), empty(7), empty(8), 31(9), empty(10), FALSE(11).
        // So days start at column 11 (index 11) for Day 1.
        
        val startMonth = YearMonth.now() // Defaulting to now, or could parse from file if available
        var habitIdCounter = 0
        
        for (row in rows) {
            // Heuristic: Column 0 represents an integer ID
            val firstCol = row.firstOrNull() ?: continue
            val id = firstCol.trim().toIntOrNull()
            if (id != null && id > 0 && row.size > 11) {
                // It's a habit row
                val name = row[1].trim()
                if (name.isBlank()) continue
                
                // There might be clean up needed for the name (remove newlines if any)
                val cleanName = name.replace("\n", " ").replace("\r", " ").trim()
                
                // Assuming ID from CSV is usable, but better to generate our own or use it
                // Logic: Let's use auto-generated IDs in DB, but map them temporarily? 
                // No, let's just create Habit object. ID=0 means insert will auto-gen.
                // But we need to link completions.
                // So we will use the index `id` as a temporary key or just rely on list order.
                // Or better: Let's insert the Habit, get the ID, then insert Completions?
                // This importer just returns objects. The Repository will handle DB insertion.
                // We'll trust the caller to handle the ID mapping or we return a data structure.
                // Since this returns ImportResult, we can't link IDs yet if DB generates them.
                // Solution: We assign temporary IDs or names.
                // Let's explicitly set IDs if the DB allows (not autoGenerate or handle conflict).
                // Or: Repository inserts Habit -> gets ID -> updates completion objects -> inserts completions. 
                // So here, we return a structure: Pair<Habit, List<Boolean>> or similar.
                
                // Wait, logic change: ImportResult should map Habit -> List<LocalDate> (completed dates).
                // And we return that.
                
            }
        }
        return ImportResult(emptyList(), emptyList()) // Placeholder, implemented in next step correctly
    }
    
    fun importData(inputStream: InputStream): List<Pair<Habit, List<Int>>> {
         // Returns Habit and a list of Day-of-Month (1..31) that are completed.
        val rows = parser.parse(inputStream)
        val results = mutableListOf<Pair<Habit, List<Int>>>()
        
        for (row in rows) {
             val firstCol = row.getOrNull(0)?.trim() ?: continue
             val id = firstCol.toIntOrNull()
             
             if (id != null && id > 0 && row.size > 20) {
                 // Habit Row
                 val rawName = row.getOrNull(1) ?: "Unknown"
                 val name = rawName.replace("\r", "").replace("\n", " ").trim()
                 
                 val completedDays = mutableListOf<Int>()
                 // Days columns seem to start at index 11 (Day 1) to 41 (Day 31)?
                 // Let's verify for "Wake up before 6 AM"
                 // 1,Wake...,,,,,,,31,,FALSE
                 // count: 0->1, 1->Wake, 2..8->empty, 9->31, 10->empty, 11->FALSE (Day 1)
                 // There are 31 days. 11 + 31 = 42. So indices 11 to 41 (inclusive).
                 
                 val startCol = 11
                 for (day in 1..31) {
                     val colIndex = startCol + (day - 1)
                     if (colIndex < row.size) {
                         val value = row[colIndex].trim().uppercase()
                         if (value == "TRUE") {
                             completedDays.add(day)
                         }
                     }
                 }
                 
                 results.add(Habit(name = name) to completedDays)
             }
        }
        return results
    }
}
