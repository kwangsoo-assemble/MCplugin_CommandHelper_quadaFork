# MCplugin_CommandHelper_quadaFork

> An **AI-assisted fork** of [EngineHub/CommandHelper](https://github.com/EngineHub/CommandHelper) (forked from master `e026498c`).
> Only the differences from upstream are listed here. For everything else, see the upstream docs ([README.upstream.md](README.upstream.md)).

> ⚠ **Unofficial fork**, not affiliated with EngineHub. Changes were written with an AI coding tool (Claude Code) and checked by the maintainer on a test server.
> Please make sure a problem is not caused by this fork before reporting it upstream.

## Server

- Built for Paper **26.4** (Java 25). Version `3.3.5.2`. `api-version` is `26.4`.
- Extensions must be built against this fork. Our [CHFeatures](https://github.com/kwangsoo-assemble/CHextension_CHFeatures/tree/26.4) and [CHPaper](https://github.com/kwangsoo-assemble/CHextension_CHPaper_quadaFork/tree/26.4) have a `26.4` branch.

## Text is MiniMessage

- Functions and events that handle Minecraft text (messages, titles, action bar, entity names, item name and lore, books, signs, inventories, boss bars, scoreboards, tab list, MOTD, chat …) take and return [MiniMessage](https://docs.papermc.io/adventure/minimessage/) strings.
- Translations (`<lang>`), atlas sprites (`<sprite>`), player heads (`<head>`), click and hover survive a read/write round trip.
- Legacy `§` codes are still accepted. Like Bukkit, a color code also turns italic off, so such text reads back with `<!italic>`.
- Text typed by players (chat, signs, books) is returned with tags escaped.
- With the [QuadaAdvancedText](https://github.com/kwangsoo-assemble/MCmod_QuadaAdvancedText) plugin on the server, its tags (`<effect:…>`, `<shadow_type:…>`, `<dye:…>`, `<scale:…>`, `<offset:…>`, `<qat:…>`) are accepted too — animated text, outlines, gradients and scale (players need the client mod of the same name to see them). Without the plugin only the standard tags are accepted.
- New functions `mm_escape(text)` and `mm_plain(text)`. `strip_colors()` also removes MiniMessage tags.
- `text-output = legacy` in `preferences.ini` returns old `§` strings (migration only: hex colors and sprites are lost).
- Still plain strings: command block minecart names, command descriptions, ban reasons, advancement titles.
- Known issue: messages sent to the console show the tags as text.

## Item arrays

- Item arrays (wherever they come from) also carry **vanilla component keys** in snake_case: `custom_model_data`, `item_model`, `item_name`, `tooltip_display`, mob variants, `enchantments`, `tool`, `consumable`, `can_break`, `damage_resistant`, `break_sound` …
- Old keys still work. If both are given, the vanilla key wins. In `set_itemmeta`, if only the old key differs from what you read, the old key is kept.
- A vanilla key set to `null` removes that component from the item.
- Not added (use the old keys): components named like an old key (`damage`, `unbreakable`, `rarity`, `glider`, `trim`, `instrument`, `equippable`, `food`, `lore`, `recipes`, `waxed`), text components (`custom_name`, books, signs), and components holding items, locations or profiles.

## Entities

- `entity_spec` also returns and accepts vanilla-name keys (`variant`, `sound_variant`, `is_baby` …) and covers more mobs (copper golem, sniffer, camel, allay, warden …).
- Entity types are returned as vanilla names (`SNOW_GOLEM`, `ITEM`, `CHEST_MINECART`), in functions and in event data. Old names (`SNOWMAN`) are still accepted as input.
- ⚠ Event prefilters compare text: `type: 'SNOWMAN'` no longer matches. Use the vanilla name.

## Registry values

- Vanilla keys take and return **lowercase namespaced keys** (`minecraft:tabby`, `mypack:spotted`). Short (`tabby`) and old uppercase names are accepted too.
- Old keys keep uppercase names. A value added by a datapack or plugin shows as `MYPACK__NAME` instead of an error.
- Fixed values (potion effects, attributes, dye colors, equipment slots …) stay uppercase, as upstream.
- `play_sound` accepts resource pack sound keys (`mypack:boss.roar`).

## License

Same as upstream: MIT / GPL dual license (`LICENSE.txt`, `SPECIAL_LICENSE.txt`).
