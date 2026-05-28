package render.ddnt.font.entry;

import render.ddnt.font.glyph.Glyph;

public record DrawEntry(float atX, float atY, int color, Glyph toDraw) {
}
