package com.skillhighlighter;

public enum HighlightStyle
{
    BACKGROUND("Background Highlight", true, false, false),
    BORDER("Border Highlight", false, true, false),
    LEVEL_TEXT("Level Text Highlight", false, false, true),
    COMBINED("Combined", true, true, true);

    private final String label;
    final boolean background;
    final boolean border;
    final boolean text;

    HighlightStyle(String label, boolean background, boolean border, boolean text)
    {
        this.label = label;
        this.background = background;
        this.border = border;
        this.text = text;
    }

    @Override
    public String toString()
    {
        return label;
    }
}
