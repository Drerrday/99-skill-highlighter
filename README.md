# 99 Skill Highlighter

Highlights real level 99+ skills in RuneLite's standard Skills tab. All 24 skills, including Sailing, are mapped explicitly. The total level, side meters and non-qualifying skills are excluded.

## Install through RuneLite

Once RuneLite approves and publishes the plugin, open **Configuration → Plugin Hub**, search for **99 Skill Highlighter** and click **Install**. Open the Skills tab to see your maxed skills. Use the gear next to the plugin to change the color or style.

## Build and launch locally

Use a full JDK 17 or 21 and set JAVA_HOME to that JDK. Extract the source ZIP, open a terminal in the directory containing settings.gradle and run the following commands. The wrapper downloads Gradle 8.10 and the build retrieves RuneLite and Maven Central dependencies on first use.

```sh
chmod +x gradlew
./gradlew clean build
./gradlew run
```

On Windows PowerShell use `.\gradlew.bat clean build` and `.\gradlew.bat run`. The build targets Java 11 bytecode and pins RuneLite 1.13.10 for reproducibility. To test against the latest release use `./gradlew -PruneliteVersion=latest.release clean build run`.

The run task starts a development client with the plugin registered. In RuneLite's Configuration sidebar, search for **99 Skill Highlighter**, switch it on and open the gear. The library JAR in build/libs requires RuneLite. For a Jagex account, follow [RuneLite’s developer login instructions](https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts).

## Settings

| Setting | Default | Effect |
| --- | --- | --- |
| Enable Highlighting | On | Clear or restore all custom styling |
| Highlight Color | #00FF00 | Choose RGB using the native picker |
| Highlight Style | Border Highlight | Border Highlight, Level Text Highlight or Border + Level Text |

## Rendering and limitations

The plugin reads Client.getRealSkillLevel and StatChanged.getLevel. BeforeRender synchronizes widgets on the client thread. Config changes apply on the next frame. No menu entries, mouse handlers or extra hitboxes are created.

The plugin leaves native tile graphics untouched. Saved Background Highlight selections switch to Border Highlight. Combined now highlights the border and level text only.

A manual overlay draws the inset border after the Stats interface. Text styling uses Widget.setTextColor on child text widgets. Inline color tags or plugins rewriting the same widgets can supersede it.

## Verification

Run `./gradlew test` and open build/reports/tests/test/index.html. The tests use mocked RuneLite objects and offscreen Java2D rendering. They cover mappings, real versus boosted levels, login refresh, all three styles, color, changed bounds, rebuilds, cleanup and preservation of tile sprites.

### In-game checklist

1. Log in with a mix of levels. Compare every tile against its real level. In the reference layout, check Attack, Strength, Defence and Woodcutting against Mining, Fishing and Sailing. Verify Sailing separately on a maxed account.
2. Boost a sub-99 skill to 99 or higher. Drain a maxed skill below 99. Confirm only the latter stays highlighted. Watch the next natural level 99 appear without reopening the tab.
3. Try all three styles and two colors with the tab open. Check that tile interiors keep their original appearance.
4. Repeat in fixed, resizable and stretched modes. Resize, hover for tooltips, click to open guides and right-click tiles. Check that icons, levels, neighboring tiles, side bars and total level remain clear.
5. Switch tabs, hop worlds and log out and in. Toggle the setting and disable the plugin separately. Confirm original text colors return and borders disappear.
