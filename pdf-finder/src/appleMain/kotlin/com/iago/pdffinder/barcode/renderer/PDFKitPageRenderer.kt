package com.iago.pdffinder.barcode.renderer

import com.iago.pdffinder.barcode.image.renderer.PdfBackground
import com.iago.pdffinder.exceptions.IncorrectPasswordException
import com.iago.pdffinder.exceptions.InvalidPdfException
import com.iago.pdffinder.exceptions.PdfPageNotFoundException
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.useContents
import platform.CoreFoundation.CFRelease
import platform.CoreGraphics.CGBitmapContextCreate
import platform.CoreGraphics.CGBitmapContextCreateImage
import platform.CoreGraphics.CGColorSpaceCreateDeviceRGB
import platform.CoreGraphics.CGColorSpaceRelease
import platform.CoreGraphics.CGContextFillRect
import platform.CoreGraphics.CGContextRelease
import platform.CoreGraphics.CGContextScaleCTM
import platform.CoreGraphics.CGContextSetRGBFillColor
import platform.CoreGraphics.CGContextTranslateCTM
import platform.CoreGraphics.CGImageAlphaInfo
import platform.CoreGraphics.CGImageRef
import platform.CoreGraphics.CGImageRelease
import platform.CoreGraphics.CGRectMake
import platform.Foundation.CFBridgingRetain
import platform.Foundation.NSData
import platform.Foundation.NSMutableData
import platform.ImageIO.CGImageDestinationAddImage
import platform.ImageIO.CGImageDestinationCreateWithData
import platform.ImageIO.CGImageDestinationFinalize
import platform.PDFKit.PDFDocument
import platform.PDFKit.kPDFDisplayBoxMediaBox
import kotlin.math.ceil
import kotlin.math.roundToInt

class PDFKitPageRenderer(private val data: NSData, private val password: String): ApplePageRenderer() {

    val document = allocate {
        try {
            PDFDocument(data)
        } catch (e: Throwable) {
            throw InvalidPdfException(e)
        }
    }

    override val pageCount: Int
        get() = document.pageCount.toInt()

    init {
        name = "PDFKitPageRasterizer"

        if (document.isLocked && !document.unlockWithPassword(password)) {
            throw IncorrectPasswordException()
        }
    }

    @OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
    override fun render(index: Int, resolution: Double, background: PdfBackground): NSData = locked {
        run("$name.render") {
            val page = document.pageAtIndex(index.toULong()) ?: throw PdfPageNotFoundException(index)
            val bounds = page.boundsForBox(kPDFDisplayBoxMediaBox)
            val (width, height) = bounds.useContents { size.width to size.height }
            val (originX, originY) = bounds.useContents { origin.x to origin.y }

            val scale = scale(width.roundToInt(), height.roundToInt(), resolution)
            val pixelWidth = ceil(width * scale).toULong()
            val pixelHeight = ceil(height * scale).toULong()

            val colorSpace = CGColorSpaceCreateDeviceRGB()
            val context = CGBitmapContextCreate(
                data = null,
                width = pixelWidth,
                height = pixelHeight,
                bitsPerComponent = 8u,
                bytesPerRow = 0u,
                space = colorSpace,
                bitmapInfo = CGImageAlphaInfo.kCGImageAlphaPremultipliedLast.value,
            )
            CGColorSpaceRelease(colorSpace)
            context ?: throw PageRenderException(index, "CGBitmapContextCreate returned null")

            val cgImage = try {
                CGContextScaleCTM(context, scale, scale)

                val (r, g, b, a) = background.toRgba()
                CGContextSetRGBFillColor(context, r, g, b, a)
                CGContextFillRect(context, CGRectMake(0.0, 0.0, width, height))

                CGContextTranslateCTM(context, -originX, -originY)
                page.drawWithBox(kPDFDisplayBoxMediaBox, context)

                CGBitmapContextCreateImage(context)
            } finally {
                CGContextRelease(context)
            } ?: throw PageRenderException(index, "CGBitmapContextCreateImage returned null")

            try {
                cgImage.toPngData()
            } finally {
                CGImageRelease(cgImage)
            } ?: throw PageRenderException(index, "PNG encoding returned null")
        }
    }

    @OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
    private fun CGImageRef.toPngData(): NSData? = run("CGImageRef.toPngData") {
        val data = NSMutableData()
        val cfData = CFBridgingRetain(data)
        val cfType = CFBridgingRetain("public.png")

        try {
            val destination = CGImageDestinationCreateWithData(
                cfData?.reinterpret(),
                cfType?.reinterpret(),
                1u,
                null
            ) ?: return@run null

            CGImageDestinationAddImage(destination, this, null)
            val ok = CGImageDestinationFinalize(destination)
            CFRelease(destination)
            return@run if (ok) data else null
        } finally {
            CFRelease(cfData)
            CFRelease(cfType)
        }
    }
    private data class Rgba(val r: Double, val g: Double, val b: Double, val a: Double)

    private fun PdfBackground.toRgba(): Rgba = when (this) {
        PdfBackground.WHITE -> Rgba(1.0, 1.0, 1.0, 1.0)
    }
}