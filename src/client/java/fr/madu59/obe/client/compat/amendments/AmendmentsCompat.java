package fr.madu59.obe.client.compat.amendments;

import net.minecraft.world.level.block.entity.BlockEntity;

import fr.madu59.obe.client.api.rendering.MeshingPredicatesAPI;

import net.mehvahdjukaar.amendments.common.ExtendedHangingSign;
import net.mehvahdjukaar.amendments.common.IBellConnection;
import net.mehvahdjukaar.amendments.configs.ClientConfigs;

public class AmendmentsCompat {
    public static boolean isSwingingHangingSign(BlockEntity be){
        return ClientConfigs.hasCustomHangingSignRenderer() && isExtendedHangingSign(be);
    }

    public static boolean isExtendedHangingSign(BlockEntity be){
        return be instanceof ExtendedHangingSign;
    }

    public static boolean isConnectedBell(BlockEntity be){
        return ClientConfigs.BELL_CONNECTION.get() && isExtendedBell(be);
    }

    public static boolean isExtendedBell(BlockEntity be){
        return be instanceof IBellConnection bell && !bell.amendments$getConnection().isEmpty();
    }

    public static void init(){
        MeshingPredicatesAPI.registerPredicate(blockEntity -> {
            if (AmendmentsCompat.isSwingingHangingSign(blockEntity)) return false;
            if (AmendmentsCompat.isConnectedBell(blockEntity)) return false;
            return true;
        });
    }
}
