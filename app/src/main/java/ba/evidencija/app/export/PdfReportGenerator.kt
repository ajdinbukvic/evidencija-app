package ba.evidencija.app.export

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.collections.get
import kotlin.div
import kotlin.math.max
import kotlin.rem
import kotlin.toString

object PdfReportGenerator {

    /*
     * A4 landscape:
     *
     * 842 x 595 PostScript tačaka.
     *
     * Jedna tačka predstavlja 1/72 inča.
     */

    private const val A4_WIDTH = 842

    private const val A4_HEIGHT = 595

    private const val MARGIN = 20f

    private const val TITLE_AREA_HEIGHT = 52f

    private const val TABLE_HEADER_HEIGHT = 24f

    private const val ROW_HEIGHT = 21f

    private const val FOOTER_HEIGHT = 18f

    private const val WORKER_COLUMN_WIDTH = 118f

    private const val TOTAL_COLUMN_WIDTH = 48f

    private fun getPageSize(
        options: ExportOptions
    ): Pair<Int, Int> {


        return when (options.layout) {


            ExportLayout.DAYS_AS_COLUMNS -> {

                Pair(
                    A4_WIDTH,
                    A4_HEIGHT
                )

            }


            ExportLayout.WORKERS_AS_COLUMNS -> {

                Pair(
                    A4_HEIGHT,
                    A4_WIDTH
                )

            }


        }

    }

    fun generate(
        data: MonthlyExportData,
        options: ExportOptions
    ): ByteArray {

        val document = PdfDocument()

        val pageSize =
            getPageSize(options)


        val pageWidth =
            pageSize.first


        val pageHeight =
            pageSize.second

        val output =
            ByteArrayOutputStream()

        try {

            var pageNumber = 1

            val availableHeight =
                pageHeight -
                        MARGIN * 2 -
                        TITLE_AREA_HEIGHT -
                        TABLE_HEADER_HEIGHT -
                        FOOTER_HEIGHT

            val workersPerPage =
                max(
                    1,
                    (availableHeight / ROW_HEIGHT)
                        .toInt()
                )

            val workerChunks =
                if (data.workers.isEmpty()) {

                    listOf(emptyList())

                } else {

                    data.workers.chunked(
                        workersPerPage
                    )
                }

            workerChunks.forEach { workers ->

                createTablePage(

                    document = document,

                    pageNumber = pageNumber,

                    data = data,

                    workers = workers,

                    pageWidth = pageWidth,

                    pageHeight = pageHeight,

                    options = options

                )

                pageNumber++

            }
            if(options.includeNotes) {
                val workersWithNotes =
                    data.workers.filter {

                        it.notes.isNotEmpty()

                    }

                if (workersWithNotes.isNotEmpty()) {

                    pageNumber =
                        createNotesPages(

                            document = document,

                            startPageNumber = pageNumber,

                            data = data,

                            workers = workersWithNotes,

                            options = options

                        )

                }
            }

            document.writeTo(output)

            return output.toByteArray()

        } finally {

            document.close()

            output.close()

        }
    }

    private fun createTablePage(

        document: PdfDocument,

        pageNumber: Int,

        data: MonthlyExportData,

        workers: List<ExportWorkerRow>,

        pageWidth: Int,

        pageHeight: Int,

        options: ExportOptions

    ) {

        val pageInfo =
            PdfDocument.PageInfo.Builder(

                pageWidth,

                pageHeight,

                pageNumber

            ).create()

        val page =
            document.startPage(pageInfo)

        val canvas =
            page.canvas

        val paints =
            createPaints()

        drawDocumentHeader(

            canvas = canvas,

            data = data,

            pageNumber = pageNumber,

            paints = paints,

            pageWidth = pageWidth,

            options = options

        )

        val tableEndY = drawTable(

            canvas = canvas,

            data = data,

            workers = workers,

            startY =
                MARGIN +
                        TITLE_AREA_HEIGHT,

            paints = paints,

            pageWidth = pageWidth,

            options = options

        )

        if (options.includeLegend) {

            drawLegend(

                canvas = canvas,

                x = MARGIN,

                y = tableEndY + 25f,

                paints = paints

            )

        }

        drawFooter(

            canvas = canvas,

            pageNumber = pageNumber,

            paints = paints,

            pageHeight = pageHeight

        )

        document.finishPage(page)

    }

    private fun drawDocumentHeader(

        canvas: Canvas,

        data: MonthlyExportData,

        pageNumber: Int,

        paints: ReportPaints,

        pageWidth:Int,

        options: ExportOptions

    ) {

        val monthName =
            getMonthName(data.month)

        canvas.drawText(

            "EVIDENCIJA RADNOG VREMENA",

            MARGIN,

            MARGIN + 15f,

            paints.title

        )

        canvas.drawText(

            "$monthName ${data.year}.",

            MARGIN,

            MARGIN + 34f,

            paints.subtitle

        )

        if (options.includeGeneratedDate) {

            canvas.drawText(

                "Izvezeno: ${
                    LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                }",

                MARGIN,

                MARGIN + 48f,

                paints.small

            )

        }

        val pageText =
            "Stranica $pageNumber"

        val pageTextWidth =
            paints.small.measureText(
                pageText
            )

        canvas.drawText(

            pageText,

            pageWidth -
                    MARGIN -
                    pageTextWidth,

            MARGIN + 15f,

            paints.small

        )

    }

    private fun drawTable(

        canvas: Canvas,

        data: MonthlyExportData,

        workers: List<ExportWorkerRow>,

        startY: Float,

        paints: ReportPaints,

        pageWidth: Int,

        options: ExportOptions

    ): Float {

        val daysInMonth =
            YearMonth.of(
                data.year,
                data.month
            ).lengthOfMonth()

        when (options.layout) {


            ExportLayout.DAYS_AS_COLUMNS -> {


                return drawDaysAsColumns(

                    canvas = canvas,

                    data = data,

                    workers = workers,

                    startY = startY,

                    paints = paints,

                    pageWidth = pageWidth,

                    options = options

                )


            }


            ExportLayout.WORKERS_AS_COLUMNS -> {


                return drawWorkersAsColumns(

                    canvas = canvas,

                    data = data,

                    workers = workers,

                    startY = startY,

                    paints = paints,

                    pageWidth = pageWidth,

                    options = options

                )


            }

        }
    }

    private fun drawDaysAsColumns(

        canvas: Canvas,

        data: MonthlyExportData,

        workers: List<ExportWorkerRow>,

        startY: Float,

        paints: ReportPaints,

        pageWidth: Int,

        options: ExportOptions

    ): Float {
        val daysInMonth =
            YearMonth.of(
                data.year,
                data.month
            ).lengthOfMonth()

        val tableWidth =
            pageWidth -
                    MARGIN * 2

        val daysTotalWidth =
            if (options.includeTotals) {

                tableWidth -
                        WORKER_COLUMN_WIDTH -
                        TOTAL_COLUMN_WIDTH

            } else {

                tableWidth -
                        WORKER_COLUMN_WIDTH

            }

        val dayColumnWidth =
            daysTotalWidth /
                    daysInMonth

        var currentX =
            MARGIN

        var currentY =
            startY

        drawCell(

            canvas = canvas,

            text = "Radnik",

            x = currentX,

            y = currentY,

            width = WORKER_COLUMN_WIDTH,

            height = TABLE_HEADER_HEIGHT,

            textPaint = paints.headerText,

            borderPaint = paints.border,

            backgroundPaint =
                paints.headerBackground,

            alignLeft = true

        )

        currentX +=
            WORKER_COLUMN_WIDTH

        for (day in 1..daysInMonth) {

            drawCell(

                canvas = canvas,

                text = day.toString(),

                x = currentX,

                y = currentY,

                width = dayColumnWidth,

                height =
                    TABLE_HEADER_HEIGHT,

                textPaint =
                    paints.headerSmallText,

                borderPaint =
                    paints.border,

                backgroundPaint =
                    paints.headerBackground

            )

            currentX +=
                dayColumnWidth

        }
        if (options.includeTotals) {
            drawCell(

                canvas = canvas,

                text = "Ukupno",

                x = currentX,

                y = currentY,

                width = TOTAL_COLUMN_WIDTH,

                height = TABLE_HEADER_HEIGHT,

                textPaint = paints.headerText,

                borderPaint = paints.border,

                backgroundPaint =
                    paints.headerBackground

            )
        }

        currentY +=
            TABLE_HEADER_HEIGHT

        workers.forEachIndexed { index, worker ->

            currentX = MARGIN

            val background =

                if (index % 2 == 0) {

                    paints.whiteBackground

                } else {

                    paints.alternateBackground

                }

            drawCell(

                canvas = canvas,

                text = worker.workerName,

                x = currentX,

                y = currentY,

                width = WORKER_COLUMN_WIDTH,

                height = ROW_HEIGHT,

                textPaint = paints.normal,

                borderPaint = paints.border,

                backgroundPaint = background,

                alignLeft = true

            )

            currentX +=
                WORKER_COLUMN_WIDTH

            for (day in 1..daysInMonth) {

                val dayValue =
                    worker.dailyValues[day]
                        .orEmpty()


                val cellBackground =
                    getCellBackground(
                        value = dayValue,
                        defaultBackground = background,
                        options = options
                    )

                drawCell(

                    canvas = canvas,

                    text =
                        worker.dailyValues[day]
                            .orEmpty(),

                    x = currentX,

                    y = currentY,

                    width = dayColumnWidth,

                    height = ROW_HEIGHT,

                    textPaint = paints.cellText,

                    borderPaint =
                        paints.border,

                    backgroundPaint =
                        cellBackground

                )

                currentX +=
                    dayColumnWidth

            }
            if (options.includeTotals) {

                drawCell(

                    canvas = canvas,

                    text =
                        formatHours(
                            worker.totalHours
                        ),

                    x = currentX,

                    y = currentY,

                    width = TOTAL_COLUMN_WIDTH,

                    height = ROW_HEIGHT,

                    textPaint = paints.normalBold,

                    borderPaint = paints.border,

                    backgroundPaint =
                        background

                )
            }

            currentY +=
                ROW_HEIGHT

        }
        return currentY + ROW_HEIGHT
    }

private fun drawWorkersAsColumns(

    canvas: Canvas,

    data: MonthlyExportData,

    workers:List<ExportWorkerRow>,

    startY:Float,

    paints:ReportPaints,

    pageWidth:Int,

    options: ExportOptions

): Float {
    val daysInMonth =
        YearMonth.of(
            data.year,
            data.month
        ).lengthOfMonth()


    val tableWidth =
        pageWidth -
                MARGIN * 2


    val dayColumnWidth =
        70f

    val totalColumnWidth =
        60f


    val workerColumnWidth =

        if(workers.isEmpty()) {

            tableWidth - dayColumnWidth - totalColumnWidth

        } else {

            (tableWidth -
                    dayColumnWidth -
                    totalColumnWidth) /
                    workers.size

        }

    var currentX =
        MARGIN


    var currentY =
        startY

    drawCell(

        canvas,

        "Dan",

        currentX,

        currentY,

        dayColumnWidth,

        TABLE_HEADER_HEIGHT,

        paints.headerText,

        paints.border,

        paints.headerBackground

    )

    currentX += dayColumnWidth

    workers.forEach {

        drawCell(

            canvas,

            it.workerName,

            currentX,

            currentY,

            workerColumnWidth,

            TABLE_HEADER_HEIGHT,

            paints.headerSmallText,

            paints.border,

            paints.headerBackground

        )


        currentX += workerColumnWidth

    }

    currentY += TABLE_HEADER_HEIGHT

    for (day in 1..daysInMonth) {


        currentX = MARGIN


        drawCell(

            canvas,

            day.toString(),

            currentX,

            currentY,

            dayColumnWidth,

            ROW_HEIGHT,

            paints.normal,

            paints.border,

            paints.whiteBackground

        )


        currentX += dayColumnWidth



        workers.forEach { worker ->

            val dayValue =
                worker.dailyValues[day]
                    .orEmpty()


            val cellBackground =
                getCellBackground(

                    value = dayValue,

                    defaultBackground =
                        paints.whiteBackground,

                    options = options

                )

            drawCell(

                canvas,

                worker.dailyValues[day]
                    .orEmpty(),

                currentX,

                currentY,

                workerColumnWidth,

                ROW_HEIGHT,

                paints.cellText,

                paints.border,

                cellBackground

            )


            currentX += workerColumnWidth

        }

        currentY += ROW_HEIGHT

    }

    currentX = MARGIN
    if(options.includeTotals) {
        drawCell(

            canvas,

            "Ukupno",

            currentX,

            currentY,

            dayColumnWidth,

            ROW_HEIGHT,

            paints.normalBold,

            paints.border,

            paints.headerBackground

        )


        currentX += dayColumnWidth


        workers.forEach { worker ->


            drawCell(

                canvas,

                formatHours(
                    worker.totalHours
                ),

                currentX,

                currentY,

                workerColumnWidth,

                ROW_HEIGHT,

                paints.normalBold,

                paints.border,

                paints.headerBackground

            )


            currentX += workerColumnWidth

        }
    }
    return currentY
}

    private fun createNotesPages(

        document: PdfDocument,

        startPageNumber: Int,

        data: MonthlyExportData,

        workers: List<ExportWorkerRow>,

        options: ExportOptions

    ): Int {

        val pageSize =
            getPageSize(options)

        val pageWidth =
            pageSize.first

        val pageHeight =
            pageSize.second

        var pageNumber =
            startPageNumber

        var page =
            startNotesPage(

                document = document,

                pageNumber = pageNumber,

                data = data,

                options = options

            )

        var canvas =
            page.canvas

        val paints =
            createPaints()

        var currentY =
            MARGIN +
                    TITLE_AREA_HEIGHT

        val bottomLimit =
            pageHeight -
                    MARGIN -
                    FOOTER_HEIGHT

        workers.forEach { worker ->

            val requiredWorkerHeaderHeight =
                25f

            if (
                currentY +
                requiredWorkerHeaderHeight >
                bottomLimit
            ) {

                drawFooter(
                    canvas,
                    pageNumber,
                    paints,
                    A4_HEIGHT
                )

                document.finishPage(page)

                pageNumber++

                page =
                    startNotesPage(

                        document,

                        pageNumber,

                        data,

                        options

                    )

                canvas =
                    page.canvas

                currentY =
                    MARGIN +
                            TITLE_AREA_HEIGHT

            }

            canvas.drawText(

                worker.workerName,

                MARGIN,

                currentY,

                paints.subtitle

            )

            currentY += 15f

            worker.notes.forEach { note ->

                val prefix =
                    "${note.day.toString().padStart(2, '0')}." +
                            "${data.month.toString().padStart(2, '0')}." +
                            "${data.year}. – "

                val lines =
                    wrapText(

                        text = prefix + note.text,

                        paint = paints.normal,

                        maxWidth =
                            pageWidth -
                                    MARGIN * 2

                    )

                val requiredHeight =
                    lines.size * 12f + 6f

                if (
                    currentY +
                    requiredHeight >
                    bottomLimit
                ) {

                    drawFooter(
                        canvas,
                        pageNumber,
                        paints,
                        A4_HEIGHT
                    )

                    document.finishPage(page)

                    pageNumber++

                    page =
                        startNotesPage(

                            document,

                            pageNumber,

                            data,

                            options

                        )

                    canvas =
                        page.canvas

                    currentY =
                        MARGIN +
                                TITLE_AREA_HEIGHT

                    canvas.drawText(

                        worker.workerName +
                                " – nastavak",

                        MARGIN,

                        currentY,

                        paints.subtitle

                    )

                    currentY += 15f

                }

                lines.forEach { line ->

                    canvas.drawText(

                        line,

                        MARGIN + 8f,

                        currentY,

                        paints.normal

                    )

                    currentY += 12f

                }

                currentY += 6f

            }

            currentY += 8f

        }

        drawFooter(
            canvas,
            pageNumber,
            paints,
            A4_HEIGHT
        )

        document.finishPage(page)

        return pageNumber + 1

    }

    private fun getCellBackground(
        value: String,
        defaultBackground: Paint,
        options: ExportOptions
    ): Paint {

        if (!options.colored) {
            return defaultBackground
        }

        return when(value.trim().uppercase()) {

            "-" -> createColorPaint(
                Color.rgb(255, 200, 200)
            )

            "B" -> createColorPaint(
                Color.rgb(255, 235, 120)
            )

            "D" -> createColorPaint(
                Color.rgb(180, 220, 255)
            )

            else -> {

                if (value.isNotBlank()) {

                    createColorPaint(
                        Color.rgb(190, 240, 190)
                    )

                } else {

                    defaultBackground

                }

            }
        }
    }


    private fun createColorPaint(
        color:Int
    ): Paint {

        return Paint().apply {

            this.color = color

            style = Paint.Style.FILL

        }

    }

    private fun getCellTextPaint(
        value: String,
        options: ExportOptions,
        paints: ReportPaints
    ): Paint {

        if (!options.colored) {
            return paints.cellText
        }


        return when {

            value == "-" -> {

                Paint(paints.cellText).apply {
                    color = Color.RED
                }

            }


            value.equals("B", ignoreCase = true) -> {

                Paint(paints.cellText).apply {
                    color = Color.YELLOW
                }

            }


            value.equals("D", ignoreCase = true) -> {

                Paint(paints.cellText).apply {
                    color = Color.rgb(
                        120,
                        200,
                        255
                    )
                }

            }


            value.matches(
                Regex("\\d+(\\.\\d+)?")
            ) -> {

                Paint(paints.cellText).apply {
                    color = Color.GREEN
                }

            }


            else -> {

                paints.cellText

            }

        }

    }

    private fun drawLegend(

        canvas: Canvas,

        x: Float,

        y: Float,

        paints: ReportPaints

    ) {

        val boxSize = 10f

        val textX =
            x + boxSize + 5f


        canvas.drawRect(

            x,

            y,

            x + boxSize,

            y + boxSize,

            createColorPaint(
                Color.rgb(190, 240, 190)
            )

        )

        canvas.drawText(

            "Radni dan (sati)",

            textX,

            y + 9f,

            paints.small

        )


        canvas.drawRect(

            x,

            y + 15f,

            x + boxSize,

            y + 15f + boxSize,

            createColorPaint(
                Color.rgb(255, 200, 200)
            )

        )

        canvas.drawText(

            "Neradni dan (-)",

            textX,

            y + 24f,

            paints.small

        )


        canvas.drawRect(

            x,

            y + 30f,

            x + boxSize,

            y + 30f + boxSize,

            createColorPaint(
                Color.rgb(255, 235, 120)
            )

        )

        canvas.drawText(

            "Bolovanje (B)",

            textX,

            y + 39f,

            paints.small

        )


        canvas.drawRect(

            x,

            y + 45f,

            x + boxSize,

            y + 45f + boxSize,

            createColorPaint(
                Color.rgb(180, 220, 255)
            )

        )

        canvas.drawText(

            "Dopust (D)",

            textX,

            y + 54f,

            paints.small

        )

    }

    private fun startNotesPage(

        document: PdfDocument,

        pageNumber: Int,

        data: MonthlyExportData,

        options: ExportOptions

    ): PdfDocument.Page {

        val pageSize =
            getPageSize(options)


        val pageInfo =
            PdfDocument.PageInfo.Builder(

                pageSize.first,

                pageSize.second,

                pageNumber

            ).create()

        val page =
            document.startPage(pageInfo)

        val paints =
            createPaints()

        page.canvas.drawText(

            "BILJEŠKE – " +
                    getMonthName(data.month) +
                    " ${data.year}.",

            MARGIN,

            MARGIN + 18f,

            paints.title

        )

        return page

    }

    private fun drawCell(

        canvas: Canvas,

        text: String,

        x: Float,

        y: Float,

        width: Float,

        height: Float,

        textPaint: Paint,

        borderPaint: Paint,

        backgroundPaint: Paint,

        alignLeft: Boolean = false

    ) {

        canvas.drawRect(

            x,

            y,

            x + width,

            y + height,

            backgroundPaint

        )

        canvas.drawRect(

            x,

            y,

            x + width,

            y + height,

            borderPaint

        )

        val displayedText =
            ellipsize(

                text = text,

                paint = textPaint,

                maxWidth = width - 5f

            )

        val textWidth =
            textPaint.measureText(
                displayedText
            )

        val textX =

            if (alignLeft) {

                x + 3f

            } else {

                x +
                        (
                                width -
                                        textWidth
                                ) / 2f
            }

        val metrics =
            textPaint.fontMetrics

        val textY =
            y +
                    height / 2f -
                    (
                            metrics.ascent +
                                    metrics.descent
                            ) / 2f

        canvas.save()

        canvas.clipRect(

            x + 1f,

            y + 1f,

            x + width - 1f,

            y + height - 1f

        )

        canvas.drawText(

            displayedText,

            textX,

            textY,

            textPaint

        )

        canvas.restore()

    }

    private fun drawFooter(

        canvas: Canvas,

        pageNumber:Int,

        paints:ReportPaints,

        pageHeight:Int

    ) {

        val text =
            "Evidencija radnog vremena – stranica $pageNumber"

        canvas.drawText(

            text,

            MARGIN,

            pageHeight - 8f,

            paints.small

        )

    }

    private fun ellipsize(

        text: String,

        paint: Paint,

        maxWidth: Float

    ): String {

        if (
            paint.measureText(text) <=
            maxWidth
        ) {
            return text
        }

        var result =
            text

        while (
            result.isNotEmpty() &&
            paint.measureText("$result…") >
            maxWidth
        ) {

            result =
                result.dropLast(1)

        }

        return "$result…"

    }

    private fun wrapText(

        text: String,

        paint: Paint,

        maxWidth: Float

    ): List<String> {

        if (text.isBlank()) {
            return emptyList()
        }

        val words =
            text.split(
                Regex("\\s+")
            )

        val lines =
            mutableListOf<String>()

        var currentLine =
            StringBuilder()

        words.forEach { word ->

            val candidate =

                if (currentLine.isEmpty()) {

                    word

                } else {

                    "$currentLine $word"

                }

            if (
                paint.measureText(candidate) <=
                maxWidth
            ) {

                if (currentLine.isNotEmpty()) {

                    currentLine.append(" ")

                }

                currentLine.append(word)

            } else {

                if (currentLine.isNotEmpty()) {

                    lines +=
                        currentLine.toString()

                }

                currentLine =
                    StringBuilder(word)

            }

        }

        if (currentLine.isNotEmpty()) {

            lines +=
                currentLine.toString()

        }

        return lines

    }

    private fun createPaints():
            ReportPaints {

        return ReportPaints(

            title =
                Paint(
                    Paint.ANTI_ALIAS_FLAG
                ).apply {

                    color = Color.BLACK

                    textSize = 15f

                    typeface =
                        Typeface.create(
                            Typeface.DEFAULT,
                            Typeface.BOLD
                        )

                },

            subtitle =
                Paint(
                    Paint.ANTI_ALIAS_FLAG
                ).apply {

                    color = Color.BLACK

                    textSize = 10f

                    typeface =
                        Typeface.create(
                            Typeface.DEFAULT,
                            Typeface.BOLD
                        )

                },

            normal =
                Paint(
                    Paint.ANTI_ALIAS_FLAG
                ).apply {

                    color = Color.BLACK

                    textSize = 7f

                },

            normalBold =
                Paint(
                    Paint.ANTI_ALIAS_FLAG
                ).apply {

                    color = Color.BLACK

                    textSize = 7f

                    typeface =
                        Typeface.create(
                            Typeface.DEFAULT,
                            Typeface.BOLD
                        )

                },

            cellText =
                Paint(
                    Paint.ANTI_ALIAS_FLAG
                ).apply {

                    color = Color.BLACK

                    textSize = 6.5f

                },

            headerText =
                Paint(
                    Paint.ANTI_ALIAS_FLAG
                ).apply {

                    color = Color.BLACK

                    textSize = 7f

                    typeface =
                        Typeface.create(
                            Typeface.DEFAULT,
                            Typeface.BOLD
                        )

                },

            headerSmallText =
                Paint(
                    Paint.ANTI_ALIAS_FLAG
                ).apply {

                    color = Color.BLACK

                    textSize = 6f

                    typeface =
                        Typeface.create(
                            Typeface.DEFAULT,
                            Typeface.BOLD
                        )

                },

            small =
                Paint(
                    Paint.ANTI_ALIAS_FLAG
                ).apply {

                    color =
                        Color.DKGRAY

                    textSize = 6f

                },

            border =
                Paint(
                    Paint.ANTI_ALIAS_FLAG
                ).apply {

                    color = Color.BLACK

                    style =
                        Paint.Style.STROKE

                    strokeWidth = 0.55f

                },

            headerBackground =
                Paint().apply {

                    color =
                        Color.rgb(
                            220,
                            220,
                            220
                        )

                    style =
                        Paint.Style.FILL

                },

            alternateBackground =
                Paint().apply {

                    color =
                        Color.rgb(
                            245,
                            245,
                            245
                        )

                    style =
                        Paint.Style.FILL

                },

            whiteBackground =
                Paint().apply {

                    color = Color.WHITE

                    style =
                        Paint.Style.FILL

                }

        )

    }

    private fun formatHours(
        hours: Double
    ): String {

        return if (
            hours % 1.0 == 0.0
        ) {

            hours.toInt().toString()

        } else {

            String.format(
                Locale.US,
                "%.2f",
                hours
            )

        }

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

                if (it.isLowerCase()) {

                    it.titlecase(
                        Locale("bs")
                    )

                } else {

                    it.toString()

                }

            }

    }

    private data class ReportPaints(

        val title: Paint,

        val subtitle: Paint,

        val normal: Paint,

        val normalBold: Paint,

        val cellText: Paint,

        val headerText: Paint,

        val headerSmallText: Paint,

        val small: Paint,

        val border: Paint,

        val headerBackground: Paint,

        val alternateBackground: Paint,

        val whiteBackground: Paint

    )
}

