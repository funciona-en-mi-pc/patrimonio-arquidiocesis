package com.example.patrimonioarquidiocesis.view.components

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.example.patrimonioarquidiocesis.ui.theme.DoradoClaro

// Id de la foto res/drawable/templo_<temploId>, o 0 si ese templo no tiene foto.
// shortcut: se busca por nombre para que la app compile aunque falte una foto;
// con muchos templos la foto iría en el backend como URL
@SuppressLint("DiscouragedApi")
fun fotoDeTemplo(context: Context, temploId: Int): Int {
    return context.resources.getIdentifier("templo_$temploId", "drawable", context.packageName)
}

// Foto del templo recortada para llenar el espacio; si no tiene, la franja dorada de siempre
@Composable
fun FotoTemplo(temploId: Int, modifier: Modifier = Modifier) {
    val foto = fotoDeTemplo(LocalContext.current, temploId)
    if (foto != 0) {
        Image(
            painter = painterResource(foto),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(modifier = modifier.background(DoradoClaro))
    }
}
