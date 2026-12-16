# Recording scrubber

The scrubber replaces player names and player-written chat in current-format
Old School `.bin` recordings from revisions 223–243 and RuneScape 3 recordings
from live/beta 950–952. It uses the packet models and encoders from `protocol`;
it does not attach to clients or alter live traffic. The command detects the game
and protocol variant from the recording header.

Run it from the repository root:

```shell
./gradlew scrub --args='"input.bin" "output.bin"'
```

The output must be a new file. The input is never overwritten. Required cache
definitions are resolved through the existing recorded-cache resolvers.

## Replacement rules

- The local player becomes `PlayerName`.
- Other known player names receive readable prefix/suffix aliases, shared across
  appearances, public chat, friends and clan packets within that recording.
- Appearances with no name use `Player-<index>`. Missing appearance blocks stay
  absent; references to those players retain their indices.
- The resource word lists provide 16,384 distinct word pairs of at most 11
  characters. Short suffixes distinguish names after every pair has been used.
- Public, private, friends-chat and clan-chat message bodies become `[redacted]`.
- Known player names are replaced in game messages, forced speech, interface text
  and clientscript string arguments; surrounding text is preserved.
- Friends, ignores, clan members and other handled name fields use the same
  player aliases. Friends/ignore notes are cleared.
- Clan and friends-chat names become `Clan 1`, `Chat 1`, and so on. Clan/member
  identifiers are remapped, and clan string settings are redacted.
- Appearance changes are limited to the player's name.
- URL-open packets retain only the HTTP(S) origin. Paths, queries and fragments
  are removed; invalid URLs, URLs with credentials and other schemes are cleared.

## RuneScape 3

RuneScape recordings use the same aliases throughout the lobby and game phases.
Player-group members and bans are handled alongside friends and clans; group
names become `Group 1`, `Group 2`, and so on. Known names are also replaced in
string variables, clientscript arguments and supported debug-text structures.
Numeric gameplay values, movement, equipment, levels and packet counters remain
unchanged. Only explicit clan/member/group identity fields are remapped.

Quick-chat phrase IDs, cache-authored templates and numeric parameters are kept;
sender/recipient names are scrubbed. Free-form player chat, notes, text-entry
dialogs, bug reports and snapshot descriptions are redacted.

The existing RS3 recording privacy policy is reapplied to older recordings:
emails, validation codes, DOB, the persistent UID and its CRC, site settings,
private messages, keyboard keys, bank-PIN actions and sensitive URLs. Protected
client actions are omitted, retaining the timestamps of all remaining packets.

The stored login-success bodies also have their local display name, DOB,
last-login address, optional auth data and raw account identity removed or
replaced. The header account hash remains intact. Initialization string variables
are scrubbed using their recorded client-variable definitions; chunk lengths and
the lobby-transfer byte count are updated when values change. Decoder sessions
are reset at the lobby/game boundary, independently of the shared alias mapping.

Unexpected undecoded appearances, opaque NPC info or unrecognized social-delta
records stop the rewrite. Unused numeric fields are preserved.

The recording header, including the account hash, is preserved byte for byte.
Packet order and timestamps are retained, apart from the protected RS3 actions
described above. Changed payloads are re-encoded and packet-group lengths are
updated; untouched payloads are copied verbatim.

## Limits

This is selective pseudonymization, not a guarantee of anonymity. Unhandled packet
types pass through unchanged. Names that never appear in structured fields can
remain in free text. Header metadata and account hashes remain linkable, and
movement or gameplay can also identify a session. Aliases are not stable across
separate runs. Generic strings receive known-name replacement; arbitrary email
addresses or identifiers in an otherwise unclassified server variable are not
automatically recognized as personal information.

The command stops on decoding, encoding or framing errors instead of publishing
a partially rewritten output. Files are currently processed in memory.
