# MCplugin_CommandHelper_quadaFork

An AI-assisted fork of [EngineHub/CommandHelper](https://github.com/EngineHub/CommandHelper), forked from master `e026498c`.
Only the differences from upstream are listed here and in the wiki.
For everything else, see the upstream docs ([README.upstream.md](README.upstream.md)).

> This is an unofficial fork and is not affiliated with EngineHub.
> Changes were written with an AI coding tool (Claude Code) and checked by the maintainer on a test server.
> Please make sure a problem is not caused by this fork before reporting it upstream.

## At a glance

| | |
|---|---|
| Version | `3.3.5.7` |
| Server | Paper 26.4 (`api-version` is `26.4`) |
| Java | 25 |
| Extensions | Must be built against this fork, such as our [CHFeatures](https://github.com/kwangsoo-assemble/CHextension_CHFeatures) and [CHPaper](https://github.com/kwangsoo-assemble/CHextension_CHPaper_quadaFork) |

Downloads are on the [Releases](https://github.com/kwangsoo-assemble/MCplugin_CommandHelper_quadaFork/releases) page.

## What it does

- Functions and events that handle Minecraft text take and return MiniMessage strings.
- Item arrays use vanilla component keys in snake_case, and most old keys were removed.
- Entity specs, entity types and registry values use vanilla names and namespaced keys.
- New functions, such as `get_entity_data`, `heal_entity` and `pcursor_item`.
- More event data and prefilters, and the new events `trade_select`, `player_trade` and `block_destroy`.

## More

The [wiki](https://github.com/kwangsoo-assemble/MCplugin_CommandHelper_quadaFork/wiki) has the details.

- [Text](https://github.com/kwangsoo-assemble/MCplugin_CommandHelper_quadaFork/wiki/Text): MiniMessage text and QuadaAdvancedText tags
- [Item Arrays](https://github.com/kwangsoo-assemble/MCplugin_CommandHelper_quadaFork/wiki/Item-Arrays): vanilla component keys and the removed old keys
- [Entities and Registry Values](https://github.com/kwangsoo-assemble/MCplugin_CommandHelper_quadaFork/wiki/Entities-and-Registry-Values): entity specs, entity types and namespaced keys
- [Functions and Events](https://github.com/kwangsoo-assemble/MCplugin_CommandHelper_quadaFork/wiki/Functions-and-Events): new functions, event data and prefilters
- [History](https://github.com/kwangsoo-assemble/MCplugin_CommandHelper_quadaFork/wiki/History): which version changed what

## License

Same as upstream: MIT / GPL dual license (`LICENSE.txt`, `SPECIAL_LICENSE.txt`).
