package de.keycommand;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class KeyCommandClient implements ClientModInitializer {
    public static final String MOD_ID = "keycommand";

    private final KeyMapping[] keys = new KeyMapping[CommandConfig.SLOTS];
    private KeyMapping editorKey;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main"));

        for (int i = 0; i < CommandConfig.SLOTS; i++) {
            keys[i] = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                    "key." + MOD_ID + ".slot" + (i + 1),
                    InputConstants.Type.KEYSYM, -1, category)); // -1 = unbelegt
        }
        editorKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key." + MOD_ID + ".editor",
                InputConstants.Type.KEYSYM, InputConstants.KEY_K, category));

        CommandConfig.writeDefaultsIfMissing();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (editorKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new CommandEditorScreen(null, keys));
                }
            }
            for (int i = 0; i < CommandConfig.SLOTS; i++) {
                while (keys[i].consumeClick()) {
                    run(client, i + 1);
                }
            }
        });
    }

    private void run(Minecraft client, int slot) {
        if (client.player == null) return;
        for (String line : CommandConfig.get(slot)) {
            String text = line.strip();
            if (text.isEmpty()) continue;
            if (text.startsWith("/")) {
                client.player.connection.sendCommand(text.substring(1));
            } else {
                client.player.connection.sendChat(text);
            }
        }
    }
}
