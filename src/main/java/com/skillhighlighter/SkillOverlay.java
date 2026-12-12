package com.skillhighlighter;

import java.awt.*;
import java.awt.geom.Area;
import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Skill;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetType;
import net.runelite.client.ui.overlay.*;

final class SkillOverlay extends Overlay
{
    private final Client client;
    private final EnumSet<Skill> visible = EnumSet.noneOf(Skill.class);
    private final Map<Widget, Integer> originals = new IdentityHashMap<>();
    private final Map<Widget, Boolean> current = new IdentityHashMap<>();
    private boolean enabled;
    private HighlightStyle style;
    private Color color;
    private int rgb;

    @Inject
    SkillOverlay(Client client)
    {
        this.client = client;
        setPosition(OverlayPosition.DYNAMIC);
        setLayer(OverlayLayer.MANUAL);
        drawAfterInterface(InterfaceID.STATS);
    }

    void configure(HighlighterConfig config)
    {
        clear();
        enabled = config.enabled();
        style = config.style();
        color = new Color(config.color().getRGB());
        rgb = color.getRGB() & 0xffffff;
    }

    void clear()
    {
        visible.clear();
        current.clear();
        originals.forEach(this::restore);
        originals.clear();
    }

    private void restore(Widget widget, int previous)
    {
        if (widget.getTextColor() == rgb)
        {
            widget.setTextColor(previous);
        }
    }

    void prepare(EnumSet<Skill> skills)
    {
        if (!enabled)
        {
            return;
        }
        visible.clear();
        visible.addAll(skills);
        if (!style.text)
        {
            return;
        }
        current.clear();
        for (Skill skill : visible)
        {
            Widget tile = client.getWidget(SkillTiles.id(skill));
            if (tile != null && !tile.isHidden())
            {
                styleWidget(tile);
            }
        }
        // A rebuilt interface can replace children without changing the group ID.
        originals.entrySet().removeIf(entry -> {
            if (current.containsKey(entry.getKey()))
            {
                return false;
            }
            restore(entry.getKey(), entry.getValue());
            return true;
        });
    }

    private void styleWidget(Widget widget)
    {
        if (widget.getType() == WidgetType.TEXT)
        {
            current.put(widget, true);
            int old = widget.getTextColor();
            if (old != rgb)
            {
                originals.put(widget, old);
                widget.setTextColor(rgb);
            }
        }
        Widget[] children = widget.getChildren();
        if (children != null)
        {
            for (Widget child : children)
            {
                if (child != null)
                {
                    styleWidget(child);
                }
            }
        }
    }

    @Override
    public Dimension render(Graphics2D graphics)
    {
        if (visible.isEmpty() || !style.border)
        {
            return null;
        }
        Widget tooltip = client.getWidget(InterfaceID.Stats.TOOLTIP);
        Rectangle exclude = tooltip == null || tooltip.isHidden() ? null : tooltip.getBounds();
        Graphics2D g = (Graphics2D) graphics.create();
        try
        {
            g.setStroke(new BasicStroke(1));
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            for (Skill skill : visible)
            {
                Widget tile = client.getWidget(SkillTiles.id(skill));
                if (tile != null && !tile.isHidden())
                {
                    paint(g, tile.getBounds(), exclude);
                }
            }
        }
        finally
        {
            g.dispose();
        }
        return null;
    }

    private void paint(Graphics2D g, Rectangle bounds, Rectangle exclude)
    {
        int w = bounds.width;
        int h = bounds.height;
        if (w < 6 || h < 6)
        {
            return;
        }
        Shape clip = g.getClip();
        g.translate(bounds.x, bounds.y);
        g.clipRect(1, 1, w - 2, h - 2);
        if (exclude != null && exclude.intersects(bounds))
        {
            Area area = new Area(g.getClip());
            area.subtract(new Area(new Rectangle(exclude.x - bounds.x, exclude.y - bounds.y,
                exclude.width, exclude.height)));
            g.setClip(area);
        }
        g.setColor(color);
        g.drawRect(1, 1, w - 3, h - 3);
        g.translate(-bounds.x, -bounds.y);
        g.setClip(clip);
    }
}
