# DESIGN — rpgmod 設計記録

## 決定 1: 対象は Minecraft 26.3 / Forge 66.1.9 / Java 25（2026-11-29）

ユーザーの「Forge、最新版、RPG系」の指示に基づく。2026-11-29 時点の最新正式版は
Minecraft Java 26.3（2026-09-15 リリース）で、Forge の 26.3 向け最新は 66.1.9
（2026-11-18）。雛形は公式 MDK（forge-26.3-66.1.9-mdk.zip）を使用する。
26.3 は出たばかりで他Modの対応は薄いが、本Modは単体で完結する内容のため問題なしと判断。

## 決定 2: RPGデータはプレイヤーの永続NBTに保存する

レベル・経験値・マナは `Player.getPersistentData()` の `rpgmod` コンパウンドに保存する。
Capability / Attachment の仕組みは Forge の世代ごとに変化が大きく、永続NBTは
バージョンをまたいでも壊れにくい。死亡時の作り直しは `PlayerEvent.Clone` で引き継ぐ。
レベルボーナスは固定IDの属性モディファイア（体力 +2/レベル、攻撃力 +0.5/レベル）で付け替え、
二重適用を防ぐ。

## 決定 3: カスタムパケットは使わない

ステータス表示はサーバー側のチャット／アクションバー表示と `/rpg` コマンドで完結させ、
クライアント同期パケットを持たない。同期ずれの事故が起きず、マルチでもそのまま動く。
HUD表示は将来の拡張（その時点でパケットを導入する）。

## 決定 4: 鉱石生成はデータ駆動（worldgen JSON + Forge biome modifier）

ミスリル鉱石の生成はコードではなく JSON で定義する
（configured/placed feature + `forge:add_features`）。バランス調整がJSONの差し替えで済む。

## 決定 5: コンパイル検証は GitHub Actions の CI で行う（2026-11-29）

Muse の実行環境では Java プロセスのTCP接続が権限レイヤーで遮断され
（other_tcp を Ask に変えても JVM の接続はリセットされることを実測）、
ローカルで Gradle を回せない。そのため検証は CI（.github/workflows/ci.yml）に寄せ、
push のたびにビルド結果を確認する運用にした。ユーザーの手元では build.sh /
build.bat で通常どおりビルドできる。

## 26.3 / Forge 66 のAPI実測メモ（初回CIのエラー4件から確定）

- イベントは全てレコード＋イベントごとの `BUS` 方式（例: `LivingDeathEvent.BUS`、
  `TickEvent.PlayerTickEvent.Post.BUS`）。登録は `BUS.addListener(...)` で行い、
  `@Mod.EventBusSubscriber` は使わない。
- `SmallFireball` は `net.minecraft.world.entity.projectile.hurtingprojectile` 配下。
  コンストラクタ `(Level, LivingEntity, Vec3)` は健在。
- `ToolMaterial` はレコードで、引数は
  `(TagKey<Block> incorrectBlocks, int durability, float speed, float attackDamageBonus,
  int enchantmentValue, TagKey<Item> repairItems)`。修理素材は Ingredient ではなく
  アイテムタグで指定する（本Modは `rpgmod:repairs_mythril_tools` タグ＝ミスリルインゴット）。
- `Ingredient` の正しい場所は `net.minecraft.world.item.crafting.Ingredient`。
- `Player.displayClientMessage(Component, boolean)` は廃止。アクションバー表示は
  `sendOverlayMessage(Component)` を使う（CI 2回目のエラー4件で確定）。

## 未検証・保留

- ゲーム内での実動作（マナ回復、レベルアップ、鉱石生成など）はユーザーの
  実機確認待ち。CIで担保できるのはコンパイルまで。
- マナベリーの入手経路は v1.0.0 ではクリエイティブタブのみ（自然生成は今後）。
