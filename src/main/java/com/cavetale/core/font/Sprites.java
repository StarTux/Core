package com.cavetale.core.font;

import java.util.Map;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.object.ObjectContents;
import static net.kyori.adventure.text.Component.object;
import static net.kyori.adventure.text.Component.text;

/**
 * Utility class to make icon components.
 */
final class Sprites {
    private static final String DEFAULT_NAMESPACE = "minecraft:";
    /** Texture folders to atlases. */
    private static final Map<String, String> ATLASES = Map.of(
        "item/", "items",
        "block/", "blocks",
        "mob_effect/", "gui",
        "painting/", "paintings",
        "entity/decorated_pot/", "decorated_pot"
    );

    private Sprites() { }

    /**
     * Make a sprite of a vanilla texture.  The client draws it with the
     * size of one square glyph, and plays the animation if there is one.
     *
     * The emoji name is the fallback where Minecraft needs plain text.
     */
    static Component vanillaSprite(final Font font, final TextColor color) {
        final String filename = font.getFilename();
        for (Map.Entry<String, String> entry : ATLASES.entrySet()) {
            final String folder = entry.getKey();
            if (!filename.startsWith(DEFAULT_NAMESPACE + folder)) continue;
            final String path = filename.substring(DEFAULT_NAMESPACE.length());
            // This atlas omits the folder.
            final String sprite = folder.equals("painting/")
                ? path.substring(folder.length())
                : path;
            return object(ObjectContents.sprite(Key.key(entry.getValue()), Key.key(sprite)))
                .fallback(text(":" + font.getEmojiName() + ":"))
                .color(color);
        }
        throw new IllegalArgumentException("No atlas: " + filename);
    }

    /**
     * Make a glyph of the resource pack font.
     */
    static Component glyph(final Font font, final TextColor color) {
        return text(font.getCharacter())
            .font(Key.key("cavetale:default"))
            .color(color);
    }
}
