# Old School recording scrubber

The scrubber replaces player names and player-written chat in current-format
Old School `.bin` recordings from revisions 223–243. It uses the packet models
and encoders from `protocol`; it does not attach to clients or alter live traffic.

Run it from the repository root:

```shell
./gradlew scrub --args='"input.bin" "output.bin"'
```

The output must be a new file. The input is never overwritten. Required cache
definitions are resolved through the existing historic cache resolver.

## Replacement rules

- The local player becomes `PlayerName`.
- Players associated with one unshared index become `Player-<index>`.
- Other players receive readable word-pair aliases, consistent within that run.
- Public, private, friends-chat and clan-chat message bodies become `[redacted]`.
- Known player names are replaced in game messages, forced speech, interface text
  and clientscript string arguments; surrounding text is preserved.
- Friends, ignores, clan members and other handled name fields use the same
  player aliases. Friends/ignore notes are cleared.
- Clan and friends-chat names become `Clan 1`, `Chat 1`, and so on. Clan/member
  identifiers are remapped, and clan string settings are redacted.
- Appearance changes are limited to the player's name.

The recording header, including the account hash, is preserved byte for byte.
Packet order and timestamps are retained. Changed payloads are re-encoded and
packet-group lengths are updated; untouched payloads are copied verbatim.

## Limits

This is selective pseudonymization, not a guarantee of anonymity. Unhandled packet
types pass through unchanged. Names that never appear in structured fields can
remain in free text. Header metadata and account hashes remain linkable, and
movement or gameplay can also identify a session. Aliases are not stable across
separate runs. RS3 recordings are not supported.

The command stops on decoding, encoding or framing errors instead of publishing
a partially rewritten output. Files are currently processed in memory.
