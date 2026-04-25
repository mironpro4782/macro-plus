package com.scriptconsole.controller;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

public class MovementController {
    
    private final MinecraftClient client;
    private float targetYaw;
    private float targetPitch;
    private boolean rotating = false;
    private int moveTicksRemaining = 0;
    private String moveDirection = null;
    
    public MovementController(MinecraftClient client) {
        this.client = client;
    }
    
    public void setRotation(float yaw, float pitch) {
        this.targetYaw = yaw;
        this.targetPitch = MathHelper.clamp(pitch, -90f, 90f);
        this.rotating = true;
    }
    
    public void tick() {
        PlayerEntity player = client.player;
        if (player == null) {
            return;
        }
        
        // Handle rotation
        if (rotating) {
            float currentYaw = player.getYaw();
            float currentPitch = player.getPitch();
            
            // Smooth rotation
            float deltaYaw = angleDifference(targetYaw, currentYaw);
            float deltaPitch = targetPitch - currentPitch;
            
            if (Math.abs(deltaYaw) < 1f && Math.abs(deltaPitch) < 1f) {
                player.setYaw(targetYaw);
                player.setPitch(targetPitch);
                rotating = false;
            } else {
                player.setYaw(currentYaw + deltaYaw * 0.3f);
                player.setPitch(currentPitch + deltaPitch * 0.3f);
            }
        }
        
        // Handle movement
        if (moveTicksRemaining > 0 && moveDirection != null) {
            executeMovement(player);
            moveTicksRemaining--;
        }
    }
    
    private void executeMovement(PlayerEntity player) {
        float yaw = player.getYaw();
        double speed = 0.2;
        
        switch (moveDirection.toLowerCase()) {
            case "forward":
                player.input.movementForward = 1.0f;
                break;
            case "backward":
                player.input.movementForward = -1.0f;
                break;
            case "left":
                player.input.movementSideways = -1.0f;
                break;
            case "right":
                player.input.movementSideways = 1.0f;
                break;
            case "up":
                player.jumpSneaking = true;
                break;
            case "down":
                player.sneaking = true;
                break;
        }
    }
    
    public void startMove(String direction, int ticks) {
        this.moveDirection = direction;
        this.moveTicksRemaining = ticks;
    }
    
    public boolean isMoving() {
        return moveTicksRemaining > 0;
    }
    
    public void stopMovement() {
        moveTicksRemaining = 0;
        moveDirection = null;
        if (client.player != null) {
            client.player.input.movementForward = 0.0f;
            client.player.input.movementSideways = 0.0f;
            client.player.jumpSneaking = false;
            client.player.sneaking = false;
        }
    }
    
    public boolean isRotating() {
        return rotating;
    }
    
    private float angleDifference(float target, float current) {
        float diff = target - current;
        while (diff > 180f) diff -= 360f;
        while (diff < -180f) diff += 360f;
        return diff;
    }
}
