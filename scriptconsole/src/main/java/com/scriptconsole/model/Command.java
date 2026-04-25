package com.scriptconsole.model;

public class Command {
    private final String type;
    private final String[] args;
    private int waitTicks = 0;
    private boolean executed = false;

    public Command(String type, String... args) {
        this.type = type;
        this.args = args;
    }

    public String getType() {
        return type;
    }

    public String[] getArgs() {
        return args;
    }

    public int getWaitTicks() {
        return waitTicks;
    }

    public void setWaitTicks(int waitTicks) {
        this.waitTicks = waitTicks;
    }

    public boolean isExecuted() {
        return executed;
    }

    public void setExecuted(boolean executed) {
        this.executed = executed;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(type);
        for (String arg : args) {
            sb.append(" ").append(arg);
        }
        return sb.toString();
    }
}
