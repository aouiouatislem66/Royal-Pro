package com.m3u.data.parser.xtream

import com.m3u.data.Certs
import com.m3u.data.SSLs
import com.m3u.data.api.ProviderOkhttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flowOn
import okhttp3.OkHttpClient

internal class XtreamParserImpl @Inject constructor(
    @ProviderOkhttpClient okHttpClient: OkHttpClient,
) : XtreamParser {
    private val streamingClient: OkHttpClient = okHttpClient.newBuilder()
        .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .callTimeout(0L, TimeUnit.MILLISECONDS)
        .sslSocketFactory(SSLs.TLSTrustAll.socketFactory, Certs.TrustAll)
        .hostnameVerifier { _, _ -> true }
        .build()

    private val delegate = dev.oxyroid.parser.xtream.XtreamParserImpl(streamingClient)

    override suspend fun getSeriesInfoOrThrow(
        input: XtreamInput,
        seriesId: Int,
    ): XtreamChannelInfo = delegate.getSeriesInfoOrThrow(input, seriesId)

    override fun parse(input: XtreamInput): Flow<XtreamData> =
        delegate.parse(input)
            .asFlow()
            .flowOn(Dispatchers.IO)

    override suspend fun getInfo(input: XtreamInput): XtreamInfo = delegate.getInfo(input)

    override suspend fun getXtreamOutput(input: XtreamInput): XtreamOutput =
        delegate.getXtreamOutput(input)

    private companion object {
        const val CONNECT_TIMEOUT_SECONDS = 30L
        const val READ_TIMEOUT_SECONDS = 120L
        const val WRITE_TIMEOUT_SECONDS = 30L
    }
}