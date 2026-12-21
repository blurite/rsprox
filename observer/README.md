# External client observation

External client observation is experimental and off by default. Enable
**Automatic Capture → Enable automatic capture** on the initial **New** screen
to opt in. The choice is saved as `app.capture.automatic` in `proxy.properties`.
Until enabled, RSProx does not start client discovery, attach to external clients,
run capture permission checks or show setup reminders. On Linux and macOS,
**Help → Capture…** leads back to the toggle while it is off. Existing proxy and
replay sessions work independently of this setting.

**More information…** beside the switch opens local documentation, available
even before opting in. It defaults to the current operating system and includes
Windows, Linux and macOS explanations, with **Overview** and **Technical details**
views. API and library references in the detailed view open in the browser only
when clicked. Reading the documentation never starts capture or permission checks.

Enabling starts permission checks and discovery immediately; subsequent launches
start them automatically while the option remains enabled. Turning it off stops
discovery and detaches capture in the background without closing game clients or
discarding the captured session tabs. Re-enabling creates a fresh observer; keep
clients at their login screens before starting another captured session. Disabling
does not undo system permissions or uninstall an existing capture component.

Observation supports Windows x64, Linux x64 and macOS. Windows supports RuneLite,
HDOS and the official native OSRS and RS3 clients;
Linux supports RuneLite, HDOS and the native RS3 OpenGL client. macOS supports
capture for RuneLite, HDOS, the Intel native OSRS client, and both Intel and ARM64
native RS3 OpenGL clients.
Each independently launched client gets a tab.
Clients launched by RSProx are registered separately and excluded. Closing an
observed tab detaches and leaves the client running.
Client families are polled independently, so a failed scan cannot discard another
family's discovered clients. A process identity is enrolled at most once while
its worker is active.

Enrollment must finish at the login screen. The footer shows capture status for
the selected tab. **Waiting for login** means the capture hooks are connected;
RuneLite's window may still be opening at that point.

On Windows, RSProx's taskbar button shows a yellow underline during preparation
or a skipped login. A red underline indicates that capture needs permission or
has failed, including when RSProx is minimized. The fill indicates status, not
preparation progress. Ready, recording and idle states have no taskbar highlight.
The indicator combines all observed tabs; closing a tab removes its contribution,
and disabling capture clears it. It starts only after client detection, so an
unchanged taskbar button alone is not confirmation that a new client is ready.
The memory reader runs with
the observed client's installed Java executable. If its Serviceability Agent (SA) module is
missing, RSProx reuses a matching local SDK or retrieves only that module from the
official Temurin or AdoptOpenJDK ZIP using HTTP byte ranges (about 2 MB for the tested Java 17
build). The classes/resources and license notices are cached in RSProx's own
configuration directory; the client's installation and Java settings are unchanged.
The cached JAR is checked against its saved SHA-256 and exact SA build version.
Servers that reject byte ranges fall back to a checksum-verified full archive
download, from which only the SA module is retained. Automatic provisioning
supports Temurin 11 and 17 and AdoptOpenJDK 11; another distribution needs an already available
matching SDK. The helper verifies that its loaded JVM library exactly matches the
client's JVM before reading memory.

## Recording names and storage

OSRS and RS3 share the same filename reservation logic. The usual name is
`yyyyMMddTHHmmss-<short-account-or-session-hash>.bin`; collisions add `-2`, `-3`,
and so on. The OSRS observer does not append a UUID. Reservations are atomic
across threads and RSProx processes, and existing recordings, incomplete files
and partial files are not overwritten.

RS3 writes its active stream to `.bin.part` and renames it when complete; a failed
stream can be finalized as `.incomplete.bin`. OSRS publishes periodic complete
snapshots as `.bin` and keeps an empty `.bin.part` reservation until terminal
shutdown, including across reconnects. That marker is removed after shutdown;
existing snapshots remain readable. Stale partial files are skipped when choosing
another name. Observed recording failures reach the tab's diagnostics and stop
capture; they are not reported as successful ongoing recording.
Stopping observation waits for both capture detachment and session cleanup,
including RS3's queued recording finalization, with bounded waits. GUI exit runs
that work off the Swing event thread. OS or filesystem stalls can still exceed
those bounds; a partial file is retained for an unfinished streaming recording.

## Modules

* `:observer` contains the shared process lifecycle, Windows debugger, Linux helper bridge, ISAAC representation, and event API.
* `:observer:linux` contains Linux process inspection, ELF symbols, read-only memory access, and the isolated tracing helper.
* `:observer:macos` contains macOS process inspection, Mach-O symbols, read-only Mach memory, PKTAP capture, and the installed capture service.
* `:observer:jvm` supplies shared JVM runtime provisioning, capture plans, and the memory-reader launcher.
* `:observer:runelite` supplies RuneLite discovery and JAR analysis.
* `:observer:hdos` supplies HDOS discovery on all three platforms and ZKM-aware cipher recognition.
* `:observer:native` supplies native discovery, executable analysis, and initialization capture.
* `:observer:memory-reader` builds the JVM helper embedded in the shared JVM observer JAR.

HDOS recognition verifies an isolated, bounded ISAAC refill against reference
states, then follows declared field types to the static packet-buffer roots.
Obfuscated class and field names are resolved from the installed client JAR.
On Windows and Linux, the reader copies both active contexts before the login
response reaches the client. On macOS, the running client's context is validated
and its initial state reconstructed. The reader does not initialize HDOS code or
use Java's attach mechanism. World and cache metadata are resolved from the
observed endpoint on the consumer thread. Older AdoptOpenJDK runtimes load the
matching SA classes on the helper's
classpath because their optional-module hash checks can reject the extracted
module. The helper still runs with and verifies the exact target JVM binary.

Native observation uses the installed executable directly. On Windows and Linux,
the analyzer identifies ISAAC initialization from its operations and verifies the
captured initial states against the reference implementation on the consumer
thread. The debugger records
the connection address and associates the original seed and seed-plus-50 states
with the login. It temporarily shares an initialization/connection breakpoint
slot with function returns. Connection addresses are resolved against the official
world list, and the master cache index is fetched with JS5 while capture continues.
Native observation supports synchronous Windows x64 game socket calls and Linux
x64 RS3 `send`/`recv` calls.
macOS instead follows code-derived object roots and validates running memory
snapshots through the Mach/PKTAP backend described below.

## Linux

JVM discovery caches process identities from `/proc`, checks the owning UID,
and analyzes the actual open client archive. RuneLite uses its injected-client
archive; HDOS is identified by its launcher or main class and `client-main.jar`.
An open `/proc/PID/fd` descriptor also supports launchers that unlink an archive
after loading it. HDOS uses the same verified cipher layout as on Windows, and
the Linux helper supplies its connection address for world and cache resolution.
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

Native RS3 discovery recognizes same-user `rs2client` and `runescape` executables,
including launchers which replace their process image. The actual engine must
contain one verified ISAAC initializer; the launcher alone is excluded. The ELF
unwind table supplies function boundaries, and the analyzer recognizes the mixer,
result count, and either the original golden-ratio constant or the constants
produced by compiler folding. The plan is relative to the mapped executable, and
its instruction prefix is checked before any thread is suspended.

The RS3 helper captures the seed arguments and complete state at initializer
return using the Linux x86-64 calling convention. It pairs the outgoing seed with
the incoming seed-plus-50 state and sends immutable snapshots to the shared native
login handler. Both states are independently verified on the consumer thread.
One hardware slot alternates between connection discovery and initialization,
and is borrowed for call returns on busy threads. Other threads are briefly
stopped when rearming idle slots, with pending events retained. Both native
ordering patterns are supported: initialization before sending the login request,
and initialization after it is sent. Lobby and game connections retain separate
identities, endpoints, and cipher contexts, including descriptor reuse. This path
does not require a matching JVM or Serviceability Agent module.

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
command. Leave the game client at its login screen: RSProx checks access once per second
and retries preparation in the same tab when it is allowed. **Help → Capture…**
opens the same permission setup after opting in, or confirms that Yama already
allows tracing. If this kernel does not expose a readable Yama policy, RSProx
leaves it unchanged and uses actual client-access failures for diagnostics. No debugger is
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

## macOS

Discovery uses the owning user, executable, arguments and native process creation
time. The reader runs with the client's own Java 11, 17 or 21 and resolves HotSpot
metadata from that exact JVM's Mach-O symbols. RSProx locates HDOS's client archive
through its classpath or the launcher's repository. It uses the same small-module
download as on Windows and Linux to provision missing SA classes. The macOS reader
loads them on its classpath without the native SA debugger.

Stock RuneLite's macOS protections deny external memory inspection under the
default system policy, including to an administrator. With automatic capture
enabled, RSProx checks the Recovery debugging setting and capture component
registration at startup. This runs in the background without administrator access,
inspecting a game client or starting the component. Incomplete setup leaves an amber
**Set up capture…** or **Finish capture setup…** action in the main footer, even
before a client opens. Opting in also opens the checklist if setup is incomplete.
While capture is enabled, **Help → Capture…** opens the same setup checklist at
any time; **File → Capture permissions…** remains an alias.

1. Before restarting, write down `csrutil enable --without debug` or photograph
   the instructions. The clipboard should not be relied on across a Recovery
   reboot. **Save instructions…** exports a text copy for reference. The checklist
   shows how to enter Recovery on Intel or Apple silicon, then asks you to open
   **Utilities → Terminal** and run that command. Restart normally afterward.
   This relaxes SIP's debugging restriction system-wide and persists across
   reboots. It is not a permission granted only to RSProx. macOS reports a custom
   configuration. See Apple's [Recovery and SIP documentation](https://developer.apple.com/library/archive/documentation/Security/Conceptual/System_Integrity_Protection_Guide/ConfiguringSystemIntegrityProtection/ConfiguringSystemIntegrityProtection.html).
2. Reopen RSProx. If you began the Recovery step in its setup window, RSProx
   remembers this and automatically reopens the remaining step once the changed
   policy is detected. Otherwise, use **Help → Capture…** or the footer reminder.
   Step 1 is marked **Complete** and the component installation button becomes
   available. Click **Install capture component…** and approve the macOS
   administrator prompt. Existing installations instead show **Update** or
   **Repair** when needed. Both steps must be complete before capture can work.

No client needs to be running during setup. Once ready, launch a supported client
normally and wait for **Waiting for login** in its RSProx tab before logging in.
If preparation encounters missing permissions, it opens the checklist once per
RSProx launch and explains how to return through **Help → Capture…**. Opening
the checklist or clicking **Recheck** only checks the setup; changes require an
explicit action. Removing the component and undoing the Recovery setting are
separate options under **Manage or remove capture setup…**, outside the initial
steps. A completed checklist confirms system setup; a client-specific failure
still has **Diagnostics…** in its tab.

The root-owned component lives in
`/Library/Application Support/RSProx/Observer`, with launchd descriptor
`/Library/LaunchDaemons/net.rsprox.observer.plist` and socket
`/var/run/net.rsprox.observer.sock`. Installation copies RSProx's current Java
runtime into this directory and verifies the staged artifacts before registration.
It does not run the matching client JDK or SA reader as administrator. The
component starts only when RSProx requests memory or traffic capture. launchd owns
the listening socket while the component is stopped; no helper JVM runs when it
is unused. Connections remain open while RSProx observes a client, including at
its login screen. After the last connection closes, the component exits within
roughly ten seconds, including when RSProx closes or crashes. A later request
starts a fresh component automatically. macOS may identify its registered
background item by the Java runtime's vendor rather than RSProx.
Updating RSProx's capture component requires another administrator authorization.
If you already enabled RuneLite capture, use **Reinstall capture component…** to
add newer client support or switch an older installation to on-demand startup.
The Recovery step only needs to be done once.

Only supported same-user processes with matching creation identities can be
requested over the local socket. The component obtains read-only Mach task ports
and shares one system-libpcap PKTAP stream across subscriptions; TCP packets are
associated with each client by PKTAP process metadata. No driver installation,
client breakpoints, thread suspension or client modifications are required.
RSProx reconstructs each TCP flow from its SYN, handles retransmissions, and stops
capture on missing data, conflicting overlaps, capture drops or queue overflow.

At login success the running JVM's cipher contexts may already be consumed.
RSProx validates a coherent snapshot, reverses ISAAC initialization, verifies the
recovered four-word seeds by regeneration, and pairs the seed-plus-50 context with
the incoming direction. All bytes buffered since the connection began are decoded
from the initial states. A bounded retry handles concurrent JVM changes; failure
stops observation without pausing the client. Login, logout and new connections
remain independent in the same observed tab.

Use **Remove component…** to stop and uninstall the on-demand component with an
administrator prompt. This leaves the system debugging policy unchanged. To
restore standard SIP protections, run `csrutil enable` from Recovery and restart.

Production capture has been validated with Intel macOS 14 and a local RuneLite
replay, including an exact comparison of all 3,167 server packets. The unchanged
shipping Java 17 runtime also passed preparation using on-demand SA provisioning.
An Intel macOS fixture using the HDOS client archive and bundled JVM passed
automatic discovery, login cipher recovery and exact comparison of the bytes in
both directions. Stock HDOS crashed in LWJGL at startup in the Intel VM, so a live
login still needs validation. Apple silicon also needs real-client validation,
including its Recovery/startup-security procedure.

Native OSRS uses the executable's function boundaries and verified ISAAC calls
to locate the game roots, connection owner and paired cipher fields. It follows
those roots again on every login and accepts a pair only after two matching memory
reads and full ISAAC regeneration. It uses the shared PKTAP transport and OSRS
decoder, without a JVM reader. Offline layout checks passed for Intel builds
223.1 and 243.1. A software-rendering copy of 243.1 passed live login, a 301 to 308
world hop, logout and reloading both saved recordings in the Intel VM.
The analyzer selects machine code from the running executable's header, including
the matching slice of a universal binary. The tested OSRS Mac distribution
(243.1) contains an Intel-only executable; Apple silicon runs that build through Rosetta.
That path still needs validation on a real Apple silicon Mac.

Native RS3 follows separately allocated cipher states through code-derived lobby
and game connection paths. A bounded pointer analysis handles calls, stack spills,
branches and compiler jump tables; ambiguous layouts are rejected. Each flow
excludes previously captured pairs and the states present at its handshake, then
validates and reconstructs the new pair by full ISAAC regeneration. The shared
transport retains the exact server prefix and begins capture on the login request,
including when TCP splits or combines that request.

RS3's Intel and ARM64 code readers share this ownership proof and capture path.
The ARM reader follows register definitions, compiler stack spills, branches and
constructor-return aliases. Unknown values and unsupported control flow cannot
produce a guessed layout.

Offline layout checks passed for Intel RS3 951/952 and ARM64 RS3 952. The ARM
instruction reader was independently compared with Capstone across all 19,113
instructions used by the ownership analysis, including register writes and memory
operands. Both derived layouts passed 200 controlled-memory sessions and 60 flows
through production TCP reconstruction, including stale/ambiguous/torn-state
rejection and exact byte comparison. A controlled-memory replay audit exercised
lobby, game and reconnect contexts through the production decoder and recorder:
all 7,821 server frames matched and the saved recording reopened.
This does not replace a real Mac login test. An RS3 login screen has not been
reached in the Intel VM. Both native RS3 architectures still need a real Mac login,
lobby-to-game handoff and world-hop test.

The unchanged Intel RS3 951 engine also passed a production-service check in the
VM: Mach reads verified its live executable header and initializer instructions,
the derived root slots were readable, and its PKTAP subscription opened. It was idle
waiting for launcher input, so this check used no account and did not verify game
login or packet decoding from that process.

## Components

* `ClientObserver` owns process discovery, cancellation, and per-client workers. Discovery caches process handles and uses PID plus native creation time, including for managed-client exclusion.
* `ClientJarAnalyzer` reads the actual injected client JAR, resolves RuneLite context accessors, and recognizes ISAAC independently of obfuscated names. It isolates the cipher bytecode in RSProx, verifies multiple seeds and refills, and maps encoded fields to canonical ISAAC state. It does not modify the client JAR or target process.
* `memory-reader` is a Kotlin helper compiled for Java 11 and packaged as a resource. A read-only HotSpot Serviceability Agent backend reads target metadata and heap fields without loading the native SA debugger. It never attaches the Windows debugger. References are followed again at capture time, so preparation does not retain stale heap addresses across GC.
* `ReaderRuntime` provisions and verifies the matching SA module. `RemoteZip` checks HTTP ranges, ZIP bounds, compression and CRC before extracting the selected module. `ServiceabilityAgent` keeps the SA classes/resources and license notices intact; Linux normalizes only the module descriptor's OS metadata.
* `WindowsNetworkObserver` owns a dedicated Win32 debug thread. Hardware breakpoints intercept synchronous `send`/`recv` on JDK 11 or `WSASend`/`WSARecv` on the JDK 17 socket implementation, plus `closesocket`. A fourth breakpoint observes each call's return. Outgoing data is copied before the call and committed only for its successful byte count; incoming data is copied after successful completion. Peek reads are excluded. Socket lifetimes have distinct identities, including reuse while old calls finish.
* `ObservedClientSession` in `:proxy` parses login control messages and creates normal decoder/transcriber/recording sessions. Cache resolution uses the captured world host and master index, ordinary JS5 with a zero key, and existing disk/archive fallbacks. `ProxyService` owns an `ObservedCacheStore` shared by observed clients; identical master indexes reuse cache and decoder instances across logins and world hops. Disconnects release their cache leases after transcription finishes, without evicting decoders. Cache resources close at service shutdown after pending users and relayed transcription have finished. Packet redaction is shared with relayed sessions.

On Windows and Linux, JVM context capture occurs at the first login-success,
reconnect, or cipher-consuming token response, before that receive reaches Java.
The memory-reader response deadline is 600 ms; the Linux tracing bridge allows
800 ms for the whole exchange. Timeouts abort observation. macOS passive snapshots
have a separate three-second reader deadline. Initial reader preparation happens
before capture is ready and has a longer deadline.
Native debug handlers do not perform disk, cache, decoding, or Swing work.
Windows idle-thread refreshes read the live debug registers to repair contexts
cleared during startup, but skip writes when their breakpoint configuration
already matches. Finishing a login or closing a socket refreshes other idle
threads only when it ends an ISAAC-initialization wait. Pending call/initializer
returns and queued breakpoint hits retain their existing registers.
Traffic mailboxes and observed transcription queues have byte limits; overflow
aborts rather than silently losing cipher alignment. Debug-event cleanup restores
the saved registers, continues pending events, and detaches with process termination
disabled. These deadlines are not hard real-time guarantees against OS or JVM stalls.

Normal logins resolve cipher direction using the initial scene opcode. Compact reconnects require a previously observed login and matching cipher field paths; their initialization is recorded using RSProx's existing reconnect record. Unsupported layouts or asynchronous game transfers stop observation. Live capture does not support enrolling midway through an existing session.

## Failure diagnostics

For OSRS, **Login skipped** means RSProx could not validate one login and
continues watching the same client. Log out and log in again to start a new
recording. The missed session cannot be recovered. The report distinguishes
`LOGIN_NO_MATCH` from `LOGIN_AMBIGUOUS` and retains the reason after a later
login succeeds. A normal server rejection does not count as an observer failure.

Observed tabs expose a **Diagnostics…** action in the footer, including after
capture fails. The failure label distinguishes operating-system permissions,
unsupported client layouts, runtime/memory-reader setup, capture data loss, login
context recovery, session decoding and recording failures. The report identifies the failing stage
and gives a suggested next step. Unknown failures retain a general setup/capture
category rather than guessing from arbitrary exception text.

Use **Copy report** or **Save report…** in the diagnostic window to share a text
report. **Refresh** updates the displayed snapshot; saving and copying use that
same snapshot. Reports include the RSProx version, OS version, RSProx architecture
and Java version, client type/PID, aggregate byte/login counts, recent status
changes, bounded failure history, and filtered exception types and source
locations. Available permission metadata includes Windows error codes, Linux Yama
mode and whether the macOS capture component is missing. Repeated identical
failures are coalesced. The history is per tab and
exists only in memory until the user explicitly exports it.

Export uses an explicit allowlist. It does not collect account details, paths,
command lines, environment variables, logs, exception messages, network endpoints,
packet contents, or cipher material. Existing application logs are separate from
this diagnostic export. A reported failure remains visible when session cleanup
finishes; closing the tab still detaches observation without terminating the client.

Background recording/transcription failures also reach the observed tab and stop
observation. Relayed sessions keep their existing failure behavior.

Capture queues reserve delivery of terminal failure diagnostics even when traffic
has exhausted their normal capacity. The packaged Linux and memory-reader helpers
propagate structured error categories across their pipes. Updated macOS capture
components also distinguish PKTAP data loss; an older installed component may
report that failure as a general capture error until reinstalled.

## Validation and remaining live checks

Windows capture paths have been exercised with real RuneLite, HDOS and native
OSRS/RS3 clients, including RS3 OpenGL and Vulkan. Linux RuneLite passed real-client
capture checks, and Linux HDOS passed live login and world-hop checks. The native
Linux RS3 OpenGL implementation still needs a real-game login, lobby-to-game
handoff and hop test because the WSL client did not finish normal loading.

macOS RuneLite has a reported real-Mac success. Native OSRS passed Intel VM login,
hop and recording reload checks using a software-rendering copy. HDOS and Intel/
ARM64 native RS3 passed the controlled checks described above, but still need
real-Mac live validation. OSRS through Rosetta also needs a real Apple silicon
check. Windows/Linux ARM64 observation and Linux/macOS Vulkan capture are not
implemented. These limits are separate from whether the desktop GUI can run on
those architectures.

## Building

`./gradlew :gui:proxy-tool:shadowJar` builds the application and its packaged Kotlin memory reader.

The reader is generated by `:observer:jvm:prepareMemoryReaderResources` and
declared as a main resource source directory. The shared observer also embeds the
Linux tracing helper and macOS capture service through
`prepareLinuxObserverResources` and `prepareMacObserverResources`. These generated
resources are included in the published module JARs and the GUI shadow JAR. Reload
the Gradle project after changing these resource declarations when using IntelliJ's
own compiler. A Gradle build prepares the resources automatically.

The debug lifecycle follows Microsoft's [running-process debugging documentation](https://learn.microsoft.com/en-us/windows/win32/debug/debugging-a-running-process) and [debug-event continuation rules](https://learn.microsoft.com/en-us/windows/win32/api/debugapi/nf-debugapi-continuedebugevent).
