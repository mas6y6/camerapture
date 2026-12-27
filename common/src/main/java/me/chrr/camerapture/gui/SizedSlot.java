package me.chrr.camerapture.gui;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;

public class SizedSlot extends Slot {
    private final int width;
    private final int height;

    public SizedSlot(Container inventory, int index, int x, int y, int width, int height, Section section) {
        super(inventory, index, x, y, section);
        this.width = width;
        this.height = height;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}