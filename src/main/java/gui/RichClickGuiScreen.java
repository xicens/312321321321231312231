package gui;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import core.ClientMain;
import core.FriendManager;
import core.LocalConfigStore;
import enums.Category;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import module.CustomThemeModule;
import module.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;
import setting.ActionKeySetting;
import setting.BooleanSetting;
import setting.ColorSetting;
import setting.GroupSetting;
import setting.KeyBindSetting;
import setting.ListSetting;
import setting.RangeSetting;
import setting.Setting;
import setting.SliderSetting;
import setting.TextSetting;

public class RichClickGuiScreen extends Screen {
    private static int BG = 0xF00F0F14;
    private static int BG_SOFT = 0xEC151820;
    private static int BG_HOVER = 0xF01E2531;
    private static int ACCENT = 0xFF7C8DFF;
    private static int TEXT_COLOR = 0xFFFFFFFF;
    private static int MUTED = 0xFFA0A0A0;
    private static final int BAD = 0xFFFF6D7A;
    private static final float DESIGN_WIDTH = 960f;
    private static final float COL_W = 115f;
    private static final float HEADER_H = 24f;
    private static final float ROW_H = 20f;
    private static final float GAP = 10f;
    private static final float RADIUS = 10f;
    private static final float SIDE_NAV_X = 10f;
    private static final float SIDE_NAV_Y = 24f;
    private static final float SIDE_NAV_W = 64f;
    private static final float SIDE_NAV_ROW_H = 14f;
    private static final Identifier ICON_COMBAT = Identifier.of("rockstar", "icons/category/combat.png");
    private static final Identifier ICON_MOVEMENT = Identifier.of("rockstar", "icons/category/movement.png");
    private static final Identifier ICON_PLAYER = Identifier.of("rockstar", "icons/category/player.png");
    private static final Identifier ICON_VISUALS = Identifier.of("rockstar", "icons/category/visuals.png");
    private static final Identifier ICON_OTHER = Identifier.of("rockstar", "icons/category/other.png");

    private static Page lastPage = Page.MODULES;
    private static String lastExpandedModuleName;
    private static final Map<Category, Vec2> COLUMN_POSITIONS = new HashMap<>();

    private final Map<Module, Rect> moduleRects = new HashMap<>();
    private final Map<Category, Rect> headerRects = new HashMap<>();
    private final Map<Module, Float> hoverAnim = new HashMap<>();
    private final Map<Module, Float> enabledAnim = new HashMap<>();
    private final List<SettingHit> settingHits = new ArrayList<>();
    private final List<TabHit> tabHits = new ArrayList<>();
    private final List<ButtonHit> buttons = new ArrayList<>();
    private final List<ListOptionHit> listOptionHits = new ArrayList<>();
    private Page page = lastPage;
    private Module expandedModule;
    private Setting focusedTextSetting;
    private boolean searchFocused;
    private boolean configNameFocused;
    private boolean friendNameFocused;
    private String searchText = "";
    private String configName = "";
    private String friendName = "";
    private String status = "";
    private double scroll;
    private SliderSetting draggingSlider;
    private RangeDrag draggingRange;
    private ListSetting openListSetting;
    private Module bindingModule;
    private Setting bindingSetting;
    private ButtonAction pendingSelfDestruct;
    private Category draggingCategory;
    private float dragOffsetX;
    private float dragOffsetY;

    public RichClickGuiScreen() {
        super(Text.of("ClickGui"));
    }

    protected RichClickGuiScreen(Text title) {
        super(title);
    }

    @Override
    protected void init() {
        COLUMN_POSITIONS.clear();
        this.scroll = 0d;
        if (this.expandedModule == null && lastExpandedModuleName != null) {
            for (Module module : modules()) {
                if (lastExpandedModuleName.equals(module.getName())) {
                    this.expandedModule = module;
                    break;
                }
            }
        }
        seedColumnPositions();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.moduleRects.clear();
        this.headerRects.clear();
        this.settingHits.clear();
        this.tabHits.clear();
        this.buttons.clear();
        this.listOptionHits.clear();
        refreshThemeColors();

        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();
        GuiDdntRender.begin(context);
        renderBackdrop(matrix);
        renderSearch(matrix);
        switch (this.page) {
            case MODULES -> renderModules(matrix, mouseX, mouseY);
            case CONFIGS -> renderConfigs(matrix, mouseX, mouseY);
            case FRIENDS -> renderFriends(matrix, mouseX, mouseY);
            case THEMES -> renderThemes(matrix);
            case SELFDESTRUCT -> renderSelfDestruct(matrix);
        }
        renderTabs(matrix);
        renderListPopup(matrix);
        renderBindingOverlay(matrix);
        GuiDdntRender.end();
    }

    private void refreshThemeColors() {
        CustomThemeModule theme = ClientMain.getInstance().getModuleManager().getModule(CustomThemeModule.class);
        if (theme == null) {
            BG = 0xF00F0F14;
            BG_SOFT = 0xEC151820;
            BG_HOVER = 0xF01E2531;
            ACCENT = 0xFF7C8DFF;
            TEXT_COLOR = 0xFFFFFFFF;
            MUTED = 0xFFA0A0A0;
            return;
        }
        ACCENT = theme.h().getRGBA();
        TEXT_COLOR = 0xFFFFFFFF;
        MUTED = 0xFFA0A0A0;
        BG = withAlpha(mix(theme.k().getRGBA(), 0xFF0F0F14, 0.42F), 240);
        BG_SOFT = withAlpha(mix(theme.j().getRGBA(), 0xFF151820, 0.36F), 236);
        BG_HOVER = withAlpha(mix(theme.j().getRGBA(), theme.h().getRGBA(), 0.14F), 240);
    }

    private float uiScale() {
        float byWidth = this.width / DESIGN_WIDTH;
        return Math.max(0.82F, Math.min(1.18F, byWidth));
    }

    private void renderBackdrop(Matrix4f matrix) {
        // Reference layout has no full-screen dark overlay.
    }

    private void renderSearch(Matrix4f matrix) {
        float s = uiScale();
        Rect search = searchRect();
        drawGlass(matrix, search, 11f * s);
        String shown = this.searchText.isEmpty() && !this.searchFocused ? "Search" : this.searchText;
        GuiDdntRender.drawText(matrix, shorten(shown, 20), search.x + 8f * s, search.y + 6f * s, 8f * s, this.searchText.isEmpty() ? MUTED : TEXT_COLOR);
    }

    private void renderTabs(Matrix4f matrix) {
        float s = uiScale();
        Page[] pages = Page.values();
        float x = SIDE_NAV_X * s;
        float y = SIDE_NAV_Y * s;
        float rowH = SIDE_NAV_ROW_H * s;
        float panelH = pages.length * rowH + 8f * s;
            drawGlass(matrix, new Rect(x, y - 4f * s, SIDE_NAV_W * s, panelH), RADIUS * s);
        for (Page page : pages) {
            Rect tab = new Rect(x + 3f * s, y, (SIDE_NAV_W - 6f) * s, 11f * s);
            drawRound(matrix, tab, page == this.page ? mix(BG_HOVER, ACCENT, 0.08F) : 0xB80B0D12, 4.0F * s);
            if (page == this.page) {
                drawRound(matrix, new Rect(tab.x + 3f * s, tab.y + 2f * s, 2f * s, tab.h - 4f * s), ACCENT, 1.0F * s);
            }
            GuiDdntRender.drawText(matrix, page.label, tab.x + 10f * s, tab.y + 2f * s, 6f * s, page == this.page ? TEXT_COLOR : MUTED);
            this.tabHits.add(new TabHit(page, tab));
            y += rowH;
        }
    }

    private void renderModules(Matrix4f matrix, int mouseX, int mouseY) {
        float s = uiScale();
        seedColumnPositions();
        for (Category category : visibleCategories()) {
            Vec2 pos = COLUMN_POSITIONS.get(category);
            float x = pos.x;
            float y = pos.y - (float)this.scroll;
            List<Module> visible = new ArrayList<>();
            float headerH = HEADER_H * s;
            float rowBase = ROW_H * s;
            float contentHeight = headerH + 9f * s;
            for (Module module : modulesFor(category)) {
                if (!matchesSearch(module)) continue;
                visible.add(module);
                contentHeight += moduleHeight(module) + 7f * s;
            }
            float colW = COL_W * s;
            Rect column = new Rect(x, y, colW, Math.max(headerH + 28f * s, contentHeight + 8f * s));
            drawPremiumColumn(matrix, column);

            GuiDdntRender.drawTexture(matrix, categoryIconTexture(category), x + 7f * s, y + 7f * s, 10f * s, 10f * s, withAlpha(ACCENT, 245));
            GuiDdntRender.drawText(matrix, category.getLocalizedName(), x + 22f * s, y + 7f * s, 9.0f * s, TEXT_COLOR);
            drawRectRaw(matrix, new Rect(x + 12f * s, y + headerH, colW - 24f * s, Math.max(1f, s)), 0x10FFFFFF);
            this.headerRects.put(category, new Rect(x, y, colW, headerH));
            y += headerH + 9f * s;
            for (Module module : visible) {
                float rowH = moduleHeight(module);
                Rect row = new Rect(x, y, colW, rowH);
                boolean hover = row.contains(mouseX, mouseY);
                float hoverT = animate(this.hoverAnim, module, hover ? 1.0F : 0.0F, 0.22F);
                float enabledT = animate(this.enabledAnim, module, module.isEnabled() ? 1.0F : 0.0F, 0.18F);
                renderModuleSlot(matrix, module, x + 13f * s, y, colW - 26f * s, hoverT, enabledT);
                String bind = module.getKeyBindSetting() == null ? "" : module.getKeyBindSetting().getFullKeyName();
                if (bind != null && !"None".equals(bind)) {
                    GuiDdntRender.drawText(matrix, shorten(bind, 6), x + colW - 68f * s, y + 7f * s, 11.0f * s, ACCENT);
                }
                if (module == this.expandedModule) {
                    Rect settingsClip = new Rect(x + 13f * s, y + rowBase + 6f * s, colW - 26f * s, rowH - rowBase - 6f * s);
                    drawRound(matrix, settingsClip, withAlpha(BG_SOFT, 205), 10.0F * s);
                    GuiDdntRender.enableScissor(settingsClip.x + 1f, settingsClip.y + 1f, settingsClip.w - 2f, settingsClip.h - 2f);
                    renderSettings(matrix, module, x + 18f * s, y + rowBase + 8f * s, colW - 36f * s);
                    GuiDdntRender.disableScissor();
                }
                this.moduleRects.put(module, row);
                y += rowH + 7f * s;
            }
        }
    }

    private void renderModuleSlot(Matrix4f matrix, Module module, float x, float y, float w, float hoverT, float enabledT) {
        float s = uiScale();
        int baseTop = mix(0xB40B0D12, 0xD91A2230, hoverT);
        int baseBottom = mix(0xC006070B, 0xE00F141D, hoverT);
        int onTop = withAlpha(mix(baseTop, ACCENT, 0.20F), Math.round(188 + enabledT * 42));
        int onBottom = withAlpha(mix(baseBottom, ACCENT, 0.10F), Math.round(196 + enabledT * 36));
        float rowH = ROW_H * s;
        GuiDdntRender.drawRoundRectGradient(matrix, x, y, w, rowH, 5.5F * s, onTop, onTop, onBottom, onBottom);
        if (enabledT > 0.01F) {
            int glow = withAlpha(ACCENT, Math.round(80 * enabledT));
            drawRound(matrix, new Rect(x + 4f * s, y + 5f * s, 3f * s, rowH - 10f * s), glow, 1.5F * s);
            drawRound(matrix, new Rect(x + 6f * s, y + 6f * s, 1.5f * s, rowH - 12f * s), withAlpha(ACCENT, Math.round(235 * enabledT)), 0.75F * s);
        }
        int text = mix(0xFFC7C7C7, TEXT_COLOR, Math.max(enabledT, hoverT * 0.7F));
        GuiDdntRender.drawText(matrix, shorten(module.getDisplayName(), 17), x + 9f * s, y + 6f * s, 7.0f * s, text);
        GuiDdntRender.drawText(matrix, "+", x + w - 13f * s, y + 6f * s, 7.0f * s, mix(MUTED, ACCENT, Math.max(enabledT, hoverT)));
    }

    private void renderSettings(Matrix4f matrix, Module module, float x, float y, float w) {
        for (Setting setting : module.getVisibleSettings()) y = renderSetting(matrix, setting, x, y, w, 0);
    }

    private float renderSetting(Matrix4f matrix, Setting setting, float x, float y, float w, int depth) {
        if (setting instanceof GroupSetting group) {
            GuiDdntRender.drawText(matrix, shorten(group.getDisplayName(), 24), x + depth * 8f, y + 5.5f, 8f, TEXT_COLOR);
            this.settingHits.add(new SettingHit(setting, HitType.GROUP, new Rect(x, y, w, 18f)));
            y += 19f;
            if (group.isExpanded()) for (Setting child : group.getVisibleSettings()) y = renderSetting(matrix, child, x, y, w, depth + 1);
            return y;
        }
        float left = x + depth * 8f;
        float usableW = w - depth * 8f;
        GuiDdntRender.drawText(matrix, shorten(setting.getDisplayName(), 22), left, y + 5.5f, 8f, MUTED);
        if (setting instanceof BooleanSetting bool) {
            Rect r = new Rect(left + usableW - 24f, y + 5f, 20f, 10f);
            drawRound(matrix, r, bool.getValue() ? ACCENT : 0xFF2D313E, 5.0F);
            drawRound(matrix, new Rect(r.x + (bool.getValue() ? 11f : 2f), r.y + 2f, 6f, 6f), 0xFFF4F4F6, 3f);
            this.settingHits.add(new SettingHit(setting, HitType.BOOLEAN, new Rect(left, y, usableW, 18f)));
        } else if (setting instanceof SliderSetting slider) {
            Rect r = new Rect(left + 2f, y + 20f, usableW - 4f, 5f);
            double pct = percent(slider.getValue(), slider.getMin(), slider.getMax());
            drawRound(matrix, r, 0xFF2B2F3B, 2.5F);
            drawRound(matrix, new Rect(r.x, r.y, (float)(r.w * pct), r.h), ACCENT, 2.5F);
            drawRound(matrix, new Rect(r.x + (float)(r.w * pct) - 3.5F, r.y - 2.0F, 7.0F, 9.0F), TEXT_COLOR, 3.5F);
            GuiDdntRender.drawText(matrix, slider.getFormattedValue(), left + usableW - 54f, y + 5f, 8f, TEXT_COLOR);
            this.settingHits.add(new SettingHit(setting, HitType.SLIDER, new Rect(left, y, usableW, 28f)));
            return y + 29f;
        } else if (setting instanceof RangeSetting range) {
            Rect r = new Rect(left + 2f, y + 20f, usableW - 4f, 5f);
            float low = (float)percent(range.getValueLow(), range.getMin(), range.getMax());
            float high = (float)percent(range.getValueHigh(), range.getMin(), range.getMax());
            drawRound(matrix, r, 0xFF2B2F3B, 2.5F);
            drawRound(matrix, new Rect(r.x + r.w * low, r.y, r.w * (high - low), r.h), ACCENT, 2.5F);
            drawRound(matrix, new Rect(r.x + r.w * low - 3.5F, r.y - 2.0F, 7.0F, 9.0F), TEXT_COLOR, 3.5F);
            drawRound(matrix, new Rect(r.x + r.w * high - 3.5F, r.y - 2.0F, 7.0F, 9.0F), TEXT_COLOR, 3.5F);
            GuiDdntRender.drawText(matrix, range.getDisplayText(), left + usableW - 66f, y + 5f, 8f, TEXT_COLOR);
            this.settingHits.add(new SettingHit(setting, HitType.RANGE, new Rect(left, y, usableW, 28f)));
            return y + 29f;
        } else if (setting instanceof ListSetting list) {
            drawRound(matrix, new Rect(left + usableW - 68f, y + 3f, 64f, 13f), 0xFF232733, 6.5F);
            GuiDdntRender.drawText(matrix, shorten(list.getFormattedValue(), 12), left + usableW - 64f, y + 6f, 8f, TEXT_COLOR);
            GuiDdntRender.drawText(matrix, this.openListSetting == list ? "^" : "v", left + usableW - 12f, y + 6f, 8f, MUTED);
            this.settingHits.add(new SettingHit(setting, HitType.LIST, new Rect(left, y, usableW, 19f)));
        } else if (setting instanceof KeyBindSetting key) {
            GuiDdntRender.drawText(matrix, shorten(key.getFullKeyName(), 13), left + usableW - 68f, y + 5f, 8f, TEXT_COLOR);
            this.settingHits.add(new SettingHit(setting, HitType.KEY, new Rect(left, y, usableW, 19f)));
        } else if (setting instanceof ActionKeySetting actionKey) {
            GuiDdntRender.drawText(matrix, shorten(actionKey.getFullKeyName(), 13), left + usableW - 68f, y + 5f, 8f, TEXT_COLOR);
            this.settingHits.add(new SettingHit(setting, HitType.KEY, new Rect(left, y, usableW, 19f)));
        } else if (setting instanceof TextSetting text) {
            String value = text.getValue().isEmpty() ? text.getPlaceholder() : text.getValue();
            drawRound(matrix, new Rect(left + usableW - 72f, y + 3f, 68f, 13f), this.focusedTextSetting == setting ? 0xFF293049 : 0xFF232733, 6.5F);
            GuiDdntRender.drawText(matrix, shorten(value, 12), left + usableW - 68f, y + 6f, 8f, text.getValue().isEmpty() ? MUTED : TEXT_COLOR);
            this.settingHits.add(new SettingHit(setting, HitType.TEXT, new Rect(left, y, usableW, 19f)));
        } else if (setting instanceof ColorSetting color) {
            drawRound(matrix, new Rect(left + usableW - 22f, y + 4f, 18f, 11f), color.getRGBA(), 5.5F);
            this.settingHits.add(new SettingHit(setting, HitType.COLOR, new Rect(left, y, usableW, 19f)));
        }
        return y + 20f;
    }

    private void renderListPopup(Matrix4f matrix) {
        if (this.openListSetting == null || this.page != Page.MODULES) {
            return;
        }
        Rect base = findSettingRect(this.openListSetting);
        if (base == null) {
            this.openListSetting = null;
            return;
        }
        List<String> values = this.openListSetting.getAvailableValues();
        if (values.isEmpty()) {
            this.openListSetting = null;
            return;
        }
        float w = Math.max(92f, base.w * 0.46f);
        float rowH = 16f;
        float x = Math.min(base.x + base.w - w, this.width - w - 4f);
        float y = base.y + base.h + 2f;
        if (y + values.size() * rowH + 4f > this.height - 24f) {
            y = Math.max(4f, base.y - values.size() * rowH - 6f);
        }
        Rect panel = new Rect(x, y, w, values.size() * rowH + 4f);
        drawPanel(matrix, panel);

        float optionY = y + 2f;
        for (String value : values) {
            boolean selected = this.openListSetting.isSelected(value);
            Rect option = new Rect(x + 2f, optionY, w - 4f, rowH);
            drawRound(matrix, option, selected ? mix(BG_HOVER, ACCENT, 0.08F) : 0xF211131A, 7.0F);
            if (selected) {
                drawRound(matrix, new Rect(option.x + 3f, option.y + 4f, 2f, option.h - 8f), ACCENT, 1.0F);
            }
            GuiDdntRender.drawText(matrix, shorten(value, 18), option.x + 6f, option.y + 5f, 8f, selected ? TEXT_COLOR : MUTED);
            this.listOptionHits.add(new ListOptionHit(this.openListSetting, value, option));
            optionY += rowH;
        }
    }

    private void renderConfigs(Matrix4f matrix, int mouseX, int mouseY) {
        float w = 430f;
        float x = (this.width - w) * 0.5f;
        float y = 76f;
        drawPanel(matrix, new Rect(x, y, w, 32f));
        Rect input = configInputRect();
        drawRound(matrix, input, this.configNameFocused ? 0xFF293049 : 0xFF232733, 7.0F);
        GuiDdntRender.drawText(matrix, this.configName.isEmpty() ? "config name" : shorten(this.configName, 28), input.x + 5f, input.y + 5f, 8f, this.configName.isEmpty() ? MUTED : TEXT_COLOR);
        addButton(matrix, "Create", x + 218f, y + 8f, 56f, ButtonAction.CONFIG_CREATE, null);
        addButton(matrix, "Load", x + 282f, y + 8f, 44f, ButtonAction.CONFIG_LOAD_NAME, null);
        if (!this.status.isEmpty()) GuiDdntRender.drawText(matrix, shorten(this.status, 44), x + 8f, y + 38f, 8f, MUTED);
        y += 56f;
        for (Path path : LocalConfigStore.listConfigs()) {
            Rect row = new Rect(x, y, w, 25f);
            drawRound(matrix, row, row.contains(mouseX, mouseY) ? BG_HOVER : BG, 8.0F);
            GuiDdntRender.drawText(matrix, shorten(path.getFileName().toString(), 34), x + 8f, y + 9f, 8f, TEXT_COLOR);
            addButton(matrix, "Load", x + w - 142f, y + 6f, 38f, ButtonAction.CONFIG_LOAD, path);
            addButton(matrix, "Save", x + w - 98f, y + 6f, 38f, ButtonAction.CONFIG_SAVE, path);
            addButton(matrix, "Del", x + w - 54f, y + 6f, 34f, ButtonAction.CONFIG_DELETE, path);
            y += 29f;
        }
    }

    private void renderFriends(Matrix4f matrix, int mouseX, int mouseY) {
        float w = 360f;
        float x = (this.width - w) * 0.5f;
        float y = 76f;
        drawPanel(matrix, new Rect(x, y, w, 32f));
        Rect input = friendInputRect();
        drawRound(matrix, input, this.friendNameFocused ? 0xFF293049 : 0xFF232733, 7.0F);
        GuiDdntRender.drawText(matrix, this.friendName.isEmpty() ? "friend name" : shorten(this.friendName, 24), input.x + 5f, input.y + 5f, 8f, this.friendName.isEmpty() ? MUTED : TEXT_COLOR);
        addButton(matrix, "Add", x + 218f, y + 8f, 44f, ButtonAction.FRIEND_ADD, null);
        addButton(matrix, "Clear", x + 270f, y + 8f, 50f, ButtonAction.FRIEND_CLEAR, null);
        if (!this.status.isEmpty()) GuiDdntRender.drawText(matrix, shorten(this.status, 40), x + 8f, y + 38f, 8f, MUTED);
        y += 56f;
        for (String friend : new TreeSet<>(FriendManager.getInstance().getFriends())) {
            Rect row = new Rect(x, y, w, 25f);
            drawRound(matrix, row, row.contains(mouseX, mouseY) ? BG_HOVER : BG, 8.0F);
            GuiDdntRender.drawText(matrix, friend, x + 8f, y + 9f, 8f, TEXT_COLOR);
            addButton(matrix, "Remove", x + w - 72f, y + 6f, 56f, ButtonAction.FRIEND_REMOVE, friend);
            y += 29f;
        }
    }

    private void renderSelfDestruct(Matrix4f matrix) {
        float w = 260f;
        float x = (this.width - w) * 0.5f;
        float y = 96f;
        drawPanel(matrix, new Rect(x, y, w, this.pendingSelfDestruct == null ? 74f : 102f));
        GuiDdntRender.drawText(matrix, "SelfDestruct", x + 84f, y + 12f, 9f, TEXT_COLOR);
        addButton(matrix, "Unhook", x + 54f, y + 38f, 68f, ButtonAction.SELF_UNHOOK, null);
        addButton(matrix, "Popagorit", x + 136f, y + 38f, 78f, ButtonAction.SELF_POPAGORIT, null);
        if (this.pendingSelfDestruct != null) {
            String selected = this.pendingSelfDestruct == ButtonAction.SELF_UNHOOK ? "Selected: Unhook" : "Selected: Popagorit";
            GuiDdntRender.drawText(matrix, selected, x + 72f, y + 62f, 8f, MUTED);
            addButton(matrix, "Confirm", x + 64f, y + 78f, 62f, ButtonAction.SELF_CONFIRM, null);
            addButton(matrix, "Cancel", x + 138f, y + 78f, 54f, ButtonAction.SELF_CANCEL, null);
        }
    }

    private void renderThemes(Matrix4f matrix) {
        CustomThemeModule theme = ClientMain.getInstance().getModuleManager().getModule(CustomThemeModule.class);
        float w = 420f;
        float x = (this.width - w) * 0.5f;
        float y = 76f;
        drawPanel(matrix, new Rect(x, y, w, 238f));
        GuiDdntRender.drawText(matrix, "Themes", x + 12f, y + 12f, 10f, TEXT_COLOR);
        if (theme == null) {
            GuiDdntRender.drawText(matrix, "Theme module is loading", x + 12f, y + 40f, 8f, MUTED);
            return;
        }
        y += 34f;
        for (String preset : theme.f().getAvailableValues()) {
            boolean selected = theme.f().isSelected(preset);
            Rect row = new Rect(x + 10f, y, 132f, 18f);
            drawRound(matrix, row, selected ? BG_HOVER : BG, 8.0F);
            if (selected) drawRound(matrix, new Rect(row.x + 3f, row.y + 4f, 2f, row.h - 8f), ACCENT, 1.0F);
            GuiDdntRender.drawText(matrix, shorten(preset, 18), row.x + 8f, row.y + 5f, 8f, selected ? TEXT_COLOR : MUTED);
            this.listOptionHits.add(new ListOptionHit(theme.f(), preset, row));
            y += 20f;
        }
        float colorX = x + 160f;
        float colorY = 110f;
        GuiDdntRender.drawText(matrix, "Custom colors", colorX, colorY - 16f, 9f, TEXT_COLOR);
        addThemeColor(matrix, "Accent", theme.h(), colorX, colorY);
        addThemeColor(matrix, "Accent 2", theme.i(), colorX, colorY + 24f);
        addThemeColor(matrix, "Panel", theme.j(), colorX, colorY + 48f);
        addThemeColor(matrix, "Background", theme.k(), colorX, colorY + 72f);
        addThemeColor(matrix, "Stroke", theme.l(), colorX, colorY + 96f);
        GuiDdntRender.drawText(matrix, "Select Custom, then click swatches to tune", colorX, colorY + 128f, 7f, MUTED);
    }

    private void addThemeColor(Matrix4f matrix, String label, ColorSetting color, float x, float y) {
        GuiDdntRender.drawText(matrix, label, x, y + 5f, 8f, MUTED);
        Rect swatch = new Rect(x + 92f, y + 2f, 46f, 15f);
        drawRound(matrix, swatch, color.getRGBA(), 6f);
        this.buttons.add(new ButtonHit(ButtonAction.THEME_COLOR, color, swatch));
    }

    private void addButton(Matrix4f matrix, String label, float x, float y, float w, ButtonAction action, Object payload) {
        Rect rect = new Rect(x, y, w, 14f);
        drawRound(matrix, rect, action == ButtonAction.CONFIG_DELETE || action == ButtonAction.FRIEND_REMOVE ? 0xFF32191E : action == ButtonAction.THEME_COLOR ? ((ColorSetting)payload).getRGBA() : 0xFF232733, 7.0F);
        GuiDdntRender.drawText(matrix, label, rect.x + 5f, rect.y + 4f, 8f, action == ButtonAction.CONFIG_DELETE || action == ButtonAction.FRIEND_REMOVE ? BAD : TEXT_COLOR);
        this.buttons.add(new ButtonHit(action, payload, rect));
    }

    private void renderBindingOverlay(Matrix4f matrix) {
        if (this.bindingModule == null && this.bindingSetting == null) return;
        String name = this.bindingModule != null ? this.bindingModule.getDisplayName() : this.bindingSetting.getDisplayName();
        String text = "Press key for " + name + " / ESC to clear";
        float w = textWidth(text) + 18f;
        drawPanel(matrix, new Rect((this.width - w) * 0.5f, this.height * 0.5f - 12f, w, 24f));
        GuiDdntRender.drawText(matrix, text, (this.width - w) * 0.5f + 9f, this.height * 0.5f - 4f, 8f, TEXT_COLOR);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.bindingModule != null || this.bindingSetting != null) {
            bindMouseButton(button);
            return true;
        }
        for (ListOptionHit hit : this.listOptionHits) {
            if (button == 0 && hit.rect.contains(mouseX, mouseY)) {
                selectListOption(hit);
                return true;
            }
        }
        for (TabHit tab : this.tabHits) {
            if (tab.rect.contains(mouseX, mouseY)) {
                this.page = tab.page;
                lastPage = this.page;
                clearFocus();
                this.openListSetting = null;
                return true;
            }
        }
        if (searchRect().contains(mouseX, mouseY)) {
            clearFocus();
            this.searchFocused = button == 0;
            this.openListSetting = null;
            return true;
        }
        for (ButtonHit hit : this.buttons) {
            if (button == 0 && hit.rect.contains(mouseX, mouseY)) {
                handleButton(hit);
                return true;
            }
        }
        if (this.page == Page.CONFIGS) {
            clearFocus();
            this.configNameFocused = configInputRect().contains(mouseX, mouseY);
            this.openListSetting = null;
            return true;
        }
        if (this.page == Page.FRIENDS) {
            clearFocus();
            this.friendNameFocused = friendInputRect().contains(mouseX, mouseY);
            this.openListSetting = null;
            return true;
        }
        if (this.page == Page.MODULES) {
            for (Map.Entry<Category, Rect> entry : this.headerRects.entrySet()) {
                if (button == 0 && entry.getValue().contains(mouseX, mouseY)) {
                    this.openListSetting = null;
                    this.draggingCategory = entry.getKey();
                    Vec2 pos = COLUMN_POSITIONS.get(this.draggingCategory);
                    this.dragOffsetX = (float)mouseX - pos.x;
                    this.dragOffsetY = (float)mouseY - pos.y;
                    return true;
                }
            }
            this.focusedTextSetting = null;
            for (SettingHit hit : this.settingHits) {
                if (hit.rect.contains(mouseX, mouseY)) {
                    handleSettingClick(hit, mouseX);
                    return true;
                }
            }
            for (Map.Entry<Module, Rect> entry : this.moduleRects.entrySet()) {
                if (entry.getValue().contains(mouseX, mouseY)) {
                    Module module = entry.getKey();
                    if (button == 0) module.toggle();
                    else if (button == 1) {
                        this.openListSetting = null;
                        this.expandedModule = this.expandedModule == module ? null : module;
                        lastExpandedModuleName = this.expandedModule == null ? null : this.expandedModule.getName();
                    } else if (button == 2) {
                        this.openListSetting = null;
                        this.bindingModule = module;
                        this.bindingSetting = null;
                    }
                    return true;
                }
            }
        }
        this.openListSetting = null;
        return true;
    }

    private void bindMouseButton(int button) {
        int key = button == GLFW.GLFW_MOUSE_BUTTON_RIGHT ? -1 : button;
        if (this.bindingModule != null) {
            if (this.bindingModule.getKeyBindSetting() != null) this.bindingModule.getKeyBindSetting().setKeyAndModifiers(key, 0);
            this.bindingModule = null;
            return;
        }
        if (this.bindingSetting instanceof KeyBindSetting keyBind) keyBind.setKeyAndModifiers(key, 0);
        if (this.bindingSetting instanceof ActionKeySetting actionKey) actionKey.setKeyAndModifiers(key, 0);
        this.bindingSetting = null;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (this.draggingCategory != null && button == 0) {
            COLUMN_POSITIONS.put(this.draggingCategory, new Vec2((float)mouseX - this.dragOffsetX, (float)mouseY - this.dragOffsetY + (float)this.scroll));
            return true;
        }
        if (this.draggingSlider != null) {
            Rect rect = findSettingRect(this.draggingSlider);
            if (rect != null) updateSlider(this.draggingSlider, rect, mouseX);
            return true;
        }
        if (this.draggingRange != null) {
            Rect rect = findSettingRect(this.draggingRange.range);
            if (rect != null) updateRange(this.draggingRange, rect, mouseX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        this.draggingCategory = null;
        this.draggingSlider = null;
        this.draggingRange = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        this.scroll = Math.max(0d, this.scroll - verticalAmount * 18d);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.bindingModule != null) {
            if (this.bindingModule.getKeyBindSetting() != null) this.bindingModule.getKeyBindSetting().setKeyAndModifiers(keyCode == GLFW.GLFW_KEY_ESCAPE ? -1 : keyCode, keyCode == GLFW.GLFW_KEY_ESCAPE ? 0 : modifiers);
            this.bindingModule = null;
            return true;
        }
        if (this.bindingSetting != null) {
            int key = keyCode == GLFW.GLFW_KEY_ESCAPE ? -1 : keyCode;
            int mods = keyCode == GLFW.GLFW_KEY_ESCAPE ? 0 : modifiers;
            if (this.bindingSetting instanceof KeyBindSetting keyBind) keyBind.setKeyAndModifiers(key, mods);
            if (this.bindingSetting instanceof ActionKeySetting actionKey) actionKey.setKeyCode(key);
            this.bindingSetting = null;
            return true;
        }
        if (this.searchFocused) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !this.searchText.isEmpty()) this.searchText = this.searchText.substring(0, this.searchText.length() - 1);
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) this.searchFocused = false;
            return true;
        }
        if (this.configNameFocused) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !this.configName.isEmpty()) this.configName = this.configName.substring(0, this.configName.length() - 1);
            if (keyCode == GLFW.GLFW_KEY_ENTER) createLocalConfig();
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) this.configNameFocused = false;
            return true;
        }
        if (this.friendNameFocused) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !this.friendName.isEmpty()) this.friendName = this.friendName.substring(0, this.friendName.length() - 1);
            if (keyCode == GLFW.GLFW_KEY_ENTER) addFriend();
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) this.friendNameFocused = false;
            return true;
        }
        if (this.focusedTextSetting instanceof TextSetting text) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !text.getValue().isEmpty()) text.setValue(text.getValue().substring(0, text.getValue().length() - 1));
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_ENTER) this.focusedTextSetting = null;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (this.searchFocused && isPrintable(chr)) {
            this.searchText += chr;
            return true;
        }
        if (this.configNameFocused && isPrintable(chr)) {
            this.configName += chr;
            return true;
        }
        if (this.friendNameFocused && isPrintable(chr)) {
            this.friendName += chr;
            return true;
        }
        if (this.focusedTextSetting instanceof TextSetting text && isPrintable(chr)) {
            text.setValue(text.getValue() + chr);
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    private void clearFocus() {
        this.searchFocused = false;
        this.configNameFocused = false;
        this.friendNameFocused = false;
        this.focusedTextSetting = null;
    }

    private void handleSettingClick(SettingHit hit, double mouseX) {
        switch (hit.type) {
            case BOOLEAN -> ((BooleanSetting)hit.setting).toggle();
            case GROUP -> ((GroupSetting)hit.setting).setExpanded(!((GroupSetting)hit.setting).isExpanded());
            case LIST -> this.openListSetting = this.openListSetting == hit.setting ? null : (ListSetting)hit.setting;
            case SLIDER -> {
                SliderSetting slider = (SliderSetting)hit.setting;
                this.draggingSlider = slider;
                updateSlider(slider, hit.rect, mouseX);
            }
            case RANGE -> {
                RangeSetting range = (RangeSetting)hit.setting;
                double clicked = percent(mouseX - hit.rect.x, 0d, hit.rect.w);
                double mid = (percent(range.getValueLow(), range.getMin(), range.getMax()) + percent(range.getValueHigh(), range.getMin(), range.getMax())) * 0.5d;
                this.draggingRange = new RangeDrag(range, clicked <= mid);
                updateRange(this.draggingRange, hit.rect, mouseX);
            }
            case KEY -> {
                this.openListSetting = null;
                this.bindingSetting = hit.setting;
                this.bindingModule = null;
            }
            case TEXT -> this.focusedTextSetting = hit.setting;
            case COLOR -> cycleColor((ColorSetting)hit.setting);
        }
    }

    private void selectListOption(ListOptionHit hit) {
        if (hit.setting.isAllowMultiple()) {
            hit.setting.toggle(hit.value);
        } else {
            hit.setting.setSelectedValues(List.of(hit.value));
            this.openListSetting = null;
        }
    }

    private void handleButton(ButtonHit hit) {
        switch (hit.action) {
            case CONFIG_CREATE -> createLocalConfig();
            case CONFIG_LOAD_NAME -> loadConfigByName();
            case CONFIG_LOAD -> loadLocalConfig((Path)hit.payload);
            case CONFIG_SAVE -> saveLocalConfig((Path)hit.payload);
            case CONFIG_DELETE -> deleteLocalConfig((Path)hit.payload);
            case FRIEND_ADD -> addFriend();
            case FRIEND_REMOVE -> removeFriend((String)hit.payload);
            case FRIEND_CLEAR -> {
                FriendManager.getInstance().clearFriends();
                this.status = "Friends cleared";
            }
            case SELF_UNHOOK, SELF_POPAGORIT -> {
                this.pendingSelfDestruct = hit.action;
                this.status = hit.action == ButtonAction.SELF_UNHOOK ? "Confirm Unhook" : "Confirm Popagorit";
            }
            case SELF_CONFIRM -> {
                ButtonAction action = this.pendingSelfDestruct;
                this.pendingSelfDestruct = null;
                if (action == ButtonAction.SELF_UNHOOK) enableModule("Unhook");
                if (action == ButtonAction.SELF_POPAGORIT) enableModule("popagorit");
            }
            case SELF_CANCEL -> {
                this.pendingSelfDestruct = null;
                this.status = "Cancelled";
            }
            case THEME_COLOR -> cycleColor((ColorSetting)hit.payload);
        }
    }

    private void enableModule(String name) {
        ClientMain client = ClientMain.getInstance();
        if (client == null || client.getModuleManager() == null) return;
        Module module = client.getModuleManager().getModule(name);
        if (module != null) module.setEnabled(true);
    }

    private void addFriend() {
        String clean = this.friendName.trim();
        if (clean.isEmpty()) {
            this.status = "Enter friend name";
            return;
        }
        FriendManager.getInstance().addFriend(clean);
        this.status = "Added " + clean;
        this.friendName = "";
    }

    private void removeFriend(String friend) {
        FriendManager.getInstance().removeFriend(friend);
        this.status = "Removed " + friend;
    }

    private void updateSlider(SliderSetting slider, Rect rect, double mouseX) {
        slider.setValue(slider.getMin() + (slider.getMax() - slider.getMin()) * percent(mouseX - rect.x, 0d, rect.w));
    }

    private void updateRange(RangeDrag drag, Rect rect, double mouseX) {
        double value = drag.range.getMin() + (drag.range.getMax() - drag.range.getMin()) * percent(mouseX - rect.x, 0d, rect.w);
        if (drag.low) drag.range.setValueLow(value); else drag.range.setValueHigh(value);
    }

    private Rect findSettingRect(Setting setting) {
        for (SettingHit hit : this.settingHits) if (hit.setting == setting) return hit.rect;
        return null;
    }

    private void cycleList(ListSetting list) {
        List<String> values = list.getAvailableValues();
        if (values.isEmpty()) return;
        if (list.isAllowMultiple()) {
            list.toggle(values.getFirst());
            return;
        }
        int index = Math.max(0, values.indexOf(list.getFirst()));
        list.setSelectedValues(List.of(values.get((index + 1) % values.size())));
    }

    private void cycleColor(ColorSetting color) {
        java.awt.Color c = color.getColor();
        color.setRGB((c.getRed() + 35) % 256, (c.getGreen() + 55) % 256, (c.getBlue() + 75) % 256);
    }

    private void createLocalConfig() {
        try {
            Path path = LocalConfigStore.createConfig(this.configName, null);
            this.status = "Created " + path.getFileName();
            this.configName = "";
        } catch (IOException exception) {
            this.status = "Create failed: " + exception.getMessage();
        }
    }

    private void loadConfigByName() {
        try {
            JsonObject snapshot = LocalConfigStore.loadSnapshotByCode(this.configName);
            this.status = applyLocalSnapshot(snapshot) ? "Loaded " + this.configName : "Load failed";
        } catch (Throwable throwable) {
            this.status = "Load failed";
        }
    }

    private void loadLocalConfig(Path path) {
        try {
            this.status = applyLocalSnapshot(LocalConfigStore.loadSnapshot(path)) ? "Loaded " + path.getFileName() : "Load failed";
        } catch (Throwable throwable) {
            this.status = "Load failed";
        }
    }

    private void saveLocalConfig(Path path) {
        try {
            LocalConfigStore.overwriteConfig(path);
            this.status = "Saved " + path.getFileName();
        } catch (Throwable throwable) {
            this.status = "Save failed";
        }
    }

    private void deleteLocalConfig(Path path) {
        try {
            LocalConfigStore.deleteConfig(path);
            this.status = "Deleted " + path.getFileName();
        } catch (Throwable throwable) {
            this.status = "Delete failed";
        }
    }

    private boolean applyLocalSnapshot(JsonObject snapshot) {
        ClientMain client = ClientMain.getInstance();
        if (client == null || client.getModuleManager() == null || snapshot == null || !snapshot.has("modules")) return false;
        JsonObject modules = snapshot.getAsJsonObject("modules");
        for (Map.Entry<String, JsonElement> entry : modules.entrySet()) {
            Module module = client.getModuleManager().getModule(entry.getKey());
            if (module == null || !entry.getValue().isJsonObject()) continue;
            JsonObject moduleJson = entry.getValue().getAsJsonObject();
            if (moduleJson.has("enabled")) {
                boolean enabled = moduleJson.get("enabled").getAsBoolean();
                if (module.isEnabled() != enabled) module.setEnabled(enabled);
            }
            if (moduleJson.has("settings") && moduleJson.get("settings").isJsonObject()) {
                JsonObject settings = moduleJson.getAsJsonObject("settings");
                for (Setting setting : module.getSettings()) {
                    JsonElement settingJson = settings.get(setting.getName());
                    if (settingJson != null && settingJson.isJsonObject()) {
                        try {
                            setting.fromJson(settingJson.getAsJsonObject());
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
        }
        return true;
    }

    private void seedColumnPositions() {
        List<Category> categories = visibleCategories();
        float s = uiScale();
        float navRight = (SIDE_NAV_X + SIDE_NAV_W) * s;
        float colW = COL_W * s;
        float gap = GAP * s;
        float minX = navRight + 22f * s;
        float totalW = categories.isEmpty() ? 0f : categories.size() * colW + (categories.size() - 1) * gap;
        float startX = Math.max(minX, (this.width - totalW) * 0.5F);
        float baseY = 94f * s;
        for (int i = 0; i < categories.size(); i++) {
            Category category = categories.get(i);
            float defaultX = startX + i * (colW + gap);
            Vec2 current = COLUMN_POSITIONS.get(category);
            boolean invalid = current == null
                || current.x < minX - colW * 0.35F
                || current.x > this.width - colW * 0.35F
                || current.y < 18f * s
                || current.y > this.height - 28f * s;
            if (invalid) {
                COLUMN_POSITIONS.put(category, new Vec2(defaultX, baseY));
            }
        }
    }

    private List<Module> modules() {
        ClientMain client = ClientMain.getInstance();
        return client == null || client.getModuleManager() == null ? List.of() : client.getModuleManager().getAllModules();
    }

    private List<Module> modulesFor(Category category) {
        ArrayList<Module> result = new ArrayList<>();
        for (Module module : modules()) if (module.getCategory() == category) result.add(module);
        return result;
    }

    private List<Category> visibleCategories() {
        ArrayList<Category> result = new ArrayList<>();
        for (Category category : Category.values()) if (!category.isSubCategory() && !modulesFor(category).isEmpty()) result.add(category);
        return result;
    }

    private boolean matchesSearch(Module module) {
        return this.searchText.isBlank() || module.getName().toLowerCase(Locale.ROOT).contains(this.searchText.toLowerCase(Locale.ROOT))
            || module.getDisplayName().toLowerCase(Locale.ROOT).contains(this.searchText.toLowerCase(Locale.ROOT));
    }

    private float moduleHeight(Module module) {
        if (module != this.expandedModule) return ROW_H;
        float h = ROW_H + 5f;
        for (Setting setting : module.getVisibleSettings()) h += settingHeight(setting, 0);
        return Math.max(ROW_H + 14f, h);
    }

    private float settingHeight(Setting setting, int depth) {
        if (setting instanceof GroupSetting group) {
            float h = 19f;
            if (group.isExpanded()) for (Setting child : group.getVisibleSettings()) h += settingHeight(child, depth + 1);
            return h;
        }
        return setting instanceof SliderSetting || setting instanceof RangeSetting ? 29f : 20f;
    }

    private Rect searchRect() {
        float s = uiScale();
        float w = 100f * s;
        float h = 20f * s;
        return new Rect(this.width * 0.5f - w * 0.5f, 18f * s, w, h);
    }

    private Rect configInputRect() {
        float w = 430f;
        float x = (this.width - w) * 0.5f;
        return new Rect(x + 8f, 84f, 200f, 16f);
    }

    private Rect friendInputRect() {
        float w = 360f;
        float x = (this.width - w) * 0.5f;
        return new Rect(x + 8f, 84f, 200f, 16f);
    }

    private static void drawPanel(Matrix4f matrix, Rect rect) {
        drawGlass(matrix, rect, RADIUS);
    }

    private static void drawGlass(Matrix4f matrix, Rect rect, float radius) {
        drawShadow(matrix, rect, radius);
        GuiDdntRender.drawRoundRect(matrix, rect.x, rect.y, rect.w, rect.h, radius, 0x14FFFFFF);
        GuiDdntRender.drawRoundRectGradient(matrix, rect.x + 1f, rect.y + 1f, rect.w - 2f, rect.h - 2f, Math.max(1f, radius - 1f), BG, BG, 0xE607080C, 0xE607080C);
    }

    private static void drawPremiumColumn(Matrix4f matrix, Rect rect) {
        drawShadow(matrix, rect, RADIUS);
        GuiDdntRender.drawRoundRect(matrix, rect.x, rect.y, rect.w, rect.h, RADIUS, 0x14FFFFFF);
        GuiDdntRender.drawRoundRectGradient(matrix, rect.x + 1f, rect.y + 1f, rect.w - 2f, rect.h - 2f, RADIUS - 1f, BG, 0xE60F1118, 0xE607080C, 0xE607080C);
    }

    private static void drawShadow(Matrix4f matrix, Rect rect, float radius) {
        GuiDdntRender.drawSoftShadow(matrix, rect.x, rect.y, rect.w, rect.h, radius, 5.0F, 48);
    }

    private static void drawRect(Matrix4f matrix, Rect rect, int color) {
        if (rect.w >= 8f && rect.h >= 8f) {
            drawRound(matrix, rect, color, RADIUS);
        } else {
            drawRectRaw(matrix, rect, color);
        }
    }

    private static void drawRectRaw(Matrix4f matrix, Rect rect, int color) {
        Rect snapped = snap(rect);
        GuiDdntRender.drawRect(matrix, snapped.x, snapped.y, snapped.w, snapped.h, color);
    }

    private static void drawRound(Matrix4f matrix, Rect rect, int color, float radius) {
        Rect snapped = snap(rect);
        float r = Math.min(radius, Math.min(snapped.w, snapped.h) * 0.5f);
        GuiDdntRender.drawRoundRect(matrix, snapped.x, snapped.y, snapped.w, snapped.h, r, color);
    }

    private static Rect snap(Rect rect) {
        float x = Math.round(rect.x);
        float y = Math.round(rect.y);
        float right = Math.round(rect.x + rect.w);
        float bottom = Math.round(rect.y + rect.h);
        return new Rect(x, y, Math.max(1f, right - x), Math.max(1f, bottom - y));
    }

    private static int mix(int a, int b, float amount) {
        float t = Math.max(0.0F, Math.min(1.0F, amount));
        int aa = a >>> 24 & 0xFF;
        int ar = a >>> 16 & 0xFF;
        int ag = a >>> 8 & 0xFF;
        int ab = a & 0xFF;
        int ba = b >>> 24 & 0xFF;
        int br = b >>> 16 & 0xFF;
        int bg = b >>> 8 & 0xFF;
        int bb = b & 0xFF;
        return (Math.round(aa + (ba - aa) * t) << 24)
            | (Math.round(ar + (br - ar) * t) << 16)
            | (Math.round(ag + (bg - ag) * t) << 8)
            | Math.round(ab + (bb - ab) * t);
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (Math.max(0, Math.min(255, alpha)) << 24);
    }

    private static float animate(Map<Module, Float> map, Module module, float target, float speed) {
        float current = map.getOrDefault(module, target);
        current += (target - current) * speed;
        if (Math.abs(current - target) < 0.01F) {
            current = target;
        }
        map.put(module, current);
        return current;
    }

    private static String categoryIcon(Category category) {
        String name = category.name();
        String icon = switch (name) {
            case "COMBAT" -> "x";
            case "MOVEMENT" -> ">";
            case "PLAYER" -> "o";
            case "RENDER", "VISUAL" -> "[]";
            case "CLIENT" -> "*";
            default -> "-";
        };
        if (icon != null) return icon;
        if ("COMBAT".equals(name)) return "⚔";
        if ("MOVEMENT".equals(name)) return "⌁";
        if ("PLAYER".equals(name)) return "◉";
        if ("RENDER".equals(name) || "VISUAL".equals(name)) return "◇";
        if ("CLIENT".equals(name)) return "◌";
        return "•";
    }

    private static Identifier categoryIconTexture(Category category) {
        String name = category.name();
        return switch (name) {
            case "COMBAT" -> ICON_COMBAT;
            case "MOVEMENT" -> ICON_MOVEMENT;
            case "PLAYER" -> ICON_PLAYER;
            case "RENDER", "VISUAL" -> ICON_VISUALS;
            case "CLIENT" -> ICON_OTHER;
            default -> ICON_OTHER;
        };
    }

    private static double percent(double value, double min, double max) {
        if (Math.abs(max - min) < 0.0001d) return 0d;
        return Math.max(0d, Math.min(1d, (value - min) / (max - min)));
    }

    private static float labelWidth(String label) {
        return Math.max(34f, textWidth(label) + 8f);
    }

    private static float textWidth(String text) {
        return text == null ? 0f : text.length() * 4.8f;
    }

    private static String shorten(String text, int max) {
        if (text == null) return "";
        return text.length() <= max ? text : text.substring(0, Math.max(0, max - 2)) + "..";
    }

    private static boolean isPrintable(char chr) {
        return chr >= 32 && chr != 127;
    }

    private record Rect(float x, float y, float w, float h) {
        boolean contains(double px, double py) {
            return px >= this.x && px <= this.x + this.w && py >= this.y && py <= this.y + this.h;
        }
    }

    private record Vec2(float x, float y) {
    }

    private record TabHit(Page page, Rect rect) {
    }

    private record SettingHit(Setting setting, HitType type, Rect rect) {
    }

    private record ButtonHit(ButtonAction action, Object payload, Rect rect) {
    }

    private record ListOptionHit(ListSetting setting, String value, Rect rect) {
    }

    private record RangeDrag(RangeSetting range, boolean low) {
    }

    private enum Page {
        MODULES("Modules"),
        CONFIGS("Configs"),
        FRIENDS("Friends"),
        THEMES("Themes"),
        SELFDESTRUCT("SelfDestruct");

        private final String label;

        Page(String label) {
            this.label = label;
        }
    }

    private enum HitType {
        BOOLEAN,
        SLIDER,
        RANGE,
        LIST,
        KEY,
        TEXT,
        COLOR,
        GROUP
    }

    private enum ButtonAction {
        CONFIG_CREATE,
        CONFIG_LOAD_NAME,
        CONFIG_LOAD,
        CONFIG_SAVE,
        CONFIG_DELETE,
        FRIEND_ADD,
        FRIEND_REMOVE,
        FRIEND_CLEAR,
        SELF_UNHOOK,
        SELF_POPAGORIT,
        SELF_CONFIRM,
        SELF_CANCEL,
        THEME_COLOR
    }
}
