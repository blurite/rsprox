package net.rsprox.gui.auth

import com.github.michaelbull.logging.InlineLogger
import io.netty.bootstrap.ServerBootstrap
import io.netty.channel.Channel
import io.netty.channel.ChannelHandlerContext
import io.netty.channel.ChannelInitializer
import io.netty.channel.EventLoopGroup
import io.netty.channel.MultiThreadIoEventLoopGroup
import io.netty.channel.SimpleChannelInboundHandler
import io.netty.channel.nio.NioIoHandler
import io.netty.channel.socket.nio.NioServerSocketChannel
import io.netty.channel.socket.nio.NioSocketChannel
import io.netty.handler.codec.http.DefaultFullHttpResponse
import io.netty.handler.codec.http.FullHttpRequest
import io.netty.handler.codec.http.HttpHeaderNames
import io.netty.handler.codec.http.HttpMethod
import io.netty.handler.codec.http.HttpObjectAggregator
import io.netty.handler.codec.http.HttpResponseStatus
import io.netty.handler.codec.http.HttpServerCodec
import io.netty.handler.codec.http.HttpVersion
import io.netty.handler.codec.http.QueryStringDecoder
import io.netty.handler.logging.LogLevel
import io.netty.handler.logging.LoggingHandler
import io.netty.util.CharsetUtil
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit

public class AuthHttpServer {
    private var listener: Listener? = null
    private val futures = mutableMapOf<Int, CompletableFuture<OAuth2Response>>()

    private fun group(numThreads: Int): EventLoopGroup {
        return MultiThreadIoEventLoopGroup(numThreads, NioIoHandler.newFactory())
    }

    private fun start(): Listener {
        val bossGroup = group(1)
        val workerGroup = group(0)
        val bootstrap =
            ServerBootstrap().apply {
                group(bossGroup, workerGroup)
                channel(NioServerSocketChannel::class.java)
                childHandler(
                    object : ChannelInitializer<NioSocketChannel>() {
                        override fun initChannel(ch: NioSocketChannel) {
                            ch.pipeline().addLast(HttpServerCodec())
                            ch.pipeline().addLast(HttpObjectAggregator(2048))
                            ch.pipeline().addLast(LoggingHandler(LogLevel.INFO))
                            ch.pipeline().addLast(AuthHttpServerHandler())
                        }
                    },
                )
            }
        var bound = false
        try {
            val channel = bootstrap.bind(80).syncUninterruptibly().channel()
            bound = true
            return Listener(channel, bossGroup, workerGroup)
        } finally {
            if (!bound) {
                bossGroup.shutdownGracefully()
                workerGroup.shutdownGracefully()
            }
        }
    }

    @Synchronized
    public fun waitForResponse(state: Int): CompletableFuture<OAuth2Response> {
        if (futures.isEmpty()) {
            // Windows can keep the port bound until the closed socket is deregistered from the selector.
            listener?.boss?.terminationFuture()?.syncUninterruptibly()
            listener = start()
        }
        val future = CompletableFuture<OAuth2Response>()
        futures[state] = future
        future.whenComplete { _, failure ->
            if (failure != null) removeFailedRequest(state, future)
        }
        return future
    }

    @Synchronized
    private fun removeFailedRequest(
        state: Int,
        future: CompletableFuture<OAuth2Response>,
    ) {
        if (futures.remove(state, future) && futures.isEmpty()) {
            val listener = checkNotNull(listener)
            listener.stopAccepting()
            listener.workers.shutdownGracefully()
        }
    }

    @Synchronized
    private fun takeResponse(
        state: Int,
        connection: Channel,
    ): CompletableFuture<OAuth2Response>? {
        val future = futures.remove(state) ?: return null
        if (futures.isEmpty()) {
            val listener = checkNotNull(listener)
            listener.stopAccepting()
            // Keep the accepted connection alive until its browser response has been sent.
            connection.closeFuture().addListener {
                listener.workers.shutdownGracefully()
            }
        }
        return future
    }

    private data class Listener(
        val channel: Channel,
        val boss: EventLoopGroup,
        val workers: EventLoopGroup,
    ) {
        fun stopAccepting() {
            channel.close()
            boss.shutdownGracefully(0, 0, TimeUnit.MILLISECONDS)
        }
    }

    private inner class AuthHttpServerHandler : SimpleChannelInboundHandler<FullHttpRequest>() {
        override fun channelRead0(
            ctx: ChannelHandlerContext,
            request: FullHttpRequest,
        ) {
            if (request.method() != HttpMethod.GET) {
                sendErrorResponse(ctx, HttpResponseStatus.METHOD_NOT_ALLOWED)
                return
            }
            val query = QueryStringDecoder(request.uri(), CharsetUtil.UTF_8)
            val params = query.parameters()
            val error = params["error"]?.firstOrNull()
            val description = params["error_description"]?.firstOrNull()
            val path = query.path()
            if (error != null) {
                logger.error { "Received error from OAuth2 server: $error: $description" }
                sendErrorResponse(ctx, HttpResponseStatus.BAD_REQUEST)
            } else if (path == "/") {
                val content =
                    createBasicHtmlPage(
                        """
                        const url = window.location.href;
                        if (url.includes("localhost/#")) {
                            window.location.href = url.replace("localhost/#", "localhost/capture?");
                        } else {
                            alert("Something went wrong");
                        }
                        """.trimIndent(),
                        "Redirecting..",
                    )
                sendHtmlResponse(ctx, content)
            } else if (path == "/capture") {
                val code = params["code"]?.firstOrNull()
                val idToken = params["id_token"]?.firstOrNull()
                val state = params["state"]?.firstOrNull()?.toIntOrNull()
                if (code == null || idToken == null || state == null) {
                    sendErrorResponse(ctx, HttpResponseStatus.BAD_REQUEST)
                    return
                }
                val future = takeResponse(state, ctx.channel())
                if (future == null) {
                    sendErrorResponse(ctx, HttpResponseStatus.BAD_REQUEST)
                    return
                }
                future.complete(OAuth2Response(code, idToken))
                sendHtmlResponse(
                    ctx,
                    createSuccessHtmlPage(
                        js = "",
                        body =
                            """
                            <div class="container">
                                <h1>Jagex sign-in complete</h1>
                                <p>You can close this window and return to RSProx.</p>
                            </div>
                            """.trimIndent(),
                    ),
                )
            } else {
                sendErrorResponse(ctx, HttpResponseStatus.NOT_FOUND)
            }
        }

        private fun sendErrorResponse(
            ctx: ChannelHandlerContext,
            status: HttpResponseStatus,
        ) {
            val response = DefaultFullHttpResponse(HttpVersion.HTTP_1_1, status)
            ctx.writeAndFlush(response).addListener { ctx.close() }
        }
    }

    public data class OAuth2Response(
        val code: String,
        val idToken: String,
    )

    private companion object {
        private val logger = InlineLogger()

        private fun sendHtmlResponse(
            ctx: ChannelHandlerContext,
            content: String,
        ) {
            val response = DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.OK)
            response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/html; charset=UTF-8")
            response.content().writeBytes(content.toByteArray(CharsetUtil.UTF_8))
            response.headers().set(HttpHeaderNames.CONTENT_LENGTH, response.content().readableBytes())
            ctx.writeAndFlush(response).addListener { ctx.close() }
        }

        private fun createBasicHtmlPage(
            js: String,
            body: String,
        ): String {
            return "<html><head><script>$js</script></head><body>$body</body></html>"
        }

        private fun createSuccessHtmlPage(
            js: String,
            body: String,
        ): String {
            return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8" />
                    <title>Jagex sign-in complete</title>
                    <style>
                        body {
                            background-color: #f9fafb;
                            font-family: Arial, sans-serif;
                            color: #111827;
                            display: flex;
                            justify-content: center;
                            align-items: center;
                            height: 100vh;
                            margin: 0;
                        }
                        .container {
                            background: #ffffff;
                            border: 1px solid #e5e7eb;
                            border-radius: 12px;
                            box-shadow: 0 4px 12px rgba(0,0,0,0.1);
                            padding: 2rem 3rem;
                            text-align: center;
                        }
                        h1 {
                            font-size: 1.75rem;
                            color: #16a34a; /* green */
                            margin-bottom: 0.75rem;
                        }
                        p {
                            margin: 0.5rem 0;
                        }
                    </style>
                    <script>$js</script>
                </head>
                <body>
                    $body
                </body>
                </html>
                """.trimIndent()
        }
    }
}
