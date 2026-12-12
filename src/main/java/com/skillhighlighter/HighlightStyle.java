package com.skillhighlighter;

public enum HighlightStyle
{
    BORDER("Border Highlight", true, false),
    LEVEL_TEXT("Level Text Highlight", false, true),
    COMBINED("Border + Level Text", true, true);

    private final String label;
    final boolean border;
    final boolean text;

    HighlightStyle(String label, boolean border, boolean text)
    {
        this.label = label;
        this.border = border;
        this.text = text;
    }

    @Override
    public String toString()
    {
        return label;
    }
}
