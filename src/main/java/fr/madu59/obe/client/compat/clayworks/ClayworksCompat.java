package fr.madu59.obe.client.compat.clayworks;

import fr.madu59.obe.client.api.rendering.MeshingPredicatesAPI;

import com.teamabnormals.clayworks.common.block.TrimmedPot;

public class ClayworksCompat {
    public static void init() {
        MeshingPredicatesAPI.registerPredicate(blockEntity -> {
            if(blockEntity instanceof TrimmedPot) {
                return false;
            }
            return true;
        });
    }
}
