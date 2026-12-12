package com.skillhighlighter;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import net.runelite.api.*;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetType;
import net.runelite.api.events.StatChanged;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.ui.overlay.OverlayManager;
import org.junit.*;
import org.mockito.*;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class HighlighterTest
{
    @Mock Client client;
    @Mock ClientThread thread;
    @Mock OverlayManager manager;
    @Mock ConfigManager settings;
    @Mock HighlighterConfig config;
    SkillOverlay overlay;
    SkillHighlighterPlugin plugin = new SkillHighlighterPlugin();
    Widget tile, label;
    AtomicInteger text = new AtomicInteger(0xffff00);

    @Before
    public void setup()
    {
        MockitoAnnotations.openMocks(this);
        overlay = new SkillOverlay(client);
        plugin.client = client;
        plugin.settings = settings;
        plugin.thread = thread;
        plugin.overlay = overlay;
        plugin.overlays = manager;
        plugin.config = config;
        when(client.getWidget(InterfaceID.Stats.SAILING)).thenAnswer(i -> tile);
        tile = mock(Widget.class);
        label = mock(Widget.class);
        when(tile.getBounds()).thenReturn(new Rectangle(10, 10, 62, 30));
        when(tile.getChildren()).thenReturn(new Widget[]{label});
        when(label.getType()).thenReturn(WidgetType.TEXT);
        when(label.getTextColor()).thenAnswer(i -> text.get());
        when(label.setTextColor(anyInt())).thenAnswer(i -> {
            text.set(i.getArgument(0));
            return label;
        });
        when(config.enabled()).thenReturn(true);
        when(config.color()).thenReturn(Color.GREEN);
        when(config.style()).thenReturn(HighlightStyle.COMBINED);
        when(client.getGameState()).thenReturn(GameState.LOGGED_IN);
        when(client.getRealSkillLevel(any())).thenReturn(98);
        doAnswer(i -> {
            ((Runnable)i.getArgument(0)).run();
            return null;
        }).when(thread).invoke(any(Runnable.class));
        plugin.startUp();
    }

    BufferedImage frame()
    {
        plugin.onBeforeRender(null);
        BufferedImage canvas = new BufferedImage(400, 350, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = canvas.createGraphics();
        assertNull(overlay.render(graphics));
        graphics.dispose();
        return canvas;
    }

    @Test public void mappings()
    {
        Set<Integer> ids = new HashSet<>();
        for (Skill skill : Skill.values())
        {
            assertNotNull(SkillTiles.id(skill));
            assertTrue(ids.add(SkillTiles.id(skill)));
        }
        assertEquals(24, ids.size());
    }

    @Test public void levelsAndLogout()
    {
        assertEquals(0, frame().getRGB(11, 11));
        plugin.onStatChanged(new StatChanged(Skill.SAILING, 0, 98, 105));
        assertEquals(0, frame().getRGB(11, 11));
        plugin.onStatChanged(new StatChanged(Skill.SAILING, 0, 99, 75));
        assertEquals(Color.GREEN.getRGB(), frame().getRGB(11, 11));
        assertEquals(0xff00, text.get());
        plugin.onGameStateChanged(null);
        assertEquals(0xffff00, text.get());
        when(client.getRealSkillLevel(Skill.SAILING)).thenReturn(99);
        frame();
        assertEquals(0xff00, text.get());
        plugin.shutDown();
        assertEquals(0xffff00, text.get());
    }

    @Test public void stylesAndBounds()
    {
        when(client.getRealSkillLevel(Skill.SAILING)).thenReturn(99);
        for (HighlightStyle style : HighlightStyle.values())
        {
            when(config.style()).thenReturn(style);
            overlay.configure(config);
            BufferedImage canvas = frame();
            assertEquals(style.text ? 0xff00 : 0xffff00, text.get());
            assertEquals(style.border ? 255 : 0, canvas.getRGB(11,11) >>> 24);
            assertEquals(0, canvas.getRGB(65,18) >>> 24);
            assertEquals(0, canvas.getRGB(20,20));
            assertEquals(0, canvas.getRGB(9,12));
        }
        when(tile.getBounds()).thenReturn(new Rectangle(155, 180, 124, 60));
        when(config.color()).thenReturn(Color.RED);
        overlay.configure(config);
        BufferedImage resized = frame();
        assertEquals(Color.RED.getRGB(), resized.getRGB(156,181));
        assertEquals(0, resized.getRGB(265,196));
        assertEquals(0xff0000, text.get());
        when(config.enabled()).thenReturn(false);
        overlay.configure(config);
        assertEquals(0, frame().getRGB(156,181));
        assertEquals(0xffff00, text.get());
    }

    @Test public void oldStyleUsesBorder()
    {
        when(settings.getConfiguration(HighlighterConfig.GROUP, "style")).thenReturn("BACKGROUND");
        plugin.shutDown();
        plugin.startUp();
        verify(settings).setConfiguration(HighlighterConfig.GROUP, "style", "BORDER");
        assertEquals(HighlightStyle.BORDER, new HighlighterConfig() {}.style());
    }

    @Test public void preservesSpritesAndRestoresRebuiltText()
    {
        Widget icon = mock(Widget.class);
        when(icon.getType()).thenReturn(WidgetType.GRAPHIC);
        when(tile.getChildren()).thenReturn(new Widget[]{icon, label});
        when(client.getRealSkillLevel(Skill.SAILING)).thenReturn(99);
        frame();
        verify(icon, never()).setSpriteId(anyInt());
        verify(client, never()).getSpriteOverrides();
        when(tile.getChildren()).thenReturn(null);
        frame();
        assertEquals(0xffff00, text.get());
    }

    @Test public void externalTextChangeSurvivesShutdown()
    {
        when(client.getRealSkillLevel(Skill.SAILING)).thenReturn(99);
        frame();
        text.set(0xabcdef);
        plugin.shutDown();
        assertEquals(0xabcdef, text.get());
    }
}
