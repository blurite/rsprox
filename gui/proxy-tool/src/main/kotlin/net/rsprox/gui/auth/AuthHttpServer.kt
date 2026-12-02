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
import java.util.Base64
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
    public fun waitForResponse(
        state: String,
        nonce: String,
    ): CompletableFuture<String> {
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
        val idToken =
            try {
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
                    createSignInPage(
                        "Finishing Jagex sign-in…",
                        """
                        <form id="capture" method="post" action="/capture" hidden>
                            <input type="hidden" name="response">
                        </form>
                        <script>
                            const fragment = window.location.hash.slice(1);
                            history.replaceState(null, "", "/");
                            if (!fragment) {
                                document.getElementById("sign-in-title").textContent = "No Jagex sign-in response was received.";
                            } else {
                                const form = document.getElementById("capture");
                                form.elements.namedItem("response").value = fragment;
                                form.submit();
                            }
                        </script>
                        """.trimIndent(),
                    )
                sendHtmlResponse(ctx, content)
            } else if (request.uri() == "/capture" && request.method() == HttpMethod.POST) {
                val form = request.content().toString(CharsetUtil.UTF_8)
                val accepted =
                    try {
                        val fragment = QueryStringDecoder(form, false).parameters()["response"]?.singleOrNull()
                        fragment != null &&
                            acceptResponse(QueryStringDecoder(fragment, false).parameters(), ctx.channel())
                    } catch (_: IllegalArgumentException) {
                        false
                    }
                if (!accepted) {
                    sendErrorResponse(ctx, HttpResponseStatus.BAD_REQUEST)
                    return
                }
                sendHtmlResponse(
                    ctx,
                    createSignInPage(
                        "Jagex sign-in complete",
                        "<p>You can close this window and return to RSProx.</p>",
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
        private val iconUrl by lazy {
            val resource = checkNotNull(AuthHttpServer::class.java.getResourceAsStream("/favicon.svg"))
            resource.use {
                "data:image/svg+xml;base64,${Base64.getEncoder().encodeToString(it.readBytes())}"
            }
        }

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

        private fun createSignInPage(
            title: String,
            body: String,
        ): String =
            """
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <meta name="color-scheme" content="dark">
                <title>$title · RSProx</title>
                <link rel="icon" type="image/svg+xml" href="$iconUrl">
                <style>
                    :root {
                        color-scheme: dark;
                        background: #1a1a1a;
                        color: #f0f0f0;
                        font: 16px/1.5 system-ui, sans-serif;
                    }
                    body {
                        box-sizing: border-box;
                        display: grid;
                        place-items: center;
                        min-height: 100vh;
                        margin: 0;
                        padding: 1.25rem;
                    }
                    main {
                        box-sizing: border-box;
                        width: min(100%, 28rem);
                        padding: 2rem clamp(1.25rem, 5vw, 2.75rem);
                        background: #252525;
                        border: 1px solid #3b3b3b;
                        border-radius: 12px;
                        box-shadow: 0 12px 32px rgb(0 0 0 / 24%);
                        text-align: center;
                    }
                    img {
                        display: block;
                        margin: 0 auto 0.875rem;
                    }
                    h1 {
                        margin: 0;
                        color: #ffb13b;
                        font-size: 1.375rem;
                        line-height: 1.3;
                        font-weight: 650;
                    }
                    p {
                        margin: 0.5rem 0 0;
                        color: #c6c6c6;
                        font-size: 0.9375rem;
                    }
                </style>
            </head>
            <body>
                <main aria-labelledby="sign-in-title">
                    <img src="$iconUrl" alt="RSProx" width="56" height="56">
                    <h1 id="sign-in-title">$title</h1>
                    $body
                </main>
            </body>
            </html>
            """.trimIndent()
    }
}
