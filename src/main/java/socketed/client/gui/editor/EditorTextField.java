package socketed.client.gui.editor;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiTextField;

public class EditorTextField {

    private final GuiTextField field;

    EditorTextField(FontRenderer font, int x, int y, int width, int height) {
        this.field = new GuiTextField(0, font, x, y, width, height);
    }

    public int getX() {
        return this.field.x;
    }

    public int getY() {
        return this.field.y;
    }

    public void setY(int y) {
        this.field.y = y;
    }

    public String getText() {
        return this.field.getText();
    }

    public void setText(String text) {
        this.field.setText(text);
    }

    public void setMaxLength(int length) {
        this.field.setMaxStringLength(length);
    }

    public void moveCursorToStart() {
        this.field.setCursorPositionZero();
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
     * @return true if the key changed or was handled by the field
     */
    public boolean keyTyped(char typedChar, int keyCode) {
        return this.field.textboxKeyTyped(typedChar, keyCode);
    }

    public void tick() {
        this.field.updateCursorCounter();
    }

    public void draw() {
        this.field.drawTextBox();
    }
}
