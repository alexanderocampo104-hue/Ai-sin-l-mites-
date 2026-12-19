package com.example.aisinlimites

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint

/** Ediciones clásicas de imagen, 100% locales y sin modelo de IA. */
object Ediciones {

    private fun conMatriz(src: Bitmap, cm: ColorMatrix): Bitmap {
        val out = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
        val paint = Paint().apply { colorFilter = ColorMatrixColorFilter(cm) }
        Canvas(out).drawBitmap(src, 0f, 0f, paint)
        return out
    }

    fun blancoNegro(b: Bitmap) = conMatriz(b, ColorMatrix().apply { setSaturation(0f) })

    fun saturacion(b: Bitmap, factor: Float) =
        conMatriz(b, ColorMatrix().apply { setSaturation(factor) })

    /** delta en 0..255 (positivo aclara, negativo oscurece). */
    fun brillo(b: Bitmap, delta: Float) = conMatriz(
        b, ColorMatrix(
            floatArrayOf(
                1f, 0f, 0f, 0f, delta,
                0f, 1f, 0f, 0f, delta,
                0f, 0f, 1f, 0f, delta,
                0f, 0f, 0f, 1f, 0f
            )
        )
    )

    /** factor > 1 sube el contraste, < 1 lo baja. */
    fun contraste(b: Bitmap, factor: Float): Bitmap {
        val t = (1f - factor) / 2f * 255f
        return conMatriz(
            b, ColorMatrix(
                floatArrayOf(
                    factor, 0f, 0f, 0f, t,
                    0f, factor, 0f, 0f, t,
                    0f, 0f, factor, 0f, t,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
    }

    fun rotar(b: Bitmap, grados: Float): Bitmap {
        val m = Matrix().apply { postRotate(grados) }
        return Bitmap.createBitmap(b, 0, 0, b.width, b.height, m, true)
    }

    fun voltear(b: Bitmap): Bitmap {
        val m = Matrix().apply { preScale(-1f, 1f) }
        return Bitmap.createBitmap(b, 0, 0, b.width, b.height, m, true)
    }
}
