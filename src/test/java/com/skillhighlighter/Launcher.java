package com.skillhighlighter;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public final class Launcher
{
    public static void main(String[] args) throws Exception
    {
        ExternalPluginManager.loadBuiltin(SkillHighlighterPlugin.class);
        RuneLite.main(args);
    }
}
