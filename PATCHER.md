# Patcher

## Native clients

The OSRS and RS3 patchers read executable sections, identify the requested
edits, and validate every edit before writing a patched copy. The native CLI
and RSProx's live and replay launchers use these patchers.

The OSRS patcher supports Windows x64 and thin x86-64 macOS executables. It can
change the javconfig and world-list URLs, game port, login RSA modulus, host
policy, client branding, site domain, and varp count. Branding requires an exact
executable SHA-256 match and an approved string slot. The Windows and macOS
OSRS 243.1 builds have approved login greeting and support link slots. Each
slot records the original text, its reviewed consumer, and how the replacement
is padded. The CLI warns when branding is unapproved or the replacement does
not fit. It also warns when a requested varp-count or macOS unrestricted-host
edit has no recognized instruction layout. RSProx's macOS launch option remains
disabled pending validation on a normal Mac.

The RS3 patcher validates the lobby and both world port selectors, replaces the
game's login RSA modulus, and sets the window title. RSProx also uses the same
edit planner to prepare the hash-pinned official Windows launcher with the
local signing key and launch directory.

### Archived client checks

Run the synthetic tests with `./gradlew :patch:patch-native:test :patch:patch-osrs:test`.
The archived fixtures are opt-in. The [OSRS manifest](patch/patch-osrs/src/test/resources/osrs-fixtures.csv)
includes Windows and macOS builds from 213.2.0 through 243.1. Place binaries
from the [OSRS archive](https://archive.lostcity.rs/oldschool.runescape.com/native/)
in the fixture directory as `windows/<revision>/osclient.exe` or
`macos/<revision>/osclient`.

```sh
./gradlew :patch:patch-osrs:verifyOsrsFixtures -PosrsFixtureDirectory=/path/to/fixtures
```

The [RS3 manifest](patch/patch-native/src/test/resources/rs3-fixtures.csv)
covers live and beta clients with OpenGL and Vulkan. Pass the
`.rsprox/clients/rs3-archive` directory or an equivalent directory with each
fixture stored as `<sha256>/rs2client.exe`.

```sh
./gradlew :patch:patch-native:verifyRs3Fixtures -Prs3FixtureDirectory=/path/to/rs3-archive
```

Both matrices check the original executable and login RSA hashes, the exact
live and replay edits, and the bytes outside the edited ranges.

### OSRS socket checks

The socket matrix launches real clients on a Windows or macOS desktop with a
saved OSRS javconfig. It checks live startup, replay startup on two world IDs,
and a connection retry on the assigned loopback socket. Windows probes use a
separate desktop so their windows cannot interrupt the active desktop.

```sh
./gradlew :patch:patch-osrs:verifyOsrsConnections \
  -PosrsFixtureDirectory=/path/to/fixtures \
  -PosrsRuntimeJavConfig=/path/to/jav_config.ws
```

Use `-PosrsRuntimeRevisions=223.1,243.1` for a smaller run. For macOS, supply
each stock bundle as `macos/<revision>/osclient.app` and make the test loopback
addresses available on the host. The task stages and signs copies locally. The
five earliest Windows builds use stock `127.0.0.1` for the live case and
per-world addresses for replay. Windows 216.1 requires its original
`discord_game_sdk.dll` and `GFSDK_SSAO.win64.dll` beside the executable.
Verify game login separately with a local replay or the current live client.

### CLI example

The CLI keeps the `win`, `mac`, and `rs3-win` types. Run this from a terminal to
patch an archived Windows OSRS client with a custom javconfig, world list,
and varp count.

```sh
./gradlew patch --args="-version=223.1 -type=win -javconfig=https://example.test/config -worldlist=https://example.test/worlds -varpcount=15000"
```

Use `-name=RSProx` and `-siteurl=example.test` with an approved executable
such as OSRS 243.1 to customize the greeting and support link. Use
`-hostdomain=example.test` with the OSRS custom host policy to set the
infrastructure domain used for routing. Use `-modulus` to supply a hexadecimal
login RSA modulus and `-acceptallhosts=false` to keep the executable's stock
host policy.

## RuneLite Patcher

The RuneLite patcher is currently only available in an integrated form, strictly
only usable with RSProx itself. As such, for the time being, it is not possible
to use it for private servers without significantly changing the back-end code.
