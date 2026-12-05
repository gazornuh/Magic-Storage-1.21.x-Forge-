# Перенос на Minecraft 1.20.1 / Forge 47.4.13 — статус

## Готово

* Сборочный сандбокс: `dev-tools/setup-1201.sh` (клиент 1.20.1 → Mojang-имена,
  `forge-1.20.1-47.4.13-universal`, `mcp_config` для реобфа, библиотеки игры,
  **JEI 15.20 под 1.20.1**; EMI из проекта удалён).
* Реестры переписаны на Forge:
  `DeferredRegister` + `RegistryObject`, `ForgeRegistries.BLOCKS/ITEMS/BLOCK_ENTITY_TYPES/MENU_TYPES`,
  `IForgeMenuType.create`, креативная вкладка через `CreativeModeTab.builder()`.
* Главный класс: `@Mod` + `FMLJavaModLoadingContext`, конфиг через
  `net.minecraftforge.common.ForgeConfigSpec`, способности (`RegisterCapabilitiesEvent` +
  `Capabilities.ItemHandler.BLOCK`).
* Сеть целиком на `SimpleChannel`: `ForgeMessage`/`ForgeNetwork` + 6 пакетов
  (`StorageActionPayload`, `CraftFill/Place/Split/Move/Recipe`), серверные обработчики
  принимают `ServerPlayer` вместо `IPayloadContext`.
* NBT вместо компонентов предметов: `NetworkStorage`/`StorageViewContainer`
  (`save(CompoundTag)`/`load(CompoundTag)`, `ItemStack.of`), блок-энтити
  (`saveAdditional(CompoundTag)`, `load(CompoundTag)`), привязка `RemoteAccessItem`
  хранится в NBT (`LinkedPos` + `LinkedDim`).
* Общие замены: `isSameItemSameTags`, `new ResourceLocation`, пакеты `net.minecraftforge.*`,
  `PacketDistributor.sendToServer(msg)`.

## Осталось (90 ошибок компиляции, все — разница API)

| файл | ошибок | что делать |
| --- | --- | --- |
| menu/AbstractStorageMenu.java | 19 | рецепты: `CraftingInput` → `CraftingContainer`, `RecipeHolder`, `getRecipeFor(RecipeType, Container, Level)` |
| block/StorageHeartBlock.java | 16 | `MenuProvider`/`use`/`getShape` под 1.20.1 |
| client/ModClient.java | 10 | `@Mod.EventBusSubscriber(Bus.MOD)` + `RegisterMenuScreensEvent` |
| storage/ItemCategory.java | 8 | нет `MaceItem`/`AnimalArmorItem`/`DataComponents`: категории по тегам и `instanceof` |
| blockentity/SmeltingAccessBlockEntity.java | 8 | `SingleRecipeInput` → `Container`, `RecipeHolder` |
| client/AbstractStorageScreen.java | 7 | `renderTooltip`, `renderItemDecorations`, мелочи GUI |
| compat/jei/CraftingTransferHandler.java | 6 | интерфейсы JEI 15.x под 1.20.1 |
| block/*.java | 12 | `Properties`, `MenuProvider`, `BlockState` |
| registry/ModMenus, ModBlockEntities, ModCreativeTab | 6 | мелочи (`RegistryObject` вместо `DeferredHolder`) |
| item/UpgradeItem, RemoteAccessItem, Config, MagicStorage | 5 | `TooltipContext`/`appendHoverText` сигнатуры |

## Дальше по этапам

1. Рецепты и меню (самый большой блок) → компилируется ядро + меню.
2. Клиент: экран, `ModClient`, настройки.
3. JEI 15.x.
4. `mods.toml` вместо `neoforge.mods.toml`, сборка jar.
5. Реобф `official → SRG` через `mcp_config` + tiny-remapper, иначе Forge не
   найдёт методы в рантайме.

### Правки по второму запуску (скриншоты image-57 / image-58)

Что было видно: панель при GUI scale 3 занимала 708 px (3 × 236) и по высоте почти весь экран
(1079 / 3 ≈ 360 против 356 design-px у окна), поэтому JEI/EMI снизу налезали своими подсказками,
а счётчик страниц `1/1` рисовался ровно поверх кнопки `1x` и читался как `1/1x`.

1. **Окно поднимается над нижней полосой.** `computeUiScale()` больше не растягивает окно на всю
   высоту: сверху оставлено 6 px, снизу — 22 px (`BOTTOM_RESERVE`, экранные пиксели, не зависят от
   GUI scale). Окно поднимается на `(22 − 6) / 2 = 8 px`; сдвиг входит в `scaleOffsetY`, поэтому
   работает и при ровно 100 % (`render()` больше не требует `uiScale != 1`).
   Итог при 1920×1080 и GUI scale 3: окно ≈ 219×331 px, верх 6 px, снизу 22 px свободно.
2. **Окно сообщает свои границы.** `AbstractStorageScreen.getWindowBounds()` → `{x, y, w, h}` в
   экранных пикселях (масштаб и сдвиг учтены). `MagicStorageJeiPlugin.registerGuiHandlers` регистрирует
   `IGuiContainerHandler.getGuiExtraAreas` для трёх терминалов, и JEI больше не ставит свои панели и
   подсказки на окно. Для EMI тот же прямоугольник отдаётся через `EmiScreenBoundsProvider`.
3. **Счётчик страниц ушёл от кнопки слияния.** В `renderStorageInfo` `page.short` теперь
   прижат вправо к счётчику заполнения (`usage.short`) и рисуется только если он не заходит на
   кнопку (`MERGE_X + MERGE_WIDTH + 4`). Больше нет наложения `1/1` на `1x`.

## Версии сборок

Каждая выдача — новая версия, чтобы в `mods/` не путались два одинаковых файла с разным
содержимым. `mod_version` живёт в `gradle.properties`, из него берутся имя jar, манифест
(`Implementation-Version`) и `mods.toml`.

| Версия | Что в ней |
| --- | --- |
| 1.10.5 | база порта + правки по первому запуску |
| 1.10.6 | окно поднято над нижней полосой EMI/JEI (`TOP_RESERVE` 6 / `BOTTOM_RESERVE` 22), `getWindowBounds()` + `getGuiExtraAreas` для JEI, счётчик страниц `1/1` больше не наезжает на кнопку `1x` |
