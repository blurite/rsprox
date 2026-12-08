package net.rsprox.gui.capture

internal enum class CapturePlatform(
    val label: String,
) {
    WINDOWS("Windows"),
    LINUX("Linux"),
    MACOS("macOS"),
    ;

    override fun toString(): String = label

    companion object {
        fun current(): CapturePlatform? {
            val os = System.getProperty("os.name")
            return when {
                os.startsWith("Windows") -> WINDOWS
                os == "Linux" -> LINUX
                os.startsWith("Mac") -> MACOS
                else -> null
            }
        }
    }
}

/** Local explanatory text only; selecting a platform never probes that operating system. */
internal object CaptureInformation {
    fun overview(platform: CapturePlatform): String =
        """
        <h2>From game traffic to readable messages</h2>
        <p>Enable Automatic Capture, then open a supported client normally or through Jagex Launcher.
        RSProx finds it and opens a capture tab. The client's files and launch settings stay unchanged.</p>
        <ol>
          <li><b>Find the client.</b> RSProx watches for supported clients running under your user account.</li>
          <li><b>Read its login context.</b> The game changes the numbers that identify network messages.
          RSProx reads the matching state from client memory so it can identify those messages.</li>
          <li><b>Copy and decode the traffic.</b> The copied data becomes readable packets and local recordings.</li>
        </ol>
        ${platformOverview(platform)}
        <h2>When to log in</h2>
        <p>Wait for <b>Waiting for login</b> in the client's RSProx tab before logging in.
        Capture needs the start of the connection; if you are already in game, log out first.
        Later logins and world hops are followed in the same tab.</p>
        ${if (platform == CapturePlatform.WINDOWS) TASKBAR_GUIDANCE else ""}
        <h2>Stopping and recording</h2>
        <p>Switching capture off detaches it and keeps your game clients and captured tabs open.
        Recordings are saved locally and contain gameplay data, including chat.
        If capture fails, use <b>Diagnostics…</b> in that client's tab.</p>
        """.trimIndent()

    private const val TASKBAR_GUIDANCE =
        """<p>Once a client is detected, RSProx's taskbar button shows a <b>yellow</b> underline while
        capture is preparing, and a <b>red</b> underline if capture is blocked or failed.
        These indicate status, not a completion percentage. The highlight clears when capture is ready or idle.
        This works while RSProx is minimized. With several clients, check the individual tab if the button is
        yellow or red. An unhighlighted button can also mean that a new client has not been detected yet.</p>"""

    private fun platformOverview(platform: CapturePlatform): String =
        when (platform) {
            CapturePlatform.WINDOWS ->
                """
                <h2>On Windows</h2>
                <p>RSProx uses Windows' built-in debugging tools to watch the client's network calls.
                A debug event briefly pauses the client while data is copied, then it resumes.</p>
                <p>Normally, running both applications as the same user needs no capture-driver installation
                or administrator setup. Different elevation levels or process permissions can block access.</p>
                """
            CapturePlatform.LINUX ->
                """
                <h2>On Linux</h2>
                <p>A separate tracing process watches the client's network calls and reads memory.
                Threads pause briefly while the required data is copied.</p>
                <p>Both applications must run as the same user. Many distributions restrict inspection of
                independently launched applications. If needed, RSProx offers a permission setup with a
                temporary or persistent option. This changes a system-wide tracing policy, not just RSProx's access.</p>
                """
            CapturePlatform.MACOS ->
                """
                <h2>On macOS</h2>
                <p>RSProx copies traffic from macOS's built-in capture stream and reads client memory
                while the client keeps running.</p>
                <p>Setup requires a one-time Recovery change to the system's debugging protection and an
                administrator-approved capture component. That component runs while clients are observed,
                including at their login screens, and exits about ten seconds after its last connection closes.
                Switching capture off does not undo the Recovery setting or uninstall the component.</p>
                """
        }.trimIndent()

    fun technical(platform: CapturePlatform): String =
        """
        <h2>Discovery and connection state</h2>
        <p>Discovery identifies supported same-user processes by their executable and client metadata.
        A PID is paired with its creation time to prevent confusion after PID reuse.
        Clients registered as launched by RSProx are excluded from external observation.</p>
        <p>Platform backends call native operating-system APIs through Java Native Access (JNA).</p>
        <p>Every connection has its own cipher and protocol state, including world hops and RS3's separate
        lobby and game connections. ISAAC scrambles packet identifiers; it does not encrypt the entire payload.
        Decoding needs the matching initial incoming and outgoing contexts and the byte stream from login onward.</p>
        ${platformTechnical(platform)}
        <h2>Finding the client context</h2>
        <p><b>RuneLite and HDOS:</b> bytecode analysis identifies the relevant cipher code and object roots.
        HDOS recognition also checks the cipher's behavior against reference states.
        The reader uses HotSpot's Serviceability Agent (SA) classes to interpret JVM structures through
        RSProx's memory-access adapter; it does not use SA's native attach debugger.</p>
        <p>The isolated memory reader runs with the client's own Java executable and checks the exact JVM library.
        Missing SA classes can be provisioned from a matching supported Temurin or AdoptOpenJDK build.
        RSProx normally retrieves just the module using HTTP byte ranges; a server without range support
        requires a verified full-archive download. These files are cached in RSProx's configuration directory.</p>
        <p><b>Native clients:</b> executable analysis recognizes ISAAC operations and the relevant calling or
        memory paths. These clients use the native capture backend directly, without a JVM reader.
        Unknown or ambiguous layouts are rejected.</p>
        <h2>Validation and limits</h2>
        <p>Cipher contexts are checked against the reference ISAAC implementation. Game packets are decoded
        from a byte stream; a captured chunk can contain part of one packet or many packets.</p>
        <p>Capture queues are bounded. Missing data, inconsistent context or an unsupported layout stops
        capture and produces a diagnostic. Attach before login and use the tab's diagnostics when an
        update changes a client layout.</p>
        <h2>Shared libraries and source references</h2>
        <ul>
          <li><a href="https://burtleburtle.net/bob/rand/isaacafa.html">ISAAC (Bob Jenkins)</a>
          — generator and reference implementation behind the packet-identifier state.</li>
          <li><a href="https://asm.ow2.io/">ASM</a> — Java bytecode analysis.</li>
          <li><a href="https://github.com/openjdk/jdk/tree/master/src/jdk.hotspot.agent">OpenJDK SA source</a>
          — HotSpot memory structures and inspection classes.</li>
          <li><a href="https://github.com/java-native-access/jna">JNA</a> — access to native OS APIs from JVM code.</li>
        </ul>
        <p>External references describe the underlying APIs. RSProx's behavior above describes this implementation.</p>
        """.trimIndent()

    private fun platformTechnical(platform: CapturePlatform): String =
        when (platform) {
            CapturePlatform.WINDOWS ->
                """
                <h2>Windows: debugger events and Winsock buffers</h2>
                <p>The x64 backend attaches with <code>DebugActiveProcess</code>, uses per-thread hardware
                execution breakpoints, and handles events with <code>WaitForDebugEvent</code> and
                <code>ContinueDebugEvent</code>. A Windows debug event suspends all threads in the debuggee
                until it is continued. Client files and instruction bytes are not patched.</p>
                <p>Network hooks observe Winsock <code>send</code>/<code>recv</code>, or synchronous
                <code>WSASend</code>/<code>WSARecv</code> for the relevant client path, alongside connection
                and socket-close events. <code>ReadProcessMemory</code> copies buffers using successful
                transfer lengths; partial calls and multiple packets per call are handled by stream decoding.</p>
                <p>Java login interception supplies a snapshot before the relevant login data is consumed.
                Native initialization hooks capture seed/state arguments and initializer results.
                Cleanup restores debugger state and detaches without terminating the client.
                Keep other debuggers detached so RSProx can own the debug session.</p>
                <ul>
                  <li><a href="https://learn.microsoft.com/en-us/windows/win32/debug/writing-the-debugger-s-main-loop">Microsoft: debugger event loop</a></li>
                  <li><a href="https://learn.microsoft.com/en-us/windows/win32/api/memoryapi/nf-memoryapi-readprocessmemory">Microsoft: ReadProcessMemory</a></li>
                  <li><a href="https://learn.microsoft.com/en-us/windows/win32/api/winsock2/nf-winsock2-recv">Microsoft: Winsock recv</a></li>
                </ul>
                """
            CapturePlatform.LINUX ->
                """
                <h2>Linux: ptrace and process memory reads</h2>
                <p>The x64 tracing helper owns <code>PTRACE_SEIZE</code>, per-thread hardware execution
                breakpoints and <code>process_vm_readv</code>. It observes libc socket calls:
                <code>send</code>/<code>recv</code> for classic sockets and native RS3, and
                <code>write</code>/<code>read</code> for Java's newer NIO implementation.</p>
                <p>It tracks successful transfer lengths, peek reads, connection closure, descriptor reuse
                and new threads. At Java login success, the remaining threads are briefly interrupted to
                capture coherent cipher state before returning the received data.
                Native RS3 initialization capture uses the Linux x86-64 calling convention.</p>
                <p>Yama's <code>ptrace_scope</code> commonly restricts access to independently launched clients.
                The setup dialog offers an authorized policy change, optionally persisted in sysctl configuration.
                Other controls, including AppArmor and non-dumpable processes, can still deny access.
                Keep other debuggers detached so RSProx can own tracing. Cleanup restores debug registers
                and detaches; the tracing helper handles normal GUI disconnects.</p>
                <ul>
                  <li><a href="https://man7.org/linux/man-pages/man2/ptrace.2.html">Linux manual: ptrace</a></li>
                  <li><a href="https://man7.org/linux/man-pages/man2/process_vm_readv.2.html">Linux manual: process_vm_readv</a></li>
                  <li><a href="https://docs.kernel.org/admin-guide/LSM/Yama.html">Linux kernel: Yama policy</a></li>
                </ul>
                """
            CapturePlatform.MACOS ->
                """
                <h2>macOS: Mach memory and PKTAP capture</h2>
                <p>The root-owned component obtains read-only Mach task ports and reads memory through
                <code>mach_vm_read_overwrite</code>. It shares one system-libpcap PKTAP stream across
                subscriptions. PKTAP process metadata associates TCP traffic with the observed client;
                only subscribed clients' TCP packets are forwarded to RSProx.</p>
                <p>TCP reassembly starts at the SYN and handles retransmissions. Conflicting overlaps,
                gaps, capture drops or queue overflow stop capture. Client threads continue running:
                this backend uses memory snapshots rather than client breakpoints.</p>
                <p>A running client may already have advanced its ISAAC state. Coherent memory snapshots
                are used to reconstruct and verify the initial context, allowing buffered traffic to be
                decoded from the start of the connection.</p>
                <p>The Recovery step relaxes SIP's debugging restriction system-wide. Separately,
                administrator-approved installation registers the on-demand component with
                <code>launchd</code>. It starts through a local socket when needed; launchd keeps the
                listener while the helper JVM is stopped. The component exits roughly ten seconds after
                its last memory/capture connection closes. Matching client JVM readers run as the user.</p>
                <ul>
                  <li><a href="https://developer.apple.com/documentation/kernel/1402127-mach_vm_read_overwrite">Apple: Mach memory reads</a></li>
                  <li><a href="https://github.com/apple-oss-distributions/libpcap">Apple: system libpcap source</a></li>
                  <li><a href="https://github.com/apple-oss-distributions/xnu/blob/main/bsd/net/pktap.h">Apple: PKTAP metadata</a></li>
                  <li><a href="https://developer.apple.com/documentation/xpc/launch_activate_socket">Apple: launchd socket activation</a></li>
                </ul>
                """
        }.trimIndent()
}
