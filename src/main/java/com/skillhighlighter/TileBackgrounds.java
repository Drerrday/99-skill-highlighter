package com.skillhighlighter;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.SpritePixels;
import net.runelite.api.gameval.SpriteID.Miscgraphics;
import net.runelite.api.widgets.Widget;
import net.runelite.client.game.SpriteManager;
import net.runelite.client.util.ImageUtil;

/** Keep the game sprites intact. Only qualifying widget children reference the tinted copies. */
final class TileBackgrounds
{
    private final Client client;
    private final SpriteManager sprites;
    private final Map<Integer, Integer> ids = new HashMap<>();
    private final Map<Integer, SpritePixels> owned = new HashMap<>();
    private final Map<Widget, Integer> previous = new IdentityHashMap<>();
    private final Map<Widget, Boolean> seen = new IdentityHashMap<>();

    @Inject
    TileBackgrounds(Client client, SpriteManager sprites)
    {
        this.client = client;
        this.sprites = sprites;
    }

    static BufferedImage tint(BufferedImage source, Color color)
    {
        int w = source.getWidth();
        int h = source.getHeight();
        BufferedImage result = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        int a = color.getAlpha();
        for (int y = 0; y < h; y++)
        {
            for (int x = 0; x < w; x++)
            {
                int pixel = source.getRGB(x, y);
                int out = pixel & 0xff000000;
                for (int shift = 0; shift <= 16; shift += 8)
                {
                    int base = (pixel >>> shift) & 255;
                    int target = (color.getRGB() >>> shift) & 255;
                    out |= ((base * (255 - a) + target * a + 127) / 255) << shift;
                }
                result.setRGB(x, y, out);
            }
        }
        return result;
    }

    boolean apply(Widget widget, Color color)
    {
        int id = widget.getSpriteId();
        Integer old = previous.get(widget);
        if (old != null && ids.get(old) == id)
        {
            seen.put(widget, true);
            return true;
        }
        switch (id)
        {
            case Miscgraphics.STATS_TILE_HALF_LEFT:
            case Miscgraphics.STATS_TILE_HALF_RIGHT:
            case Miscgraphics.STATS_TILE_HALF_RIGHT_WITH_SLASH:
            case Miscgraphics.STATS_TILE_HALF_LEFT_SELECTED:
            case Miscgraphics.STATS_TILE_HALF_RIGHT_SELECTED:
            case Miscgraphics.STATS_TILE_HALF_RIGHT_WITH_SLASH_SELECTED:
                break;
            default:
                return false;
        }
        Integer key = ids.get(id);
        if (key == null)
        {
            SpritePixels override = client.getSpriteOverrides().get(id);
            BufferedImage source = override == null ? sprites.getSprite(id, 0) : override.toBufferedImage();
            if (source == null)
            {
                return false;
            }
            // Allocate outside the unsigned 16-bit game cache range. Never overwrite another entry.
            key = 0x990000 + id;
            while (client.getSpriteOverrides().containsKey(key))
            {
                key++;
            }
            SpritePixels copy = ImageUtil.getImageSpritePixels(tint(source, color), client);
            client.getSpriteOverrides().put(key, copy);
            owned.put(key, copy);
            ids.put(id, key);
        }
        previous.put(widget, id);
        seen.put(widget, true);
        widget.setSpriteId(key);
        return true;
    }

    void finishFrame()
    {
        previous.entrySet().removeIf(entry -> {
            Widget widget = entry.getKey();
            if (seen.containsKey(widget))
            {
                return false;
            }
            if (widget.getSpriteId() == ids.get(entry.getValue()))
            {
                widget.setSpriteId(entry.getValue());
            }
            return true;
        });
        seen.clear();
    }

    void clear()
    {
        seen.clear();
        finishFrame();
        owned.forEach((key, value) -> client.getSpriteOverrides().remove(key, value));
        owned.clear();
        ids.clear();
    }
}
