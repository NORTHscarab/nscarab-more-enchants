# Nscarab More Enchants

一个为 Minecraft 1.21.11 添加多种全新附魔的 Fabric 模组合集。

持续更新中（也许）

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.11-green)](https://www.minecraft.net/)
[![Fabric](https://img.shields.io/badge/Mod%20Loader-Fabric-blue)](https://fabricmc.net/)
[![Java](https://img.shields.io/badge/Java-21-orange)](https://adoptium.net/)

---

## 模组信息

| 项目 | 详情                    |
|------|-----------------------|
| 模组名称 | Nscarab More Enchants |
| Minecraft 版本 | 1.21.11               |
| 模组加载器 | Fabric                |
| Java 版本 | 21                    |
| Fabric API | 0.141.6+              |
| 模组版本 | 0.1.0                 |

---

## 附魔列表

### 压力 (Pressure)

- **最大等级**：3
- **适用物品**：镐、剑、斧（以及附魔书）
- **附魔槽位**：主手
- **稀有度权重**：5

> 压力附魔赋予了工具两种不同的能力：挖掘煤矿时有机率获得钻石，以及在战斗中造成额外伤害并施加特殊控制效果。

#### 挖掘效果

当使用附有"压力"附魔的工具挖掘**煤矿石**或**深层煤矿石**时，有一定概率掉落**钻石**而非煤炭。

| 附魔等级 | 煤矿石掉落钻石概率 | 煤炭块掉落钻石概率 |
|----------|:------------------:|:------------------:|
| 等级 I   | 10%                | 20%                |
| 等级 II  | 20%                | 40%                |
| 等级 III | 30%                | 60%                |

- 煤炭块的掉落概率为煤矿石的 **2 倍**
- 仅在**生存模式**下生效
- 挖掘煤矿石时，原有的煤炭掉落将被替换为 1 个钻石
- 概率判定失败时，方块正常掉落煤炭

#### 战斗效果

使用附有"压力"附魔的武器攻击目标时，将造成**额外伤害**并触发特殊效果。

**额外伤害**

| 附魔等级 | 额外伤害 |
|----------|:----:|
| 等级 I   |  +1  |
| 等级 II  |  +2  |
| 等级 III | +3   |

**免疫机制**

为防止压力附魔过于强大，模组内置了**伤害累计与免疫系统**：

- 系统会追踪目标在 **5 秒内**受到的压力额外伤害总量
- 当累计额外伤害达到 **6.0** 时，目标将获得 **10 秒免疫**，期间不会受到压力附魔的额外伤害和特殊效果
- 免疫结束后，伤害记录清零，目标可再次受到压力附魔影响

**目标类型与特殊效果**

压力附魔的额外效果会因目标类型不同而有所区别：

| 目标类型 | 特殊效果 | 持续时间 |
|----------|----------|:--------:|
| **玩家** | 移动速度 **-20%**、攻击速度 **-20%** | 等级 × 1 秒 |
| **普通生物** | 逃离攻击者 | 等级 × 1 秒 |
| **Boss生物**（末影龙、凋零、监守者） | 无特殊效果 | - |

#### 逃跑系统

当普通生物受到压力附魔攻击后，将触发逃跑行为：

- 生物会**清除**当前对攻击者的仇恨目标
- 生物会主动向**远离攻击者**的方向移动
- 在逃跑期间，生物**无法重新将攻击者设为目标**（通过 Mixin 拦截 `setTarget` 方法）
- 逃跑持续时间结束后，生物恢复正常行为
- 逃跑速度默认为 **1.1**，可通过游戏内指令调整

#### 玩家负面效果

当玩家受到压力附魔攻击时：

- 移动速度降低 20%（`ADD_MULTIPLIED_TOTAL` 运算）
- 攻击速度降低 20%（`ADD_MULTIPLIED_TOTAL` 运算）
- 效果持续时间为 `附魔等级 × 1 秒`
- 效果到期后自动移除属性修饰符

---

### 赖着不死（Refuse to Die）

#### 灵感来源：
游戏《明日方舟》的干员斩业星熊。

穿上附有该附魔的盔甲，玩家将获得强大的生存能力——生命值提升至**三倍**，并在原本的生命值耗尽时进入黄色血条状态。

#### 附魔特质

该附魔可以附给盔甲（和附魔书），等级仅有1级，不能与保护、爆炸保护、火焰保护、弹射物保护等"保护"类附魔共存于一件装备上，且当玩家穿有两件及以上带有该附魔的装备时，附魔效果**不可叠加**。

#### 生命值扩展

穿上附有"赖着不死"附魔的盔甲后，玩家的**最大生命值提升至 300%**（即原本最大生命值的 3 倍）。

- 基础生命值 20 点（10 颗心）→ 附魔后 60 点（30 颗心）
- 脱下盔甲后，生命值自动恢复为正常上限
- 处于黄色血条时脱下唯一附有"赖着不死"的盔甲，角色会**直接死亡**

#### 红血区（200% ~ 300%）

当生命值处于最大生命值的 200% ~ 300% 时，血条显示为**正常的红色**。

- 此阶段所有机制与原版一致
- 自然回血正常工作
- 治疗效果正常生效

#### 黄血区（0% ~ 200%）

当生命值降至最大生命值的 200% 以下时，进入**黄血状态**，血条显示为黄色。

| 特性 | 说明 |
|------|------|
| 自然回血 | **被阻止**——黄血状态下无法自然恢复生命 |
| 外部治疗 | **被阻止**——药水、金苹果等治疗效果均无效 |
| 缓慢再生 | 受到伤害后需等待 **5 秒**（100 tick），之后以 **2.5%黄色血条上限/秒** 的速度缓慢恢复 |
| 受伤重置 | 每次受到伤害都会重置受伤冷却，重新等待 5 秒 |
| 恢复上限 | 缓慢再生仅能将生命值恢复到黄血区上限（200%），达到后自动切回红血 |

#### 视觉变化

| 状态 | 血条颜色 | 血条上限 |
|------|---------|---------|
| 红血区（200% ~ 300% HP） | 红色 ❤ | 20 格（10 颗心） |
| 黄血区（0 ~ 200% HP） | 黄色 💛 | 显示当前黄血值 |

---

### 睡着了 (Sleepy)

#### 附魔特质

- **类别**：诅咒附魔（不会出现在附魔台；与普通诅咒一样属于宝藏附魔，可通过战利品和交易获得）
- **最大等级**：2
- **适用物品**：盔甲（`#minecraft:enchantable/armor`）
- **附魔槽位**：`armor`
- **与其他附魔可共存**，但睡着时同一件盔甲上的其他附魔也会一并失效

#### 入睡

每个附有“睡着了”的盔甲槽位独立计时。穿戴者在这件盔甲穿戴期间保持未受伤：

| 附魔等级 | 未受伤时间 |
|----------|------------|
| I        | 2 分钟     |
| II       | 1 分钟     |

时间一到，这件盔甲进入睡眠状态：

- 盔甲上的**全部附魔**（包括“睡着了”自身和其他所有附魔）暂时失效
- 盔甲的**护甲值、护甲韧性等属性修饰符**也一并失效，相当于暂时没穿这件盔甲
- 动作栏提示 `z...z...z...`

#### 唤醒

盔甲**不会自然醒来**：只要不挨打，就会一直睡下去。唤醒需要穿戴者在短时间内连续受到两次伤害：

| 附魔等级 | 两次受击之间的唤醒窗口 |
|----------|------------------------|
| I        | 30 秒                  |
| II       | 15 秒                  |

- 盔甲睡着期间受到第一次伤害：动作栏提示 `干嘛……`，并从这一刻开始计算唤醒窗口
- 在唤醒窗口内再受到一次伤害：盔甲被唤醒，恢复全部附魔与护甲属性，动作栏提示 `！`
- 超过唤醒窗口才再次受伤：这次伤害不算第二次受击，而是作为新的第一次受击重新计时，并再次提示 `干嘛……`
- 醒着的盔甲只要穿戴者受到伤害，就会重置无伤计时
- 睡眠状态与暂存的附魔保存在物品数据中，脱下再穿仍会保持睡着；被唤醒前物品上的附魔与属性不会显示

#### 技术实现

- `SleepyManager`：管理无伤计时、入睡、受击窗口与唤醒
- 入睡时将 `DataComponents.ENCHANTMENTS` 与 `DataComponents.ATTRIBUTE_MODIFIERS` 编码后暂存进物品的 `CUSTOM_DATA`，再从物品上移除这两个组件；唤醒时解码并恢复
- `ServerTickMixin` 每 tick 驱动 `SleepyManager.tick`
- `LivingEntityHurtMixin` 在玩家成功受伤后调用 `SleepyManager.onPlayerHurt`

---

### 诈尸 (Playing Possum)

#### 附魔特质

- **最大等级**：1
- **适用物品**：头盔（`#minecraft:enchantable/head_armor`）
- **附魔槽位**：`head`
- **获取**：可出现在附魔台、村民交易与随机战利品中
- **生物限制**：没有放入 `#minecraft:non_treasure`，而是显式写入 `in_enchanting_table`、`tradeable`、`on_traded_equipment` 和 `on_random_loot`，因此正常刷怪装备不会带这个附魔；诈尸的触发逻辑本身也只对玩家生效

#### 效果

穿戴附有“诈尸”附魔的头盔时，玩家死亡后，死亡界面会在原有的【重生】/【旁观】和【返回标题界面】之外额外显示【诈尸】选项：

- 选择【诈尸】：原地以 **1 点生命**复活，**物品与经验都不掉落**
- 复活后获得 **3 秒缓慢 I**（不加失明）
- 复活后，该头盔上的“诈尸”附魔会被移除，一件头盔只能触发一次；消耗后附魔组件会保留为空，因此可以再次通过附魔台、铁砧或 `/enchant` 重新附上
- 选择【重生】或【返回标题界面】：原本的死亡掉落会照常结算（实现上被推迟到重生或退出时执行），不会因为这条附魔改变原版结果
- 若 gamerule `keepInventory` 为 `true`，死亡本来就不会掉落物品，此附魔正常可用
- “睡着了”会让头盔暂时失去全部附魔，此时死亡界面不会出现【诈尸】

#### 技术实现

- `DeathScreenMixin`：在死亡界面追加【诈尸】按钮，点击后发送 C2S 请求
- `PlayingPossumPayloads`：C2S 诈尸请求与 S2C 复活成功通知
- `LivingEntityHurtMixin`：在 `dropAllDeathLoot` 处暂缓符合条件玩家的死亡掉落，并阻止可诈尸玩家的服务端死亡实体被提前移除
- `LocalPlayerMixin`（客户端）：阻止可诈尸玩家的客户端 `LocalPlayer` 被 `tickDeath` 移除，否则诈尸后客户端玩家实体已失效，血量和界面正常但无法移动
- `PlayerListMixin`：在 `PlayerList.respawn`/`remove` 时补做暂缓的掉落，确保未选择【诈尸】时行为与原版一致；服务器关闭时也会在保存前补做掉落
- `PlayingPossumManager`：校验请求，移除头盔上的诈尸附魔（保留空的附魔组件，避免之后无法重新附魔），将生命设为 1，施加 3 秒缓慢 I，并恢复死亡时暂停的区块加载、清掉重生用的 60 tick 客户端加载等待，避免诈尸后短暂无法移动

### 甩锅 (Scapegoat)

#### 附魔特质

- **最大等级**：3
- **适用物品**：胸甲（`#minecraft:enchantable/chest_armor`）
- **附魔槽位**：`armor`（由适用物品限定到胸甲）
- **获取**：普通附魔，已加入 `#minecraft:non_treasure`，可出现在附魔台、交易和随机战利品中，也可能随生物生成装备出现
- **稀有度权重**：4

#### 效果

穿戴附有“甩锅”附魔的胸甲时，受到伤害会把一部分伤害转给 **当前等级生效范围内符合优先级的另一个目标**：

| 等级 | 转移比例 | 生效范围 |
|------|----------|----------|
| I | 20% | 9 格 |
| II | 30% | 12 格 |
| III | 50% | 18 格 |

- 在生效范围内的目标中按以下优先级选择：**敌对生物 > 友好生物与中立生物 > 其他玩家**；同一优先级内选择距离穿戴者最近的
- 敌对生物用原版 `Enemy` 判断，但实现了 `NeutralMob` 的生物归入中立档（例如末影人、狼、蜜蜂、铁傀儡等）；其余非玩家生物归入友好档
- 不包括穿戴者自己，也会排除已死亡、旁观者、无法受伤的生物和盔甲架
- 生效范围按穿戴者与目标的中心距离计算
- 当前等级生效范围内找不到能够承受伤害的其他生物时，穿戴者自己承受全部伤害
- 转移出去的伤害不会再次触发“甩锅”，即使目标也穿着“甩锅”胸甲
- 不转嫁 `/kill`、虚空等绕过无敌判定的伤害，避免管理指令或必死伤害牵连附近的生物
- 按原始伤害的比例拆分；之后穿戴者和目标分别照常受到各自护甲、抗性等减伤

#### 技术实现

- `LivingEntityScapegoatMixin` / `PlayerScapegoatMixin`：分别对 `LivingEntity.actuallyHurt` 和 `Player.actuallyHurt` 的伤害参数使用 `@ModifyVariable`（`Player` 重写该方法且不调用 `super`，需要单独注入），只在原版确认此次伤害会真正结算后拆分，避免格挡或受伤冷却期间也触发
- `ScapegoatManager`：读取胸甲附魔等级，在对应等级生效范围（9/12/18 格）内按“敌对 > 友好与中立 > 其他玩家、同级按距离”选取可受伤目标，拆分伤害，并用 `ThreadLocal` 深度标记保护转嫁伤害不再触发“甩锅”

#### 伤害归属

- 转嫁调用目标的 `hurtServer` 时沿用原始的 `DamageSource`：伤害类型、攻击者和击杀归属都不变
- 被转嫁伤害击杀的玩家沿用原伤害的死亡消息：例如被原攻击者击杀时就是“被原攻击者杀死了”，原伤害是无攻击者的摔落或溺水时则沿用对应的原版文案
- 转嫁伤害是直接调用 `hurtServer`，不会经过攻击后处理（`post_attack`），因此不会触发目标护甲上的荆棘；原来那次攻击自带的攻击后处理仍照常执行

---

### 天地同寿 (Mutual Destruction)

#### 附魔特质

- **最大等级**：3
- **适用物品**：头盔（`#minecraft:enchantable/head_armor`）
- **附魔槽位**：`head`
- **获取**：宝藏附魔，只加入 `treasure`、`on_random_loot`、`on_traded_equipment` 和 `tradeable`；没有加入 `non_treasure`、`in_enchanting_table`、`on_mob_spawn_equipment`，因此只通过随机战利品与村民交易获得，不会出现在附魔台或自然生成生物的装备上
- **互斥**：与【诈尸】（`playing_possum`）互斥，互斥集合为 `nscarab-more-enchants:exclusive_set/mutual_destruction`
- **非法共存兜底**：如果通过物品组件等非正常方式把两个附魔强行放在同一顶头盔上，死亡时优先进入【诈尸】流程，不会同时召唤苦力怕；诈尸复活会消耗自身附魔，之后的死亡再由天地同寿生效
- **触发条件**：穿戴者死亡时，头盔上的天地同寿附魔仍然有效，且致死伤害的 `getEntity()` 是另一个 `LivingEntity`。自己对自己造成的伤害不触发
- **距离与冷却**：不检查穿戴者与攻击者的距离，也没有冷却；每次符合条件的死亡都会触发
- **睡着了联动**：睡着时 `SleepyManager` 会暂存并移除盔甲上的附魔组件，因此睡着头盔上的天地同寿不会触发

#### 效果

触发后在攻击者周围召唤一只立即点燃的苦力怕：

| 等级 | 苦力怕 | 引信 | 爆炸威力 | 位置距离权重 |
|------|--------|------|----------|----------------|
| I | 普通苦力怕 | 15 tick（0.75 秒） | 2.0 | 每个候选位置等权（均匀分布） |
| II | 普通苦力怕 | 8 tick（0.4 秒） | 3.0 | `1 / (d + 0.5)` |
| III | 闪电苦力怕 | 5 tick（0.25 秒） | 4.0 | `1 / (d + 0.5)^2` |

- `d` 为候选位置与攻击者的距离，等级越高越偏向贴脸生成
- 召唤位置限攻击者周围 3 格以内（按三维欧氏距离），优先选择脚下有支撑、整个苦力怕碰撞箱都不与实心方块重叠的可站立位置；找不到时依次退回“不卡墙”的位置、攻击者当前位置，尽量降低窒息或卡墙的可能
- 爆炸沿用原版 `ServerLevel.explode` 的伤害与护甲减免计算，不额外增强 Boss 的击飞或破盾
- 爆炸使用带原穿戴者引用的自定义 `DamageSource`；死亡消息中 `%1$s` 为被炸死者，`%2$s` 为原穿戴者：`%1$s 被 %2$s 拉去垫背了`
- 玩家沿用原版死亡界面的死亡消息广播；非玩家生物被该爆炸炸死时也会向全服广播同一条自定义消息
- 该爆炸不会进入【甩锅】的转嫁流程，不会引发甩锅递归；也不会因为该爆炸再次触发新的天地同寿连锁

#### 技术实现

- `MutualDestructionManager`：读取头盔等级、判定死亡来源、按等级权重选择位置、配置召唤出的苦力怕并处理爆炸与死亡消息
- `MutualDestructionDamageSource`：沿用原版爆炸伤害类型和苦力怕来源，额外记录原穿戴者并提供自定义死亡消息
- `MutualDestructionLivingEntityMixin` / `MutualDestructionServerPlayerMixin`：分别监听 `LivingEntity.die` 与 `ServerPlayer.die`（`ServerPlayer` 重写了 `die` 且不调用父类实现）
- `MutualDestructionCreeperMixin`：设置 `maxSwell`、`explosionRadius` 与闪电苦力怕状态，并把 `Creeper.explodeCreeper` 的爆炸调用重定向到带归属信息的自定义伤害来源
- `MutualDestructionItemEntityMixin`：关闭“破坏掉落物”时拦截该爆炸对 `ItemEntity.hurtServer` 的伤害
- `ScapegoatManager`：收到 `MutualDestructionDamageSource` 时直接返回原伤害，阻止甩锅转嫁

---

## 技术架构

### 压力附魔 - Mixin 注入点

| Mixin 类 | 注入目标 | 功能 |
|----------|----------|------|
| `BlockPlayerDestroyMixin` | `Block.playerDestroy` | 拦截煤矿挖掘，概率掉落钻石 |
| `LivingEntityHurtMixin` | `LivingEntity.hurtServer` | 注入额外伤害和特殊效果 |
| `MobEntityTickMixin` | `Mob.tick` | 控制逃跑生物的行为逻辑 |
| `MobEntitySetTargetMixin` | `Mob.setTarget` | 阻止逃跑中的生物重新锁定目标 |
| `PlayerEntityTickMixin` | `Player.tick` | 检查玩家负面效果是否过期 |
| `ServerTickMixin` | `MinecraftServer.tickChildren` | 定期清理过期效果数据 |

### 压力附魔 - 核心类

| 类 | 功能 |
|----|------|
| `PressureEffectTracker` | 效果追踪器：管理逃跑、负面效果、伤害历史、免疫状态及逃跑速度配置 |
| `PressureCommand` | 指令处理器：注册 `/pressure fleespeed` 指令，支持运行时调整逃跑速度 |

### 赖着不死 - 关键技术点

- **AttributeModifier**：通过 `ADD_MULTIPLIED_BASE` 操作给 `MAX_HEALTH` 属性添加 +200% 修饰符，确保客户端与服务端数据一致
- **Mixin 注入**：修改 `Player.tick`、`Player.hurtServer`、`LivingEntity.heal` 和 `Gui.renderHearts` 方法实现核心机制
- **动态注册表**：通过 `entity.level().registryAccess()` 获取运行时注册表，兼容 1.21.11 的动态注册表系统

---

## 安装与使用

### 前置要求

- Minecraft 1.21.11
- Fabric Loader >= 0.19.3
- Fabric API >= 0.141.6
- Java 21

### 安装步骤

1. 下载模组 `.jar` 文件
2. 将其放入 Minecraft 游戏目录下的 `mods` 文件夹
3. 确保已安装 Fabric API
4. 启动游戏

### 获取附魔

- **附魔台**：使用附魔台对对应工具/盔甲进行附魔时有概率获得
- **附魔书**：通过村民交易、钓鱼、探索战利品箱等方式获取附魔书
- **铁砧**：使用附魔书通过铁砧将附魔应用到物品上

---

## 游戏内指令

### `/pressure fleespeed`

用于查看或调整被压力附魔攻击后生物的逃跑速度。

| 指令                            | 说明 |
|-------------------------------|------|
| `/pressure fleespeed`         | 查看当前逃跑速度 |
| `/pressure fleespeed <value>` | 设置逃跑速度，范围 0.1 ~ 10.0 |
| `/pressure fleespeed default` | 重置逃跑速度为默认值（1.1） |

- 默认逃跑速度：**1.1**
- 速度值越大，生物逃跑越快
- 设置后立即生效，影响所有后续触发逃跑的生物

**示例：**
```
/pressure fleespeed          # 查看当前逃跑速度
/pressure fleespeed 2.0      # 设置逃跑速度为2.0
/pressure fleespeed default  # 重置为默认值1.1
```

### `/mutualdestruction`

用于查看或调整“天地同寿”召唤的苦力怕的爆炸行为。两个开关互相独立，修改后立即生效，仅运行时生效，重启后恢复默认值。

| 指令 | 说明 |
|------|------|
| `/mutualdestruction griefing` | 查看当前是否破坏方块 |
| `/mutualdestruction griefing <true\|false>` | 设置是否破坏方块，默认开启（`true`） |
| `/mutualdestruction griefing default` | 重置破坏方块开关为默认值（`true`） |
| `/mutualdestruction destroyitems` | 查看当前是否破坏掉落物 |
| `/mutualdestruction destroyitems <true\|false>` | 设置是否破坏掉落物，默认关闭（`false`） |
| `/mutualdestruction destroyitems default` | 重置破坏掉落物开关为默认值（`false`） |

- `griefing=true` 时使用 `Level.ExplosionInteraction.MOB`，仍受原版 `mobGriefing` 游戏规则和爆炸衰减规则影响；`false` 时使用 `Level.ExplosionInteraction.NONE`
- `destroyitems=false` 时，该爆炸不会摧毁任何地上的 `ItemEntity`；`true` 时按原版爆炸规则处理
- 开关只影响“天地同寿”召唤的苦力怕爆炸，不影响普通苦力怕、TNT 或其他爆炸

**示例：**
```
/mutualdestruction griefing          # 查看破坏方块开关
/mutualdestruction griefing false    # 关闭破坏方块
/mutualdestruction griefing default  # 恢复默认值：开启
/mutualdestruction destroyitems      # 查看破坏掉落物开关
/mutualdestruction destroyitems true # 按原版规则允许爆炸损坏掉落物
/mutualdestruction destroyitems default # 恢复默认值：关闭
```

---

## 开发

### 构建项目

```bash
./gradlew build
```

构建完成后，`build/libs/` 目录下将生成模组 `.jar` 文件。

### 运行开发环境

```bash
./gradlew runClient
```

### Git 提交规范

- 提交信息使用 Conventional Commits 格式，例如 `feat(scapegoat): 按等级调整生效范围`
- 仓库提供 `.gitmessage` 提交模板，可执行以下命令启用：

```bash
git config commit.template .gitmessage
```

详细类型、scope 与分支规则见 [CONTRIBUTING.md](CONTRIBUTING.md)。

---

## License

This template is available under the CC0 license. Feel free to learn from it and incorporate it in your own projects.
