package com.gurbakir.mobile.media

import coil3.intercept.Interceptor
import coil3.network.HttpException
import coil3.request.ErrorResult
import coil3.request.ImageResult
import coil3.size.Dimension
import com.gurbakir.storefront.StorefrontMediaPolicy
import java.net.HttpURLConnection

internal class StorefrontThumbnailInterceptor(private val mediaPolicy: StorefrontMediaPolicy) : Interceptor {
    override suspend fun intercept(chain: Interceptor.Chain): ImageResult {
        val thumbnail = chain.thumbnail() ?: return chain.proceed()
        val result = chain.withRequest(chain.request.newBuilder().data(thumbnail).build()).proceed()
        val failure = (result as? ErrorResult)?.throwable as? HttpException
        return if (failure?.response?.code == HttpURLConnection.HTTP_NOT_FOUND) chain.proceed() else result
    }

    private fun Interceptor.Chain.thumbnail(): String? {
        val url = request.data as? String
        val width = size.width as? Dimension.Pixels
        val height = size.height as? Dimension.Pixels
        return if (url != null && width != null && height != null) {
            mediaPolicy.thumbnailUrl(url, width.px, height.px)
        } else {
            null
        }
    }
}
