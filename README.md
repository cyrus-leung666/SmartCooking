# SmartCooking · 智能烹饪与卡路里管理

SmartCooking 是一个**本地优先**的 Android 健康饮食应用：根据你的身体数据计算 BMI、基础代谢（BMR）、每日总消耗（TDEE）与每日热量目标，并据此推荐菜谱；同时提供菜谱搜索、营养详情和自定义餐食热量计算。

应用内置离线规则推荐，也支持**用户接入自己的 AI 大模型 API Key**（OpenAI 兼容接口，如 DeepSeek、OpenAI、Kimi、智谱 GLM、通义千问、OpenRouter、Ollama 等）。开启后由大模型从内置菜谱中挑选推荐；未配置或调用失败时自动回退到本地规则。

界面采用 **「餐桌手账」（Kitchen Ledger）** 编辑式视觉风格：暖纸底色、纸白面板、森林绿主色、衬线标题与细线分隔，主要文案为中文，并支持浅色 / 深色主题。

**技术栈**：Kotlin · Jetpack Compose · Material 3 · Hilt · Room · DataStore · Retrofit / OkHttp

<p align="center">
  <img src="screen_splash.png" width="260" alt="启动页" />
  <img src="screen1.png" width="260" alt="个人档案页" />
</p>

> 仓库内截图拍摄于较早版本；当前界面已重构为「餐桌手账」风格，详见 [界面设计](#界面设计)。

## 目录

- [功能一览](#功能一览)
- [使用指南](#使用指南)
- [构建与运行](#构建与运行)
- [项目结构](#项目结构)
- [界面设计](#界面设计)
- [当前推荐逻辑](#当前推荐逻辑)
- [一日三餐计划逻辑](#一日三餐计划逻辑)
- [接入自己的大模型 API](#接入自己的大模型-api)
- [已知限制](#已知限制)

---

## 功能一览

| 模块 | 说明 |
|---|---|
| 个人档案 | 性别、年龄、身高、体重、活动水平，计算 BMI / BMR / TDEE / 每日热量目标与三大营养素配比 |
| 个性化推荐 | 「今日推荐」按单餐热量预算推荐 2 道菜；保存新档案后自动重算；下拉刷新重新随机或重新请求 AI |
| AI 模型设置 | 在应用内填写自己的大模型 API Key（OpenAI 兼容接口），支持连接测试；开启后由大模型生成推荐，失败自动回退本地规则；不填则完全离线 |
| 一日三餐计划 | 「今日三餐」按每日目标的 30% / 40% / 30% 生成早餐、午餐、晚餐组合（每餐 1-3 样）；支持换一批 |
| 菜谱库 | 14 道内置菜谱，支持按**菜名或食材名**搜索，按难度、烹饪时长筛选；带序号的编辑式列表 |
| 菜谱详情 | 封面、时长 / 难度 / 热量、食材用量与吸油系数、编号分步做法、每项食材热量 |
| 热量计算器 | 自由组合食材、重量、烹饪方式与额外用油，计算整餐总热量与蛋白质 / 碳水 / 脂肪 |
| 界面设计 | 「餐桌手账」编辑式视觉：暖纸底、森林绿主色、衬线标题与细线分隔，浅色 / 深色主题，中文文案，自绘矢量图标与新启动页 / 应用图标 |
| 离线可用 | 首次启动自动写入 Room 种子数据，档案保存在 DataStore；不配置大模型时无需联网即可使用全部功能 |

> 界面文案已整体本地化为中文（底部标签为 **档案 / 三餐 / 菜谱 / 计算**）；后接入的 **AI Model Settings** 设置页沿用英文表单标签。

---

## 使用指南

### 1. 启动应用

编辑式启动页（暖纸底、森林绿「食」字印章、`SMART COOKING` 衬线字标与「好好吃饭 · 认真生活」标语）渐显约 1.8 秒后自动进入主界面，默认停留在 **档案** 标签页。底部导航包含四个入口：

- **档案**：填写身体数据、计算并保存热量目标；页面中的 **AI Model Settings** 入口用于配置自己的大模型 API Key
- **三餐**：查看按热量目标生成的一日三餐计划
- **菜谱**：浏览今日推荐与全部菜谱
- **计算**：自定义餐食热量计算

### 2. 填写个人档案（档案）

1. 选择 **性别**：男 / 女。
2. 在「基本信息」中填写 **年龄**（岁）、**身高**（cm）、**体重**（kg）。
3. 选择 **日常活动量**：
   - 久坐少动（系数 1.2）
   - 轻度活动（1.375）
   - 中度活动（1.55）
   - 高强度（1.725）
4. 点击 **计算每日热量目标**。
5. 页面顶部显示深绿色「身体质量指数 · BMI」能量卡片与详细结果：
   - **BMI 与体型分类**：`偏瘦 · 建议增重`（BMI < 18.5）、`正常 · 保持`（18.5–23.9）、`超重 · 建议减脂`（≥ 24）
   - **每日目标**：每日目标热量（kcal）
   - **基础代谢**：BMR
   - **每日消耗**：TDEE
   - **三大营养素**：碳水 / 蛋白质 / 脂肪比例及克数，附饮食建议
6. 点击 **保存档案** 保存。保存成功后底部弹出 `档案已保存` 提示。

> **推荐功能依赖已保存的档案。** 如果不点「保存档案」，菜谱页不会出现「今日推荐」区域。档案会持久化，下次启动自动回填。

> **可选：接入自己的大模型。** 在档案页点击 **AI Model Settings** 即可填写 API Key 与模型信息，详细步骤与常见服务商配置见 [接入自己的大模型 API](#接入自己的大模型-api)。不配置也不影响任何功能。

计算规则：

- BMR 使用 Mifflin-St Jeor 公式（男性 / 女性分别计算）
- TDEE = BMR × 活动系数
- 目标热量：BMI ≥ 24 时取 TDEE × 0.8；BMI < 18.5 时取 TDEE × 1.15；正常范围取 TDEE
- 营养素比例：减脂 40/30/30、增重 55/25/20、维持 50/20/30（碳水 / 蛋白质 / 脂肪）

### 3. 查看一日三餐计划（三餐）

1. 先在 **档案** 页填写并保存档案（未保存时「三餐」页会显示空态，并提供「去填写档案」入口）。
2. 切换到 **三餐** 标签：
   - 顶部深绿色「今日计划」卡片显示每日目标热量、计划合计、与目标的差值（`正好贴合目标` / `比目标少 xx kcal` / `比目标多 xx kcal`）以及蛋白质 / 碳水 / 脂肪合计；卡片右上角有「换一批」按钮。
   - 下方依次是 **早餐 / 午餐 / 晚餐**（附 `BREAKFAST / LUNCH / DINNER` 小标），每餐列出 1-3 样具体食物及该餐实际 / 目标热量。
3. 点击 **换一批** 或在页面顶部下拉，可重新随机一份计划。
4. 点击任意食物卡片进入菜谱详情。
5. 修改并保存档案后，三餐页会自动按新目标重算；计划不跨 App 重启保存，重启后会重新生成。

> 热量分配：早餐 30%、午餐 40%、晚餐 30%。计划只以热量为约束，蛋白质 / 碳水 / 脂肪合计仅作展示。

### 4. 浏览与筛选菜谱（菜谱）

- 页面标题为「菜谱库」，顶部栏右侧显示当前菜谱数量（如 `14 道`）。
- 顶部 **今日推荐** 区域：若已保存档案，显示 2 道按单餐预算挑选的推荐菜谱（带 `01` / `02` 序号与「今日推荐」标签）。未配置大模型时由本地规则挑选；配置大模型后由大模型从候选菜谱中选择（失败时自动回退本地规则）。推荐区会以 `powered by your AI model` 标明由大模型生成（本地规则时为 `based on your profile`）。
- **搜索框**：输入菜名或食材名（如“鸡胸肉”“番茄”）即可模糊搜索，支持一键清除。
- **难度筛选**：全部 / 简单 / 中等 / 困难。
- **时长筛选**：不限 / ≤15 分钟 / ≤30 分钟 / ≤60 分钟 / ≤2 小时。
- **下拉刷新**：在列表顶部下拉，会重新加载列表并**重新推荐**两道菜（本地规则随机，或重新请求大模型）。
- 无匹配结果时显示「没有找到合适的菜谱」空态，并可点击「清除筛选」。
- 点击任意菜谱卡片进入详情页。

### 5. 查看菜谱详情

详情页依次展示：

1. 返回按钮与「菜谱详情」标注
2. 封面图、「家常菜谱 · RECIPE」标注与菜名
3. 标签：烹饪时长（或「即食」）、难度、总热量
4. 菜谱简介
5. **总热量** 深绿色能量卡片：总热量及蛋白质 / 碳水 / 脂肪
6. **食材**：每种食材的用量、烹饪方式、额外用油与对应热量
7. **做法**：带 `01`、`02`… 编号的分步做法

### 6. 计算自定义餐食热量（计算）

1. 在食材卡片中通过 **食材** 下拉框选择食材（共 18 种内置食材）。
2. 输入 **重量**（g）。
3. 选择 **烹饪方式**（水煮、清蒸、凉拌、煎、炒、炖、烤、炸、即食）。
4. 输入 **额外用油**（g，没有可填 0）。
5. 点击 **＋ 添加食材** 可添加多行；点击 **移除** 删除当前行（至少保留一行）。
6. 点击 **计算热量**，查看深绿色结果卡片中的总热量与蛋白质 / 碳水 / 脂肪。

计算方式：食材自身热量按 `每 100g 热量 × 重量 / 100` 计算；额外用油按 `油量 × 9 kcal/g × 该烹饪方式的吸油系数` 计入总热量与脂肪。

### 7. 数据说明

- 菜谱、食材、烹饪方式在首次启动时写入本地 Room 数据库（18 种食材、9 种烹饪方式、14 道菜谱），之后完全离线可用。
- 个人档案保存在 DataStore，重启应用后仍然有效。
- 大模型配置（Base URL / API Key / 模型名）保存在本机独立的 DataStore 文件中，仅本机使用。
- 当前没有账号体系，数据仅存于本机；卸载应用会清空数据。

---

## 构建与运行

### 环境要求

- Android Studio（支持 `compileSdk 37`）
- JDK 11+
- Android SDK Platform 37
- 最低运行版本：Android 8.0（API 26）

### 步骤

1. 克隆仓库：

   ```bash
   git clone https://github.com/cyrus-leung666/SmartCooking.git
   cd SmartCooking
   ```

2. 在项目根目录创建 `local.properties`，指向本机 Android SDK：

   ```properties
   sdk.dir=/path/to/Android/Sdk
   ```

   Windows 示例：`sdk.dir=C\:\\Users\\<you>\\AppData\\Local\\Android\\Sdk`

3. 构建 Debug APK：

   ```bash
   # macOS / Linux
   ./gradlew assembleDebug

   # Windows
   gradlew.bat assembleDebug
   ```

4. 产物路径：`app/build/outputs/apk/debug/app-debug.apk`，也可直接在 Android Studio 中点击 Run 安装到模拟器或真机。

5. 运行单元测试：

   ```bash
   ./gradlew test
   ```

   测试覆盖 BMI 计算、菜谱热量计算、本地推荐/三餐计划逻辑、大模型配置校验与响应解析、AI 设置 ViewModel 等。

---

## 项目结构

```
app/src/main/
├── java/com/example/smartcooking/
│   ├── SplashActivity.kt   # 「餐桌手账」编辑式启动页（约 1.8 秒后进入主界面）
│   ├── MainActivity.kt
│   ├── ui/                 # Compose 界面层
│   │   ├── profile/        # 身体档案页（含 AI Model Settings 入口）
│   │   ├── settings/       # AI 模型设置页（API Key / Base URL / 模型 / 连接测试）
│   │   ├── recipe/         # 菜谱库、菜谱详情、热量计算器
│   │   ├── plan/           # 今日三餐页
│   │   ├── components/     # Editorial 编辑式组件（BrandBar/PageTitle/…）与 RecipeCard、EnergyCard、DropdownSelector 等
│   │   ├── navigation/     # 编辑式底部导航（档案/三餐/菜谱/计算）与路由
│   │   └── theme/          # 「餐桌手账」主题：颜色 tokens、衬线/无衬线字体、近直角形状
│   ├── domain/             # 领域层
│   │   ├── model/          # UserProfile、Recipe、LlmSettings、BmiResult 等模型
│   │   ├── usecase/        # 计算 BMI、搜索菜谱、获取推荐、读写大模型配置等用例
│   │   ├── calculator/     # 菜谱热量计算
│   │   ├── mealplan/       # 一日三餐计划生成接口
│   │   └── ai/             # AiRecipeAssistant 推荐接口、LlmChatClient 客户端接口
│   ├── data/               # 数据层
│   │   ├── local/db/       # Room 数据库、DAO、种子数据
│   │   ├── local/datastore/ # 用户档案与大模型配置持久化
│   │   ├── repository/     # Repository 实现
│   │   ├── api/            # Retrofit 接口（当前为后端留桩）
│   │   ├── mealplan/       # 本地三餐计划生成实现
│   │   └── ai/             # 本地规则、远程大模型、自动回退三个 AiRecipeAssistant 实现
│   │       └── remote/     # OpenAI 兼容客户端、推荐提示词与 JSON 解析
│   └── di/                 # Hilt 依赖注入模块
└── res/
    ├── drawable/           # 自绘矢量图标（导航、搜索、刷新、箭头等）与自适应启动图标
    ├── drawable-nodpi/     # 菜谱封面图
    ├── mipmap-*/           # 应用图标各密度资源
    ├── values/             # 浅色窗口背景、主题与字符串资源
    ├── values-night/       # 深色窗口背景（夜墨）
    └── xml/                # network_security_config.xml（HTTPS 优先，本机地址可 HTTP）
```

---

## 界面设计

界面已重构为 **「餐桌手账」（Kitchen Ledger）** 编辑式设计语言，参考 STAY / hotel-go 的纸面排版风格，刻意去掉常见的“AI 生成感”：不使用渐变色块、悬浮圆角卡片和投影，而是用暖纸底色、细线边框、衬线大字与克制的单一主色建立层次。

### 视觉规则

- **色彩**：浅色主题以暖纸色 `#F2EDE2` 为背景、纸白 `#FFFDF7` 为卡片面板、暖近黑 `#1E1D1A` 为正文；主色为森林绿 `#1D4B3E`，赭石 `#9A6B2F` 与陶土红 `#A4452F` 仅少量用于强调和错误提示。深色主题（「夜墨」）使用 `#121512` 背景、`#EDE8DB` 米白文字与提亮的森林绿 `#8FC4AF`。
- **字体**：页面标题、菜名、大数字与编号使用系统**衬线体**（宋体 / Noto Serif）半粗；正文、表单与按钮使用系统无衬线体，保证清晰可读。
- **形状与层次**：圆角收紧到 2–6dp（近直角），用 1dp 细线边框 / 分隔线代替阴影与浮层；主按钮为扁平森林绿，次按钮为细线描边。
- **数字锚点**：每个页面的关键数字放在深绿色「数字块」`EnergyCard` 中——身体档案的 BMI、三餐的今日计划、菜谱详情与计算器的总热量。
- **编辑式组件**（`ui/components/Editorial.kt`）：`BrandBar`（「食」字印章 + `SMART COOKING` 衬线字标 + 「每日饮食手账」+ 双细线，可带右侧状态标签如 `14 道`、`早午晚`、`自选搭配`）、`PageTitle`、`SectionHeading`、`Hairline`、`LedgerTag`、`TagChip`、`SegmentedToggle`、`LabeledInput`、`LedgerInputRow`、`PrimaryButton` / `SecondaryButton` / `OnBlockButton`、`NoticeLine`、`EmptyState`；`uiMessage()` 把领域层英文错误信息映射为中文提示。
- **图标与启动页**：底部导航改为自绘细线矢量图标（`ic_nav_profile` / `ic_nav_plan` / `ic_nav_recipes` / `ic_nav_calculator`），选中态用短绿色横线与绿色文字标记；搜索、刷新、关闭、返回、下拉箭头也使用同一套自绘图标。启动页改为纯 Compose 编辑式启动页（暖纸底 + 森林绿「食」字印章 + 衬线字标 + 「好好吃饭 · 认真生活」标语，约 0.65 秒渐显、停留约 1.8 秒）。自适应应用图标更新为暖奶油底色 + 森林绿 / 陶土色炖锅插画，并补充 monochrome 图层；浅色 / 深色窗口背景分别预设为纸色 / 夜墨色，避免启动白屏。
- **中文文案**：主要页面的标签、按钮与提示均改为中文（底部标签：档案 / 三餐 / 菜谱 / 计算）；后接入的 **AI Model Settings** 设置页仍保留英文表单标签。

### 各页面要点

- **身体档案**：`BrandBar` + 「身体档案」衬线标题；BMI 深绿数字卡片；性别分段切换；年龄 / 身高 / 体重合并为手账式输入行；活动量改用方形标签；主按钮「计算每日热量目标」/「保存档案」；三大营养素分区展示。
- **今日三餐**：「今日计划」深绿数字卡片（目标、合计、偏差与「换一批」按钮）；早餐 / 午餐 / 晚餐标题与 `BREAKFAST / LUNCH / DINNER` 小标；无档案或无法生成时使用编辑式空态引导。
- **菜谱库**：搜索框 + 难度 / 时长方形筛选标签；「今日推荐」与「全部菜谱」分区；菜谱行带 `01`、`02`… 序号、细边框缩略图、衬线菜名与绿色热量数字；无结果时显示空态与「清除筛选」。
- **菜谱详情**：返回按钮、封面、「家常菜谱 · RECIPE」标注、衬线菜名与标签行；深绿「总热量」数字块；食材清单与 `01`、`02`… 编号步骤。
- **热量计算器**：编号食材卡片（「食材 1」）、`LabeledInput` 重量 / 额外用油输入框、带下拉箭头的食材 / 烹饪方式选择器、扁平主按钮与深绿结果数字块。

---

## 当前推荐逻辑

推荐入口由 Hilt 绑定为 `FallbackAiRecipeAssistant`，根据大模型配置自动选择：

### 未配置大模型（默认，界面显示 `based on your profile`）

由 `LocalRuleBasedAiAssistant` 在本地完成：

1. 由档案计算每日目标热量 `target`。
2. 取单餐预算 `mealBudget = target / 3`。
3. 先从午/晚餐标签的菜谱中筛选热量落在 `mealBudget × [0.70, 1.30]` 的菜谱。
4. 若候选不足 3 道，则每次把容差扩大 10% 重新筛选，直到候选 ≥ 3 或覆盖全部菜谱。
5. 优先排除当前已展示的两道菜，再随机取 2 道。
6. 下拉刷新会重新洗牌，因此每次下拉都可能得到不同推荐。

### 已配置大模型（界面显示 `powered by your AI model`）

优先由 `RemoteAiRecipeAssistant` 调用用户配置的模型：

1. 读取已保存的档案，计算每日目标热量与单餐预算 `target / 3`。
2. 把档案指标（性别、年龄、身高、体重、活动水平）与候选菜谱的非敏感字段（`recipeId`、标题、热量、蛋白质 / 碳水 / 脂肪、时长、难度、餐次）发送到 `{Base URL}/chat/completions`。
3. 系统提示词要求模型**只能从候选 `recipeId` 中选择 2 道**并返回固定 JSON：`{"recommendations":[{"recipeId":"...","reason":"..."}]}`。
4. App 用候选 ID 白名单校验模型输出并回查 Room 中的完整菜谱；编造或未知的 ID 会被丢弃。
5. 未配置、网络失败、超时、限流、返回非 JSON 或无有效 `recipeId` 时，自动回退到上面的本地规则，界面不会报错。
6. 下拉刷新会跳过当前已展示的两道菜重新请求模型；保存或清除 AI 设置后推荐会自动重算；菜谱列表先显示，推荐结果异步更新，不会被大模型请求阻塞。

> 本地规则是“可解释、零成本、离线可用”的基线策略；大模型只负责在候选集内做选择，不直接改写菜谱与热量数据。

---

## 一日三餐计划逻辑

三餐页使用 `LocalRuleBasedMealPlanGenerator`：

1. 由档案计算每日目标热量，按早餐 30%、午餐 40%、晚餐 30% 得到各餐预算。
2. 每餐从对应餐次标签的菜谱中枚举 1-3 样的组合，保留最接近预算的 40 组；严格解不存在时把上限扩大到 80、160 重试。
3. 三餐组合做笛卡尔积，剔除跨餐重复菜谱。
4. 优先选择每餐偏差 ≤25% 且全天偏差 ≤10% 的组合；无严格解时放宽到 35% / 15%；即使已有放宽解，也继续寻找严格解。
5. 常规有界搜索完全无解时，移除所有保留组合共同包含的菜谱后补充组合做一次多样性补救；补救后仍无解才提示无法生成。
6. 点「换一批」/ 下拉刷新时，优先选择与当前计划重合最少的组合。
7. 计划不做跨重启持久化；保存新档案后自动重算。

---

## 接入自己的大模型 API

SmartCooking 采用 **BYOK（Bring Your Own Key，自带密钥）** 方式接入大模型：你在 App 里填写自己的 API Key，App 直接请求你选择的模型服务商。应用本身**不内置任何密钥**，也不会把你的密钥上传给开发者。

只要服务商支持 **OpenAI 兼容的 Chat Completions 接口**（`POST {Base URL}/chat/completions`）即可接入，包括 DeepSeek、OpenAI、Moonshot Kimi、智谱 GLM、通义千问（DashScope 兼容模式）、OpenRouter、Ollama / LM Studio 本地模型等。

### 1. 在 App 中配置（3 步）

1. 打开应用，进入 **档案** 标签页，点击页面中的 **AI Model Settings** 入口。
2. 在 **Provider presets** 中点击预设（如 **DeepSeek**）自动填入 Base URL 与默认模型，也可以手动填写任意兼容服务：
   - **Base URL**：服务商的接口地址，通常以 `/v1` 结尾，例如 `https://api.deepseek.com/v1`。App 会自动请求 `{Base URL}/chat/completions`。
   - **API Key**：在服务商控制台创建的密钥（如 `sk-...`），输入框支持点击眼睛图标显示/隐藏。
   - **Model**：模型名称，例如 `deepseek-chat`。
3. 点击 **Test connection** 验证配置（只发送一个极小的测试请求），看到 `Connection succeeded! Your model responded.` 后点击 **Save** 保存。

保存后返回 **菜谱** 标签页下拉刷新，推荐区副标题会从 `based on your profile` 变为 `powered by your AI model`，表示当前由你的大模型生成推荐。点击 **Clear AI settings** 可随时清除密钥并恢复离线规则推荐。

### 2. 常见服务商配置示例

| 服务商 | Base URL | 模型示例 | 获取 API Key |
|---|---|---|---|
| DeepSeek | `https://api.deepseek.com/v1` | `deepseek-chat`（通用）、`deepseek-reasoner`（推理） | platform.deepseek.com |
| OpenAI | `https://api.openai.com/v1` | `gpt-4o-mini`（或账号可用的其他模型） | platform.openai.com |
| Moonshot Kimi | `https://api.moonshot.cn/v1` | `moonshot-v1-8k`（以控制台为准） | platform.moonshot.cn |
| 智谱 GLM | `https://open.bigmodel.cn/api/paas/v4` | `glm-4-flash`（以控制台为准） | open.bigmodel.cn |
| 通义千问（DashScope 兼容模式） | `https://dashscope.aliyuncs.com/compatible-mode/v1` | `qwen-plus`、`qwen-turbo`、`qwen-max` | bailian.console.aliyun.com |
| OpenRouter | `https://openrouter.ai/api/v1` | `deepseek/deepseek-chat`（或平台列出的任意模型） | openrouter.ai |
| Ollama（本机模型） | 模拟器：`http://10.0.2.2:11434/v1`；真机见下文 | 先运行 `ollama list` 查看，如 `qwen2.5:7b` | 不需要 API Key |

> 模型名称会随服务商更新而变化，请以各家控制台/文档中可用的 Chat Completions 模型名为准；上表只是常用示例。

### 3. 本地模型（Ollama / LM Studio）说明

- 本地服务无需 API Key，**API Key 留空即可**（App 仅在填写了 Key 时才发送 `Authorization` 头）。
- **Android 模拟器**访问电脑上的 Ollama：Base URL 填 `http://10.0.2.2:11434/v1`，模型填 `ollama list` 看到的名称。
- **真机**访问电脑上的 Ollama：推荐在电脑上执行 `adb reverse tcp:11434 tcp:11434`，然后 Base URL 填 `http://127.0.0.1:11434/v1`；直接访问电脑局域网 IP 的 `http://192.168.x.x:11434/v1` 会被 Android 的明文 HTTP 策略拦截（见下方安全说明）。
- 本地模型能力差异较大；如果模型输出无法解析为规定 JSON，App 会自动回退本地规则推荐。

### 4. 工作方式与数据流

```text
App「AI Model Settings」
  └─ 保存 Base URL / API Key / 模型名到本机 DataStore（llm_settings）
       └─ 菜谱页推荐时进入 FallbackAiRecipeAssistant
            ├─ 已配置：RemoteAiRecipeAssistant
            │     └─ OpenAiCompatibleClient → POST {Base URL}/chat/completions
            │           └─ 校验 recipeId 白名单 → 返回 2 道菜
            └─ 未配置 / 失败 / 非法结果：LocalRuleBasedAiAssistant（离线规则）
```

- **发送给模型的内容**：性别、年龄、身高、体重、活动水平等档案指标（不含姓名、账号等身份信息），单餐预算，以及候选菜谱的非敏感营养字段。
- **输出约束**：系统提示词要求模型只能从给定 `recipeId` 中选择 2 道并返回 `{"recommendations":[{"recipeId":"...","reason":"..."}]}`；App 只接受候选列表里存在的 `recipeId`，编造的 ID 会被丢弃。
- **回退策略**：未配置、网络失败、超时、限流、返回非 JSON 或无有效 `recipeId` 时，自动回退到本地规则，界面仍能显示推荐。
- **超时设置**：连接 15s、写入 30s、读取 90s、总调用 120s；超时同样回退本地规则。

### 5. 安全与隐私说明

- **密钥只保存在本机**：存储位置是应用私有目录下的 DataStore 偏好文件（`llm_settings`），不会打包进 APK，也不会发送给开发者。卸载应用或清除应用数据即可删除；root 设备或系统备份中理论上可读取，请使用权限最小、可随时吊销的专用 Key。
- **只发往你配置的地址**：API Key 只作为 `Authorization: Bearer` 请求头发送到你填写的 Base URL；保存前请确认 Base URL 是你信任的服务商。
- **HTTPS 优先**：应用默认禁止明文 HTTP，仅对 `localhost`、`127.0.0.1`、`10.0.2.2`（模拟器访问宿主机）放开 HTTP，用于本地 Ollama / LM Studio（配置见 `app/src/main/res/xml/network_security_config.xml`）。如需连接局域网内其他 HTTP 地址，请自行修改该配置或使用 HTTPS 隧道。
- **费用自理**：请求直接由你的设备发往服务商，Token 消耗按你在服务商的账号计费，请留意额度。
- **仅供一般建议**：模型推荐与营养数据均为估算，不构成医疗或营养诊断。

### 6. 常见问题排查

| 现象 | 可能原因与处理 |
|---|---|
| `Invalid API key (HTTP 401)` | API Key 填错、已过期或被吊销；重新复制 Key 并 Test connection |
| `Endpoint or model not found (HTTP 404)` | Base URL 多了/少了 `/v1`，或模型名不存在；对照上表检查 |
| `Rate limit or insufficient quota (HTTP 429)` | 账号余额不足或触发限流；到服务商控制台检查额度，稍后重试 |
| 提示 `Network error` / 一直失败 | 检查手机网络；本地 Ollama 是否启动、地址是否为 `10.0.2.2`（模拟器）或已执行 `adb reverse`；超时也会显示网络错误 |
| 提示无法解析 JSON / 模型输出格式错误 | 模型未按 JSON 返回（部分小模型能力不足）；换更强的模型或保持默认本地规则，App 会自动回退 |
| 保存后推荐没有变化 | 到菜谱页下拉刷新；确认推荐区副标题显示 `powered by your AI model`；若模型选出的菜与之前相同属于正常 |
| 之前能用，现在总是返回本地推荐 | 检查余额/Key 是否有效；清空后重新 Test connection 与 Save |

### 7. 对开发者：扩展与二次开发

- 推荐抽象：`domain/ai/AiRecipeAssistant.kt`（`recommend(profile, recipes, exclude)`）。
- 远程实现：`data/ai/RemoteAiRecipeAssistant.kt` + `data/ai/remote/OpenAiCompatibleClient.kt`（OpenAI 兼容协议）。需要支持其他协议（例如 Anthropic Messages API 或 Gemini 原生接口）时，可新增 `LlmChatClient` 实现并在 `di/RepositoryModule.kt` 中切换绑定。
- 回退入口：`data/ai/FallbackAiRecipeAssistant.kt`；本地规则：`data/ai/LocalRuleBasedAiAssistant.kt`。
- 配置读写：`data/local/datastore/LlmSettingsDataStore.kt`、`domain/model/LlmSettings.kt`。
- 界面扩展：新增或改造页面时，复用 `ui/components/Editorial.kt` 的 `BrandBar`、`PageTitle`、`EnergyCard`、`EmptyState` 等编辑式组件，并沿用 `ui/theme/` 中的颜色 tokens、字体与形状，保持「餐桌手账」风格一致。
- **不要**把开发者自己的共享 API Key 硬编码进 App，或写进 `local.properties` / `BuildConfig` 后随 APK 发布。如需让所有用户共用开发者额度，应由你自己的后端持有密钥并提供鉴权接口，再新增一个 `AiRecipeAssistant` / `LlmChatClient` 实现调用该后端。
- 后续可扩展方向：对话式营养/烹饪助手、拍照估算热量、生成个性化菜谱与一周饮食计划（生成内容仍应经过本地营养表校验并允许用户确认）。

---

## 已知限制

- 内置数据有限：18 种食材、9 种烹饪方式、14 道菜谱；暂不支持用户自建菜谱。
- 一日三餐计划仅以热量为约束，且不跨 App 重启持久化。
- 推荐默认使用本地规则；配置自己的大模型 API Key 后由大模型从内置候选菜谱中选择，未配置或调用失败时自动回退本地规则。
- 大模型目前仅用于“推荐 2 道菜”，暂不支持多轮对话、拍照识别或生成新菜谱。
- 大模型配置以明文偏好文件保存在本机应用私有目录，未接入 Android Keystore 加密；请使用可吊销的专用 Key。
- 无账号、无云同步、无后端；数据只在本机（接入大模型时由 App 直接请求用户配置的服务商）。
- 主要界面文案为中文；AI Model Settings 设置页仍为英文标签；菜谱内容为中文。
- 仓库内 `screen*.png` 截图仍为改版前版本，尚未替换为新版界面截图。
- 未配置 Release 签名与混淆，当前仅适合开发/演示。
- 热量与营养数据为估算值，不能替代专业医疗或营养建议。
