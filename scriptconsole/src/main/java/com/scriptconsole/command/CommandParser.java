package com.scriptconsole.command;

import com.scriptconsole.model.Command;
import java.util.ArrayList;
import java.util.List;

public class CommandParser {
    
    public static List<Command> parse(String input) {
        List<Command> commands = new ArrayList<>();
        
        if (input == null || input.trim().isEmpty()) {
            return commands;
        }
        
        String[] lines = input.split("\n");
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            
            Command cmd = parseLine(line);
            if (cmd != null) {
                commands.add(cmd);
            }
        }
        
        return commands;
    }
    
    private static Command parseLine(String line) {
        String[] parts = line.split("\\s+");
        if (parts.length == 0) {
            return null;
        }
        
        String type = parts[0].toLowerCase();
        String[] args = new String[parts.length - 1];
        System.arraycopy(parts, 1, args, 0, args.length);
        
        switch (type) {
            case "look":
                if (args.length >= 2) {
                    return new Command("look", args[0], args[1]);
                }
                break;
            case "move":
                if (args.length >= 2) {
                    return new Command("move", args[0], args[1]);
                }
                break;
            case "goto":
                if (args.length >= 3) {
                    return new Command("goto", args[0], args[1], args[2]);
                }
                break;
            case "break":
                return new Command("break");
            case "place":
                if (args.length >= 1) {
                    return new Command("place", args[0]);
                }
                break;
            case "wait":
                if (args.length >= 1) {
                    Command waitCmd = new Command("wait", args[0]);
                    try {
                        int ticks = Integer.parseInt(args[0]);
                        waitCmd.setWaitTicks(ticks);
                    } catch (NumberFormatException e) {
                        // Invalid wait value
                    }
                    return waitCmd;
                }
                break;
        }
        
        return null;
    }
}
