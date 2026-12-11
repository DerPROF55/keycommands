package de.keycommand;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class CommandEditorScreen extends Screen {
    private final Screen parent;
    private final KeyMapping[] keys;
    private final EditBox[] boxes = new EditBox[CommandConfig.SLOTS];

    public CommandEditorScreen(Screen parent, KeyMapping[] keys) {
        super(Component.translatable("screen.keycommand.title"));
        this.parent = parent;
        this.keys = keys;
    }

    @Override
    protected void init() {
        int w = 320;
        int left = this.width / 2 - w / 2;

        addRenderableWidget(new StringWidget(left, 12, w, 9, this.title, this.font).alignCenter());
        addRenderableWidget(new StringWidget(left, 26, w, 9,
                Component.translatable("screen.keycommand.hint"), this.font).alignCenter());

        int y = 46;
        for (int i = 0; i < CommandConfig.SLOTS; i++) {
            Component label = Component.literal((i + 1) + " [")
                    .append(keys[i].getTranslatedKeyMessage())
                    .append("]");
            addRenderableWidget(new StringWidget(left, y + 6, 70, 9, label, this.font));

            EditBox box = new EditBox(this.font, left + 75, y, w - 75, 20, Component.literal("Slot " + (i + 1)));
            box.setMaxLength(512);
            box.setValue(CommandConfig.getAsLine(i + 1));
            boxes[i] = box;
            addRenderableWidget(box);
            y += 26;
        }

        y += 6;
        addRenderableWidget(Button.builder(Component.translatable("screen.keycommand.keys"),
                b -> this.minecraft.setScreen(new KeyBindsScreen(this, this.minecraft.options)))
                .bounds(left, y, w, 20).build());
        y += 24;
        addRenderableWidget(Button.builder(Component.translatable("screen.keycommand.save"), b -> {
            List<String> lines = new ArrayList<>();
            for (EditBox box : boxes) lines.add(box.getValue());
            CommandConfig.saveLines(lines);
            onClose();
        }).bounds(left, y, w / 2 - 2, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.keycommand.cancel"), b -> onClose())
                .bounds(left + w / 2 + 2, y, w / 2 - 2, 20).build());
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }
}
