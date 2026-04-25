package com.scriptconsole.interactor;

import net.minecraft.client.MinecraftClient;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class WorldInteractor {
    
    private final MinecraftClient client;
    
    public WorldInteractor(MinecraftClient client) {
        this.client = client;
    }
    
    public boolean breakBlock() {
        if (client.player == null || client.world == null) {
            return false;
        }
        
        HitResult hitResult = client.crosshairTarget;
        if (hitResult == null || hitResult.getType() != HitResult.Type.BLOCK) {
            return false;
        }
        
        BlockHitResult blockHit = (BlockHitResult) hitResult;
        BlockPos pos = blockHit.getBlockPos();
        
        // Send block break action
        client.interactionManager.updateBlockBreakingProgress(pos, blockHit.getSide());
        return true;
    }
    
    public boolean placeBlock(String blockId) {
        if (client.player == null || client.world == null) {
            return false;
        }
        
        // Find the block in player's inventory or select it
        Item targetItem = getBlockItem(blockId);
        if (targetItem == null) {
            log("Unknown block: " + blockId);
            return false;
        }
        
        // Try to find the block in hotbar
        int slot = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (stack.getItem() == targetItem) {
                slot = i;
                break;
            }
        }
        
        if (slot == -1) {
            log("Block not in hotbar: " + blockId);
            return false;
        }
        
        // Select the slot
        client.player.getInventory().selectedSlot = slot;
        
        HitResult hitResult = client.crosshairTarget;
        if (hitResult == null || hitResult.getType() != HitResult.Type.BLOCK) {
            // Place at crosshair position or in front of player
            Vec3d pos = client.player.getPos().add(client.player.getRotationVector().multiply(2));
            BlockPos blockPos = new BlockPos((int) pos.x, (int) pos.y, (int) pos.z);
            
            if (client.world.isAir(blockPos)) {
                client.interactionManager.interactBlock(
                    client.player,
                    Hand.MAIN_HAND,
                    new BlockHitResult(
                        Vec3d.ofCenter(blockPos),
                        client.player.getHorizontalFacing().getOpposite(),
                        blockPos,
                        false
                    )
                );
                return true;
            }
            return false;
        }
        
        BlockHitResult blockHit = (BlockHitResult) hitResult;
        BlockPos placePos = blockHit.getBlockPos().offset(blockHit.getSide());
        
        if (client.world.isAir(placePos)) {
            client.interactionManager.interactBlock(
                client.player,
                Hand.MAIN_HAND,
                blockHit
            );
            return true;
        }
        
        return false;
    }
    
    private Item getBlockItem(String blockId) {
        // Parse block ID and find corresponding item
        Block block = getBlockFromString(blockId);
        if (block != null) {
            return block.asItem();
        }
        return null;
    }
    
    private Block getBlockFromString(String blockId) {
        // Simple block lookup - in production you'd use registry
        switch (blockId.toLowerCase()) {
            case "stone": return Blocks.STONE;
            case "dirt": return Blocks.DIRT;
            case "grass_block": return Blocks.GRASS_BLOCK;
            case "cobblestone": return Blocks.COBBLESTONE;
            case "oak_planks": return Blocks.OAK_PLANKS;
            case "oak_log": return Blocks.OAK_LOG;
            case "glass": return Blocks.GLASS;
            case "sand": return Blocks.SAND;
            case "gravel": return Blocks.GRAVEL;
            case "coal_ore": return Blocks.COAL_ORE;
            case "iron_ore": return Blocks.IRON_ORE;
            case "gold_ore": return Blocks.GOLD_ORE;
            case "diamond_ore": return Blocks.DIAMOND_ORE;
            case "redstone": return Blocks.REDSTONE_WIRE;
            case "torch": return Blocks.TORCH;
            case "water": return Blocks.WATER;
            case "lava": return Blocks.LAVA;
            default:
                // Try to parse as minecraft:block format
                if (blockId.contains(":")) {
                    String[] parts = blockId.split(":");
                    if (parts.length == 2) {
                        return getBlockFromString(parts[1]);
                    }
                }
                return null;
        }
    }
    
    private void log(String message) {
        if (client.player != null) {
            client.player.sendMessage(net.minecraft.text.Text.literal("[ScriptConsole] " + message), true);
        }
    }
}
