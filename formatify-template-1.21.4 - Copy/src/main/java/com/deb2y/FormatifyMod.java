package com.deb2y;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

public class FormatifyMod implements ClientModInitializer {
    private static String currentFormat = "";
    private static boolean isRandom = false;
    private static final String[] colors = {"&0", "&1", "&2", "&3", "&4", "&5", "&6", "&7", "&8", "&9", "&a", "&b", "&c", "&d", "&e", "&f"};
    private static final String[] styles = {"", "&l", "&m", "&n", "&o"};
    private static final Random random = new Random();
    private static Path configPath;

    @Override
    public void onInitializeClient() {
        configPath = FabricLoader.getInstance().getConfigDir().resolve("formatify.txt");
        loadConfig();

        ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
            if (message.startsWith(".text")) {
                handleCommand(message.trim());
                return false;
            }
            return true;
        });

        ClientSendMessageEvents.MODIFY_CHAT.register(message -> {
            if (message.startsWith("/") || message.startsWith(".")) {
                return message;
            }

            if (!isRandom && currentFormat.isEmpty()) {
                return message;
            }

            String format = isRandom ? generateRandomFormat() : currentFormat;

            if (message.startsWith("!")) {
                return "!" + format + message.substring(1);
            } else {
                return format + message;
            }
        });
    }

    private void handleCommand(String message) {
        String lowerMessage = message.toLowerCase();

        if (lowerMessage.equals(".text")) {
            sendMessage("Commands instruction:");
            sendMessage(".text <format> - Set formatting (e.g. .text &c&l)");
            sendMessage(".text random - Set random color and style");
            sendMessage(".text reset - Disable formatting");
        } else if (lowerMessage.startsWith(".text ")) {
            String arg = message.substring(6).trim();

            if (arg.isEmpty()) {
                sendMessage("Please specify an argument. Example: .text &c");
            } else if (arg.equalsIgnoreCase("reset")) {
                currentFormat = "";
                isRandom = false;
                saveConfig();
                sendMessage("Text formatting has been reset.");
            } else if (arg.equalsIgnoreCase("random")) {
                isRandom = true;
                currentFormat = "";
                saveConfig();
                sendMessage("Set to random color and style for each message.");
            } else {
                if (!arg.matches("^(&[0-9a-fA-Fk-oK-OrR])+$")) {
                    sendMessage("Invalid format! Use only '&' and valid codes (e.g. &c, &l).");
                } else {
                    isRandom = false;
                    currentFormat = arg.toLowerCase();
                    saveConfig();
                    sendMessage("Formatting set to: " + currentFormat.replace("&", "§") + "Example");
                }
            }
        } else {
            sendMessage("Unknown command. Type .text for instructions.");
        }
    }

    private static void loadConfig() {
        if (Files.exists(configPath)) {
            try {
                String content = Files.readString(configPath).trim();
                if (content.equals("random")) {
                    isRandom = true;
                    currentFormat = "";
                } else {
                    isRandom = false;
                    currentFormat = content;
                }
            } catch (IOException ignored) {
            }
        }
    }

    private static void saveConfig() {
        try {
            String content = isRandom ? "random" : currentFormat;
            Files.writeString(configPath, content);
        } catch (IOException ignored) {
        }
    }

    private static String generateRandomFormat() {
        String color = colors[random.nextInt(colors.length)];
        String style = styles[random.nextInt(styles.length)];
        return color + style;
    }

    public static void sendMessage(String text) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.sendMessage(Text.literal("§8[§bFormatify§8] §f" + text), false);
        }
    }
}