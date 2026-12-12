package com.skillhighlighter;

import java.awt.Color;
import net.runelite.client.config.*;

@ConfigGroup(HighlighterConfig.GROUP)
public interface HighlighterConfig extends Config
{
    String GROUP = "skillhighlighter99";

    @ConfigItem(keyName = "enabled", name = "Enable Highlighting", position = 0,
        description = "Highlight skills with a real level of at least 99")
    default boolean enabled() { return true; }

    @ConfigItem(keyName = "color", name = "Highlight Color", position = 1,
        description = "Color used for all qualifying skills")
    default Color color() { return Color.GREEN; }

    @ConfigItem(keyName = "style", name = "Highlight Style", position = 2,
        description = "Choose which parts of each tile to highlight")
    default HighlightStyle style() { return HighlightStyle.BACKGROUND; }

    @Range(min = 0, max = 100)
    @Units(Units.PERCENT)
    @ConfigItem(keyName = "opacity", name = "Opacity", position = 3,
        description = "Opacity of the background only")
    default int opacity() { return 40; }
}
