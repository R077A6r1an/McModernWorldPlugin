package org.r077a6r1an.modernWorld.util;

import org.bukkit.plugin.java.JavaPlugin;

public class Logger {
    private final JavaPlugin plugin;
    private LogLevel lvl;

    public void setLogLevel(LogLevel lvl) {
        this.lvl = lvl;
    }

    public Logger(JavaPlugin plugin, LogLevel lvl) {
        this.plugin = plugin;
        this.lvl = lvl;
    }

    public void debug(String s) {
        LogLevel.DEBUG.print(this.plugin, this.lvl, s);
    }

    public boolean debug_if(String s, boolean condition) {
        if(condition) {
            this.debug(s);
        }

        return condition;
    }

    public void info(String s) {
        LogLevel.INFO.print(this.plugin, this.lvl, s);
    }

    public void err(String s) {
        LogLevel.ERR.print(this.plugin, this.lvl, s);
    }

    public enum LogLevel {
        INFO,
        DEBUG,
        ERR;

        public String toString() {
            return switch(this) {
               case INFO -> "[INFO]";
               case DEBUG -> "[DEBUG]";
               case ERR -> "[ERR]";
            };
        }

        void print(JavaPlugin plugin, LogLevel lvl, String s) {
            switch(lvl) {
                case DEBUG: {
                    print(plugin, s);
                    break;
                }
                case INFO: {
                    if(this == DEBUG) return;
                    print(plugin, s);
                    break;
                }
                case ERR: {
                    if(this == ERR) print(plugin, s);
                }
            }
        }

        private void print(JavaPlugin plugin, String s) {
            String res = this.toString() + " " + s;
            plugin.getLogger().info(res);
        }
    }
}
