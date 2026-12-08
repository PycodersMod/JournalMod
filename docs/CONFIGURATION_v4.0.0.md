# JournalMod v4.0.0 Configuration

The Forge common configuration is generated at `.minecraft/config/journalmod-common.toml`. Back up the file before editing it. Restart the world/server after changing progression awards so the generated data pack is rebuilt and loaded.

## Dropped-item protection

These settings apply to Journal Books and Journal Pages dropped as item entities. All default to `false`.

```toml
["General Settings"]
fireResistance = false
lavaResistance = false
voidResistance = false
```

- `fireResistance`: protects the items from fire damage.
- `lavaResistance`: protects the items from lava damage.
- `voidResistance`: keeps the items from being lost below the current dimension's minimum build height; they float just above that boundary. The dimension's actual minimum height is used.

Fire and lava protection are independent. Void protection only changes behavior below the dimension boundary.

## Journal Book Space

`journalBookSpaceEnabled` is an optional, player-bound journal space. It defaults to `false`, which preserves normal Journal Book use. Set it to `true` and restart the world/server to enable it.

```toml
["General Settings"]
journalBookSpaceEnabled = false
```

When enabled, right-clicking a Journal Book for the first time consumes one copy and stores its existing pages in that player's space. The action-bar message confirms activation. Later Journal Books are not consumed; they only show that the space is already active. Press **J** to open the stored journal. The key can be rebound in Minecraft's Controls settings. The space is stored in server-side player data and persists across multiplayer logout and rejoin. Pages can be added only after activation; a new page is consumed after it is recorded, while a duplicate page is kept and reported. When this option is disabled, the stored data is retained, and ordinary physical-book behavior resumes.

## Optional progression awards

The new default config contains five examples covering the task, goal, and challenge frames. Replace or remove entries as needed; an empty list disables JournalMod advancements. Each entry becomes `journalmod:user/<id>` and uses the selected vanilla advancement frame.

```toml
["Page Settings"]
progressionAwards = [
    "first_page|first_page_collected||task|第一页|首次将任意书页添加到日志书。|minecraft:book",
    "chapter_two|chapter_any_page|2|goal|第二章|首次将第二章的任意书页添加到日志书。|minecraft:writable_book",
    "chapter_three_complete|chapter_complete|3|goal|第三章完成|在日志书中收集齐第三章全部书页。|minecraft:knowledge_book",
    "first_chapter_first_page|page_first_obtained|1|goal|第一章第一节|将第一章第一节 Departure 添加到日志书。|minecraft:paper",
    "all_complete|book_complete||challenge|全部完成|在日志书中收集齐整本书的全部内容。|minecraft:enchanted_book"
]
```

Fields are separated by `|` and must appear in this order:

`id|trigger|target|frame|title|description|icon`

This is **7 fields**. In the first example, `target` is intentionally blank, so `||` separates fields 2 and 4: `first_page | first_page_collected | [blank target] | task | 第一页 | ... | minecraft:book`. Here, `task` is field 4 (`frame`).

- `id`: unique lower-case ID using letters, numbers, `.`, `_`, or `-`.
- `trigger`: one of the six values below.
- `target`: use a page ID for `page_first_obtained`, a one-based chapter number for `chapter_any_page` / `chapter_complete`, and leave it empty for `book_first_obtained`, `first_page_collected`, or `book_complete`. Missing required targets or supplying an unused target makes that entry invalid.
- `frame`: `task`, `goal`, or `challenge`.
- `title` and `description`: displayed in the advancement UI.
- `icon`: an item resource ID, such as `minecraft:book`.

| Trigger | Requirement |
|---|---|
| `book_first_obtained` | The player first obtains a Journal Book; with Journal Book Space enabled, activation also awards it. |
| `page_first_obtained` | The player records the specified page ID in a Journal Book or Journal Book Space; picking up an unrecorded page does not trigger. |
| `chapter_any_page` | The player records any page from the specified chapter in a Journal Book or Journal Book Space. |
| `chapter_complete` | One Journal Book or Journal Book Space contains all configured pages from the specified chapter. |
| `first_page_collected` | The player records the first page in a Journal Book or Journal Book Space. |
| `book_complete` | One Journal Book or Journal Book Space contains all configured pages. |

Chapter numbers follow the order of chapter entries in `pageChapters`. A configured advancement is awarded once per player by Minecraft's normal advancement progress tracking. Invalid entries are rejected by config validation.
All JournalMod-configured advancements are hidden from the advancement screen until their trigger is earned. They are grouped beneath one `JournalMod` tab with a plain white background. The tab is generated only while `progressionAwards` contains at least one valid entry. Clearing the list disables this tab and its configured awards; vanilla and other mods' advancements are not replaced or edited.

## Page image files

On startup, JournalMod creates `journalmod/images` directly in the active Minecraft instance/game directory. The bundled Journal Book item icon is copied as `journalmod_logo.png`; the bundled author avatar is copied as `pycoder_avatar.png`. Existing user files are preserved. If an older `journalmod_logo.png` is byte-for-byte identical to the formerly mis-seeded avatar, it is replaced by the correct Journal Book icon. Put custom PNGs in this folder and reference them in page text with `[[image:journalmod:external/<filename>.png]]`, for example:

```text
Every journey starts with a single step. [[image:journalmod:external/journalmod_logo.png]]
But this is not the end; it is a new beginning. [[image:journalmod:external/pycoder_avatar.png]]
```

Only a flat PNG filename is accepted. JournalMod does not read absolute paths or files elsewhere on the computer. The existing `[[image:<namespace>:textures/...png]]` resource-pack syntax remains supported.

## Page item command IDs

Both command spellings are accepted; JournalMod normalizes the tag back to canonical `PageId` when the page is read or used.

```mcfunction
/give @p journalmod:journal_page{PageId:1}
/give @p journalmod:journal_page{pageid:1}
```

## 中文说明

Forge 通用配置文件会生成在 `.minecraft/config/journalmod-common.toml`。编辑前建议备份。修改进度奖励后，重启世界或服务器，以重新生成并加载对应数据包。

### 掉落物抗性

以下配置只影响掉落在世界中的日志书和书页，默认值均为 `false`：

```toml
["General Settings"]
fireResistance = false
lavaResistance = false
voidResistance = false
```

- `fireResistance`：启用后，物品不会被火焰伤害摧毁。
- `lavaResistance`：启用后，物品不会被熔岩伤害摧毁。
- `voidResistance`：启用后，物品会在当前维度的最低建筑高度上方漂浮，不会继续掉入虚空；使用维度自己的最低高度，不固定写死主世界坐标。

火焰与熔岩抗性互相独立；虚空抗性只改变物品越过维度下界后的行为。

### 日志书空间

`journalBookSpaceEnabled` 是可选的玩家专属日志书空间，默认 `false`，此时日志书保持原有右键打开方式。将其设为 `true` 并重启世界/服务器后启用：首次右键日志书会消耗一本，并把该书已有的书页存入玩家专属空间；字幕栏会提示开启成功。开启后再右键日志书不会消耗物品，只提示空间已开启。按 **J** 打开空间中的日志书，按键可在 Minecraft 控制设置中重新绑定。空间保存在服务端玩家数据中，多人游戏下线再上线仍会保留。只有空间开启后，右键书页才会将其加入空间；新书页加入后消耗，重复书页不消耗并提示已收录。关闭此配置不会删除已有空间数据，玩家会恢复使用实体日志书。

### 可选进度奖励

新生成的默认配置包含五个示例，覆盖进度、目标和挑战三种样式。开发者可以按需替换或删除；列表留空时不生成 JournalMod 自定义进度，也不会出现“JournalMod”章节。所有配置进度都归在单独的“JournalMod”章节下，使用纯白背景；原版和其他 Mod 的进度不受影响。每项对应 `journalmod:user/<id>`，并使用所选的原版进度框架样式。

```toml
["Page Settings"]
progressionAwards = [
    "first_page|first_page_collected||task|第一页|首次将任意书页添加到日志书。|minecraft:book",
    "chapter_two|chapter_any_page|2|goal|第二章|首次将第二章的任意书页添加到日志书。|minecraft:writable_book",
    "chapter_three_complete|chapter_complete|3|goal|第三章完成|在日志书中收集齐第三章全部书页。|minecraft:knowledge_book",
    "first_chapter_first_page|page_first_obtained|1|goal|第一章第一节|将第一章第一节 Departure 添加到日志书。|minecraft:paper",
    "all_complete|book_complete||challenge|全部完成|在日志书中收集齐整本书的全部内容。|minecraft:enchanted_book"
]
```

字段必须按以下顺序填写，并使用 `|` 分隔：

`id|trigger|target|frame|title|description|icon`

这里是 **7 项**。第一条例子中的 `target` 按触发类型留空，因此 `||` 分隔第 2 项和第 4 项：`first_page | first_page_collected | [target 留空] | task | 第一页 | ... | minecraft:book`。其中第 4 项 `task` 就是 `frame`。

- `id`：唯一小写 ID，可使用字母、数字、`.`、`_`、`-`。
- `trigger`：使用下表中的六种触发条件之一。
- `target`：`page_first_obtained` 填书页 ID；`chapter_any_page` / `chapter_complete` 填从 1 开始的章节编号；`book_first_obtained`、`first_page_collected`、`book_complete` 必须留空。缺少必需目标或给无需目标的类型填写内容，都会使该条目无效。
- `frame`：`task`（进度）、`goal`（目标）或 `challenge`（挑战）。
- `title` 和 `description`：游戏进度界面中显示的名称与描述。
- `icon`：物品资源 ID，例如 `minecraft:book`。

| 触发条件 | 要求 |
|---|---|
| `book_first_obtained` | 玩家首次获得日志书；启用日志书空间时，首次开启空间也会触发。 |
| `page_first_obtained` | 指定 ID 的书页被加入日志书或日志书空间；只捡起未收录的书页不会触发。 |
| `chapter_any_page` | 玩家将指定章节的任意书页记录进日志书或日志书空间。 |
| `chapter_complete` | 一本日志书或日志书空间收录了指定章节的全部已配置书页。 |
| `first_page_collected` | 玩家首次将书页记录进日志书或日志书空间。 |
| `book_complete` | 一本日志书或日志书空间收录了全部已配置书页。 |

章节编号按照 `pageChapters` 中章节信息出现的顺序计算。Minecraft 会按原版规则为每位玩家记录一次进度。格式不合法的条目会被配置校验拒绝。
所有由 JournalMod 配置的进度在达成条件前都会隐藏，触发后才会显示。

### 书页图片

JournalMod 启动后会在当前 Minecraft 实例/游戏目录中创建 `journalmod/images` 文件夹。若文件不存在，会把 Journal Book 物品图标复制为 `journalmod_logo.png`，把作者头像复制为 `pycoder_avatar.png`；玩家自定义的文件会保留。若旧版曾把与内置头像完全相同的图片错误放在 `journalmod_logo.png`，升级时会将其替换为正确的书本图标。将自定义 PNG 放入此文件夹后，在书页文字中使用 `[[image:journalmod:external/<文件名>.png]]` 引用，例如：

```text
Every journey starts with a single step. [[image:journalmod:external/journalmod_logo.png]]
But this is not the end; it is a new beginning. [[image:journalmod:external/pycoder_avatar.png]]
```

只接受文件夹根目录下的 PNG 文件名，不读取任意绝对路径或电脑其他位置的文件。原有 `[[image:<命名空间>:textures/...png]]` 资源包格式仍然兼容。

### 书页指令

两种大小写形式都可使用；读取或使用书页时，JournalMod 会将小写键规范化回原有的 `PageId`：

```mcfunction
/give @p journalmod:journal_page{PageId:1}
/give @p journalmod:journal_page{pageid:1}
```
