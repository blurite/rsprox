# External client observation

The desktop GUI starts observation automatically on Windows x64 and Linux x64. Windows supports RuneLite and the official native OSRS and RS3 clients; Linux supports RuneLite. Each independently launched client gets a tab. Clients launched by RSProx are registered separately and excluded. Closing an observed tab detaches and leaves the client running.

Enrollment must finish at the login screen. The footer shows capture status for
the selected tab. **Waiting for login** means the capture hooks are connected;
RuneLite's window may still be opening at that point. The memory reader runs with
RuneLite's installed Java executable. If its Serviceability Agent (SA) module is
missing, RSProx reuses a matching local SDK or retrieves only that module from the
official Temurin JDK ZIP using HTTP byte ranges (about 2 MB for the tested Java 17
build). The classes/resources and license notices are cached in RSProx's own
configuration directory; RuneLite's installation and Java settings are unchanged.
The cached JAR is checked against its saved SHA-256 and exact SA build version.
Servers that reject byte ranges fall back to a checksum-verified full archive
download, from which only the SA module is retained. Automatic provisioning
supports Temurin 11 and 17; another distribution needs an already available
matching SDK. The helper verifies that its loaded `jvm.dll` exactly matches the
client's JVM before reading memory.

## Modules

* `:observer` contains the shared process lifecycle, Windows debugger, Linux helper bridge, ISAAC representation, and event API.
* `:observer:linux` contains Linux process inspection, ELF symbols, read-only memory access, and the isolated tracing helper.
* `:observer:runelite` supplies RuneLite discovery, JAR analysis, JVM runtime provisioning, and the memory-reader launcher.
* `:observer:native` supplies native discovery, executable analysis, and initialization capture.
* `:observer:memory-reader` builds the JVM helper embedded in the RuneLite observer JAR.

Native observation uses the installed executable directly. The analyzer identifies
ISAAC initialization from its operations and verifies the captured initial states
against the reference implementation on the consumer thread. The debugger records
the connection address and associates the original seed and seed-plus-50 states
with the login. It temporarily shares an initialization/connection breakpoint
slot with function returns. Connection addresses are resolved against the official
world list, and the master cache index is fetched with JS5 while capture continues.
Native observation currently supports synchronous Windows x64 game socket calls.

## Linux

RuneLite discovery caches process identities from `/proc`, checks the owning UID,
and analyzes the actual loaded injected-client archive. An open `/proc/PID/fd`
descriptor also supports replay launchers that unlink a JAR after loading it.
The reader uses the client's installed JVM, verifies the exact `libjvm.so` hash,
and resolves Linux C++ vtables from its ELF symbol tables. The existing SA module
provisioning also works on Linux: the downloaded Java classes contain both OS
adapters. The module descriptor's OS constant is normalized to Linux while
preserving its remaining bytes, including the exact module identity checked by
`java.base`. The native SA debugging libraries are never loaded.

A separate JVM owns `PTRACE_SEIZE`, per-thread hardware execution breakpoints,
and `process_vm_readv`. Classic Java sockets use libc `send`/`recv`; Java's newer
NIO socket implementation uses `write`/`read`. The helper also tracks `connect`,
`close`, successful transfer lengths, peek reads and descriptor reuse. At login
success it briefly interrupts the remaining threads, asks the memory reader for
the fresh cipher context, and resumes them before returning the received data.
Pipe queues and capture waits are bounded. Thread clone events install the hooks
on new workers. Signals are forwarded, and preexisting hardware breakpoints are
rejected without replacing them.

Both applications must run as the same user, and the kernel must permit external
process inspection. Yama `ptrace_scope=1` normally disallows independently launched
clients; modes 2 and 3 impose stronger restrictions. AppArmor, containers or a
non-dumpable client can also deny access. RSProx reports permission failures and
does not elevate privileges or change host policies automatically.

If a read is denied with Yama mode 1 or 2, the footer shows **Linux permissions
required** and an **Enable capture…** button. The dialog explains the system-wide
change and offers desktop administrator authorization through `pkexec`, or a
copyable terminal command. **Keep enabled after reboot** is selected by default:
this creates `/etc/sysctl.d/99-rsprox-observer.conf` and applies the setting now.
RSProx refuses to overwrite a conflicting file. Uncheck it to change only the
running kernel with `sudo sysctl -w kernel.yama.ptrace_scope=0`.
Only clicking **Authorize…** requests the change; RSProx never handles the
administrator password. If desktop authorization is unavailable, use the terminal
command. Leave RuneLite at its login screen: RSProx checks access once per second
and retries preparation in the same tab when it is allowed. No debugger is
attached while waiting. The dialog provides commands to remove the persistent
file, if selected, and restore the previous value if you want to undo the change. Other
sysctl configuration files or system policy can override the setting. Mode 3 cannot
be relaxed until reboot, and other access restrictions need separate resolution.

Closing the GUI pipe requests cleanup in the independent tracing helper. Cleanup
restores debug registers and detaches stopped threads immediately while waiting
for any remaining thread to become interruptible. Do not forcibly terminate the
actual tracing helper: Linux can deliver a pending hardware `SIGTRAP` to the client
when its tracer disappears. The separate helper handles GUI exits, pipe failures
and ordinary tracing exceptions; it cannot guarantee survival after its own
unrecoverable JVM crash or `SIGKILL`.

## Components

* `ClientObserver` owns process discovery, cancellation, and per-client workers. Discovery caches process handles and uses PID plus native creation time, including for managed-client exclusion.
* `ClientJarAnalyzer` reads the actual injected client JAR, resolves RuneLite context accessors, and recognizes ISAAC independently of obfuscated names. It isolates the cipher bytecode in RSProx, verifies multiple seeds and refills, and maps encoded fields to canonical ISAAC state. It does not modify the client JAR or target process.
* `memory-reader` is a Java 11 helper packaged as a resource. A read-only HotSpot Serviceability Agent backend reads target metadata and heap fields without loading the native SA debugger. It never attaches the Windows debugger. References are followed again at capture time, so preparation does not retain stale heap addresses across GC.
* `ReaderRuntime` provisions and verifies the matching SA module. `RemoteZip` checks HTTP ranges, ZIP bounds, compression and CRC before extracting the selected module. `ServiceabilityAgent` builds a modular JAR without altering its classes/resources and preserves its license notices.
* `WindowsNetworkObserver` owns a dedicated Win32 debug thread. Hardware breakpoints intercept synchronous `send`/`recv` on JDK 11 or `WSASend`/`WSARecv` on the JDK 17 socket implementation, plus `closesocket`. A fourth breakpoint observes each call's return. Outgoing data is copied before the call and committed only for its successful byte count; incoming data is copied after successful completion. Peek reads are excluded. Socket lifetimes have distinct identities, including reuse while old calls finish.
* `ObservedClientSession` in `:proxy` parses login control messages and creates normal decoder/transcriber/recording sessions. Cache resolution uses the captured world host and master index, ordinary JS5 with a zero key, and existing disk/archive fallbacks. `ProxyService` owns an `ObservedCacheStore` shared by observed clients; identical master indexes reuse cache and decoder instances across logins and world hops. Disconnects release their cache leases after transcription finishes, without evicting decoders. Cache resources close at service shutdown after pending users and relayed transcription have finished. Packet redaction is shared with relayed sessions.

Capture occurs at the first login-success, reconnect, or cipher-consuming token response, before that receive reaches Java. The helper response deadline is 600 ms; timeouts abort observation. Native handlers do not perform disk, cache, decoding, or Swing work. Traffic mailboxes and observed transcription queues have byte limits; overflow aborts rather than silently losing cipher alignment. Debug-event cleanup restores the saved registers, continues pending events, and detaches with process termination disabled. This deadline is not a hard real-time guarantee against an OS or JVM stall.

Normal logins resolve cipher direction using the initial scene opcode. Compact reconnects require a previously observed login and matching cipher field paths; their initialization is recorded using RSProx's existing reconnect record. Unsupported layouts or asynchronous game transfers stop observation. Live capture does not support enrolling midway through an existing session.

## Building

`./gradlew :gui:proxy-tool:shadowJar` builds the application and its packaged Kotlin memory reader.

The reader is generated by `:observer:runelite:prepareMemoryReaderResources` and declared as a main resource source directory. Reload the Gradle project after changing these resource declarations when using IntelliJ's own compiler. A Gradle build prepares the resource automatically.

The debug lifecycle follows Microsoft's [running-process debugging documentation](https://learn.microsoft.com/en-us/windows/win32/debug/debugging-a-running-process) and [debug-event continuation rules](https://learn.microsoft.com/en-us/windows/win32/api/debugapi/nf-debugapi-continuedebugevent).
