package fr.madu59.obe.client.util;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * @deprecated Use {@link Backports} instead.
 * Kept for compatibility with Quark that still use this class.
 */
@Deprecated(forRemoval = true)
public class BackportUtil {
    /**
     * @deprecated Use {@link Backports} instead.
     */
    @Deprecated(forRemoval = true)
    public static <T extends Comparable<T>> T getValueOrElse(BlockState state, Property<T> property, T fallback){
        return state.hasProperty(property) ? state.getValue(property) : fallback;
    }
}
