package com.example.catastrophe.vista

import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.widget.ImageView
import androidx.annotation.DrawableRes

/**
 * Muestra un sprite de pixel art en un ImageView sin que se vea borroso.
 * Por defecto Android "suaviza" las imágenes al agrandarlas; aquí se desactiva
 * ese filtro (igual que en JuegoView) para que los píxeles queden nítidos.
 * Con [pixelArt] = false (fotos) se deja el suavizado normal.
 */
fun ImageView.mostrarPixelArt(@DrawableRes sprite: Int, pixelArt: Boolean = true) {
    val opciones = BitmapFactory.Options().apply { inScaled = false }
    val bitmap = BitmapFactory.decodeResource(resources, sprite, opciones)
    setImageDrawable(BitmapDrawable(resources, bitmap).apply { isFilterBitmap = !pixelArt })
}
