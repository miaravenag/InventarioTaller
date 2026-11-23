package com.example.tallerinventario

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

/** Crea una HttpException como la que lanza Retrofit cuando el servidor responde un error (404, 409, 500...). */
fun crearErrorHttp(codigo: Int, cuerpoJson: String = "{}"): HttpException =
    HttpException(Response.error<Any>(codigo, cuerpoJson.toResponseBody("application/json".toMediaType())))
