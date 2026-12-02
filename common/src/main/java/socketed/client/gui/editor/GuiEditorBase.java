package socketed.client.gui.editor;

import net.minecraft.SharedConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;

/**
 * Shared theme, widgets and input handling for the editor screens
 * Widgets are drawn manually rather than using vanilla buttons, as they need to scroll and clip inside of panes
 */
public abstract class GuiEditorBase extends Screen {
    protected static final int COLOR_PANEL = 0xF01A1E24;
    protected static final int COLOR_PANE = 0xFF0F1216;
    protected static final int COLOR_BORDER = 0xFF3A4450;
    protected static final int COLOR_BUTTON = 0xFF2A323C;
    protected static final int COLOR_BUTTON_HOVER = 0xFF3C4856;
    protected static final int COLOR_ACCENT = 0xFF3789C6;
    protected static final int COLOR_TEXT = 0xFFE6E6E6;
    protected static final int COLOR_TEXT_DIM = 0xFF96A0AC;
    protected static final int COLOR_TEXT_DISABLED = 0xFF5C6670;
    protected static final int COLOR_INVALID = 0xFFFF5555;
    protected static final int COLOR_SUCCESS = 0xFF55FF55;
    protected static final int COLOR_EFFECT = 0xFFFFC857;
    protected static final int COLOR_ACTIVATOR = 0xFF5FD7E8;
    protected static final int COLOR_TARGET = 0xFF8FE36B;
    protected static final int COLOR_CONDITION = 0xFFE98CF0;
    protected static final int COLOR_FILTER = 0xFFA6B1FF;

    static final int KEY_ESCAPE = GLFW.GLFW_KEY_ESCAPE;
    static final int KEY_TAB = GLFW.GLFW_KEY_TAB;
    static final int KEY_ENTER = GLFW.GLFW_KEY_ENTER;
    static final int KEY_NUMPAD_ENTER = GLFW.GLFW_KEY_KP_ENTER;
    static final int KEY_BACKSPACE = GLFW.GLFW_KEY_BACKSPACE;

    @Nullable
    private EditorDropdown dropdown = null;

    @Nullable
    GuiGraphics graphics = null;
    int mouseX = 0;
    int mouseY = 0;

    protected GuiEditorBase() {
        super(Component.translatable("socketed.editor.title"));
    }

    protected class FlatButton {
        public int x;
        public int y;
        public int width;
        public int height;
        public String label;
        public final Runnable action;
        public boolean enabled = true;
        public boolean selected = false;
        public int textColor = COLOR_TEXT;

        public FlatButton(int x, int y, int width, int height, String label, Runnable action) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.label = label;
            this.action = action;
        }

        public boolean isInside(int mouseX, int mouseY) {
            return mouseX >= this.x && mouseX < this.x + this.width && mouseY >= this.y && mouseY < this.y + this.height;
        }

        public boolean click(int mouseX, int mouseY) {
            if(!this.enabled || !this.isInside(mouseX, mouseY)) return false;
            playClickSound();
            this.action.run();
            return true;
        }

        public void draw(int mouseX, int mouseY, boolean canHover) {
            boolean hovered = canHover && !isDropdownOpen() && this.enabled && this.isInside(mouseX, mouseY);
            fill(this.x, this.y, this.x + this.width, this.y + this.height, this.selected ? COLOR_ACCENT : COLOR_BORDER);
            fill(this.x + 1, this.y + 1, this.x + this.width - 1, this.y + this.height - 1, hovered ? COLOR_BUTTON_HOVER : COLOR_BUTTON);
            String text = trimText(this.label, this.width - 6);
            int color = !this.enabled ? COLOR_TEXT_DISABLED : this.textColor;
            drawText(text, this.x + (this.width - textWidth(text)) / 2, this.y + (this.height - 8) / 2, color);
        }
    }

    //
    // Version specific drawing and utilities, the editor screens only use these
    //

    protected void fill(int left, int top, int right, int bottom, int color) {
        if(this.graphics != null) this.graphics.fill(left, top, right, bottom, color);
    }

    protected void drawText(String text, int x, int y, int color) {
        if(this.graphics != null) this.graphics.drawString(this.font, text, x, y, color, false);
    }

    protected int textWidth(String text) {
        return this.font.width(text);
    }

    protected String trimText(String text, int width) {
        return this.font.plainSubstrByWidth(text, Math.max(0, width));
    }

    protected EditorTextField createTextField(int x, int y, int width, int height) {
        return new EditorTextField(this, this.font, x, y, width, height);
    }

    /**
     * @param screen the screen to open, or null to close the editor
     */
    protected void displayScreen(@Nullable GuiEditorBase screen) {
        if(this.minecraft != null) this.minecraft.setScreen(screen);
    }

    protected static String translate(String key, Object... args) {
        return I18n.get(key, args);
    }

    protected static boolean isAllowedCharacter(char character) {
        return SharedConstants.isAllowedChatCharacter(character);
    }

    protected static int clamp(int value, int min, int max) {
        return value < min ? min : Math.min(value, max);
    }

    protected void playClickSound() {
        if(this.minecraft != null) this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    protected boolean isDropdownOpen() {
        return this.dropdown != null;
    }

    protected void closeDropdown() {
        this.dropdown = null;
    }

    protected void openDropdown(int x, int y, int width, int height, List<String> options, String current, ToIntFunction<String> optionColor, Consumer<String> onSelect) {
        this.dropdown = new EditorDropdown(this, x, y, width, height, this.width, this.height, options, current, optionColor, onSelect);
    }

    protected void beginClip(int x, int y, int width, int height) {
        if(this.graphics != null) this.graphics.enableScissor(x, y, x + Math.max(0, width), y + Math.max(0, height));
    }

    protected void endClip() {
        if(this.graphics != null) this.graphics.disableScissor();
    }

    protected void drawPane(int left, int top, int right, int bottom) {
        this.fill(left - 1, top - 1, right + 1, bottom + 1, COLOR_BORDER);
        this.fill(left, top, right, bottom, COLOR_PANE);
    }

    protected abstract void drawContent(int mouseX, int mouseY);

    protected abstract void onMouseClick(int mouseX, int mouseY, int mouseButton);

    /**
     * @param typedChar the typed character, or 0 for key presses
     * @param keyCode the pressed key, or 0 for typed characters
     */
    protected abstract void onKey(char typedChar, int keyCode);

    protected abstract void onWheel(int mouseX, int mouseY, int direction);

    /**
     * Called when the screen is initialized or resized
     */
    public void initGui() {
        this.closeDropdown();
    }

    /**
     * Called every client tick while the screen is open
     */
    public void updateScreen() {
    }

    @Override
    protected final void init() {
        this.initGui();
    }

    @Override
    public final void tick() {
        this.updateScreen();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.graphics = graphics;
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        this.renderBackground(graphics);
        this.drawContent(mouseX, mouseY);
        if(this.dropdown != null) {
            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 200);
            this.dropdown.draw(mouseX, mouseY);
            graphics.pose().popPose();
        }
        this.graphics = null;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if(delta == 0) return false;
        int direction = delta > 0 ? -1 : 1;
        if(this.dropdown != null) this.dropdown.scroll(direction);
        else this.onWheel((int)mouseX, (int)mouseY, direction);
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
        if(this.dropdown != null) {
            EditorDropdown open = this.dropdown;
            this.closeDropdown();
            if(open.click((int)mouseX, (int)mouseY)) this.playClickSound();
            return true;
        }
        this.onMouseClick((int)mouseX, (int)mouseY, mouseButton);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if(this.dropdown != null) {
            if(keyCode == KEY_ESCAPE || this.dropdown.key((char)0, keyCode)) this.closeDropdown();
            return true;
        }
        this.onKey((char)0, keyCode);
        return true;
    }

    @Override
    public boolean charTyped(char typedChar, int modifiers) {
        if(this.dropdown != null) {
            if(this.dropdown.key(typedChar, 0)) this.closeDropdown();
            return true;
        }
        this.onKey(typedChar, 0);
        return true;
    }
}