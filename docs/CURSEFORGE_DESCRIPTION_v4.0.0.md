# Journal Book Mod

A Minecraft Forge mod for version 1.20.1 that adds a collectible journal book system.

---

## Overview

This mod adds two items: the **Journal Book** and **Journal Pages**. All configurable content can be modified in the `journalmod-common.toml` file located in the `config` folder, including the content and default names of the journal book and pages. In-game, simply add pages to the journal book to read their contents.

## Features

- **Journal Book** — A leather-bound book that stores collected journal pages. Right-click to open and read.
- **Journal Pages** — Collectible pages distinguished by NBT data (`PageId: 1-n`). Right-click while holding a journal book in your inventory or offhand to add the page. A new page is consumed after it is added; duplicates are not added again and are kept.
- **Page Names** — Each page uses its configured title as its default item name, making it easy to recognize pages before collecting them. Players can rename pages with an anvil.
- **Fully Configurable** — All text content, page names, chapter names, and descriptions are defined in the config file.
- **Custom GUI** — An immersive book-style interface with page-turning animations, compact previous-page/next-page/table-of-contents buttons, and **Esc** to close the book.
- **Collected-Page Ordering** — Collected pages are arranged in the configured chapter and page order. Uncollected pages, including hidden story pages, do not leave blank spaces in the player's journal. Their configured `PageId` values remain stable, so authors can place later discoveries exactly where they belong in the story.
- **Page Images** — Add PNG illustrations to page text with a resource marker. Images keep their aspect ratio and stay on one page; see **Insert Images in a Page** below.
- **Journal Book Space** — Optionally store the journal in player-bound data and open it with the configurable **J** key.
- **Configurable Milestones** — Define six journal-related advancement triggers, hidden until earned and grouped in one white-background **JournalMod** tab.
- **Dropped-Item Protection** — Independently configure fire, lava, and void protection for dropped books and pages; all options default to `false`.
- **Datapack Rewards** — Listen for `journalmod:milestone` in your own datapack to grant items, experience, or run functions.

## Obtaining Items

Currently, neither item has a crafting recipe. They can be obtained through:

- **Creative Mode Inventory** — Look for the "Journal Book Mod" tab
- **Commands** — Use `/give` to obtain items with specific NBT data

### Command Examples

```mcfunction
/give @p journalmod:journal_book
/give @p journalmod:journal_page{PageId:1}
/give @p journalmod:journal_page{PageId:2}
```

Use `{PageId:1}` through `{PageId:n}` to get different pages. Each `PageId` corresponds to a page name defined in the config file.
The lowercase `pageid` spelling is also accepted in `/give` commands and is normalized to the existing `PageId` key when the page is read or used.

## Integration Ideas

These items can be integrated into various gameplay systems:

- **Loot Tables** — Add to dungeon chests, temples, or other structures
- **FTB Quests** — Use as quest rewards to gradually reveal the world's lore
- **Advancements and Achievements** — Reward pages when players reach important milestones
- **Mob Drops** — Let players discover pages through encounters
- **Custom Reward Systems** — Any mod or datapack that supports item rewards

This mod is ideal for **worldbuilding** — players gradually uncover the history and lore of your world as they collect new journal pages. Modpack creators can tell an original story in chapters, distribute pages at different stages of progression, and hide key pages as rewards or discoveries. Players can gather the pages into one journal and piece together the world's truth over time. Missing pages stay hidden from the player's view instead of appearing as empty entries, while their configured page IDs preserve their intended order.

### Datapack Rewards for Journal Milestones

JournalMod's `progressionAwards` config creates the journal milestones and their display. Item, experience, function, or progression rewards can be added separately in a datapack; no JournalMod code change is needed. Add a second advancement with your own namespace and ID, listening for the same `journalmod:milestone` event. This keeps your reward advancement separate from JournalMod's generated `journalmod:user/<id>` advancements.

Each JournalMod config row has 7 pipe-separated fields: `id|trigger|target|frame|title|description|icon`. For example, `first_page|first_page_collected||task|A Story Begins|Record your first page|minecraft:book` has an empty third field (`target`), shown by the adjacent `||`; `task` is the fourth field (`frame`). The other frame values are `goal` and `challenge`.

Available config triggers and their `target` values:

| Trigger | What it detects | `target` |
|---|---|---|
| `book_first_obtained` | First Journal Book obtained; first Journal Book Space activation also counts when enabled. | Leave blank |
| `page_first_obtained` | A specific page first recorded in a Journal Book or Journal Book Space; pickup alone does not count. | Page ID |
| `chapter_any_page` | First page recorded from a configured chapter. | One-based chapter number |
| `chapter_complete` | All configured pages from that chapter recorded in one journal. | One-based chapter number |
| `first_page_collected` | First page recorded in a journal. | Leave blank |
| `book_complete` | All configured pages recorded in one journal. | Leave blank |

Configured entries stay hidden until earned and are grouped beneath one white-background **JournalMod** tab. Clearing `progressionAwards` disables that tab and its configured awards without modifying vanilla or other mods' advancements. Config entries define the milestone and its display; they do not themselves grant rewards.

For Minecraft 1.20.1, place a datapack in `saves/<world>/datapacks/story_rewards/`. For example, `data/story_rewards/advancements/journal/first_page.json` can reward the first page recorded in a book or Journal Book Space:

```json
{
  "display": {
    "icon": { "item": "minecraft:book" },
    "title": { "text": "A Story Begins" },
    "description": { "text": "Record your first journal page." },
    "frame": "task",
    "hidden": true
  },
  "criteria": {
    "first_page_recorded": {
      "trigger": "journalmod:milestone",
      "conditions": { "milestone": "first_page_collected" }
    }
  },
  "rewards": {
    "experience": 25,
    "function": "story_rewards:journal/first_page"
  }
}
```

Create `data/story_rewards/functions/journal/first_page.mcfunction` to grant items or mark a story state:

```mcfunction
give @s minecraft:emerald 3
tag @s add forest_story_unlocked
```

The function runs for the player who earned the advancement. A tag can be used by your own datapack logic as a progression flag; unlocking a region controlled by another mod requires that mod's supported command or API. Vanilla datapacks cannot grant operator permissions. Other milestone values include `page_first_obtained:1`, `chapter_any_page:2`, `chapter_complete:3`, and `book_complete`. Install the datapack before players reach the milestone; custom event triggers are not retroactively fired for earlier gameplay. Run `/reload` after adding the pack. If the same milestone is also listed in `progressionAwards`, both advancements can appear; remove the matching config entry if you only want the datapack-defined advancement.

## How to Play

1. Obtain a Journal Book and the Journal Pages you discover during play.
2. Keep the Journal Book in your inventory or offhand.
3. Hold a Journal Page and right-click to add it to the book. The page is consumed when successfully added; a duplicate is not added again.
4. Right-click the Journal Book to read the pages you have collected. Use the previous-page, next-page, and table-of-contents buttons to navigate; press **Esc** to close it.

### Optional Journal Book Space

`journalBookSpaceEnabled` defaults to `false`, so the physical Journal Book works as usual. When enabled, the first right-click on a Journal Book consumes that book and activates a journal space bound to that player. Its existing collected pages are stored in the space. Later Journal Books are not consumed; they only show that the space is already active.

Press **J** to open the stored journal; the key can be rebound in Minecraft's Controls settings. Right-click a page to record it after activation. New pages are consumed when added, while duplicate pages are kept. Space data is stored with the player on the server and persists after logout and rejoin. Each player has a separate space. Disabling the option does not erase saved space data.

## Insert Images in a Page

Put a PNG in a mod or resource pack and insert its Minecraft resource location into the page text:

```text
The expedition reached the old gate. [[image:journalmod:textures/gui/old_gate.png]] Beyond it, the road descends underground.
```

For this example, the resource file is `assets/journalmod/textures/gui/old_gate.png`. Do not include the `assets/` directory in the marker. Use the correct namespace and a resource path ending in `.png`.

Images keep their aspect ratio and never split across pages. The layout scales an image to fit within one page. If it is scaled to fit the page height, that page contains only the image. If it is scaled to fit the page width, the image is centered; following text continues underneath only when more than one line fits in the remaining space. Otherwise, the text moves to the next page.

JournalMod also creates an instance-local `journalmod/images/` folder containing `journalmod_logo.png` (the Journal Book icon) and `pycoder_avatar.png` (the author avatar). Add custom PNGs directly to this folder and reference one with `[[image:journalmod:external/<filename>.png]]`. This format only accepts a flat PNG filename in that folder; it does not load arbitrary absolute paths. Existing custom images are preserved.

## Configuration

Config file location: `.minecraft/config/journalmod-common.toml`

```toml
["General Settings"]
journalBookName = "Journal Book"
coverTitle = "Adventure Journal"
introductionText = "A journal recording your adventures..."

["Page Settings"]
pageChapters = [
    "\"Beginnings\":\"The first traces of your adventure.\"",
    [
        "\"Departure\":\"Your journey begins here.\"",
        "\"Exploration\":\"You discover a new place. [[image:journalmod:textures/gui/old_gate.png]]\""
    ]
]
```

The outer `pageChapters` list alternates between a chapter entry (`"Chapter Name":"Chapter Introduction"`) and that chapter's list of page entries (`"Page Name":"Page Content"`). Chapter introductions and page content support `\n` line breaks and the image marker shown above. A page's configured name is also its default in-game item name.

In `General Settings`, `fireResistance`, `lavaResistance`, and `voidResistance` control dropped-item protection and default to `false`. `journalBookSpaceEnabled` also defaults to `false`. Under `Page Settings`, `progressionAwards` is optional and contains five sample milestones by default. The list can be edited or cleared; each entry uses `id|trigger|target|frame|title|description|icon`. See the trigger table above and the bilingual configuration guide for field meanings.

### JournalMod files in the config folder

JournalMod keeps its editable settings in `config/journalmod-common.toml` (directly inside `config`). It also creates `config/journalmod/generated_datapacks/journalmod_progression/` for configured advancement rewards. This generated pack contains:

- `pack.mcmeta` — identifies the generated data pack for Minecraft.
- `data/journalmod/advancements/root.json` — the shared root of the **JournalMod** advancement tab, including its white background. It exists only when at least one valid JournalMod award is configured.
- `data/journalmod/advancements/user/<id>.json` — one generated advancement for each entry in `progressionAwards`; `<id>` is the entry's first field.

These files are generated from `journalmod-common.toml`; do not edit them manually because JournalMod may regenerate them at startup. Clearing `progressionAwards` removes the generated root and award files, so the JournalMod tab is absent. Vanilla and other mods' advancement files are kept separate and are not modified.

## Credits

- **Author:** pycoder
- **Minecraft Version:** 1.20.1
- **Forge Version:** 47.2.0

---

# 日志书 Mod

一个适用于 Minecraft 1.20.1 的 Forge 模组，添加了可收集的日志书系统。

---

## 概述

这个 Mod 添加了两个物品：**日志书** 和 **书页**。所有可调信息都可在 `config` 文件夹的 `journalmod-common.toml` 文件中修改，包括日志书和书页的内容以及默认命名。游戏中将书页添加给日志书便可查看内容。

## 功能特性

- **日志书** — 一本皮革装订的书，用于存储收集到的书页。右键打开阅读。
- **书页** — 可收集的页面，通过 NBT 数据（`PageId: 1-n`）区分不同页码。在物品栏或副手持有日志书时，手持书页右键即可添加；新页成功添加后会被消耗，重复书页不会再次加入，也不会被消耗。
- **书页名称** — 每张书页默认显示配置中设置的标题，方便玩家在收集前辨认；玩家也可以用铁砧改名。
- **完全可配置** — 所有文本内容、书页名称、章节名称和描述均在配置文件中定义。
- **自定义 GUI** — 沉浸式的书本风格界面，带有翻页动画、简洁的上一页/下一页/目录按钮，并可按 **Esc** 关闭。
- **已收集书页排序** — 已收集的内容按照配置中的章节和书页顺序排列。尚未收集的书页（包括隐藏剧情页）不会在玩家看到的日志书中留下空位；每页原本配置的 `PageId` 仍保持不变，方便作者安排后续发现内容在故事中的位置。
- **书页图片** — 可在正文中插入 PNG 插图。图片保持比例且不会跨页，详见下方“在书页中插入图片”。
- **日志书空间** — 可将日志书存入绑定玩家的数据中，并通过可配置的 **J** 键打开。
- **可配置里程碑** — 设置六类日志相关进度触发；触发前隐藏，并统一归在一个纯白背景的 **JournalMod** 章节。
- **掉落物保护** — 分别配置掉落书本和书页的火焰、熔岩和虚空保护，默认均关闭。
- **数据包奖励接口** — 在自己的数据包中监听 `journalmod:milestone`，发放物品、经验或执行函数。

## 获取物品

目前这两种物品都未添加合成配方，可通过以下方式获取：

- **创造模式物品栏** — 找到“日志书模组”标签页
- **指令获取** — 使用 `/give` 指令获取带有特定 NBT 数据的物品

### 指令示例

```mcfunction
/give @p journalmod:journal_book
/give @p journalmod:journal_page{PageId:1}
/give @p journalmod:journal_page{PageId:2}
```

使用 `{PageId:1}` 到 `{PageId:n}` 获取不同的书页。每个 `PageId` 对应配置文件中设置的书页名称。
`/give` 也兼容小写 `pageid`；读取或使用时会规范化为原有的 `PageId` 键。

## 集成建议

这些物品可以集成到各种游戏系统中：

- **战利品表** — 添加到地牢、神殿或其他结构的箱子中
- **FTB 任务书** — 作为任务奖励，逐步揭示世界观的设定
- **进度与成就** — 在玩家达成重要里程碑时奖励书页
- **生物掉落** — 让玩家通过战斗和探索发现书页
- **自定义奖励系统** — 任何支持物品奖励的 Mod 或数据包

这个 Mod 非常适合作为**讲述游戏世界观的方式**。整合包作者可以把自创故事拆分成不同章节，在玩家推进任务、获得进度、探索结构或击败特定生物时发放对应书页，也可以把关键线索设为隐藏内容。玩家在游玩过程中把书页逐步收集进同一本日志书，自行拼出这个世界的真相。未收集内容在玩家视角中不会显示为空位；与此同时，每页配置的 `PageId` 仍然固定，因此作者可以预先安排故事顺序。

### 用数据包为日志里程碑添加奖励

JournalMod 的 `progressionAwards` 配置负责生成日志书里程碑及其显示；物品、经验、函数或剧情奖励可由独立数据包配置，无需修改 JournalMod 代码。数据包新增一个使用自己命名空间和 ID 的进度，并监听相同的 `journalmod:milestone` 事件。这样奖励进度与 JournalMod 自动生成的 `journalmod:user/<id>` 进度相互独立，不需要覆盖 Mod 生成的文件。

JournalMod 配置中每条进度由 7 项组成，以竖线分隔：`id|trigger|target|frame|title|description|icon`。例如，`first_page|first_page_collected||task|第一页|首次收录书页|minecraft:book` 的第 3 项 `target` 按触发类型留空，所以会看到连续的 `||`；`task` 是第 4 项 `frame`。其他 frame 值为 `goal` 和 `challenge`。

配置触发类型及 `target` 填写规则：

| 触发类型 | 判定条件 | `target` |
|---|---|---|
| `book_first_obtained` | 首次获得日志书；启用日志书空间时，首次激活也会触发。 | 留空 |
| `page_first_obtained` | 指定书页首次收录进日志书或日志书空间；只拾取不会触发。 | 书页 ID |
| `chapter_any_page` | 首次收录指定章节的任意书页。 | 从 1 开始的章节编号 |
| `chapter_complete` | 一本日志书收录该章节的全部已配置书页。 | 从 1 开始的章节编号 |
| `first_page_collected` | 首次将任意书页收录进日志。 | 留空 |
| `book_complete` | 一本日志书收录全部已配置书页。 | 留空 |

配置进度在达成前隐藏，并归在一个纯白背景的 **JournalMod** 章节。清空 `progressionAwards` 后该章节和配置进度关闭，原版及其他 Mod 的进度不受影响。配置条目定义里程碑条件和显示，本身不会发放奖励。

在 Minecraft 1.20.1 中，将数据包放入 `saves/<世界名>/datapacks/story_rewards/`。例如，`data/story_rewards/advancements/journal/first_page.json` 可以在玩家首次把书页收录到日志书或日志书空间时发放奖励：

```json
{
  "display": {
    "icon": { "item": "minecraft:book" },
    "title": { "text": "故事的开始" },
    "description": { "text": "将第一张书页收录进日志书。" },
    "frame": "task",
    "hidden": true
  },
  "criteria": {
    "first_page_recorded": {
      "trigger": "journalmod:milestone",
      "conditions": { "milestone": "first_page_collected" }
    }
  },
  "rewards": {
    "experience": 25,
    "function": "story_rewards:journal/first_page"
  }
}
```

再创建 `data/story_rewards/functions/journal/first_page.mcfunction` 来发放物品或标记剧情状态：

```mcfunction
give @s minecraft:emerald 3
tag @s add forest_story_unlocked
```

函数会以达成进度的玩家为执行对象。玩家标签可供自己的数据包逻辑作为剧情进度标记；若要解锁由其他 Mod 控制的区域，需要调用该 Mod 支持的命令或 API。原版数据包不能直接授予管理员权限。其他里程碑值包括 `page_first_obtained:1`、`chapter_any_page:2`、`chapter_complete:3` 和 `book_complete`。请在玩家达成里程碑前安装数据包；此前发生过的自定义事件不会追溯触发。添加数据包后运行 `/reload`。如果同一里程碑也写在 `progressionAwards` 中，两项进度都会显示；只想显示数据包的进度时，可以从配置中移除对应条目。

## 玩家使用方法

1. 获取一本日志书和探索过程中发现的书页。
2. 将日志书放在物品栏或副手中。
3. 手持书页右键，将它加入日志书。成功加入后书页会被消耗；已经收集过的重复书页不会再次加入。
4. 右键日志书阅读已收集内容。使用上一页、下一页和目录按钮翻阅；按 **Esc** 关闭日志书。

### 可选日志书空间

`journalBookSpaceEnabled` 默认是 `false`，实体日志书保持原有用法。启用后，首次右键日志书会消耗这本书，并开启绑定到该玩家的日志空间；书中已收集的页面也会保存进去。之后右键其他日志书不会消耗，只会提示空间已开启。

按 **J** 打开日志空间；可以在 Minecraft 控制设置中更改按键。空间开启后，右键书页会将其收录：新书页会被消耗，重复书页会保留。空间数据保存在服务端玩家数据中，退出后再次加入仍会保留；每名玩家各自独立。关闭该配置不会删除已有空间数据。

## 在书页中插入图片

将 PNG 图片放入某个 Mod 资源或资源包，并在书页正文中写入 Minecraft 资源位置：

```text
探险队抵达了古老的大门。[[image:journalmod:textures/gui/old_gate.png]] 大门后方的道路通往地下。
```

此例中的文件路径为 `assets/journalmod/textures/gui/old_gate.png`。标记中不要写 `assets/`，命名空间和资源路径必须正确，路径以 `.png` 结尾。

图片保持宽高比例，并且不会拆分到不同页面；系统会把图片缩放到单页范围内。图片按高度缩放并占满页面高度时，该页只显示图片。图片按宽度缩放时会在页面中居中；只有剩余空间能容纳超过一行文字时，后续文字才会继续排在图片下方，否则文字会移到下一页。

JournalMod 会在当前 Minecraft 实例目录创建 `journalmod/images/`，其中 `journalmod_logo.png` 是日志书物品图标，`pycoder_avatar.png` 是作者头像。开发者可将自己的 PNG 放在此目录根部，并通过 `[[image:journalmod:external/<文件名>.png]]` 引用；仅接受该目录内的单层 PNG 文件名，不读取电脑上的任意路径，已有自定义图片会保留。
当前 Minecraft 实例目录会创建 `journalmod/images/`，其中 `journalmod_logo.png` 是日志书物品图标，`pycoder_avatar.png` 是作者头像。开发者可将自己的 PNG 放在此目录根部，并通过 `[[image:journalmod:external/<文件名>.png]]` 引用；仅接受该目录内的单层 PNG 文件名，不读取电脑上的任意路径，已有自定义图片会保留。

## 配置文件

配置文件位置：`.minecraft/config/journalmod-common.toml`

```toml
["General Settings"]
journalBookName = "日志书"
coverTitle = "冒险日志"
introductionText = "这是一本记录冒险经历的日志书..."

["Page Settings"]
pageChapters = [
    "\"启程\":\"冒险的第一段记录。\"",
    [
        "\"离开故乡\":\"旅程从这里开始。\"",
        "\"探索遗迹\":\"你发现了一处新地点。[[image:journalmod:textures/gui/old_gate.png]]\""
    ]
]
```

外层 `pageChapters` 列表按顺序交替放置章节信息（`"章节名称":"章节介绍"`）和该章节的书页列表（`"书页名称":"书页正文"`）。章节介绍与书页正文都支持 `\n` 换行和上方的图片标记。配置中的书页名称同时也是游戏内书页物品的默认名称。

`General Settings` 中的 `fireResistance`、`lavaResistance`、`voidResistance` 控制掉落物保护，默认均为 `false`；`journalBookSpaceEnabled` 也默认关闭。`Page Settings` 中的 `progressionAwards` 默认带有五个进度示例，可自行修改或清空。每条格式为 `id|trigger|target|frame|title|description|icon`，字段和触发条件详见上表及双语配置指南。

### config 文件夹中的 JournalMod 文件

可编辑设置保存在 `config/journalmod-common.toml`（直接位于 `config` 文件夹中）。此外，JournalMod 会在 `config/journalmod/generated_datapacks/journalmod_progression/` 自动生成进度奖励数据包，其中包括：

- `pack.mcmeta` — Minecraft 识别该生成数据包所需的元数据。
- `data/journalmod/advancements/root.json` — **JournalMod** 进度章节的共同根节点和纯白背景。只有配置了至少一条有效 JournalMod 进度时才会生成。
- `data/journalmod/advancements/user/<id>.json` — `progressionAwards` 每条配置对应一个进度文件；`<id>` 是该条目的第一项。

这些文件由 `journalmod-common.toml` 自动生成，不要手动编辑，否则 JournalMod 可能在启动时重新生成并覆盖。清空 `progressionAwards` 后，生成的根节点和奖励文件会被移除，因此不会出现 JournalMod 进度章节。原版及其他 Mod 的进度文件与此分开，不会被修改。

## 制作信息

- **作者：** pycoder
- **Minecraft 版本：** 1.20.1
- **Forge 版本：** 47.2.0
