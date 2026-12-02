package socketed.client.gui.editor;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

public class EditorTextField {

    private final GuiEditorBase owner;
    private final EditBox field;

    EditorTextField(GuiEditorBase owner, Font font, int x, int y, int width, int height) {
        this.owner = owner;
        this.field = new EditBox(font, x, y, width, height, Component.empty());
    }

    public int getX() {
        return this.field.getX();
    }

    public int getY() {
        return this.field.getY();
    }

    public void setY(int y) {
        this.field.setY(y);
    }

    public String getText() {
        return this.field.getValue();
    }

    public void setText(String text) {
        this.field.setValue(text);
    }

    public void setMaxLength(int length) {
        this.field.setMaxLength(length);
    }

    public void moveCursorToStart() {
        this.field.moveCursorToStart();
    }

    public void setTextColor(int color) {
        this.field.setTextColor(color);
    }

    public boolean isFocused() {
        return this.field.isFocused();
    }

    public void setFocused(boolean focused) {
        this.field.setFocused(focused);
    }

    public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
        return this.field.mouseClicked(mouseX, mouseY, mouseButton);
    }

    /**
     * @param typedChar the typed character, or 0 for key presses
     * @param keyCode the pressed key, or 0 for typed characters
     * @return true if the key changed or was handled by the field
     */
    public boolean keyTyped(char typedChar, int keyCode) {
        if(typedChar != 0) return this.field.charTyped(typedChar, 0);
        return this.field.keyPressed(keyCode, 0, 0);
    }

    public void tick() {
        this.field.tick();
    }

    public void draw() {
        if(this.owner.graphics != null) this.field.render(this.owner.graphics, this.owner.mouseX, this.owner.mouseY, 0.0F);
    }
}
