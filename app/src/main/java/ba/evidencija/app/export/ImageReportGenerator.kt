package ba.evidencija.app.export

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import java.io.ByteArrayOutputStream
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.max

object ImageReportGenerator {

    private const val IMAGE_WIDTH =
        2480

    private const val MARGIN =
        60f

    private const val TITLE_HEIGHT =
        170f

    private const val HEADER_HEIGHT =
        75f

    private const val ROW_HEIGHT =
        65f

    private const val NOTES_TITLE_HEIGHT =
        80f

    fun generate(
        data: MonthlyExportData,
        options: ExportOptions
    ): ByteArray {

        val daysInMonth =
            YearMonth.of(
                data.year,
                data.month
            ).lengthOfMonth()

        val noteCount =
            data.workers.sumOf {

                it.notes.size

            }

        val notesHeight =

            if (noteCount == 0) {

                0f

            } else {

                NOTES_TITLE_HEIGHT +
                        noteCount * 55f +
                        data.workers.count {
                            it.notes.isNotEmpty()
                        } * 45f
            }

        val legendHeight =

            if(options.includeLegend) {

                230f

            } else {

                0f

            }

        var tableRows =
            when(options.layout){

                ExportLayout.DAYS_AS_COLUMNS -> {

                    data.workers.size

                }


                ExportLayout.WORKERS_AS_COLUMNS -> {

                    daysInMonth + 10

                }

            }
        if(options.includeNotes) tableRows += 10

        val imageHeight =
            max(

                1200,

                (
                        MARGIN * 2 +
                                TITLE_HEIGHT +
                                HEADER_HEIGHT +
                                tableRows *
                                ROW_HEIGHT +
                                legendHeight +
                                notesHeight
                        ).toInt()

            )

        val bitmap =
            Bitmap.createBitmap(

                IMAGE_WIDTH,

                imageHeight,

                Bitmap.Config.ARGB_8888

            )

        val canvas =
            Canvas(bitmap)

        canvas.drawColor(
            Color.WHITE
        )

        val titlePaint =
            Paint(
                Paint.ANTI_ALIAS_FLAG
            ).apply {

                color = Color.BLACK

                textSize = 52f

                typeface =
                    Typeface.create(
                        Typeface.DEFAULT,
                        Typeface.BOLD
                    )

            }

        val subtitlePaint =
            Paint(
                Paint.ANTI_ALIAS_FLAG
            ).apply {

                color = Color.BLACK

                textSize = 34f

                typeface =
                    Typeface.create(
                        Typeface.DEFAULT,
                        Typeface.BOLD
                    )

            }

        val normalPaint =
            Paint(
                Paint.ANTI_ALIAS_FLAG
            ).apply {

                color = Color.BLACK

                textSize = 24f

            }

        val smallPaint =
            Paint(
                Paint.ANTI_ALIAS_FLAG
            ).apply {

                color = Color.BLACK

                textSize = 20f

            }

        val headerPaint =
            Paint(
                Paint.ANTI_ALIAS_FLAG
            ).apply {

                color = Color.BLACK

                textSize = 22f

                typeface =
                    Typeface.create(
                        Typeface.DEFAULT,
                        Typeface.BOLD
                    )

            }

        val linePaint =
            Paint(
                Paint.ANTI_ALIAS_FLAG
            ).apply {

                color = Color.BLACK

                style =
                    Paint.Style.STROKE

                strokeWidth = 2f

            }

        val headerBackground =
            Paint().apply {

                color =
                    Color.rgb(
                        220,
                        220,
                        220
                    )

                style =
                    Paint.Style.FILL

            }

        canvas.drawText(

            "EVIDENCIJA RADNOG VREMENA",

            MARGIN,

            MARGIN + 52f,

            titlePaint

        )

        canvas.drawText(

            "${getMonthName(data.month)} ${data.year}.",

            MARGIN,

            MARGIN + 105f,

            subtitlePaint

        )

        if (options.includeGeneratedDate) {

            val datePaint =
                Paint(
                    Paint.ANTI_ALIAS_FLAG
                ).apply {

                    color = Color.DKGRAY

                    textSize = 24f

                }


            canvas.drawText(

                "Izvezeno: ${
                    java.time.LocalDate.now()
                        .format(
                            java.time.format.DateTimeFormatter.ofPattern(
                                "dd.MM.yyyy"
                            )
                        )
                }",

                MARGIN,

                MARGIN + 140f,

                datePaint

            )

        }

        val tableEndY =
            when(options.layout){

                ExportLayout.DAYS_AS_COLUMNS -> {

                    drawDaysAsColumns(

                        canvas = canvas,

                        data = data,

                        startY = MARGIN + TITLE_HEIGHT,

                        headerPaint = headerPaint,

                        normalPaint = normalPaint,

                        smallPaint = smallPaint,

                        linePaint = linePaint,

                        headerBackground = headerBackground,

                        options = options

                    )

                }


                ExportLayout.WORKERS_AS_COLUMNS -> {

                    drawWorkersAsColumns(

                        canvas = canvas,

                        data = data,

                        startY = MARGIN + TITLE_HEIGHT,

                        headerPaint = headerPaint,

                        normalPaint = normalPaint,

                        smallPaint = smallPaint,

                        linePaint = linePaint,

                        headerBackground = headerBackground,

                        options = options

                    )

                }

            }

        var currentY = tableEndY

        if(options.includeLegend){

            currentY += 40f


            drawLegend(

                canvas,

                MARGIN,

                currentY

            )


            currentY += 180f

        }
        if(options.includeNotes) {
            val workersWithNotes =
                data.workers.filter {

                    it.notes.isNotEmpty()

                }

            if (workersWithNotes.isNotEmpty()) {

                currentY += 65f

                canvas.drawText(

                    "BILJEŠKE",

                    MARGIN,

                    currentY,

                    subtitlePaint

                )

                currentY += 55f

                workersWithNotes.forEach { worker ->

                    canvas.drawText(

                        worker.workerName,

                        MARGIN,

                        currentY,

                        headerPaint

                    )

                    currentY += 40f

                    worker.notes.forEach { note ->

                        val text =
                            "${note.day.toString().padStart(2, '0')}." +
                                    "${data.month.toString().padStart(2, '0')}." +
                                    "${data.year}. – ${note.text}"

                        canvas.drawText(

                            text,

                            MARGIN + 25f,

                            currentY,

                            normalPaint

                        )

                        currentY += 45f

                    }

                    currentY += 15f

                }

            }
        }
        val output =
            ByteArrayOutputStream()

        try {

            bitmap.compress(

                Bitmap.CompressFormat.PNG,

                100,

                output

            )

            return output.toByteArray()

        } finally {

            bitmap.recycle()

            output.close()

        }

    }

    private fun drawDaysAsColumns(

        canvas: Canvas,

        data: MonthlyExportData,

        startY: Float,

        headerPaint: Paint,

        normalPaint: Paint,

        smallPaint: Paint,

        linePaint: Paint,

        headerBackground: Paint,

        options: ExportOptions

    ): Float {


        val daysInMonth =
            YearMonth.of(
                data.year,
                data.month
            ).lengthOfMonth()


        val tableWidth =
            IMAGE_WIDTH -
                    MARGIN * 2


        val workerColumnWidth =
            390f


        val totalColumnWidth =
            150f


        val dayColumnWidth =
            (
                    tableWidth -
                            workerColumnWidth -
                            totalColumnWidth
                    ) / daysInMonth



        var currentX =
            MARGIN


        var currentY =
            startY



        drawCell(

            canvas,
            "Radnik",
            currentX,
            currentY,
            workerColumnWidth,
            HEADER_HEIGHT,
            headerPaint,
            linePaint,
            headerBackground,
            true

        )


        currentX += workerColumnWidth



        for(day in 1..daysInMonth){

            drawCell(

                canvas,
                day.toString(),
                currentX,
                currentY,
                dayColumnWidth,
                HEADER_HEIGHT,
                smallPaint,
                linePaint,
                headerBackground

            )


            currentX += dayColumnWidth

        }



        if(options.includeTotals) {

            drawCell(

                canvas,
                "Ukupno",
                currentX,
                currentY,
                totalColumnWidth,
                HEADER_HEIGHT,
                headerPaint,
                linePaint,
                headerBackground

            )

        }


        currentY += HEADER_HEIGHT



        data.workers.forEach { worker ->


            currentX = MARGIN


            drawCell(

                canvas,
                worker.workerName,
                currentX,
                currentY,
                workerColumnWidth,
                ROW_HEIGHT,
                normalPaint,
                linePaint,
                Paint().apply {
                    color = Color.WHITE
                },
                true

            )


            currentX += workerColumnWidth



            for(day in 1..daysInMonth){


                val value =
                    worker.dailyValues[day]
                        .orEmpty()


                drawCell(

                    canvas,
                    value,
                    currentX,
                    currentY,
                    dayColumnWidth,
                    ROW_HEIGHT,
                    smallPaint,
                    linePaint,
                    getCellBackground(
                        value,
                        Color.WHITE,
                        options
                    )

                )


                currentX += dayColumnWidth

            }


            if(options.includeTotals) {
                drawCell(

                    canvas,

                    formatHours(
                        worker.totalHours
                    ),

                    currentX,

                    currentY,

                    totalColumnWidth,

                    ROW_HEIGHT,

                    normalPaint,

                    linePaint,

                    Paint().apply {
                        color = Color.WHITE
                    }

                )
            }

            currentY += ROW_HEIGHT

        }


        return currentY

    }

    private fun drawWorkersAsColumns(

        canvas: Canvas,

        data: MonthlyExportData,

        startY: Float,

        headerPaint: Paint,

        normalPaint: Paint,

        smallPaint: Paint,

        linePaint: Paint,

        headerBackground: Paint,

        options: ExportOptions

    ): Float {


        val daysInMonth =
            YearMonth.of(
                data.year,
                data.month
            ).lengthOfMonth()


        val tableWidth =
            IMAGE_WIDTH -
                    MARGIN * 2


        val dayColumnWidth =
            120f


        val workerColumnWidth =
            (
                    tableWidth -
                            dayColumnWidth
                    ) / data.workers.size



        var currentX =
            MARGIN


        var currentY =
            startY



        // HEADER - Dan

        drawCell(

            canvas,

            "Dan",

            currentX,

            currentY,

            dayColumnWidth,

            HEADER_HEIGHT,

            headerPaint,

            linePaint,

            headerBackground

        )


        currentX += dayColumnWidth



        // HEADER - radnici

        data.workers.forEach { worker ->


            drawCell(

                canvas,

                worker.workerName,

                currentX,

                currentY,

                workerColumnWidth,

                HEADER_HEIGHT,

                smallPaint,

                linePaint,

                headerBackground

            )


            currentX += workerColumnWidth

        }



        currentY += HEADER_HEIGHT



        // REDOVI - dani

        for(day in 1..daysInMonth){


            currentX = MARGIN



            drawCell(

                canvas,

                day.toString(),

                currentX,

                currentY,

                dayColumnWidth,

                ROW_HEIGHT,

                normalPaint,

                linePaint,

                Color.WHITE.toPaint()

            )


            currentX += dayColumnWidth



            data.workers.forEach { worker ->


                val value =
                    worker.dailyValues[day]
                        .orEmpty()


                drawCell(

                    canvas,

                    value,

                    currentX,

                    currentY,

                    workerColumnWidth,

                    ROW_HEIGHT,

                    smallPaint,

                    linePaint,

                    getCellBackground(
                        value,
                        Color.WHITE,
                        options
                    )

                )


                currentX += workerColumnWidth

            }



            currentY += ROW_HEIGHT

        }



        // UKUPNO RED

        if(options.includeTotals) {

            currentX = MARGIN


            drawCell(

                canvas,

                "Ukupno",

                currentX,

                currentY,

                dayColumnWidth,

                ROW_HEIGHT,

                normalPaint,

                linePaint,

                headerBackground

            )


            currentX += dayColumnWidth



            data.workers.forEach { worker ->


                drawCell(

                    canvas,

                    formatHours(
                        worker.totalHours
                    ),

                    currentX,

                    currentY,

                    workerColumnWidth,

                    ROW_HEIGHT,

                    normalPaint,

                    linePaint,

                    headerBackground

                )


                currentX += workerColumnWidth

            }
        }


        return currentY + ROW_HEIGHT

    }

    private fun Int.toPaint(): Paint {

        return Paint().apply {

            color = this@toPaint

            style = Paint.Style.FILL

        }

    }

    private fun getCellBackground(
        value: String,
        defaultColor: Int,
        options: ExportOptions
    ): Paint {

        if (!options.colored) {

            return Paint().apply {

                color = defaultColor

                style = Paint.Style.FILL

            }

        }


        val color = when(value.trim().uppercase()) {


            "-" -> {

                Color.rgb(
                    255,
                    200,
                    200
                )

            }


            "B" -> {

                Color.rgb(
                    255,
                    235,
                    120
                )

            }


            "D" -> {

                Color.rgb(
                    180,
                    220,
                    255
                )

            }


            else -> {

                if(value.isNotBlank()) {

                    Color.rgb(
                        190,
                        240,
                        190
                    )

                } else {

                    defaultColor

                }

            }

        }


        return Paint().apply {

            this.color = color

            style = Paint.Style.FILL

        }

    }

    private fun drawLegend(

        canvas: Canvas,

        x: Float,

        y: Float

    ) {

        val boxSize = 25f

        val textPaint =
            Paint(
                Paint.ANTI_ALIAS_FLAG
            ).apply {

                color = Color.BLACK

                textSize = 24f

            }


        fun drawItem(
            color:Int,
            text:String,
            offsetY:Float
        ){

            val boxPaint =
                Paint().apply {

                    this.color = color

                    style =
                        Paint.Style.FILL

                }


            canvas.drawRect(

                x,

                y + offsetY,

                x + boxSize,

                y + offsetY + boxSize,

                boxPaint

            )


            canvas.drawText(

                text,

                x + boxSize + 15f,

                y + offsetY + 22f,

                textPaint

            )

        }


        drawItem(

            Color.rgb(
                190,
                240,
                190
            ),

            "Radni dan (sati)",

            0f

        )


        drawItem(

            Color.rgb(
                255,
                200,
                200
            ),

            "Neradni dan (-)",

            45f

        )


        drawItem(

            Color.rgb(
                255,
                235,
                120
            ),

            "Bolovanje (B)",

            90f

        )


        drawItem(

            Color.rgb(
                180,
                220,
                255
            ),

            "Dopust (D)",

            135f

        )

    }

    private fun drawCell(

        canvas: Canvas,

        text: String,

        x: Float,

        y: Float,

        width: Float,

        height: Float,

        textPaint: Paint,

        linePaint: Paint,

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
            linePaint

        )

        val displayedText =
            ellipsize(

                text,
                textPaint,
                width - 12f

            )

        val textWidth =
            textPaint.measureText(
                displayedText
            )

        val textX =

            if (alignLeft) {

                x + 8f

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

            x + 2f,
            y + 2f,
            x + width - 2f,
            y + height - 2f

        )

        canvas.drawText(

            displayedText,

            textX,

            textY,

            textPaint

        )

        canvas.restore()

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

                it.titlecase(
                    Locale("bs")
                )

            }

    }
}