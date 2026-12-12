# MCplugin_CommandHelper_quadaFork

> An **AI-assisted fork** of [EngineHub/CommandHelper](https://github.com/EngineHub/CommandHelper) (forked from master `e026498c`).
> Only the differences from upstream are listed here. For everything else, see the upstream docs ([README.upstream.md](README.upstream.md)).

> ⚠ **Unofficial fork**, not affiliated with EngineHub. Changes were written with an AI coding tool (Claude Code) and checked by the maintainer on a test server.
> Please make sure a problem is not caused by this fork before reporting it upstream.

## Server

- Built for Paper **26.4** (Java 25). Version `3.3.5.5`. `api-version` is `26.4`.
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

- Item arrays (wherever they come from) carry **vanilla component keys** in snake_case: `custom_name`, `custom_model_data`, `item_model`, `item_name`, `tooltip_display`, mob variants, `enchantments`, `tool`, `consumable`, `can_break`, `damage_resistant`, `break_sound`, `container_loot`, `sulfur_cube_content`, `container`, `potion_contents`, `profile`, `written_book_content`, `attribute_modifiers` …
- ⚠ Old keys with a vanilla key for the same data were **removed** (3.3.5.4). They are no longer read, and writing one throws a `FormatException` that names the key to use: `display` → `custom_name`, `model` → `custom_model_data`, `flags` → `tooltip_display`, `enchants` → `enchantments`, `stored` → `stored_enchantments`, `repair` → `repair_cost`, `itemmodel` → `item_model`, `tooltipstyle` → `tooltip_style`, `maxstacksize` → `max_stack_size`, `maxdamage` → `max_damage`, `glint` → `enchantment_glint_override`, `enchantability` → `enchantable`, `cooldown` → `use_cooldown`, `jukeboxsong` → `jukebox_playable`, `noteblocksound` → `note_block_sound`, `ominousamplifier` → `ominous_bottle_amplifier`, `mapid` → `map_id`, `patterns` → `banner_patterns`, `basecolor` → `base_color`, `variant` → `axolotl_variant`, `fishpattern` / `fishcolor` / `fishpatterncolor` → `tropical_fish_pattern` / `tropical_fish_base_color` / `tropical_fish_pattern_color`, and `color` on dyeable armor → `dyed_color`.
- ⚠ 3.3.5.5 removed the keys that held items, text, effects, profiles, locations or block states, the same way: `modifiers` → `attribute_modifiers`, `items` → `bundle_contents`, `inventory` (also the named furnace and brewing stand slots) → `container`, `projectiles` → `charged_projectiles`, `firework` → `fireworks`, `effect` → `firework_explosion`, `potiontype` / `potions` → `potion_contents` (`potions` of suspicious stew → `suspicious_stew_effects`), `owner` / `owneruuid` / `texture` → `profile`, `title` / `author` / `generation` / `pages` → `written_book_content` (`pages` of a book and quill → `writable_book_content`), `target` / `lodestone` → `lodestone_tracker`, `sherds` → `pot_decorations`, `remainder` → `use_remainder`, `blockdata` → `block_state`, `signtext` / `glowing` → `sign_text_front`, `backtext` / `backglowing` / `backcolor` → `sign_text_back`. `color` is gone everywhere (potions → `potion_contents.custom_color`, signs → `sign_text_front.color`).
- Their vanilla keys use vanilla field names and values, with CommandHelper values inside: item arrays, location arrays, `{r, g, b}` colors and MiniMessage text (book pages, sign lines). For example `container: {0: {name: 'DIAMOND'}}` (slot number → item; furnace 0 smelting · 1 fuel · 2 result, brewing stand 0 - 2 bottles · 3 ingredient · 4 fuel), `potion_contents: {potion: 'minecraft:long_swiftness', custom_color, custom_effects: [{id, amplifier, duration …}], custom_name}`, `profile: {name, id, properties: [{name: 'textures', value, signature}], texture, cape, elytra, model: 'wide'}` (`texture` is the skin asset key, as in vanilla; a base64 skin is the `textures` property), `written_book_content: {title, author, generation: 0, pages, resolved}`, `fireworks: {flight_duration, explosions: [{shape: 'star', colors, fade_colors, has_trail, has_twinkle}]}`, `sign_text_front: {messages: [4 lines], color: 'black', has_glowing_text}`, `pot_decorations: [back, left, right, front]`, `block_state: {facing: 'north'}`, `attribute_modifiers: [{type: 'minecraft:armor', id, amount, operation: 'add_value', slot: 'armor', display: {type: 'default'}}]`. Writing also takes old names inside (`ORIGINAL`, `BALL_LARGE`, `ADD_NUMBER`, `strength`, `effects`, `fade`, `trail`, `flicker`, `attribute`, slot `HELMET` …).
- Still CommandHelper keys (block entity data without a vanilla component): sign `waxed`, decorated pot `item`, furnace `burntime` / `cooktime`, brewing stand `brewtime` / `fuel`, spawner, beehive and command block keys, and `tags`.
- `rarity`, `trim`, `food` and `equippable` read in the vanilla shape: `rarity: 'epic'`, `trim: {material: 'minecraft:iron', pattern: 'minecraft:coast'}`, `food: {nutrition, saturation, can_always_eat}`, `equippable: {slot: 'head', equip_sound, asset_id, camera_overlay, allowed_entities, dispensable, swappable, damage_on_hurt, equip_on_interact, can_be_sheared, shearing_sound}`. Writing still takes the old shape (`EPIC`, `IRON`, `always`, `sound`, `asset`, `overlay`, `entities`, `damageable`, `interactable`, slot `HELMET` …).
- Item matching (`phas_item`, `ptake_item` …) compares `custom_name`, `lore`, `enchantments` and `custom_model_data`.
- A vanilla key set to `null` removes that component from the item.
- Kept as CommandHelper keys: keys with the vanilla name and shape (`damage`, `unbreakable`, `glider`, `instrument`, `lore`, `recipes`, `waxed`). The command block key `customname` is the name of the stored command block, not the item name.

## Entities

- `entity_spec` also returns and accepts vanilla-name keys (`variant`, `sound_variant`, `is_baby` …) and covers more mobs (copper golem, sniffer, camel, allay, warden …).
- Entity types are returned as vanilla names (`SNOW_GOLEM`, `ITEM`, `CHEST_MINECART`), in functions and in event data. Old names (`SNOWMAN`) are still accepted as input.
- ⚠ Event prefilters compare text: `type: 'SNOWMAN'` no longer matches. Use the vanilla name.

## Registry values

- Vanilla keys take and return **lowercase namespaced keys** (`minecraft:tabby`, `mypack:spotted`). Short (`tabby`) and old uppercase names are accepted too.
- Old keys keep uppercase names. A value added by a datapack or plugin shows as `MYPACK__NAME` instead of an error.
- Fixed values (potion effects, attributes, dye colors, equipment slots …) stay uppercase, as upstream.
- `play_sound` accepts resource pack sound keys (`mypack:boss.roar`).

## Functions

- New: `get_entity_data` / `set_entity_data` (custom data on an entity, also reads data written by CHFeatures), `heal_entity`, `get_tracked_by`, `get_collision_top`, `get_trading_inventory` / `set_trading_inventory`, `is_material_tagged`, `get_material_tag`, `pcursor_item` / `set_pcursor_item` (item on the mouse cursor), `pupdate_inventory`.
- `get_highest_block_at` takes an optional heightmap (`MOTION_BLOCKING_NO_LEAVES` …). `pcooldown` / `set_pcooldown` also take a cooldown group key (`mypack:wand`). `play_entity_effect` `HURT` plays the hurt animation again. `material_info` has `compostChance`.

## Events

- Player events carry `uuid`. Hand events carry `hand_slot` (off hand is `-106`). Damage and projectile events carry `damager_uuid`, `damager_type`, `shooter_uuid`, `shooter_type` (and `shooter_location` for dispensers).
- The `player` prefilter ignores case everywhere and was added to inventory, item, block, entity and vehicle events. Block events got a `world` prefilter.
- Inventory events carry `title`, `holder`, `clicked_inventory` (`TOP` / `BOTTOM` / null), `swap_item` / `swap_slot` (number keys and off-hand swap), close `reason`. `inventory_open` can change the window title (`modify_event('title', …)`).
- New events: `trade_select`, `player_trade`, `block_destroy`.
- ⚠ `entity_damage_player`: the `id` and `damager` prefilters now mean what the data says (`id` = the player who was hit). Use the new `damager_type` prefilter to filter by type.
- Old keys keep their names and values.

## License

Same as upstream: MIT / GPL dual license (`LICENSE.txt`, `SPECIAL_LICENSE.txt`).
