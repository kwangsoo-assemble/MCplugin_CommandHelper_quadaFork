# MCplugin_CommandHelper_quadaFork

> An **AI-assisted fork** of [EngineHub/CommandHelper](https://github.com/EngineHub/CommandHelper) (forked from master `e026498c`).
> Only the differences from upstream are listed here. For everything else, see the upstream docs ([README.upstream.md](README.upstream.md)).

> ⚠ **Unofficial fork**, not affiliated with EngineHub. Changes were written with an AI coding tool (Claude Code) and checked by the maintainer on a test server.
> Please make sure a problem is not caused by this fork before reporting it upstream.

## Server

- Built for Paper **26.4** (Java 25). Version `3.3.5.1`.

## Text is MiniMessage

- Every function and event that handles Minecraft text (messages, titles, action bar, entity names, item name and lore, books, signs, inventories, boss bars, scoreboards, tab list, MOTD, chat …) takes and returns [MiniMessage](https://docs.papermc.io/adventure/minimessage/) strings.
- Translations (`<lang>`), atlas sprites (`<sprite>`), player heads (`<head>`), click and hover survive a read/write round trip.
- Legacy `§` codes are still accepted (converted to MiniMessage on input).
- Text typed by players (chat, signs, books) is returned with tags escaped.
- New functions `mm_escape(text)` and `mm_plain(text)`. `strip_colors()` also removes MiniMessage tags.
- `text-output = legacy` in `preferences.ini` returns old `§` strings (migration only: hex colors and sprites are lost).

## Item arrays and `entity_spec`

- Item arrays (wherever they come from) and `entity_spec` arrays also carry **vanilla component keys**: `custom_model_data`, `item_model`, `item_name`, mob variants, sound variants, `damage_type`, `tool`, `repairable` …
- Old keys still work. If both are given, the vanilla key wins.
- `entity_spec` covers more 26.4 mobs (copper golem, sniffer, camel, allay, warden …).
- Entity type names are returned as vanilla names (`SNOW_GOLEM`). Old names (`SNOWMAN`) are still accepted.

## Registry values

- Values that datapacks, resource packs or plugins can add (enchantments, trims, banner patterns, mob variants, sounds, damage types …) are taken and returned as **lowercase namespaced keys** (`minecraft:tabby`, `mypack:frost`). Old uppercase names are still accepted.
- Fixed values (potion effects, attributes, dye colors, equipment slots …) stay uppercase, as upstream.
- `play_sound` accepts resource pack sound keys.

## License

Same as upstream: MIT / GPL dual license (`LICENSE.txt`, `SPECIAL_LICENSE.txt`).
