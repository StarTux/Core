package com.cavetale.core.font;

import java.util.function.Supplier;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Art;
import static com.cavetale.core.util.CamelCase.toCamelCase;

@Getter
public enum VanillaPaintings implements Font, ComponentLike {
    ALBAN(() -> Art.ALBAN, 0xE186, 16),
    AZTEC2(() -> Art.AZTEC2, 0xE187, 16),
    AZTEC(() -> Art.AZTEC, 0xE188, 16),
    BOMB(() -> Art.BOMB, 0xE189, 16),
    BURNING_SKULL(() -> Art.BURNING_SKULL, 0xE18A, 16),
    BUST(() -> Art.BUST, 0xE18B, 16),
    COURBET(() -> Art.COURBET, 0xE18C, 32),
    CREEBET(() -> Art.CREEBET, 0xE18D, 32),
    DONKEY_KONG(() -> Art.DONKEY_KONG, 0xE18E, 21),
    FIGHTERS(() -> Art.FIGHTERS, 0xE18F, 32),
    GRAHAM(() -> Art.GRAHAM, 0xE190, 8),
    KEBAB(() -> Art.KEBAB, 0xE191, 16),
    MATCH(() -> Art.MATCH, 0xE192, 16),
    PIGSCENE(() -> Art.PIGSCENE, 0xE193, 16),
    PLANT(() -> Art.PLANT, 0xE194, 16),
    POINTER(() -> Art.POINTER, 0xE195, 16),
    POOL(() -> Art.POOL, 0xE196, 32),
    SEA(() -> Art.SEA, 0xE197, 32),
    SKELETON(() -> Art.SKELETON, 0xE198, 21),
    SKULL_AND_ROSES(() -> Art.SKULL_AND_ROSES, 0xE199, 16),
    STAGE(() -> Art.STAGE, 0xE19A, 16),
    SUNSET(() -> Art.SUNSET, 0xE19B, 32),
    VOID(() -> Art.VOID, 0xE19C, 16),
    WANDERER(() -> Art.WANDERER, 0xE19D, 8),
    WASTELAND(() -> Art.WASTELAND, 0xE19E, 16),
    WITHER(() -> Art.WITHER, 0xE19F, 16),
    EARTH(() -> Art.EARTH, 0xE1A0, 16),
    WIND(() -> Art.WIND, 0xE1A1, 16),
    WATER(() -> Art.WATER, 0xE1A2, 16),
    FIRE(() -> Art.FIRE, 0xE1A3, 16),
    // 2024
    BAROQUE(() -> Art.BAROQUE, 0xe1b4, 16),
    HUMBLE(() -> Art.HUMBLE, 0xe1b5, 16),
    MEDITATIVE(() -> Art.MEDITATIVE, 0xe1b6, 16),
    PRAIRIE_RIDE(() -> Art.PRAIRIE_RIDE, 0xe1b7, 8),
    UNPACKED(() -> Art.UNPACKED, 0xe1b8, 16),
    BACKYARD(() -> Art.BACKYARD, 0xe1b9, 12),
    BOUQUET(() -> Art.BOUQUET, 0xe1ba, 16),
    CAVEBIRD(() -> Art.CAVEBIRD, 0xe1bb, 16),
    CHANGING(() -> Art.CHANGING, 0xe1bc, 32),
    COTAN(() -> Art.COTAN, 0xe1bd, 16),
    ENDBOSS(() -> Art.ENDBOSS, 0xe1be, 16),
    FERN(() -> Art.FERN, 0xe1bf, 16),
    FINDING(() -> Art.FINDING, 0xe1c0, 32),
    LOWMIST(() -> Art.LOWMIST, 0xe1c1, 32),
    ORB(() -> Art.ORB, 0xe1c2, 16),
    OWLEMONS(() -> Art.OWLEMONS, 0xe1c3, 16),
    PASSAGE(() -> Art.PASSAGE, 0xe1c4, 32),
    POND(() -> Art.POND, 0xe1c5, 12),
    SUNFLOWERS(() -> Art.SUNFLOWERS, 0xe1c6, 16),
    TIDES(() -> Art.TIDES, 0xe1c7, 16),
    // 2025
    DENNIS(() -> Art.DENNIS, 0xe1c8, 16),
    ;

    public final Supplier<Art> artSupplier;
    public final String emojiName;
    public final String filename;
    public final int ascent = 8;
    public final int height = 8;
    public final char character;
    public final Component component;
    public final Component displayName;
    /** 16 times the width divided by the height. */
    public final int pixelWidth;

    VanillaPaintings(final Supplier<Art> artSupplier, final int character, final int pixelWidth) {
        this.artSupplier = artSupplier;
        this.emojiName = name().toLowerCase() + "_painting";
        this.filename = "minecraft:painting/" + name().toLowerCase();
        this.character = (char) character;
        this.pixelWidth = pixelWidth;
        this.component = isSquare()
            ? Sprites.vanillaSprite(this, NamedTextColor.WHITE)
            : Sprites.glyph(this, NamedTextColor.WHITE);
        this.displayName = Component.text(toCamelCase(" ", this));
    }

    /**
     * Sprites are always square, so other shapes need a glyph.
     */
    public boolean isSquare() {
        return pixelWidth == 16;
    }

    public static VanillaPaintings of(Art art) {
        for (var it : values()) {
            if (it.getArt() == art) return it;
        }
        return null;
    }

    public static Component componentOf(Art art) {
        VanillaPaintings inst = of(art);
        return inst != null
            ? inst.component
            : Component.empty();
    }

    public Art getArt() {
        return artSupplier.get();
    }

    @Override
    public int getRows() {
        return 1;
    }

    @Override
    public GlyphPolicy getPolicy() {
        return GlyphPolicy.PUBLIC;
    }

    @Override
    public Component asComponent() {
        return component;
    }

    @Override
    public String getCategory() {
        return "Painting";
    }

    public static void test() {
        //int nextHex = 0xe1b4;
        for (Art art : Art.values()) {
            VanillaPaintings painting = VanillaPaintings.of(art);
            if (painting == null) {
                System.err.println("No VanillaPaintings: " + art);
                //System.err.println("    " + art + "(() -> Art." + art + ", 0x" + Integer.toHexString(nextHex++) + ", 16),");
                continue;
            }
            if (!painting.name().equals(art.name())) {
                System.err.println("Different VanillaPaintings Name: " + art + "/" + painting);
            }
        }
    }
}
