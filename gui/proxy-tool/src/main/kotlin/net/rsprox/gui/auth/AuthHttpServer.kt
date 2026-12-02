package net.rsprox.gui.auth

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
import io.netty.util.CharsetUtil
import java.net.InetAddress
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit

public class AuthHttpServer {
    private var listener: Listener? = null
    private val pending = mutableMapOf<String, PendingRequest>()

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
                            ch.pipeline().addLast(HttpObjectAggregator(16 * 1024))
                            ch.pipeline().addLast(AuthHttpServerHandler())
                        }
                    },
                )
            }
        var bound = false
        try {
            val channel = bootstrap.bind(InetAddress.getLoopbackAddress(), 80).syncUninterruptibly().channel()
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
    public fun waitForResponse(state: String, nonce: String): CompletableFuture<String> {
        check(state !in pending) { "A sign-in attempt already uses this state" }
        if (pending.isEmpty()) {
            // Windows can keep the port bound until the closed socket is deregistered from the selector.
            listener?.boss?.terminationFuture()?.syncUninterruptibly()
            listener = start()
        }
        val future = CompletableFuture<String>()
        val request = PendingRequest(nonce, future)
        pending[state] = request
        future.whenComplete { _, failure ->
            if (failure != null) removeFailedRequest(state, request)
        }
        return future
    }

    @Synchronized
    private fun removeFailedRequest(
        state: String,
        request: PendingRequest,
    ) {
        if (pending.remove(state, request) && pending.isEmpty()) {
            val listener = checkNotNull(listener)
            listener.stopAccepting()
            listener.workers.shutdownGracefully()
        }
    }

    @Synchronized
    private fun acceptResponse(
        parameters: Map<String, List<String>>,
        connection: Channel,
    ): Boolean {
        val state = parameters["state"]?.singleOrNull() ?: return false
        val request = pending[state] ?: return false
        val declined = parameters["error"]?.singleOrNull() != null
        val idToken = try {
            if (declined) {
                null
            } else {
                JagexAuthenticator.validateResponse(parameters, state, request.nonce)
            }
        } catch (_: IllegalStateException) {
            return false
        }
        pending.remove(state)
        if (pending.isEmpty()) {
            val listener = checkNotNull(listener)
            listener.stopAccepting()
            // Keep the accepted connection alive until its browser response has been sent.
            connection.closeFuture().addListener {
                listener.workers.shutdownGracefully()
            }
        }
        if (idToken != null) return request.future.complete(idToken)
        request.future.completeExceptionally(IllegalStateException("Jagex declined the sign-in"))
        return false
    }

    private data class PendingRequest(
        val nonce: String,
        val future: CompletableFuture<String>,
    )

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
            if (request.uri() == "/" && request.method() == HttpMethod.GET) {
                val content =
                    createBasicHtmlPage(
                        """
                        window.addEventListener("DOMContentLoaded", () => {
                            const fragment = window.location.hash.slice(1);
                            history.replaceState(null, "", "/");
                            if (!fragment) {
                                document.body.textContent = "No Jagex sign-in response was received.";
                                return;
                            }
                            const form = document.getElementById("capture");
                            form.elements.namedItem("response").value = fragment;
                            form.submit();
                        });
                        """.trimIndent(),
                        """
                        <form id="capture" method="post" action="/capture">
                            <input type="hidden" name="response">
                        </form>
                        Finishing Jagex sign-in…
                        """.trimIndent(),
                    )
                sendHtmlResponse(ctx, content)
            } else if (request.uri() == "/capture" && request.method() == HttpMethod.POST) {
                val form = request.content().toString(CharsetUtil.UTF_8)
                val accepted =
                    try {
                        val fragment = QueryStringDecoder(form, false).parameters()["response"]?.singleOrNull()
                        fragment != null && acceptResponse(QueryStringDecoder(fragment, false).parameters(), ctx.channel())
                    } catch (_: IllegalArgumentException) {
                        false
                    }
                if (!accepted) {
                    sendErrorResponse(ctx, HttpResponseStatus.BAD_REQUEST)
                    return
                }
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

    private companion object {
        private fun sendHtmlResponse(
            ctx: ChannelHandlerContext,
            content: String,
        ) {
            val response = DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.OK)
            response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/html; charset=UTF-8")
            response.headers().set(HttpHeaderNames.CACHE_CONTROL, "no-store")
            response.headers().set("Referrer-Policy", "no-referrer")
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
