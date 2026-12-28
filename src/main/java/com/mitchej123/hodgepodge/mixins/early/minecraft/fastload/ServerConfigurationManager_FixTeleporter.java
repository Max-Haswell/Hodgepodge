package com.mitchej123.hodgepodge.mixins.early.minecraft.fastload;

import net.minecraft.entity.Entity;
import net.minecraft.server.management.ServerConfigurationManager;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

@Mixin(value = ServerConfigurationManager.class, remap = false)
public class ServerConfigurationManager_FixTeleporter {

    // Restoring at RETURN left findingSpawnPoint stuck at true whenever the transfer threw;
    // a finally around the whole call restores the previous value on every path.
    @WrapMethod(
            method = "transferEntityToWorld(Lnet/minecraft/entity/Entity;ILnet/minecraft/world/WorldServer;Lnet/minecraft/world/WorldServer;Lnet/minecraft/world/Teleporter;)V")
    private void hodgepodge$transferWithFindingSpawnPoint(Entity entityIn, int originDim, WorldServer origin,
            WorldServer destination, Teleporter teleporter, Operation<Void> original) {
        final boolean previousFindingSpawnPoint = destination.findingSpawnPoint;
        destination.findingSpawnPoint = true;
        try {
            original.call(entityIn, originDim, origin, destination, teleporter);
        } finally {
            destination.findingSpawnPoint = previousFindingSpawnPoint;
        }
    }
}
