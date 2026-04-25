package com.scriptconsole;

import com.scriptconsole.controller.MovementController;
import com.scriptconsole.gui.ConsoleScreen;
import com.scriptconsole.interactor.WorldInteractor;
import com.scriptconsole.manager.CommandManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ScriptConsoleClient implements ClientModInitializer {
    
    public static final String MOD_ID = "scriptconsole";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    
    private static MinecraftClient client;
    private static MovementController movementController;
    private static WorldInteractor worldInteractor;
    private static CommandManager commandManager;
    private static KeyBinding openConsoleKey;
    
    @Override
    public void onInitializeClient() {
        client = MinecraftClient.getInstance();
        
        // Initialize components
        movementController = new MovementController(client);
        worldInteractor = new WorldInteractor(client);
        commandManager = new CommandManager(client, movementController, worldInteractor);
        
        // Register key binding
        openConsoleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.scriptconsole.open_console",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_GRAVE_ACCENT, // ` key (tilde)
            "category.scriptconsole.main"
        ));
        
        // Register tick event
        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
        
        LOGGER.info("Script Console mod initialized!");
        LOGGER.info("Press ` (grave accent) to open the console");
    }
    
    private void onClientTick(MinecraftClient client) {
        // Check for key press to open console
        while (openConsoleKey.wasPressed()) {
            if (client.currentScreen == null) {
                client.setScreen(new ConsoleScreen(commandManager));
            }
        }
        
        // Tick controllers and command manager
        movementController.tick();
        commandManager.tick();
    }
    
    public static CommandManager getCommandManager() {
        return commandManager;
    }
    
    public static MovementController getMovementController() {
        return movementController;
    }
    
    public static WorldInteractor getWorldInteractor() {
        return worldInteractor;
    }
}
