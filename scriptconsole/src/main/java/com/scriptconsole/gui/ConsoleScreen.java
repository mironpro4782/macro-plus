package com.scriptconsole.gui;

import com.scriptconsole.manager.CommandManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class ConsoleScreen extends Screen {
    
    private final CommandManager commandManager;
    private TextFieldWidget inputField;
    private ButtonWidget executeButton;
    private ButtonWidget stopButton;
    private ButtonWidget clearButton;
    private List<String> outputLines;
    private int scrollOffset = 0;
    private static final int PANEL_WIDTH = 400;
    private static final int PANEL_HEIGHT = 300;
    
    public ConsoleScreen(CommandManager commandManager) {
        super(Text.literal("Script Console"));
        this.commandManager = commandManager;
        this.outputLines = new ArrayList<>();
    }
    
    @Override
    protected void init() {
        int x = 10;
        int y = 10;
        
        // Input field
        inputField = new TextFieldWidget(
            textRenderer,
            x,
            y,
            PANEL_WIDTH - 100,
            20,
            Text.literal("Command Input")
        );
        inputField.setMaxLength(10000);
        addDrawableChild(inputField);
        
        // Execute button
        executeButton = ButtonWidget.builder(
            Text.literal("Execute"),
            btn -> executeScript()
        )
        .dimensions(x + PANEL_WIDTH - 85, y, 75, 20)
        .build();
        addDrawableChild(executeButton);
        
        // Stop button
        stopButton = ButtonWidget.builder(
            Text.literal("Stop"),
            btn -> stopScript()
        )
        .dimensions(x + PANEL_WIDTH - 85, y + 25, 75, 20)
        .build();
        addDrawableChild(stopButton);
        
        // Clear button
        clearButton = ButtonWidget.builder(
            Text.literal("Clear"),
            btn -> clearOutput()
        )
        .dimensions(x + PANEL_WIDTH - 165, y + 25, 75, 20)
        .build();
        addDrawableChild(clearButton);
        
        setInitialFocus(inputField);
    }
    
    private void executeScript() {
        String script = inputField.getText();
        if (!script.isEmpty()) {
            commandManager.executeScript(script);
            inputField.setText("");
        }
    }
    
    private void stopScript() {
        commandManager.stopExecution();
    }
    
    private void clearOutput() {
        outputLines.clear();
        scrollOffset = 0;
    }
    
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Render background panel
        int x = 10;
        int y = 10;
        
        // Dark semi-transparent background
        context.fill(x - 5, y - 5, x + PANEL_WIDTH + 5, y + PANEL_HEIGHT + 50, 0xD0000000);
        
        // Title
        context.drawText(textRenderer, "Script Console", x + 5, y - 15, 0xFFFFFF, true);
        
        // Output area label
        context.drawText(textRenderer, "Output Log:", x + 5, y + 55, 0xAAAAAA, true);
        
        // Render output log
        renderOutputLog(context, x, y);
        
        // Render queue status
        String status = commandManager.isExecuting() 
            ? "Status: Running (Queue: " + commandManager.getQueueSize() + ")" 
            : "Status: Idle";
        context.drawText(textRenderer, status, x + 5, y + 35, 0x00FF00, true);
        
        super.render(context, mouseX, mouseY, delta);
    }
    
    private void renderOutputLog(DrawContext context, int x, int y) {
        // Update output lines from command manager
        outputLines = commandManager.getOutputLog();
        
        int logX = x + 5;
        int logY = y + 65;
        int logWidth = PANEL_WIDTH - 10;
        int logHeight = PANEL_HEIGHT - 20;
        
        // Clip rendering to output area
        context.enableScissor(logX, logY, logX + logWidth, logY + logHeight);
        
        // Fill output background
        context.fill(logX - 2, logY - 2, logX + logWidth + 2, logY + logHeight + 2, 0xFF1A1A1A);
        
        // Render visible lines
        int lineHeight = 10;
        int maxVisibleLines = logHeight / lineHeight;
        
        for (int i = 0; i < Math.min(outputLines.size(), maxVisibleLines); i++) {
            int lineIndex = Math.max(0, outputLines.size() - maxVisibleLines - scrollOffset) + i;
            if (lineIndex >= 0 && lineIndex < outputLines.size()) {
                String line = outputLines.get(lineIndex);
                int color = line.contains("Error") || line.contains("Invalid") ? 0xFF5555 : 
                           line.contains("completed") ? 0x55FF55 : 0xFFFFFF;
                context.drawText(textRenderer, line, logX, logY + i * lineHeight, color, false);
            }
        }
        
        context.disableScissor();
        
        // Scroll bar indicator
        if (outputLines.size() > maxVisibleLines) {
            int scrollbarHeight = Math.max(20, (maxVisibleLines * logHeight) / outputLines.size());
            int scrollbarY = logY + (scrollOffset * (logHeight - scrollbarHeight)) / Math.max(1, outputLines.size() - maxVisibleLines);
            context.fill(logX + logWidth, scrollbarY, logX + logWidth + 5, scrollbarY + scrollbarHeight, 0xFF888888);
        }
    }
    
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        
        // Handle scroll wheel for output log
        if (keyCode == GLFW.GLFW_KEY_UP) {
            scrollOffset = Math.max(0, scrollOffset - 5);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_DOWN) {
            scrollOffset = Math.min(outputLines.size(), scrollOffset + 5);
            return true;
        }
        
        // Ctrl+Enter to execute
        if (keyCode == GLFW.GLFW_KEY_ENTER && (modifiers & 0x0002) != 0) {
            executeScript();
            return true;
        }
        
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (verticalAmount > 0) {
            scrollOffset = Math.max(0, scrollOffset - 3);
        } else if (verticalAmount < 0) {
            scrollOffset = Math.min(outputLines.size(), scrollOffset + 3);
        }
        return true;
    }
    
    @Override
    public boolean shouldPause() {
        return false;
    }
}
