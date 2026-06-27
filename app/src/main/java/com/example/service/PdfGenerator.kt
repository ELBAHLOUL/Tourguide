package com.example.service

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import com.example.data.model.TrailEntity
import com.example.data.model.TrailImageEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfGenerator {

    fun generateTrailPdf(
        context: Context,
        trail: TrailEntity,
        images: List<TrailImageEntity>,
        guideName: String,
        guideLevel: String,
        distanceLabel: String,
        elevationLabel: String
    ): File? {
        val pdfDocument = PdfDocument()
        val pageWidth = 595 // A4 width in points
        val pageHeight = 842 // A4 height in points
        var pageNumber = 1

        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas

        // Paints
        val titlePaint = Paint().apply {
            color = Color.parseColor("#2D5A27") // Deep Forest Green
            textSize = 22f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val headerTextPaint = Paint().apply {
            color = Color.WHITE
            textSize = 14f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val metaPaint = Paint().apply {
            color = Color.parseColor("#666666")
            textSize = 10f
            isAntiAlias = true
        }

        val sectionTitlePaint = Paint().apply {
            color = Color.parseColor("#2D5A27")
            textSize = 14f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val bodyPaint = Paint().apply {
            color = Color.parseColor("#212121")
            textSize = 11f
            isAntiAlias = true
        }

        val captionPaint = Paint().apply {
            color = Color.parseColor("#555555")
            textSize = 10f
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.ITALIC)
            isAntiAlias = true
        }

        val cardBgPaint = Paint().apply {
            color = Color.parseColor("#F1F5F0") // Very soft green background
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val cardBorderPaint = Paint().apply {
            color = Color.parseColor("#D4E2D2")
            style = Paint.Style.STROKE
            strokeWidth = 1f
            isAntiAlias = true
        }

        val dividerPaint = Paint().apply {
            color = Color.parseColor("#E0E0E0")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        // 1. Draw Forest Green Header Banner
        val headerPaint = Paint().apply {
            color = Color.parseColor("#2D5A27")
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 65f, headerPaint)

        // Header content
        canvas.drawText("SUMMITBERBER - TRAIL LOG REPORT", 30f, 38f, headerTextPaint)
        
        val dateString = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(trail.dateCreated))
        canvas.drawText("Generated: $dateString", pageWidth - 200f, 28f, metaPaint.apply { color = Color.WHITE })
        
        val guideProfile = if (guideName.isNotEmpty()) "$guideName ($guideLevel)" else "Professional Trail Guide"
        canvas.drawText("Guide: $guideProfile", pageWidth - 200f, 44f, metaPaint.apply { color = Color.WHITE })

        var yPos = 100f

        // 2. Draw Trail Title
        canvas.drawText(trail.title, 30f, yPos, titlePaint)
        yPos += 22f

        // Park Name
        canvas.drawText("Park/Location: ${trail.parkName}", 30f, yPos, bodyPaint.apply { isFakeBoldText = true })
        yPos += 30f

        // 3. Draw Stats Cards Grid
        // 3 Cards: Distance, Duration, Elevation Gain
        val cardWidth = 160f
        val cardHeight = 55f
        val startX = 30f
        val cardSpacing = 20f

        // Card 1: Distance
        val c1Left = startX
        val c1Right = c1Left + cardWidth
        canvas.drawRoundRect(c1Left, yPos, c1Right, yPos + cardHeight, 8f, 8f, cardBgPaint)
        canvas.drawRoundRect(c1Left, yPos, c1Right, yPos + cardHeight, 8f, 8f, cardBorderPaint)
        canvas.drawText("DISTANCE", c1Left + 15f, yPos + 20f, metaPaint.apply { color = Color.parseColor("#666666"); textSize = 9f })
        canvas.drawText(distanceLabel, c1Left + 15f, yPos + 40f, bodyPaint.apply { isFakeBoldText = true; textSize = 14f })

        // Card 2: Duration
        val c2Left = c1Right + cardSpacing
        val c2Right = c2Left + cardWidth
        canvas.drawRoundRect(c2Left, yPos, c2Right, yPos + cardHeight, 8f, 8f, cardBgPaint)
        canvas.drawRoundRect(c2Left, yPos, c2Right, yPos + cardHeight, 8f, 8f, cardBorderPaint)
        canvas.drawText("DURATION", c2Left + 15f, yPos + 20f, metaPaint.apply { color = Color.parseColor("#666666") })
        val durationLabel = if (trail.duration % 1.0 == 0.0) "${trail.duration.toInt()} hrs" else "${trail.duration} hrs"
        canvas.drawText(durationLabel, c2Left + 15f, yPos + 40f, bodyPaint)

        // Card 3: Elevation
        val c3Left = c2Right + cardSpacing
        val c3Right = c3Left + cardWidth
        canvas.drawRoundRect(c3Left, yPos, c3Right, yPos + cardHeight, 8f, 8f, cardBgPaint)
        canvas.drawRoundRect(c3Left, yPos, c3Right, yPos + cardHeight, 8f, 8f, cardBorderPaint)
        canvas.drawText("ELEVATION GAIN", c3Left + 15f, yPos + 20f, metaPaint.apply { color = Color.parseColor("#666666") })
        canvas.drawText(elevationLabel, c3Left + 15f, yPos + 40f, bodyPaint)

        yPos += cardHeight + 35f

        // 4. GPX Route Association (if any)
        if (!trail.gpxPath.isNullOrEmpty()) {
            val fileName = trail.gpxPath.substringAfterLast('/')
            canvas.drawText("GPX Route: Linked File ($fileName)", 30f, yPos, bodyPaint.apply { isFakeBoldText = false; textSize = 11f })
            yPos += 25f
        }

        // Divider
        canvas.drawLine(30f, yPos, pageWidth - 30f, yPos, dividerPaint)
        yPos += 20f

        // 5. Description
        canvas.drawText("TRAIL DESCRIPTION", 30f, yPos, sectionTitlePaint)
        yPos += 18f

        bodyPaint.apply { isFakeBoldText = false; textSize = 11f; color = Color.parseColor("#333333") }
        yPos = drawMultilineText(
            canvas = canvas,
            text = if (trail.description.trim().isEmpty()) "No description provided." else trail.description,
            x = 30f,
            y = yPos,
            paint = bodyPaint,
            maxWidth = pageWidth - 60f,
            lineHeight = 16f
        )
        yPos += 30f

        // 6. Image Gallery
        if (images.isNotEmpty()) {
            canvas.drawText("TRAIL GALLERY", 30f, yPos, sectionTitlePaint)
            yPos += 22f

            for (imgEntity in images) {
                // Determine remaining page space
                // Each image container (image + caption) takes ~240 points
                if (yPos + 240f > pageHeight - 50f) {
                    // Start new page
                    pdfDocument.finishPage(page)
                    pageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                    yPos = 50f // starting margin on new page
                }

                // Try to load bitmap
                val bitmap = loadUriAsBitmap(context, imgEntity.imageUri, 400)
                if (bitmap != null) {
                    val targetWidth = 350f
                    val targetHeight = (bitmap.height.toFloat() / bitmap.width.toFloat()) * targetWidth
                    
                    // Center the image
                    val startXOffset = (pageWidth - targetWidth) / 2f
                    val rectSrc = Rect(0, 0, bitmap.width, bitmap.height)
                    val rectDst = Rect(
                        startXOffset.toInt(),
                        yPos.toInt(),
                        (startXOffset + targetWidth).toInt(),
                        (yPos + targetHeight).toInt()
                    )
                    
                    canvas.drawBitmap(bitmap, rectSrc, rectDst, Paint().apply { isFilterBitmap = true })
                    yPos += targetHeight + 12f

                    // Draw image caption
                    val captionWidth = 400f
                    val captionX = (pageWidth - captionWidth) / 2f
                    yPos = drawMultilineText(
                        canvas = canvas,
                        text = if (imgEntity.captionText.trim().isEmpty()) "Uncaptioned Photo." else imgEntity.captionText,
                        x = captionX,
                        y = yPos,
                        paint = captionPaint,
                        maxWidth = captionWidth,
                        lineHeight = 14f
                    )
                    
                    bitmap.recycle() // free memory
                    yPos += 25f // space before next image
                } else {
                    // Fallback block if image could not be loaded
                    canvas.drawRect(80f, yPos, pageWidth - 80f, yPos + 100f, cardBgPaint)
                    canvas.drawText("[Image could not be loaded]", 120f, yPos + 55f, captionPaint)
                    yPos += 110f
                    yPos = drawMultilineText(
                        canvas = canvas,
                        text = "Caption: " + imgEntity.captionText,
                        x = 100f,
                        y = yPos,
                        paint = captionPaint,
                        maxWidth = pageWidth - 200f,
                        lineHeight = 14f
                    )
                    yPos += 25f
                }
            }
        }

        // Finish last page
        pdfDocument.finishPage(page)

        // Save file
        val documentsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
        if (documentsDir != null && !documentsDir.exists()) {
            documentsDir.mkdirs()
        }
        val safeTitle = trail.title.replace("[^a-zA-Z0-9]".toRegex(), "_")
        val fileName = "SummitBerber_${safeTitle}_${trail.id}.pdf"
        val pdfFile = File(documentsDir, fileName)

        return try {
            val fos = FileOutputStream(pdfFile)
            pdfDocument.writeTo(fos)
            fos.close()
            pdfDocument.close()
            pdfFile
        } catch (e: Exception) {
            e.printStackTrace()
            pdfDocument.close()
            null
        }
    }

    private fun drawMultilineText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        paint: Paint,
        maxWidth: Float,
        lineHeight: Float
    ): Float {
        var currentY = y
        val words = text.split(" ")
        var line = StringBuilder()
        for (word in words) {
            val testLine = if (line.isEmpty()) word else "${line} $word"
            val width = paint.measureText(testLine)
            if (width > maxWidth) {
                canvas.drawText(line.toString(), x, currentY, paint)
                line = StringBuilder(word)
                currentY += lineHeight
            } else {
                line = StringBuilder(testLine)
            }
        }
        if (line.isNotEmpty()) {
            canvas.drawText(line.toString(), x, currentY, paint)
            currentY += lineHeight
        }
        return currentY
    }

    private fun loadUriAsBitmap(context: Context, uriString: String, maxDimension: Int): Bitmap? {
        return try {
            val uri = Uri.parse(uriString)
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null

            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeStream(inputStream, null, options)
            inputStream.close()

            var srcWidth = options.outWidth
            var srcHeight = options.outHeight
            var sampleSize = 1
            while (srcWidth / 2 >= maxDimension || srcHeight / 2 >= maxDimension) {
                srcWidth /= 2
                srcHeight /= 2
                sampleSize *= 2
            }

            val finalOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
            }
            val finalInputStream = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(finalInputStream, null, finalOptions)
            finalInputStream?.close()
            bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
