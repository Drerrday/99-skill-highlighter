package com.skillhighlighter;

import com.google.inject.Provides;
import java.util.EnumSet;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Skill;
import net.runelite.api.events.BeforeRender;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.StatChanged;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(name = "99 Skill Highlighter",
    description = "Highlight level 99 skills in the Skills tab",
    tags = {"skills", "max", "sailing"})
public class SkillHighlighterPlugin extends Plugin
{
    @Inject Client client;
    @Inject ConfigManager settings;
    @Inject ClientThread thread;
    @Inject OverlayManager overlays;
    @Inject SkillOverlay overlay;
    @Inject HighlighterConfig config;

    private final EnumSet<Skill> eligible = EnumSet.noneOf(Skill.class);
    private boolean refresh;
    private volatile boolean active;

    @Provides
    HighlighterConfig provideConfig(ConfigManager manager)
    {
        return manager.getConfig(HighlighterConfig.class);
    }

    @Override
    protected void startUp()
    {
        if ("BACKGROUND".equals(settings.getConfiguration(HighlighterConfig.GROUP, "style")))
        {
            settings.setConfiguration(HighlighterConfig.GROUP, "style", HighlightStyle.BORDER.name());
        }
        active = true;
        overlays.add(overlay);
        thread.invoke(() -> { refresh = true; });
    }

    @Override
    protected void shutDown()
    {
        active = false;
        overlays.remove(overlay);
        thread.invoke(this::reset);
    }

    private void reset()
    {
        overlay.clear();
        eligible.clear();
        refresh = true;
    }

    @Subscribe
    public void onGameStateChanged(GameStateChanged event)
    {
        reset();
    }

    @Subscribe
    public void onConfigChanged(ConfigChanged event)
    {
        if (HighlighterConfig.GROUP.equals(event.getGroup()))
        {
            thread.invoke(() -> { refresh = true; });
        }
    }

    @Subscribe
    public void onStatChanged(StatChanged event)
    {
        update(event.getSkill(), event.getLevel());
    }

    private void update(Skill skill, int real)
    {
        if (real >= 99 && SkillTiles.id(skill) != null)
        {
            eligible.add(skill);
        }
        else
        {
            eligible.remove(skill);
        }
    }

    @Subscribe
    public void onBeforeRender(BeforeRender event)
    {
        if (!active || client.getGameState() != GameState.LOGGED_IN)
        {
            return;
        }
        if (refresh)
        {
            overlay.configure(config);
            refresh = false;
            for (Skill skill : Skill.values())
            {
                int level = client.getRealSkillLevel(skill);
                update(skill, level);
                refresh |= level <= 0;
            }
        }
        overlay.prepare(eligible);
    }
}
