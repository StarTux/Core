package com.cavetale.core.font;

import net.kyori.adventure.text.ObjectComponent;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public final class SpritesTest {
    @Test
    public void test() {
        for (VanillaItems it : VanillaItems.values()) {
            assertEquals(it.name(), !it.isEssential(), it.component instanceof ObjectComponent);
        }
        for (VanillaEffects it : VanillaEffects.values()) {
            assertEquals(it.name(), true, it.component instanceof ObjectComponent);
        }
        for (VanillaPaintings it : VanillaPaintings.values()) {
            assertEquals(it.name(), it.isSquare(), it.component instanceof ObjectComponent);
        }
    }
}
