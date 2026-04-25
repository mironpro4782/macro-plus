package com.scriptconsole.manager;

import com.scriptconsole.command.CommandParser;
import com.scriptconsole.controller.MovementController;
import com.scriptconsole.interactor.WorldInteractor;
import com.scriptconsole.model.Command;
import net.minecraft.client.MinecraftClient;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class CommandManager {
    
    private final MinecraftClient client;
    private final MovementController movementController;
    private final WorldInteractor worldInteractor;
    private final Queue<Command> commandQueue;
    private Command currentCommand;
    private int waitCounter = 0;
    private boolean executing = false;
    private List<String> outputLog;
    
    public CommandManager(MinecraftClient client, MovementController movementController, WorldInteractor worldInteractor) {
        this.client = client;
        this.movementController = movementController;
        this.worldInteractor = worldInteractor;
        this.commandQueue = new LinkedList<>();
        this.outputLog = new java.util.ArrayList<>();
    }
    
    public void executeScript(String script) {
        List<Command> commands = CommandParser.parse(script);
        if (commands.isEmpty()) {
            log("No valid commands found");
            return;
        }
        
        // Add all commands to queue
        for (Command cmd : commands) {
            commandQueue.offer(cmd);
        }
        
        if (!executing && !commandQueue.isEmpty()) {
            executing = true;
            currentCommand = commandQueue.poll();
            log("Started executing " + commands.size() + " commands");
        }
    }
    
    public void tick() {
        if (!executing || currentCommand == null) {
            return;
        }
        
        // Handle wait ticks
        if (waitCounter > 0) {
            waitCounter--;
            if (waitCounter <= 0) {
                currentCommand = null;
            }
            return;
        }
        
        // Check if movement is still in progress
        if (movementController.isMoving() || movementController.isRotating()) {
            return;
        }
        
        // Execute current command
        if (currentCommand != null) {
            executeCommand(currentCommand);
        }
    }
    
    private void executeCommand(Command cmd) {
        String type = cmd.getType();
        String[] args = cmd.getArgs();
        
        boolean completed = false;
        
        switch (type) {
            case "look":
                try {
                    float yaw = Float.parseFloat(args[0]);
                    float pitch = Float.parseFloat(args[1]);
                    movementController.setRotation(yaw, pitch);
                    completed = true; // Will complete when rotation finishes
                } catch (NumberFormatException e) {
                    log("Invalid look parameters: " + cmd);
                    completed = true;
                }
                break;
                
            case "move":
                try {
                    String direction = args[0];
                    int seconds = Integer.parseInt(args[1]);
                    int ticks = seconds * 20;
                    movementController.startMove(direction, ticks);
                    completed = true; // Will complete when movement finishes
                } catch (NumberFormatException e) {
                    log("Invalid move parameters: " + cmd);
                    completed = true;
                }
                break;
                
            case "goto":
                try {
                    double x = Double.parseDouble(args[0]);
                    double y = Double.parseDouble(args[1]);
                    double z = Double.parseDouble(args[2]);
                    
                    if (client.player != null) {
                        double dx = x - client.player.getX();
                        double dy = y - client.player.getY();
                        double dz = z - client.player.getZ();
                        
                        // Calculate direction
                        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90f;
                        float pitch = (float) Math.toDegrees(-Math.atan2(dy, Math.sqrt(dx*dx + dz*dz)));
                        
                        movementController.setRotation(yaw, pitch);
                        
                        int distance = (int) Math.sqrt(dx*dx + dy*dy + dz*dz);
                        int ticks = distance * 3; // Approximate ticks to reach target
                        
                        movementController.startMove("forward", ticks);
                        completed = true;
                    } else {
                        completed = true;
                    }
                } catch (NumberFormatException e) {
                    log("Invalid goto parameters: " + cmd);
                    completed = true;
                }
                break;
                
            case "break":
                worldInteractor.breakBlock();
                completed = true;
                log("Broke block");
                break;
                
            case "place":
                if (args.length > 0) {
                    worldInteractor.placeBlock(args[0]);
                    log("Placed " + args[0]);
                }
                completed = true;
                break;
                
            case "wait":
                waitCounter = cmd.getWaitTicks();
                log("Waiting " + cmd.getWaitTicks() + " ticks");
                return; // Don't set completed yet
                
            default:
                log("Unknown command: " + type);
                completed = true;
        }
        
        if (completed) {
            currentCommand.setExecuted(true);
            currentCommand = null;
            
            // Get next command
            if (!commandQueue.isEmpty()) {
                currentCommand = commandQueue.poll();
            } else {
                executing = false;
                log("Script execution completed");
            }
        }
    }
    
    public void stopExecution() {
        commandQueue.clear();
        currentCommand = null;
        executing = false;
        waitCounter = 0;
        movementController.stopMovement();
        log("Execution stopped");
    }
    
    public boolean isExecuting() {
        return executing;
    }
    
    public void log(String message) {
        outputLog.add(message);
        // Keep only last 100 lines
        while (outputLog.size() > 100) {
            outputLog.remove(0);
        }
        
        if (client.player != null) {
            client.player.sendMessage(net.minecraft.text.Text.literal("[ScriptConsole] " + message), true);
        }
    }
    
    public List<String> getOutputLog() {
        return new java.util.ArrayList<>(outputLog);
    }
    
    public int getQueueSize() {
        return commandQueue.size();
    }
}
