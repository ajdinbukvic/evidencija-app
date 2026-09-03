package ba.evidencija.app.export

import org.apache.poi.ss.usermodel.BorderStyle
import org.apache.poi.ss.usermodel.CellStyle
import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.ss.usermodel.HorizontalAlignment
import org.apache.poi.ss.usermodel.IndexedColors
import org.apache.poi.ss.usermodel.PrintSetup
import org.apache.poi.ss.usermodel.VerticalAlignment
import org.apache.poi.ss.util.CellRangeAddress
import org.apache.poi.xssf.usermodel.XSSFCellStyle
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.ByteArrayOutputStream
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import java.time.LocalDate
import java.time.format.DateTimeFormatter

object ExcelReportGenerator {

    fun generate(
        data: MonthlyExportData,
        options: ExportOptions
    ): ByteArray {

        val workbook =
            XSSFWorkbook()

        val output =
            ByteArrayOutputStream()

        try {

            val sheet =
                workbook.createSheet(
                    "Evidencija"
                )

            when (options.layout) {

                ExportLayout.DAYS_AS_COLUMNS -> {

                    createDaysAsColumnsSheet(
                        workbook = workbook,
                        sheet = sheet,
                        data = data,
                        options = options
                    )

                }


                ExportLayout.WORKERS_AS_COLUMNS -> {

                    createWorkersAsColumnsSheet(
                        workbook = workbook,
                        sheet = sheet,
                        data = data,
                        options = options
                    )

                }

            }

            workbook.write(output)

            return output.toByteArray()

        } finally {

            workbook.close()

            output.close()

        }

    }

    private fun createDaysAsColumnsSheet(

        workbook: XSSFWorkbook,

        sheet: org.apache.poi.ss.usermodel.Sheet,

        data: MonthlyExportData,

        options: ExportOptions

    ) {

        val daysInMonth =
            YearMonth.of(
                data.year,
                data.month
            ).lengthOfMonth()

        val lastColumn =
            if (options.includeTotals) {
                daysInMonth + 1
            } else {
                daysInMonth
            }

        val styles =
            ExcelStyles(

                title = createTitleStyle(workbook),

                subtitle = createSubtitleStyle(workbook),

                header = createHeaderStyle(workbook),

                worker = createWorkerStyle(workbook),

                value = createValueStyle(workbook),

                total = createTotalStyle(workbook),

                note = createNoteStyle(workbook)

            )

        /*
         * NASLOV
         */

        val titleRow =
            sheet.createRow(0)

        titleRow.heightInPoints =
            28f

        val titleCell =
            titleRow.createCell(0)

        titleCell.setCellValue(
            "EVIDENCIJA RADNOG VREMENA"
        )

        titleCell.cellStyle =
            styles.title as XSSFCellStyle?

        sheet.addMergedRegion(

            CellRangeAddress(
                0,
                0,
                0,
                lastColumn
            )

        )

        /*
         * PODNASLOV
         */

        val subtitleRow =
            sheet.createRow(1)

        val subtitleCell =
            subtitleRow.createCell(0)

        subtitleCell.setCellValue(

            "${getMonthName(data.month)} ${data.year}."

        )

        subtitleCell.cellStyle =
            styles.subtitle as XSSFCellStyle?

        sheet.addMergedRegion(

            CellRangeAddress(
                1,
                1,
                0,
                lastColumn
            )

        )

        if (options.includeGeneratedDate) {

            val dateRow =
                sheet.createRow(2)

            val dateCell =
                dateRow.createCell(0)

            dateCell.setCellValue(

                "Izvezeno: ${
                    LocalDate.now().format(
                        DateTimeFormatter.ofPattern("dd.MM.yyyy")
                    )
                }"

            )

            dateCell.cellStyle =
                createNoteStyle(workbook)

            sheet.addMergedRegion(

                CellRangeAddress(
                    2,
                    2,
                    0,
                    lastColumn
                )

            )

        }

        /*
         * ZAGLAVLJE TABELE
         */

        val headerRowIndex =

            if (options.includeGeneratedDate) {

                4

            } else {

                3

            }

        val headerRow =
            sheet.createRow(
                headerRowIndex
            )

        headerRow.heightInPoints =
            24f

        val workerHeader =
            headerRow.createCell(0)

        workerHeader.setCellValue(
            "Radnik"
        )

        workerHeader.cellStyle =
            styles.header as XSSFCellStyle?

        for (day in 1..daysInMonth) {

            val cell =
                headerRow.createCell(day)

            cell.setCellValue(
                day.toDouble()
            )

            cell.cellStyle =
                styles.header

        }

        if (options.includeTotals) {

            val totalHeader =
                headerRow.createCell(lastColumn)

            totalHeader.setCellValue("Ukupno")

            totalHeader.cellStyle =
                styles.header as XSSFCellStyle?

        }

        /*
         * RADNICI
         */

        var currentRowIndex =
            headerRowIndex + 1

        data.workers.forEach { worker ->

            val row =
                sheet.createRow(
                    currentRowIndex
                )

            row.heightInPoints =
                22f

            val workerCell =
                row.createCell(0)

            workerCell.setCellValue(
                worker.workerName
            )

            workerCell.cellStyle =
                styles.worker as XSSFCellStyle?

            for (day in 1..daysInMonth) {

                val cell =
                    row.createCell(day)

                cell.setCellValue(

                    worker.dailyValues[day]
                        .orEmpty()

                )

                cell.cellStyle =
                    getValueStyle(
                        workbook,
                        worker.dailyValues[day].orEmpty(),
                        options
                    )

            }

            if (options.includeTotals) {

                val totalCell =
                    row.createCell(lastColumn)

                totalCell.setCellValue(
                    worker.totalHours
                )

                totalCell.cellStyle =
                    styles.total as XSSFCellStyle?

            }

            currentRowIndex++

        }
        if(options.includeLegend){

            currentRowIndex =
                addLegend(

                    sheet = sheet,

                    workbook = workbook,

                    startRow = currentRowIndex + 1,

                    lastColumn = lastColumn

                )

        }
        /*
         * BILJEŠKE
         */
        if(options.includeNotes) {
            val workersWithNotes =
                data.workers.filter {

                    it.notes.isNotEmpty()

                }

            if (workersWithNotes.isNotEmpty()) {

                currentRowIndex += 2

                val notesTitleRow =
                    sheet.createRow(
                        currentRowIndex
                    )

                val notesTitleCell =
                    notesTitleRow.createCell(0)

                notesTitleCell.setCellValue(
                    "BILJEŠKE"
                )

                notesTitleCell.cellStyle =
                    styles.subtitle

                sheet.addMergedRegion(

                    CellRangeAddress(
                        currentRowIndex,
                        currentRowIndex,
                        0,
                        lastColumn
                    )

                )

                currentRowIndex++

                workersWithNotes.forEach { worker ->

                    val workerNoteTitleRow =
                        sheet.createRow(
                            currentRowIndex
                        )

                    val workerNoteTitleCell =
                        workerNoteTitleRow
                            .createCell(0)

                    workerNoteTitleCell.setCellValue(
                        worker.workerName
                    )

                    workerNoteTitleCell.cellStyle =
                        styles.worker as XSSFCellStyle?

                    sheet.addMergedRegion(

                        CellRangeAddress(
                            currentRowIndex,
                            currentRowIndex,
                            0,
                            lastColumn
                        )

                    )

                    currentRowIndex++

                    worker.notes.forEach { note ->

                        val noteRow =
                            sheet.createRow(
                                currentRowIndex
                            )

                        noteRow.heightInPoints =
                            30f

                        val noteCell =
                            noteRow.createCell(0)

                        noteCell.setCellValue(

                            "${note.day.toString().padStart(2, '0')}." +
                                    "${data.month.toString().padStart(2, '0')}." +
                                    "${data.year}. – ${note.text}"

                        )

                        noteCell.cellStyle =
                            styles.note as XSSFCellStyle?

                        sheet.addMergedRegion(

                            CellRangeAddress(
                                currentRowIndex,
                                currentRowIndex,
                                0,
                                lastColumn
                            )

                        )

                        currentRowIndex++

                    }

                    currentRowIndex++

                }

            }
        }
        /*
         * ŠIRINE KOLONA
         */

        sheet.setColumnWidth(

            0,

            25 * 256

        )

        for (column in 1..daysInMonth) {

            sheet.setColumnWidth(

                column,

                4 * 256

            )

        }

        if (options.includeTotals) {

            sheet.setColumnWidth(
                lastColumn,
                10 * 256
            )

        }

        /*
         * ZAMRZAVANJE ZAGLAVLJA
         */

//        sheet.createFreezePane(
//
//            1,
//
//            headerRowIndex + 1
//
//        )

        /*
         * POSTAVKE ZA A4 ŠTAMPU
         */

        sheet.printSetup.apply {

            landscape = true

            paperSize =
                PrintSetup.A4_PAPERSIZE

            fitWidth = 1

            fitHeight = 0

        }

        sheet.fitToPage =
            true

        sheet.autobreaks =
            true

        sheet.setMargin(

            org.apache.poi.ss.usermodel.Sheet.LeftMargin,

            0.25

        )

        sheet.setMargin(

            org.apache.poi.ss.usermodel.Sheet.RightMargin,

            0.25

        )

        sheet.setMargin(

            org.apache.poi.ss.usermodel.Sheet.TopMargin,

            0.4

        )

        sheet.setMargin(

            org.apache.poi.ss.usermodel.Sheet.BottomMargin,

            0.4

        )

        sheet.setRepeatingRows(

            CellRangeAddress(
                headerRowIndex,
                headerRowIndex,
                -1,
                -1
            )

        )
    }


    private fun createWorkersAsColumnsSheet(

        workbook: XSSFWorkbook,

        sheet: org.apache.poi.ss.usermodel.Sheet,

        data: MonthlyExportData,

        options: ExportOptions

    ) {

        val daysInMonth =
            YearMonth.of(
                data.year,
                data.month
            ).lengthOfMonth()

        val lastColumn =
            if (options.includeTotals) {
                data.workers.size + 1
            } else {
                data.workers.size
            }

        val styles =
            ExcelStyles(

                title = createTitleStyle(workbook),

                subtitle = createSubtitleStyle(workbook),

                header = createHeaderStyle(workbook),

                worker = createWorkerStyle(workbook),

                value = createValueStyle(workbook),

                total = createTotalStyle(workbook),

                note = createNoteStyle(workbook)

            )

        /*
         * NASLOV
         */

        val titleRow =
            sheet.createRow(0)

        titleRow.heightInPoints =
            28f

        val titleCell =
            titleRow.createCell(0)

        titleCell.setCellValue(
            "EVIDENCIJA RADNOG VREMENA"
        )

        titleCell.cellStyle =
            styles.title as XSSFCellStyle?

        sheet.addMergedRegion(

            CellRangeAddress(
                0,
                0,
                0,
                lastColumn
            )

        )

        /*
         * PODNASLOV
         */

        val subtitleRow =
            sheet.createRow(1)

        val subtitleCell =
            subtitleRow.createCell(0)

        subtitleCell.setCellValue(

            "${getMonthName(data.month)} ${data.year}."

        )

        subtitleCell.cellStyle =
            styles.subtitle as XSSFCellStyle?

        sheet.addMergedRegion(

            CellRangeAddress(
                1,
                1,
                0,
                lastColumn
            )

        )

        if (options.includeGeneratedDate) {

            val dateRow =
                sheet.createRow(2)

            val dateCell =
                dateRow.createCell(0)

            dateCell.setCellValue(

                "Izvezeno: ${
                    LocalDate.now().format(
                        DateTimeFormatter.ofPattern("dd.MM.yyyy")
                    )
                }"

            )

            dateCell.cellStyle =
                createNoteStyle(workbook)

            sheet.addMergedRegion(

                CellRangeAddress(
                    2,
                    2,
                    0,
                    lastColumn
                )

            )

        }

        /*
         * ZAGLAVLJE TABELE
         */

        val headerRowIndex =

            if (options.includeGeneratedDate) {

                4

            } else {

                3

            }

        val headerRow =
            sheet.createRow(headerRowIndex)

        val dayHeader =
            headerRow.createCell(0)

        dayHeader.setCellValue(
            "Dan"
        )

        dayHeader.cellStyle =
            styles.header as XSSFCellStyle?

        data.workers.forEachIndexed { index, worker ->

            val cell =
                headerRow.createCell(
                    index + 1
                )

            cell.setCellValue(
                worker.workerName
            )

            cell.cellStyle =
                styles.header as XSSFCellStyle?

        }

        var rowIndex = 5


        for(day in 1..daysInMonth){

            val row =
                sheet.createRow(
                    rowIndex
                )


            val dayCell =
                row.createCell(0)

            dayCell.setCellValue(
                day.toDouble()
            )

            dayCell.cellStyle =
                styles.worker as XSSFCellStyle?


            data.workers.forEachIndexed { index, worker ->


                val cell =
                    row.createCell(
                        index + 1
                    )


                cell.setCellValue(

                    worker.dailyValues[day]
                        .orEmpty()

                )


                cell.cellStyle =
                    getValueStyle(
                        workbook,
                        worker.dailyValues[day].orEmpty(),
                        options
                    )


            }


            rowIndex++

        }

        if(options.includeTotals){

            val row =
                sheet.createRow(
                    rowIndex
                )


            val title =
                row.createCell(0)

            title.setCellValue(
                "Ukupno"
            )

            title.cellStyle =
                styles.total as XSSFCellStyle?


            data.workers.forEachIndexed { index, worker ->


                val cell =
                    row.createCell(
                        index + 1
                    )


                cell.setCellValue(
                    worker.totalHours
                )

                cell.cellStyle =
                    styles.total as XSSFCellStyle?

            }

        }
        /*
         * BILJEŠKE
         */
        var currentRowIndex = rowIndex + 1
        if(options.includeLegend){

            currentRowIndex =
                addLegend(

                    sheet = sheet,

                    workbook = workbook,

                    startRow = currentRowIndex + 1,

                    lastColumn = lastColumn

                )

        }
        if(options.includeNotes) {
            val workersWithNotes =
                data.workers.filter {

                    it.notes.isNotEmpty()

                }

            if (workersWithNotes.isNotEmpty()) {

                currentRowIndex += 2

                val notesTitleRow =
                    sheet.createRow(
                        currentRowIndex
                    )

                val notesTitleCell =
                    notesTitleRow.createCell(0)

                notesTitleCell.setCellValue(
                    "BILJEŠKE"
                )

                notesTitleCell.cellStyle =
                    styles.subtitle

                sheet.addMergedRegion(

                    CellRangeAddress(
                        currentRowIndex,
                        currentRowIndex,
                        0,
                        lastColumn
                    )

                )

                currentRowIndex++

                workersWithNotes.forEach { worker ->

                    val workerNoteTitleRow =
                        sheet.createRow(
                            currentRowIndex
                        )

                    val workerNoteTitleCell =
                        workerNoteTitleRow
                            .createCell(0)

                    workerNoteTitleCell.setCellValue(
                        worker.workerName
                    )

                    workerNoteTitleCell.cellStyle =
                        styles.worker as XSSFCellStyle?

                    sheet.addMergedRegion(

                        CellRangeAddress(
                            currentRowIndex,
                            currentRowIndex,
                            0,
                            lastColumn
                        )

                    )

                    currentRowIndex++

                    worker.notes.forEach { note ->

                        val noteRow =
                            sheet.createRow(
                                currentRowIndex
                            )

                        noteRow.heightInPoints =
                            30f

                        val noteCell =
                            noteRow.createCell(0)

                        noteCell.setCellValue(

                            "${note.day.toString().padStart(2, '0')}." +
                                    "${data.month.toString().padStart(2, '0')}." +
                                    "${data.year}. – ${note.text}"

                        )

                        noteCell.cellStyle =
                            styles.note as XSSFCellStyle?

                        sheet.addMergedRegion(

                            CellRangeAddress(
                                currentRowIndex,
                                currentRowIndex,
                                0,
                                lastColumn
                            )

                        )

                        currentRowIndex++

                    }

                    currentRowIndex++

                }

            }
        }

        sheet.setColumnWidth(
            0,
            10 * 256
        )


        for(i in 1..data.workers.size){

            sheet.setColumnWidth(
                i,
                15 * 256
            )

        }

//        sheet.createFreezePane(
//            1,
//            headerRowIndex + 1
//        )

    }


        private fun createTitleStyle(
        workbook: XSSFWorkbook
    ): CellStyle {

        return workbook
            .createCellStyle()
            .apply {

                alignment =
                    HorizontalAlignment.CENTER

                verticalAlignment =
                    VerticalAlignment.CENTER

                val font =
                    workbook.createFont()

                font.bold = true

                font.fontHeightInPoints = 16

                setFont(font)

            }

    }

    private fun createSubtitleStyle(
        workbook: XSSFWorkbook
    ): CellStyle {

        return workbook
            .createCellStyle()
            .apply {

                alignment =
                    HorizontalAlignment.CENTER

                verticalAlignment =
                    VerticalAlignment.CENTER

                val font =
                    workbook.createFont()

                font.bold = true

                font.fontHeightInPoints = 12

                setFont(font)

            }

    }

    private fun createHeaderStyle(
        workbook: XSSFWorkbook
    ): CellStyle {

        return workbook
            .createCellStyle()
            .apply {

                alignment =
                    HorizontalAlignment.CENTER

                verticalAlignment =
                    VerticalAlignment.CENTER

                fillForegroundColor =
                    IndexedColors.GREY_25_PERCENT.index

                fillPattern =
                    FillPatternType.SOLID_FOREGROUND

                setAllBorders(
                    BorderStyle.THIN
                )

                val font =
                    workbook.createFont()

                font.bold = true

                font.fontHeightInPoints = 9

                setFont(font)

            }

    }

    private fun createWorkerStyle(
        workbook: XSSFWorkbook
    ): CellStyle {

        return workbook
            .createCellStyle()
            .apply {

                alignment =
                    HorizontalAlignment.LEFT

                verticalAlignment =
                    VerticalAlignment.CENTER

                setAllBorders(
                    BorderStyle.THIN
                )

                val font =
                    workbook.createFont()

                font.fontHeightInPoints = 9

                setFont(font)

            }

    }

    private fun createValueStyle(
        workbook: XSSFWorkbook
    ): CellStyle {

        return workbook
            .createCellStyle()
            .apply {

                alignment =
                    HorizontalAlignment.CENTER

                verticalAlignment =
                    VerticalAlignment.CENTER

                setAllBorders(
                    BorderStyle.THIN
                )

                val font =
                    workbook.createFont()

                font.fontHeightInPoints = 8

                setFont(font)

            }

    }

    private fun createTotalStyle(
        workbook: XSSFWorkbook
    ): CellStyle {

        return workbook
            .createCellStyle()
            .apply {

                alignment =
                    HorizontalAlignment.CENTER

                verticalAlignment =
                    VerticalAlignment.CENTER

                dataFormat =
                    workbook
                        .createDataFormat()
                        .getFormat("0.##")

                setAllBorders(
                    BorderStyle.THIN
                )

                val font =
                    workbook.createFont()

                font.bold = true

                font.fontHeightInPoints = 9

                setFont(font)

            }

    }

    private fun createNoteStyle(
        workbook: XSSFWorkbook
    ): CellStyle {

        return workbook
            .createCellStyle()
            .apply {

                alignment =
                    HorizontalAlignment.LEFT

                verticalAlignment =
                    VerticalAlignment.TOP

                wrapText = true

                val font =
                    workbook.createFont()

                font.fontHeightInPoints = 9

                setFont(font)

            }

    }

    private fun createHoursStyle(
        workbook: XSSFWorkbook
    ): CellStyle {

        return createValueStyle(workbook).apply {

            fillForegroundColor =
                IndexedColors.LIGHT_GREEN.index

            fillPattern =
                FillPatternType.SOLID_FOREGROUND

        }

    }

    private fun createHolidayStyle(
        workbook: XSSFWorkbook
    ): CellStyle {

        return createValueStyle(workbook).apply {

            fillForegroundColor =
                IndexedColors.ROSE.index

            fillPattern =
                FillPatternType.SOLID_FOREGROUND

        }

    }

    private fun createSickStyle(
        workbook: XSSFWorkbook
    ): CellStyle {

        return createValueStyle(workbook).apply {

            fillForegroundColor =
                IndexedColors.LIGHT_YELLOW.index

            fillPattern =
                FillPatternType.SOLID_FOREGROUND

        }

    }

    private fun createVacationStyle(
        workbook: XSSFWorkbook
    ): CellStyle {

        return createValueStyle(workbook).apply {

            fillForegroundColor =
                IndexedColors.PALE_BLUE.index

            fillPattern =
                FillPatternType.SOLID_FOREGROUND

        }

    }

    private fun getValueStyle(

        workbook: XSSFWorkbook,

        value: String,

        options: ExportOptions

    ): CellStyle {

        if (!options.colored) {

            return createValueStyle(workbook)

        }

        return when (value.trim().uppercase()) {

            "-" ->
                createHolidayStyle(workbook)

            "B" ->
                createSickStyle(workbook)

            "D" ->
                createVacationStyle(workbook)

            else -> {

                if (value.isNotBlank()) {

                    createHoursStyle(workbook)

                } else {

                    createValueStyle(workbook)

                }

            }

        }

    }

    private fun CellStyle.setAllBorders(
        borderStyle: BorderStyle
    ) {

        borderTop =
            borderStyle

        borderBottom =
            borderStyle

        borderLeft =
            borderStyle

        borderRight =
            borderStyle

    }

    private fun addLegend(
        sheet: org.apache.poi.ss.usermodel.Sheet,
        workbook: XSSFWorkbook,
        startRow: Int,
        lastColumn: Int
    ): Int {

        var rowIndex = startRow

        val titleRow =
            sheet.createRow(rowIndex)

        val titleCell =
            titleRow.createCell(0)

        titleCell.setCellValue(
            "LEGENDA"
        )

        titleCell.cellStyle =
            createSubtitleStyle(workbook)

        sheet.addMergedRegion(

            CellRangeAddress(
                rowIndex,
                rowIndex,
                0,
                lastColumn
            )

        )

        rowIndex++


        val legendItems =
            listOf(

                Triple(
                    "Radni dan (sati)",
                    IndexedColors.LIGHT_GREEN.index,
                    "🟩"
                ),

                Triple(
                    "Neradni dan (-)",
                    IndexedColors.ROSE.index,
                    "🟥"
                ),

                Triple(
                    "Bolovanje (B)",
                    IndexedColors.LIGHT_YELLOW.index,
                    "🟨"
                ),

                Triple(
                    "Dopust (D)",
                    IndexedColors.LIGHT_BLUE.index,
                    "🟦"
                )

            )


        legendItems.forEach { item ->

            val row =
                sheet.createRow(
                    rowIndex
                )


            val colorCell =
                row.createCell(0)

            colorCell.setCellValue(
                ""
            )

            val colorStyle =
                workbook.createCellStyle()

            colorStyle.fillForegroundColor =
                item.second

            colorStyle.fillPattern =
                FillPatternType.SOLID_FOREGROUND

            colorStyle.setAllBorders(
                BorderStyle.THIN
            )

            colorCell.cellStyle =
                colorStyle


            val textCell =
                row.createCell(1)

            textCell.setCellValue(
                item.first
            )

            textCell.cellStyle =
                createNoteStyle(workbook)


            rowIndex++

        }


        return rowIndex
    }

    private fun getMonthName(
        month: Int
    ): String {

        return Month.of(month)
            .getDisplayName(
                TextStyle.FULL,
                Locale("bs")
            )
            .replaceFirstChar {

                it.titlecase(
                    Locale("bs")
                )

            }

    }
}

private data class ExcelStyles(

    val title: CellStyle,

    val subtitle: CellStyle,

    val header: CellStyle,

    val worker: CellStyle,

    val value: CellStyle,

    val total: CellStyle,

    val note: CellStyle

)