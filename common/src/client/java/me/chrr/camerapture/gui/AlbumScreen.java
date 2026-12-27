package me.chrr.camerapture.gui;

import me.chrr.camerapture.Camerapture;
import me.chrr.camerapture.item.AlbumItem;
import me.chrr.camerapture.item.PictureItem;
import me.chrr.camerapture.picture.ClientPictureStore;
import me.chrr.camerapture.picture.RemotePicture;
import me.chrr.camerapture.util.PictureDrawingUtil;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.PageButton;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import net.minecraft.resources.Identifier;

public class AlbumScreen extends AbstractContainerScreen<AlbumMenu> {
    private static final Identifier TEXTURE = Camerapture.id("textures/gui/edit_album.png");

    private int activePage = 0;
    private Component pageText = Component.empty();

    private PageButton previousButton;
    private PageButton nextButton;

    public AlbumScreen(AlbumMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 280, 237);

        this.inventoryLabelX = 60;
        this.inventoryLabelY = this.imageHeight - 94;

        this.titleLabelX = 19;
        this.titleLabelY = 15;
    }

    @Override
    protected void init() {
        super.init();

        previousButton = addRenderableWidget(new PageButton(leftPos + 22, topPos + 121, false, button -> this.changePage(-1), true));
        nextButton = addRenderableWidget(new PageButton(leftPos + 234, topPos + 121, true, button -> this.changePage(1), true));
        updatePage();
    }

    private void changePage(int delta) {
        this.activePage = Math.min(Math.max(this.activePage + delta, 0), AlbumItem.PAGES);
        updatePage();
    }

    private void updatePage() {
        for (int i = 0; i < AlbumItem.SLOTS; i++) {
            int page = i / AlbumItem.ITEMS_PER_PAGE;
            ((PictureSlot) this.menu.slots.get(i)).setEnabled(page == this.activePage);
        }

        this.pageText = Component.translatable("book.pageIndicator", this.activePage + 1, AlbumItem.PAGES);
        this.previousButton.setVisible(this.activePage != 0);
        this.nextButton.setVisible(this.activePage != AlbumItem.PAGES - 1);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, 512, 512);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {
        // We're overriding this method to make the inventory title black.
        graphics.text(this.font, this.title, this.titleLabelX, this.titleLabelY, CommonColors.BLACK, false);
        graphics.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, CommonColors.DARK_GRAY, false);

        // Draw the page number text
        int textWidth = this.font.width(this.pageText);
        int pageX = this.imageWidth - this.titleLabelX - textWidth;
        graphics.text(this.font, this.pageText, pageX, this.titleLabelY, CommonColors.BLACK, false);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY) {
        int xOffset = mouseY - this.topPos > 148 ? 52 : 0;
        return mouseX < this.leftPos + xOffset
                || mouseY < this.topPos
                || mouseX >= this.leftPos + this.imageWidth - xOffset
                || mouseY >= this.topPos + this.imageHeight;
    }

    @Override
    protected void extractSlots(GuiGraphicsExtractor graphics) {
        // The default slot rendering draws the picture item itself; we draw the
        // actual remote picture (or the empty-slot background) on top of it.
        super.extractSlots(graphics);

        for (Slot slot : this.menu.slots) {
            if (slot instanceof PictureSlot pictureSlot && pictureSlot.isActive()) {
                if (pictureSlot.hasItem()) {
                    PictureItem.PictureData pictureData = PictureItem.getPictureData(slot.getItem());
                    if (pictureData != null) {
                        RemotePicture picture = ClientPictureStore.getInstance().ensureRemotePicture(pictureData.id());
                        PictureDrawingUtil.drawPicture(graphics, font, picture,
                                slot.x + this.leftPos, slot.y + this.topPos, pictureSlot.getWidth(), pictureSlot.getHeight());
                    }
                } else {
                    graphics.blit(GuiPipeline.TEXTURED, TEXTURE, slot.x + this.leftPos - 1, slot.y + this.topPos - 1, 280, 0, pictureSlot.getWidth() + 2, pictureSlot.getHeight() + 2, 512, 512);
                }
            }
        }
    }
}