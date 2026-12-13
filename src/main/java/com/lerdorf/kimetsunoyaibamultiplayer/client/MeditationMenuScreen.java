package com.lerdorf.kimetsunoyaibamultiplayer.client;

import com.lerdorf.kimetsunoyaibamultiplayer.api.Bone;
import com.lerdorf.kimetsunoyaibamultiplayer.api.BoneStatus;
import com.lerdorf.kimetsunoyaibamultiplayer.injury.BoneStatusManager;
import com.lerdorf.kimetsunoyaibamultiplayer.items.ModItems;
import com.lerdorf.kimetsunoyaibamultiplayer.meditation.MeditationMenuData;
import com.lerdorf.kimetsunoyaibamultiplayer.meditation.MeditationMenuService;
import com.lerdorf.kimetsunoyaibamultiplayer.network.ModNetworking;
import com.lerdorf.kimetsunoyaibamultiplayer.network.packets.AdjustPassiveSkillPacket;
import com.lerdorf.kimetsunoyaibamultiplayer.network.packets.RequestBloodDemonArtBuilderPacket;
import com.lerdorf.kimetsunoyaibamultiplayer.network.packets.SelectMeditationTargetPacket;
import com.lerdorf.kimetsunoyaibamultiplayer.network.packets.RequestMeditationWaypointPacket;
import com.lerdorf.kimetsunoyaibamultiplayer.config.SwordDisplayConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MeditationMenuScreen extends Screen {
    private static final int PANEL_WIDTH = 372;
    private static final int PANEL_HEIGHT = 222;
    private static final int INNER_MARGIN = 12;
    private static final int TAB_Y = 30;
    private static final int TAB_HEIGHT = 18;
    private static final int BODY_TOP = 56;
    private static final int BODY_BOTTOM_MARGIN = 12;
    private static final int ROW_HEIGHT = 18;
    private static final int DEMON_CUSTOMIZATION_CONTENT_HEIGHT = 166;

    private final MeditationMenuData data;
    private Tab activeTab = Tab.INFO;
    private int infoScroll;
    private int questScroll;
    private int locationScroll;
    private int skillsScroll;
    private int buffsScroll;
    private int detailScroll;
    private final List<Rect2i> tabBounds = new ArrayList<>();
    private final List<InfoHitbox> infoHitboxes = new ArrayList<>();
    private final List<EntryHitbox> questHitboxes = new ArrayList<>();
    private final List<EntryHitbox> locationHitboxes = new ArrayList<>();
    private final List<EntryHitbox> waypointHitboxes = new ArrayList<>();
    private final List<PassiveSkillHitbox> passiveSkillHitboxes = new ArrayList<>();
    private ItemStack hoveredStack = ItemStack.EMPTY;
    private List<Component> hoveredTooltip = List.of();
    private final Set<String> expandedInfoSections = new HashSet<>(Set.of("demons_killed", "humans_killed"));
    private Rect2i demonEyesButtonBounds;
    private Rect2i bloodDemonArtBuilderButtonBounds;
    private Rect2i passiveSkillsButtonBounds;
    private Rect2i buffsButtonBounds;
    private Rect2i passiveSkillsBackButtonBounds;
    private Rect2i buffsBackButtonBounds;
    private Rect2i sheathEditorButtonBounds;
    private Rect2i cosmeticsDemonEyesButtonBounds;
    private int localDemonEyesIndex;
    private int localDemonEyesHue;
    private boolean passiveSkillsOpen;
    private boolean buffsOpen;
    private SwordDisplayConfig.SwordDisplayPosition localSheathPosition;
    private int localSheathTextureIndex;
    private double localSheathTranslateX;
    private double localSheathTranslateY;
    private double localSheathTranslateZ;
    private double localSheathRotateX;
    private double localSheathRotateY;
    private double localSheathRotateZ;
    private HealthPreviewPlayer healthPreviewPlayer;

    public MeditationMenuScreen(MeditationMenuData data) {
        super(Component.literal("Meditation"));
        this.data = data;
        this.localDemonEyesIndex = data.demonEyesIndex();
        this.localDemonEyesHue = data.demonEyesHue();
        this.localSheathPosition = parseSheathPosition(data.sheathPosition());
        this.localSheathTextureIndex = data.sheathTextureIndex();
        this.localSheathTranslateX = data.sheathTranslateX();
        this.localSheathTranslateY = data.sheathTranslateY();
        this.localSheathTranslateZ = data.sheathTranslateZ();
        this.localSheathRotateX = data.sheathRotateX();
        this.localSheathRotateY = data.sheathRotateY();
        this.localSheathRotateZ = data.sheathRotateZ();
        if (minecraft != null && minecraft.player != null) {
            SheathCosmeticsClientState.set(minecraft.player.getUUID(), localSheathPosition, localSheathTextureIndex,
                localSheathTranslateX, localSheathTranslateY, localSheathTranslateZ,
                localSheathRotateX, localSheathRotateY, localSheathRotateZ);
        }
    }

    public MeditationMenuScreen refreshed(MeditationMenuData newData) {
        MeditationMenuScreen screen = new MeditationMenuScreen(newData);
        screen.activeTab = activeTab;
        screen.infoScroll = infoScroll;
        screen.questScroll = questScroll;
        screen.locationScroll = locationScroll;
        screen.skillsScroll = skillsScroll;
        screen.buffsScroll = buffsScroll;
        screen.detailScroll = detailScroll;
        screen.expandedInfoSections.clear();
        screen.expandedInfoSections.addAll(expandedInfoSections);
        screen.localDemonEyesIndex = localDemonEyesIndex;
        screen.localDemonEyesHue = localDemonEyesHue;
        screen.localSheathPosition = localSheathPosition;
        screen.localSheathTextureIndex = localSheathTextureIndex;
        screen.localSheathTranslateX = localSheathTranslateX;
        screen.localSheathTranslateY = localSheathTranslateY;
        screen.localSheathTranslateZ = localSheathTranslateZ;
        screen.localSheathRotateX = localSheathRotateX;
        screen.localSheathRotateY = localSheathRotateY;
        screen.localSheathRotateZ = localSheathRotateZ;
        screen.passiveSkillsOpen = passiveSkillsOpen;
        screen.buffsOpen = buffsOpen;
        return screen;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics);

        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;

        hoveredStack = ItemStack.EMPTY;
        hoveredTooltip = List.of();
        tabBounds.clear();
        infoHitboxes.clear();
        questHitboxes.clear();
        locationHitboxes.clear();
        waypointHitboxes.clear();
        passiveSkillHitboxes.clear();
        demonEyesButtonBounds = null;
        bloodDemonArtBuilderButtonBounds = null;
        passiveSkillsButtonBounds = null;
        buffsButtonBounds = null;
        passiveSkillsBackButtonBounds = null;
        buffsBackButtonBounds = null;
        sheathEditorButtonBounds = null;
        cosmeticsDemonEyesButtonBounds = null;

        guiGraphics.fill(left - 4, top - 4, left + PANEL_WIDTH + 4, top + PANEL_HEIGHT + 4, 0xAA0A0A10);
        guiGraphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xF1211B19);
        guiGraphics.fill(left + 1, top + 1, left + PANEL_WIDTH - 1, top + PANEL_HEIGHT - 1, 0xF5362D28);
        guiGraphics.fill(left + 8, top + 24, left + PANEL_WIDTH - 8, top + 25, 0xFF8A6A3E);

        guiGraphics.drawString(font, title, left + 12, top + 8, 0xF7E5C7, false);
        guiGraphics.drawString(font, font.plainSubstrByWidth(data.role() + " | " + data.rank(), PANEL_WIDTH - 110),
            left + 86, top + 8, 0xD9C6A1, false);

        renderTabs(guiGraphics, left, top, mouseX, mouseY);

        switch (activeTab) {
            case INFO -> renderInfoTab(guiGraphics, left, top);
            case NAVIGATION -> renderNavigationTab(guiGraphics, left, top, mouseX, mouseY);
            case SKILLS -> renderSkillsTab(guiGraphics, left, top);
            case COSMETICS -> renderCosmeticsTab(guiGraphics, left, top);
            case HEALTH -> renderHealthTab(guiGraphics, left, top);
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);

        if (!hoveredStack.isEmpty()) {
            guiGraphics.renderTooltip(font, hoveredStack, mouseX, mouseY);
        } else if (!hoveredTooltip.isEmpty()) {
            guiGraphics.renderComponentTooltip(font, hoveredTooltip, mouseX, mouseY);
        }
    }

    private void renderTabs(GuiGraphics guiGraphics, int left, int top, int mouseX, int mouseY) {
        int tabX = left + 12;
        for (Tab tab : Tab.values()) {
            int tabWidth = 65;
            int tabHeight = TAB_HEIGHT;
            boolean enabled = tab != Tab.NAVIGATION || data.navigationEnabled();
            boolean hovered = mouseX >= tabX && mouseX <= tabX + tabWidth && mouseY >= top + TAB_Y && mouseY <= top + TAB_Y + TAB_HEIGHT;
            boolean selected = tab == activeTab;
            int fill = !enabled ? 0xFF292522 : selected ? 0xFFAE8A4F : hovered ? 0xFF6B5741 : 0xFF4A3B32;
            guiGraphics.fill(tabX, top + TAB_Y, tabX + tabWidth, top + TAB_Y + TAB_HEIGHT, fill);
            guiGraphics.drawCenteredString(font, tab.label, tabX + tabWidth / 2, top + TAB_Y + 5,
                !enabled ? 0xFF77716A : selected ? 0x1D1208 : 0xF3E0C2);
            tabBounds.add(new Rect2i(tabX, top + TAB_Y, tabWidth, tabHeight));
            tabX += tabWidth + 6;
        }
    }

    private void renderInfoTab(GuiGraphics guiGraphics, int left, int top) {
        int bodyLeft = left + INNER_MARGIN;
        int bodyTop = top + BODY_TOP;
        int bodyRight = left + PANEL_WIDTH - INNER_MARGIN;
        int bodyBottom = top + PANEL_HEIGHT - BODY_BOTTOM_MARGIN;
        int statsTop = infoStatsTop(top);
        guiGraphics.fill(bodyLeft, statsTop, bodyRight, bodyBottom, 0xAA15100E);

        guiGraphics.drawString(font, "Role", bodyLeft, bodyTop, 0x8FD48C, false);
        guiGraphics.drawString(font, data.role(), bodyLeft + 52, bodyTop, 0xF0E3C2, false);
        guiGraphics.drawString(font, "Rank", bodyLeft, bodyTop + 18, 0x8FD48C, false);
        guiGraphics.drawString(font, data.rank(), bodyLeft + 52, bodyTop + 18, 0xF0E3C2, false);
        if (data.slayerExperienceVisible()) {
            guiGraphics.drawString(font, "Slayer Experience", bodyLeft, bodyTop + 36, 0x8FD48C, false);
            String experienceText = data.slayerExperienceRequired() > 0
                ? data.slayerExperience() + " XP | " + data.slayerExperienceProgress() + " / "
                    + data.slayerExperienceRequired() + " to " + data.nextSlayerRank()
                : data.slayerExperience() + " XP | Max Rank";
            guiGraphics.drawString(font, font.plainSubstrByWidth(experienceText, bodyRight - bodyLeft - 100),
                bodyLeft + 100, bodyTop + 36, 0xF0E3C2, false);

            int barTop = bodyTop + 49;
            int barHeight = 7;
            int barWidth = bodyRight - bodyLeft;
            guiGraphics.fill(bodyLeft, barTop, bodyRight, barTop + barHeight, 0xFF30251D);
            int filledWidth = data.slayerExperienceRequired() <= 0
                ? barWidth
                : (int) ((long) barWidth * data.slayerExperienceProgress() / data.slayerExperienceRequired());
            if (filledWidth > 0) {
                guiGraphics.fill(bodyLeft, barTop, bodyLeft + filledWidth, barTop + barHeight, 0xFF8FBF65);
            }
            if (!data.slayerExperienceQuestRequirement().isBlank()) {
                String requirement = "Quest required: " + data.slayerExperienceQuestRequirement();
                guiGraphics.drawString(font, font.plainSubstrByWidth(requirement, bodyRight - bodyLeft),
                    bodyLeft, bodyTop + 60, 0xE8B86A, false);
            }
        }
        if (data.demonPlayer()) {
            guiGraphics.drawString(font, "Slayer Rank", bodyLeft, bodyTop + 36, 0x8FD48C, false);
            guiGraphics.drawString(font, data.slayerRank(), bodyLeft + 78, bodyTop + 36, 0xF0E3C2, false);
        }

        List<InfoRow> rows = flattenInfoRows(data.infoSections(), 0);
        int lineHeight = 10;
        int visible = Math.max(1, (bodyBottom - statsTop - 16) / lineHeight);
        infoScroll = clampScroll(infoScroll, rows.size(), visible);

        guiGraphics.enableScissor(bodyLeft + 4, statsTop + 4, bodyRight - 6, bodyBottom - 4);
        int y = statsTop + 8;
        for (int i = infoScroll; i < Math.min(rows.size(), infoScroll + visible); i++) {
            InfoRow row = rows.get(i);
            int rowY = y;
            int rowX = bodyLeft + 8 + row.depth() * 12;
            if (row.section().children().isEmpty()) {
                guiGraphics.drawString(font, row.section().title(), rowX, rowY, 0xEADCC0, false);
            } else {
                String prefix = expandedInfoSections.contains(row.section().id()) ? "[-] " : "[+] ";
                guiGraphics.drawString(font, prefix + row.section().title(), rowX, rowY, 0xF0E3C2, false);
                infoHitboxes.add(new InfoHitbox(new Rect2i(bodyLeft + 6, rowY - 1, bodyRight - bodyLeft - 20, lineHeight + 1), row.section().id()));
            }
            String count = Integer.toString(row.section().count());
            guiGraphics.drawString(font, count, bodyRight - 12 - font.width(count), rowY, 0xCBE7C8, false);
            y += lineHeight;
        }
        guiGraphics.disableScissor();
        renderScrollbar(guiGraphics, bodyRight - 8, statsTop + 8, bodyBottom - 8, rows.size(), visible, infoScroll);
    }

    private void renderNavigationTab(GuiGraphics guiGraphics, int left, int top, int mouseX, int mouseY) {
        if (!data.navigationEnabled()) {
            guiGraphics.drawCenteredString(font, "Navigation is disabled while custom progression is disabled.",
                left + PANEL_WIDTH / 2, top + BODY_TOP + 52, 0xD9C6A1);
            return;
        }
        int bodyTop = top + BODY_TOP;
        int bodyBottom = top + PANEL_HEIGHT - BODY_BOTTOM_MARGIN;
        int listLeft = left + INNER_MARGIN;
        int listWidth = 138;
        int listRight = listLeft + listWidth;
        int detailLeft = listRight + 10;
        int detailRight = left + PANEL_WIDTH - INNER_MARGIN;

        int gap = 10;
        int totalListHeight = bodyBottom - bodyTop;
        int questBoxHeight = Math.max(64, (totalListHeight - gap) / 2 - 10);
        int questBoxTop = bodyTop;
        int questBoxBottom = questBoxTop + questBoxHeight;
        int locationBoxTop = questBoxBottom + gap;
        int locationBoxBottom = bodyBottom;

        guiGraphics.fill(listLeft, questBoxTop, listRight, questBoxBottom, 0xAA15100E);
        guiGraphics.fill(listLeft, locationBoxTop, listRight, locationBoxBottom, 0xAA15100E);
        guiGraphics.fill(detailLeft, bodyTop, detailRight, bodyBottom, 0xAA15100E);

        guiGraphics.drawString(font, "Quests", listLeft + 6, questBoxTop + 6, 0xF5D18A, false);
        guiGraphics.drawString(font, "Locations", listLeft + 6, locationBoxTop + 6, 0xF5D18A, false);

        renderQuestList(guiGraphics, listLeft + 4, questBoxTop + 20, listWidth - 12, questBoxBottom - questBoxTop - 24, mouseX, mouseY);
        renderLocationList(guiGraphics, listLeft + 4, locationBoxTop + 20, listWidth - 12, locationBoxBottom - locationBoxTop - 24, mouseX, mouseY);
        renderDetailPane(guiGraphics, detailLeft + 8, bodyTop + 8, detailRight - detailLeft - 16,
            bodyBottom - bodyTop - 16, mouseX, mouseY);
    }

    private void renderQuestList(GuiGraphics guiGraphics, int x, int y, int width, int height, int mouseX, int mouseY) {
        int visible = Math.max(1, height / ROW_HEIGHT);
        questScroll = clampScroll(questScroll, data.quests().size(), visible);

        guiGraphics.enableScissor(x, y, x + width + 2, y + height);
        for (int i = 0; i < visible && i + questScroll < data.quests().size(); i++) {
            MeditationMenuData.QuestEntry quest = data.quests().get(i + questScroll);
            int rowTop = y + i * ROW_HEIGHT;
            boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= rowTop && mouseY <= rowTop + 16;
            int fill = quest.selected() ? 0xFF9B7443 : hovered ? 0xFF604A33 : 0xFF392D24;
            guiGraphics.fill(x, rowTop, x + width, rowTop + 16, fill);
            ItemStack questStack = new ItemStack(ModItems.QUEST_SCROLL.get());
            questStack.setHoverName(Component.literal(quest.name()).withStyle(style -> style.withItalic(false)));
            guiGraphics.renderItem(questStack, x + 1, rowTop);
            guiGraphics.drawString(font, font.plainSubstrByWidth(quest.name(), width - 24), x + 20, rowTop + 4,
                quest.completed() ? 0xA4FFB1 : 0xF3E0C2, false);
            questHitboxes.add(new EntryHitbox(new Rect2i(x, rowTop, width, 16), MeditationMenuService.SELECTED_TYPE_QUEST, quest.id()));
            if (hovered) {
                hoveredStack = questStack;
                hoveredTooltip = buildQuestTooltip(quest);
            }
        }
        guiGraphics.disableScissor();
        renderScrollbar(guiGraphics, x + width + 2, y, y + height, data.quests().size(), visible, questScroll);
    }

    private void renderLocationList(GuiGraphics guiGraphics, int x, int y, int width, int height, int mouseX, int mouseY) {
        int visible = Math.max(1, height / ROW_HEIGHT);
        locationScroll = clampScroll(locationScroll, data.locations().size(), visible);

        guiGraphics.enableScissor(x, y, x + width + 2, y + height);
        for (int i = 0; i < visible && i + locationScroll < data.locations().size(); i++) {
            MeditationMenuData.LocationEntry location = data.locations().get(i + locationScroll);
            int rowTop = y + i * ROW_HEIGHT;
            boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= rowTop && mouseY <= rowTop + 16;
            int fill = location.selected() ? 0xFF688B72 : hovered ? 0xFF475F4E : 0xFF2D3A31;
            guiGraphics.fill(x, rowTop, x + width, rowTop + 16, fill);
            ItemStack locationStack = new ItemStack(ModItems.NAV_PIN_WAYPOINT.get());
            locationStack.setHoverName(Component.literal(location.name()).withStyle(style -> style.withItalic(false)));
            guiGraphics.renderItem(locationStack, x + 1, rowTop);
            guiGraphics.drawString(font, font.plainSubstrByWidth(location.name(), width - 24), x + 20, rowTop + 4, 0xE5F2DD, false);
            locationHitboxes.add(new EntryHitbox(new Rect2i(x, rowTop, width, 16), MeditationMenuService.SELECTED_TYPE_LOCATION, location.id()));
            if (hovered) {
                hoveredStack = locationStack;
                hoveredTooltip = List.of(
                    Component.literal(location.name()).withStyle(ChatFormatting.WHITE),
                    Component.literal(location.description()).withStyle(ChatFormatting.GRAY)
                );
            }
        }
        guiGraphics.disableScissor();
        renderScrollbar(guiGraphics, x + width + 2, y, y + height, data.locations().size(), visible, locationScroll);
    }

    private void renderDetailPane(GuiGraphics guiGraphics, int x, int y, int width, int height,
                                  int mouseX, int mouseY) {
        SelectedEntry selected = getSelectedEntry();
        if (selected == null) {
            guiGraphics.drawString(font, "Select a quest or location.", x, y, 0xF0E3C2, false);
            return;
        }

        // Pre-build all detail lines to calculate total height
        List<DetailLine> detailLines = new ArrayList<>();
        
        // Title
        for (FormattedCharSequence sequence : font.split(Component.literal(selected.title()), width - 22)) {
            detailLines.add(new DetailLine(sequence, 0xF5D18A));
        }
        detailLines.add(new DetailLine(null, 0)); // spacer

        ItemStack waypointStack = new ItemStack(ModItems.NAV_PIN_WAYPOINT.get());
        waypointStack.setHoverName(Component.literal("Waypoint").withStyle(style -> style.withItalic(false)));
        int pinX = x + width - 18;
        guiGraphics.renderItem(waypointStack, pinX, y);
        String selectedType = selected.quest != null
            ? MeditationMenuService.SELECTED_TYPE_QUEST
            : MeditationMenuService.SELECTED_TYPE_LOCATION;
        String selectedId = selected.quest != null ? selected.quest.id() : selected.location.id();
        Rect2i pinBounds = new Rect2i(pinX, y, 16, 16);
        waypointHitboxes.add(new EntryHitbox(pinBounds, selectedType, selectedId));
        if (contains(pinBounds, mouseX, mouseY)) {
            hoveredStack = waypointStack;
        }

        if (selected.quest != null) {
            // Progress text
            for (FormattedCharSequence seq : font.split(Component.literal(selected.quest.progressText()), width - 26)) {
                detailLines.add(new DetailLine(seq, 0xD6E3C5, 22));
            }
            detailLines.add(new DetailLine(null, 0)); // spacer

            // Description
            List<String> descriptionLines = new ArrayList<>();
            String currentQuestName = null;
            for (String line : selected.quest.description()) {
                if (line.startsWith("Current Quest: ")) {
                    currentQuestName = line.substring("Current Quest: ".length());
                } else {
                    descriptionLines.add(line);
                }
            }
            for (FormattedCharSequence seq : wrapLines(descriptionLines, width)) {
                detailLines.add(new DetailLine(seq, 0xEADCC0));
            }

            if (currentQuestName != null && !currentQuestName.isBlank()) {
                detailLines.add(new DetailLine(null, 0)); // spacer
                detailLines.add(new DetailLine(Component.literal("Current Quest").getVisualOrderText(), 0x8FD48C));
                for (FormattedCharSequence seq : font.split(Component.literal(currentQuestName), width)) {
                    detailLines.add(new DetailLine(seq, 0xEADCC0));
                }
            }

            // Rewards
            detailLines.add(new DetailLine(null, 0)); // spacer
            detailLines.add(new DetailLine(Component.literal("Rewards").getVisualOrderText(), 0x8FD48C));
            for (FormattedCharSequence seq : prefixWrappedLines(selected.quest.rewards(), "- ", width)) {
                detailLines.add(new DetailLine(seq, 0xCBE7C8));
            }
        } else {
            detailLines.add(new DetailLine(null, 0)); // spacer
            for (FormattedCharSequence seq : font.split(Component.literal(selected.location.description()), width - 24)) {
                detailLines.add(new DetailLine(seq, 0xEADCC0, 22));
            }
        }

        int lineHeight = 10;
        int totalLines = detailLines.size();
        int visible = Math.max(1, height / lineHeight);
        detailScroll = clampScroll(detailScroll, totalLines, visible);

        guiGraphics.enableScissor(x, y, x + width, y + height);
        int scrollOffset = detailScroll * lineHeight;
        for (int i = detailScroll; i < Math.min(detailLines.size(), detailScroll + visible + 1); i++) {
            DetailLine line = detailLines.get(i);
            int lineY = y + (i - detailScroll) * lineHeight;
            if (line.sequence() != null) {
                int drawX = line.indent() > 0 ? x + line.indent() : x;
                guiGraphics.drawString(font, line.sequence(), drawX, lineY, line.color(), false);
            }
        }
        guiGraphics.disableScissor();

        // Render scrollbar
        renderDetailScrollbar(guiGraphics, x + width + 2, y, y + height, totalLines, visible);
    }

    private void renderDetailScrollbar(GuiGraphics guiGraphics, int x, int top, int bottom, int total, int visible) {
        int height = bottom - top;
        guiGraphics.fill(x, top, x + 4, bottom, 0x55281F1A);
        if (total <= visible) {
            guiGraphics.fill(x, top, x + 4, bottom, 0xAA8A6A3E);
            return;
        }
        int knobHeight = Math.max(10, height * visible / total);
        int travel = height - knobHeight;
        int maxScroll = Math.max(1, total - visible);
        int knobTop = top + (travel * detailScroll / maxScroll);
        guiGraphics.fill(x, knobTop, x + 4, knobTop + knobHeight, 0xFFB08D55);
    }

    private record DetailLine(FormattedCharSequence sequence, int color, int indent) {
        DetailLine(FormattedCharSequence sequence, int color) {
            this(sequence, color, 0);
        }
    }

    private void renderSkillsTab(GuiGraphics guiGraphics, int left, int top) {
        int bodyLeft = left + INNER_MARGIN;
        int bodyTop = top + BODY_TOP;
        int bodyRight = left + PANEL_WIDTH - INNER_MARGIN;
        int bodyBottom = top + PANEL_HEIGHT - BODY_BOTTOM_MARGIN;
        guiGraphics.fill(bodyLeft, bodyTop, bodyRight, bodyBottom, 0xAA15100E);

        if (passiveSkillsOpen) {
            renderPassiveSkillsView(guiGraphics, bodyLeft, bodyTop, bodyRight, bodyBottom);
            return;
        }
        if (buffsOpen) {
            renderBuffsView(guiGraphics, bodyLeft, bodyTop, bodyRight, bodyBottom);
            return;
        }

        if (data.demonPlayer()) {
            int buttonHeight = 18;
            int cardLeft = bodyLeft + 10;
            int cardTop = bodyTop + 12;
            int cardRight = bodyRight - 10;
            int cardBottom = bodyBottom - 8;
            guiGraphics.fill(cardLeft, cardTop, cardRight, cardBottom, 0x88312420);

            int clipTop = cardTop + 4;
            int clipBottom = cardBottom - 4;
            int visible = Math.max(1, clipBottom - clipTop);
            skillsScroll = clampScroll(skillsScroll, DEMON_CUSTOMIZATION_CONTENT_HEIGHT, visible);
            int yOffset = skillsScroll;

            guiGraphics.enableScissor(cardLeft + 4, clipTop, cardRight - 6, clipBottom);
            int contentTop = cardTop - yOffset;
            guiGraphics.drawString(font, "Demon Skills", cardLeft + 8, contentTop + 8, 0xF5D18A, false);
            guiGraphics.drawString(font, "Demon eyes are available in Cosmetics.", cardLeft + 8, contentTop + 24, 0xF0E3C2, false);

            int buttonTop = contentTop + 60;
            Rect2i passiveSkills = new Rect2i(cardLeft + 8, buttonTop, cardRight - cardLeft - 16, buttonHeight);
            renderButton(guiGraphics, passiveSkills, "Passive Skills", 0xFF8A6A3E, 0x1D1208);
            if (isVerticallyVisible(passiveSkills, clipTop, clipBottom)) {
                passiveSkillsButtonBounds = passiveSkills;
            }

            Rect2i buffs = new Rect2i(cardLeft + 8, buttonTop + 24, cardRight - cardLeft - 16, buttonHeight);
            renderButton(guiGraphics, buffs, "Buffs", 0xFF8A6A3E, 0x1D1208);
            if (isVerticallyVisible(buffs, clipTop, clipBottom)) {
                buffsButtonBounds = buffs;
            }

            Rect2i builder = new Rect2i(cardLeft + 8, buttonTop + 48, cardRight - cardLeft - 16, buttonHeight);
            renderButton(guiGraphics, builder, "Open Blood Demon Art Builder", 0xFF688B72, 0x102015);
            if (isVerticallyVisible(builder, clipTop, clipBottom)) {
                bloodDemonArtBuilderButtonBounds = builder;
            }

            guiGraphics.drawString(font, "Muzan Blood Consumed: " + data.muzanBlood(), cardLeft + 8, contentTop + 126, 0xB8A48B, false);
            guiGraphics.drawString(font, "Humans Consumed: " + data.humansConsumed(), cardLeft + 166, contentTop + 126, 0xB8A48B, false);
            guiGraphics.drawString(font, "The builder opens in a separate editor window from this tab.", cardLeft + 8, contentTop + 150, 0x9F978D, false);
            guiGraphics.disableScissor();
            renderScrollbar(guiGraphics, cardRight - 6, clipTop, clipBottom, DEMON_CUSTOMIZATION_CONTENT_HEIGHT, visible, skillsScroll);
            return;
        }

        int buttonHeight = 18;
        passiveSkillsButtonBounds = new Rect2i(bodyLeft + 10, bodyTop + 12, bodyRight - bodyLeft - 20, buttonHeight);
        renderButton(guiGraphics, passiveSkillsButtonBounds, "Passive Skills", 0xFF8A6A3E, 0x1D1208);
        buffsButtonBounds = new Rect2i(bodyLeft + 10, bodyTop + 36, bodyRight - bodyLeft - 20, buttonHeight);
        renderButton(guiGraphics, buffsButtonBounds, "Buffs", 0xFF8A6A3E, 0x1D1208);

        List<String> lines = List.of("Role: " + data.role(), "Rank: " + data.rank(), "", "Passive Skills and current buffs are available from the buttons above.");

        List<FormattedCharSequence> wrappedLines = wrapLines(lines, bodyRight - bodyLeft - 20);
        int lineHeight = 10;
        int visible = Math.max(1, (bodyBottom - bodyTop - 68) / lineHeight);
        skillsScroll = clampScroll(skillsScroll, wrappedLines.size(), visible);

        guiGraphics.enableScissor(bodyLeft + 4, bodyTop + 64, bodyRight - 6, bodyBottom - 4);
        int y = bodyTop + 68;
        for (int i = skillsScroll; i < Math.min(wrappedLines.size(), skillsScroll + visible); i++) {
            guiGraphics.drawString(font, wrappedLines.get(i), bodyLeft + 8, y, 0xF0E3C2, false);
            y += lineHeight;
        }
        guiGraphics.disableScissor();
        renderScrollbar(guiGraphics, bodyRight - 8, bodyTop + 68, bodyBottom - 8, wrappedLines.size(), visible, skillsScroll);
    }

    private void renderCosmeticsTab(GuiGraphics guiGraphics, int left, int top) {
        int bodyLeft = left + INNER_MARGIN;
        int bodyTop = top + BODY_TOP;
        int bodyRight = left + PANEL_WIDTH - INNER_MARGIN;
        int bodyBottom = top + PANEL_HEIGHT - BODY_BOTTOM_MARGIN;
        guiGraphics.fill(bodyLeft, bodyTop, bodyRight, bodyBottom, 0xAA15100E);

        int cardLeft = bodyLeft + 10;
        int cardRight = bodyRight - 10;
        int y = bodyTop + 14;
        if (data.demonPlayer()) {
            guiGraphics.drawString(font, "Demon Eyes", cardLeft, y, 0xF5D18A, false);
            guiGraphics.drawString(font, DemonEyesResourceHelper.getLabel(localDemonEyesIndex) + " | Hue " + localDemonEyesHue,
                cardLeft, y + 14, 0xCBE7C8, false);
            cosmeticsDemonEyesButtonBounds = new Rect2i(cardLeft, y + 30, cardRight - cardLeft, 18);
            renderButton(guiGraphics, cosmeticsDemonEyesButtonBounds, "Change Demon Eyes", 0xFF8A6A3E, 0x1D1208);
            y += 60;
        }

        guiGraphics.drawString(font, "Sheath Editor", cardLeft, y, 0xF5D18A, false);
        guiGraphics.drawString(font, "Position: " + localSheathPosition.name() + " | Texture: " + localSheathTextureIndex,
            cardLeft, y + 14, 0xCBE7C8, false);
        sheathEditorButtonBounds = new Rect2i(cardLeft, y + 30, cardRight - cardLeft, 18);
        renderButton(guiGraphics, sheathEditorButtonBounds, "Edit Sheath Display", 0xFF688B72, 0x102015);
        guiGraphics.drawString(font, "Customize how your sheath appears to other players.", cardLeft, y + 58, 0xB8A48B, false);
    }

    private void renderHealthTab(GuiGraphics guiGraphics, int left, int top) {
        int bodyLeft = left + INNER_MARGIN;
        int bodyTop = top + BODY_TOP;
        int bodyRight = left + PANEL_WIDTH - INNER_MARGIN;
        int bodyBottom = top + PANEL_HEIGHT - BODY_BOTTOM_MARGIN;
        guiGraphics.fill(bodyLeft, bodyTop, bodyRight, bodyBottom, 0xAA15100E);
        guiGraphics.drawCenteredString(font, "Bone Health",
            (bodyLeft + bodyRight) / 2, bodyTop + 5, 0xF5D18A);

        if (minecraft == null || minecraft.player == null) {
            return;
        }

        int centerX = (bodyLeft + bodyRight) / 2;
        int previewBaseY = bodyBottom - 7;
        int previewScale = 68;
        guiGraphics.fill(centerX - 48, bodyTop + 18, centerX + 48, bodyBottom - 4, 0x55110C0A);

        HealthPreviewPlayer preview = ensureHealthPreviewPlayer();
        if (preview == null) {
            return;
        }

        preview.copyFrom(minecraft.player);
        preview.setPose(Pose.STANDING);
        preview.setXRot(0.0F);
        preview.setYRot(180.0F);
        preview.yBodyRot = 180.0F;
        preview.yHeadRot = 180.0F;
        preview.yBodyRotO = 180.0F;
        preview.yHeadRotO = 180.0F;
        preview.setOnGround(true);
        BoneStatusPreviewState.begin(minecraft.player, preview);
        try {
            InventoryScreen.renderEntityInInventory(guiGraphics, centerX, previewBaseY, previewScale,
                new Quaternionf().rotateZ((float) Math.PI), new Quaternionf(), preview);
        } finally {
            BoneStatusPreviewState.end();
        }

        drawBoneStatus(guiGraphics, minecraft.player, Bone.HEAD, bodyLeft + 6, bodyTop + 24);
        drawBoneStatus(guiGraphics, minecraft.player, Bone.BODY, bodyLeft + 6, bodyTop + 49);
        drawBoneStatus(guiGraphics, minecraft.player, Bone.LEFT_ARM, bodyLeft + 6, bodyTop + 74);
        drawBoneStatus(guiGraphics, minecraft.player, Bone.LEFT_LEG, bodyLeft + 6, bodyTop + 99);
        drawBoneStatus(guiGraphics, minecraft.player, Bone.RIGHT_ARM, bodyRight - 108, bodyTop + 74);
        drawBoneStatus(guiGraphics, minecraft.player, Bone.RIGHT_LEG, bodyRight - 108, bodyTop + 99);
    }

    private void drawBoneStatus(GuiGraphics guiGraphics, net.minecraft.world.entity.LivingEntity entity,
                                Bone bone, int x, int y) {
        BoneStatus status = BoneStatusManager.getBoneStatus(entity, bone);
        String boneName = bone.getNbtKey().replace('_', ' ');
        boneName = Character.toUpperCase(boneName.charAt(0)) + boneName.substring(1);
        Component label = Component.literal(boneName + ": " +
            status.name().toLowerCase(Locale.ROOT))
            .withStyle(style -> style.withColor(statusColor(status))
                .withItalic(status == BoneStatus.SEVERED));
        guiGraphics.drawString(font, label, x, y, statusColor(status));
    }

    private HealthPreviewPlayer ensureHealthPreviewPlayer() {
        if (minecraft == null || minecraft.level == null || minecraft.player == null) {
            healthPreviewPlayer = null;
            return null;
        }
        if (healthPreviewPlayer == null
            || !healthPreviewPlayer.getUUID().equals(minecraft.player.getUUID())) {
            healthPreviewPlayer = new HealthPreviewPlayer(minecraft.level, minecraft.player);
        }
        return healthPreviewPlayer;
    }

    private int statusColor(BoneStatus status) {
        return switch (status) {
            case HEALTHY -> 0x55FF55;
            case INJURED -> 0xFFFF55;
            case DISLOCATED -> 0xFFAA00;
            case BROKEN -> 0xFF5555;
            case INCAPACITATED -> 0xAA00AA;
            case SEVERED -> 0x550000;
        };
    }

    private static final class HealthPreviewPlayer extends RemotePlayer {
        private Player appearanceSource;

        private HealthPreviewPlayer(ClientLevel level, Player source) {
            super(level, source.getGameProfile());
            this.appearanceSource = source;
        }

        private void copyFrom(Player source) {
            appearanceSource = source;
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                setItemSlot(slot, source.getItemBySlot(slot).copy());
            }
        }

        @Override
        public boolean isModelPartShown(PlayerModelPart part) {
            return appearanceSource == null
                ? super.isModelPartShown(part)
                : appearanceSource.isModelPartShown(part);
        }
    }

    private void renderPassiveSkillsView(GuiGraphics guiGraphics, int bodyLeft, int bodyTop, int bodyRight, int bodyBottom) {
        passiveSkillsBackButtonBounds = new Rect2i(bodyLeft + 8, bodyTop + 8, 54, 18);
        renderButton(guiGraphics, passiveSkillsBackButtonBounds, "Back", 0xFF4A3B32, 0xF3E0C2);
        guiGraphics.drawString(font, "Passive Skills", bodyLeft + 72, bodyTop + 13, 0xF5D18A, false);
        guiGraphics.drawString(font, "Available Points: " + data.passiveSkillPoints(),
            bodyRight - 118, bodyTop + 13, 0xCBE7C8, false);

        if (data.passiveSkills().isEmpty()) {
            List<FormattedCharSequence> lines = new ArrayList<>();
            lines.addAll(font.split(Component.literal("No passive skills are available for " + data.role() + "."), bodyRight - bodyLeft - 24));
            int y = bodyTop + 38;
            for (FormattedCharSequence line : lines) {
                guiGraphics.drawString(font, line, bodyLeft + 12, y, 0xEADCC0, false);
                y += 10;
            }
            return;
        }

        int listTop = bodyTop + 36;
        int rowHeight = 45;
        int visible = Math.max(1, (bodyBottom - listTop - 8) / rowHeight);
        skillsScroll = clampScroll(skillsScroll, data.passiveSkills().size(), visible);

        guiGraphics.enableScissor(bodyLeft + 8, listTop, bodyRight - 10, bodyBottom - 6);
        for (int i = skillsScroll; i < Math.min(data.passiveSkills().size(), skillsScroll + visible); i++) {
            MeditationMenuData.PassiveSkillEntry skill = data.passiveSkills().get(i);
            int rowTop = listTop + (i - skillsScroll) * rowHeight;
            int rowLeft = bodyLeft + 10;
            int rowRight = bodyRight - 12;
            guiGraphics.fill(rowLeft, rowTop, rowRight, rowTop + rowHeight - 4, 0x88312420);
            int headerColor = skill.active() ? 0xCBE7C8 : 0xB8A48B;
            guiGraphics.drawString(font, skill.name(), rowLeft + 8, rowTop + 6, headerColor, false);
            String level = "Lv " + skill.level() + "/" + skill.maxLevel();
            guiGraphics.drawString(font, level, rowRight - 84, rowTop + 6, 0xF5D18A, false);

            Rect2i decrease = new Rect2i(rowRight - 38, rowTop + 4, 14, 14);
            Rect2i increase = new Rect2i(rowRight - 20, rowTop + 4, 14, 14);
            renderButton(guiGraphics, decrease, "-", skill.canDecrease() ? 0xFF6B5741 : 0xFF302820, skill.canDecrease() ? 0xF3E0C2 : 0x77706A);
            renderButton(guiGraphics, increase, "+", skill.canIncrease() ? 0xFF8A6A3E : 0xFF302820, skill.canIncrease() ? 0x1D1208 : 0x77706A);
            passiveSkillHitboxes.add(new PassiveSkillHitbox(decrease, skill.id(), -1, skill.canDecrease()));
            passiveSkillHitboxes.add(new PassiveSkillHitbox(increase, skill.id(), 1, skill.canIncrease()));

            guiGraphics.drawString(font, font.plainSubstrByWidth(skill.description(), rowRight - rowLeft - 18),
                rowLeft + 8, rowTop + 20, 0xEADCC0, false);
            guiGraphics.drawString(font, font.plainSubstrByWidth(skill.statusText(), rowRight - rowLeft - 18),
                rowLeft + 8, rowTop + 31, 0xB8A48B, false);
        }
        guiGraphics.disableScissor();
        renderScrollbar(guiGraphics, bodyRight - 8, listTop, bodyBottom - 8, data.passiveSkills().size(), visible, skillsScroll);
    }

    private void renderBuffsView(GuiGraphics guiGraphics, int bodyLeft, int bodyTop, int bodyRight, int bodyBottom) {
        buffsBackButtonBounds = new Rect2i(bodyLeft + 8, bodyTop + 8, 54, 18);
        renderButton(guiGraphics, buffsBackButtonBounds, "Back", 0xFF4A3B32, 0xF3E0C2);
        guiGraphics.drawString(font, "Buffs", bodyLeft + 72, bodyTop + 13, 0xF5D18A, false);
        guiGraphics.drawString(font, "Role: " + data.role(), bodyLeft + 12, bodyTop + 38, 0xEADCC0, false);
        guiGraphics.drawString(font, data.demonPlayer() ? "Slayer Rank: " + data.slayerRank() : "Rank: " + data.rank(),
            bodyLeft + 12, bodyTop + 50, 0xEADCC0, false);

        int listTop = bodyTop + 68;
        int rowHeight = 18;
        int visible = Math.max(1, (bodyBottom - listTop - 8) / rowHeight);
        if (data.buffs().isEmpty()) {
            guiGraphics.drawString(font, "This role and rank grant no potion buffs.", bodyLeft + 12, listTop, 0xB8A48B, false);
            return;
        }

        buffsScroll = clampScroll(buffsScroll, data.buffs().size(), visible);
        guiGraphics.enableScissor(bodyLeft + 8, listTop, bodyRight - 10, bodyBottom - 6);
        for (int i = buffsScroll; i < Math.min(data.buffs().size(), buffsScroll + visible); i++) {
            MeditationMenuData.BuffEntry buff = data.buffs().get(i);
            int rowY = listTop + (i - buffsScroll) * rowHeight;
            guiGraphics.drawString(font, buff.name(), bodyLeft + 12, rowY, 0xCBE7C8, false);
            String level = "Level " + buff.level();
            guiGraphics.drawString(font, level, bodyRight - 82, rowY, 0xF5D18A, false);
        }
        guiGraphics.disableScissor();
        renderScrollbar(guiGraphics, bodyRight - 8, listTop, bodyBottom - 8, data.buffs().size(), visible, buffsScroll);
    }

    private void renderButton(GuiGraphics guiGraphics, Rect2i bounds, String label, int fill, int textColor) {
        guiGraphics.fill(bounds.getX(), bounds.getY(), bounds.getX() + bounds.getWidth(), bounds.getY() + bounds.getHeight(), fill);
        guiGraphics.drawCenteredString(font, label, bounds.getX() + bounds.getWidth() / 2, bounds.getY() + 5, textColor);
    }

    private boolean isVerticallyVisible(Rect2i bounds, int top, int bottom) {
        return bounds.getY() + bounds.getHeight() > top && bounds.getY() < bottom;
    }

    private void renderScrollbar(GuiGraphics guiGraphics, int x, int top, int bottom, int total, int visible, int scroll) {
        guiGraphics.fill(x, top, x + 4, bottom, 0x55281F1A);
        if (total <= visible) {
            guiGraphics.fill(x, top, x + 4, bottom, 0xAA8A6A3E);
            return;
        }
        int height = Math.max(10, (bottom - top) * visible / total);
        int travel = (bottom - top) - height;
        int maxScroll = Math.max(1, total - visible);
        int knobTop = top + (travel * scroll / maxScroll);
        guiGraphics.fill(x, knobTop, x + 4, knobTop + height, 0xFFB08D55);
    }

    private List<Component> buildQuestTooltip(MeditationMenuData.QuestEntry quest) {
        List<Component> tooltip = new ArrayList<>();
        tooltip.add(Component.literal(quest.name()).withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal(quest.categoryLabel()).withStyle(style -> style.withColor(quest.categoryColor())));
        for (String line : quest.description()) {
            tooltip.add(Component.literal(line).withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.literal(quest.progressText()).withStyle(ChatFormatting.GREEN));
        return tooltip;
    }

    private SelectedEntry getSelectedEntry() {
        if (MeditationMenuService.SELECTED_TYPE_QUEST.equals(data.selectedType())) {
            for (MeditationMenuData.QuestEntry quest : data.quests()) {
                if (quest.id().equals(data.selectedId())) {
                    return new SelectedEntry(quest, null);
                }
            }
        }
        if (MeditationMenuService.SELECTED_TYPE_LOCATION.equals(data.selectedType())) {
            for (MeditationMenuData.LocationEntry location : data.locations()) {
                if (location.id().equals(data.selectedId())) {
                    return new SelectedEntry(null, location);
                }
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (int i = 0; i < tabBounds.size(); i++) {
                Rect2i rect = tabBounds.get(i);
                if (contains(rect, mouseX, mouseY)) {
                    Tab clickedTab = Tab.values()[i];
                    if (clickedTab == Tab.NAVIGATION && !data.navigationEnabled()) {
                        return true;
                    }
                    activeTab = clickedTab;
                    return true;
                }
            }
            if (activeTab == Tab.INFO) {
                for (InfoHitbox hitbox : infoHitboxes) {
                    if (contains(hitbox.rect, mouseX, mouseY)) {
                        toggleInfoSection(hitbox.id);
                        return true;
                    }
                }
            }
            if (activeTab == Tab.NAVIGATION) {
                for (EntryHitbox hitbox : waypointHitboxes) {
                    if (contains(hitbox.rect, mouseX, mouseY)) {
                        ModNetworking.sendToServer(new RequestMeditationWaypointPacket(
                            hitbox.type, hitbox.id));
                        return true;
                    }
                }
                for (EntryHitbox hitbox : questHitboxes) {
                    if (contains(hitbox.rect, mouseX, mouseY)) {
                        select(hitbox.type, hitbox.id);
                        return true;
                    }
                }
                for (EntryHitbox hitbox : locationHitboxes) {
                    if (contains(hitbox.rect, mouseX, mouseY)) {
                        select(hitbox.type, hitbox.id);
                        return true;
                    }
                }
            }
            if (activeTab == Tab.SKILLS) {
                if (passiveSkillsButtonBounds != null && contains(passiveSkillsButtonBounds, mouseX, mouseY)) {
                    passiveSkillsOpen = true;
                    buffsOpen = false;
                    skillsScroll = 0;
                    return true;
                }
                if (buffsButtonBounds != null && contains(buffsButtonBounds, mouseX, mouseY)) {
                    passiveSkillsOpen = false;
                    buffsOpen = true;
                    buffsScroll = 0;
                    return true;
                }
                if (passiveSkillsBackButtonBounds != null && contains(passiveSkillsBackButtonBounds, mouseX, mouseY)) {
                    passiveSkillsOpen = false;
                    skillsScroll = 0;
                    return true;
                }
                if (buffsBackButtonBounds != null && contains(buffsBackButtonBounds, mouseX, mouseY)) {
                    buffsOpen = false;
                    buffsScroll = 0;
                    return true;
                }
                if (passiveSkillsOpen) {
                    for (PassiveSkillHitbox hitbox : passiveSkillHitboxes) {
                        if (contains(hitbox.rect, mouseX, mouseY)) {
                            if (hitbox.enabled) {
                                ModNetworking.sendToServer(new AdjustPassiveSkillPacket(hitbox.skillId, hitbox.delta));
                            }
                            return true;
                        }
                    }
                }
                if (bloodDemonArtBuilderButtonBounds != null && contains(bloodDemonArtBuilderButtonBounds, mouseX, mouseY)) {
                    ModNetworking.sendToServer(new RequestBloodDemonArtBuilderPacket());
                    return true;
                }
            }
            if (activeTab == Tab.COSMETICS) {
                if (cosmeticsDemonEyesButtonBounds != null && contains(cosmeticsDemonEyesButtonBounds, mouseX, mouseY)) {
                    minecraft.setScreen(new DemonEyesCustomizationScreen(this, localDemonEyesIndex, localDemonEyesHue));
                    return true;
                }
                if (sheathEditorButtonBounds != null && contains(sheathEditorButtonBounds, mouseX, mouseY)) {
                    minecraft.setScreen(new SheathCustomizationScreen(this, localSheathPosition, localSheathTextureIndex,
                        localSheathTranslateX, localSheathTranslateY, localSheathTranslateZ,
                        localSheathRotateX, localSheathRotateY, localSheathRotateZ));
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollY) {
        int amount = scrollY > 0 ? -1 : 1;
        if (activeTab == Tab.INFO) {
            int left = (width - PANEL_WIDTH) / 2;
            int top = (height - PANEL_HEIGHT) / 2;
            int bodyLeft = left + INNER_MARGIN;
            int bodyTop = infoStatsTop(top);
            int bodyRight = left + PANEL_WIDTH - INNER_MARGIN;
            int bodyBottom = top + PANEL_HEIGHT - BODY_BOTTOM_MARGIN;
            if (mouseX >= bodyLeft && mouseX <= bodyRight && mouseY >= bodyTop && mouseY <= bodyBottom) {
                List<InfoRow> rows = flattenInfoRows(data.infoSections(), 0);
                int visible = Math.max(1, (bodyBottom - bodyTop - 16) / 10);
                infoScroll = clampScroll(infoScroll + amount, rows.size(), visible);
            }
        } else if (activeTab == Tab.NAVIGATION) {
            int left = (width - PANEL_WIDTH) / 2;
            int top = (height - PANEL_HEIGHT) / 2;
            int bodyTop = top + BODY_TOP;
            int bodyBottom = top + PANEL_HEIGHT - BODY_BOTTOM_MARGIN;
            int listLeft = left + INNER_MARGIN;
            int listRight = listLeft + 138;
            int gap = 10;
            int totalListHeight = bodyBottom - bodyTop;
            int questBoxHeight = Math.max(64, (totalListHeight - gap) / 2 - 10);
            int questBoxTop = bodyTop;
            int questBoxBottom = questBoxTop + questBoxHeight;
            int locationBoxTop = questBoxBottom + gap;

            if (mouseX >= listLeft && mouseX <= listRight) {
                if (mouseY >= questBoxTop && mouseY <= questBoxBottom) {
                    int visible = Math.max(1, (questBoxBottom - questBoxTop - 24) / ROW_HEIGHT);
                    questScroll = clampScroll(questScroll + amount, data.quests().size(), visible);
                } else if (mouseY >= locationBoxTop && mouseY <= bodyBottom) {
                    int visible = Math.max(1, (bodyBottom - locationBoxTop - 24) / ROW_HEIGHT);
                    locationScroll = clampScroll(locationScroll + amount, data.locations().size(), visible);
                }
            } else {
                // Detail pane scrolling
                int detailLeft = listRight + 10 + 8;
                int detailRight = left + PANEL_WIDTH - INNER_MARGIN;
                if (mouseX >= detailLeft && mouseX <= detailRight && mouseY >= bodyTop && mouseY <= bodyBottom) {
                    // Recalculate detail lines count for scroll clamping
                    SelectedEntry selected = getSelectedEntry();
                    if (selected != null) {
                        int lineCount = countDetailLines(selected, detailRight - detailLeft - 16);
                        int lineHeight = 10;
                        int detailHeight = bodyBottom - bodyTop - 16;
                        int visible = Math.max(1, detailHeight / lineHeight);
                        detailScroll = clampScroll(detailScroll + amount, lineCount, visible);
                    }
                }
            }
        } else {
            int left = (width - PANEL_WIDTH) / 2;
            int top = (height - PANEL_HEIGHT) / 2;
            int bodyLeft = left + INNER_MARGIN;
            int bodyTop = top + BODY_TOP;
            int bodyRight = left + PANEL_WIDTH - INNER_MARGIN;
            int bodyBottom = top + PANEL_HEIGHT - BODY_BOTTOM_MARGIN;
            if (mouseX >= bodyLeft && mouseX <= bodyRight && mouseY >= bodyTop && mouseY <= bodyBottom) {
                if (passiveSkillsOpen) {
                    int visible = Math.max(1, (bodyBottom - (bodyTop + 36) - 8) / 45);
                    skillsScroll = clampScroll(skillsScroll + amount, data.passiveSkills().size(), visible);
                } else if (buffsOpen) {
                    int visible = Math.max(1, (bodyBottom - (bodyTop + 68) - 8) / 18);
                    buffsScroll = clampScroll(buffsScroll + amount, data.buffs().size(), visible);
                } else if (data.demonPlayer()) {
                    int clipTop = bodyTop + 16;
                    int clipBottom = bodyBottom - 12;
                    int visible = Math.max(1, clipBottom - clipTop);
                    skillsScroll = clampScroll(skillsScroll + amount * 10, DEMON_CUSTOMIZATION_CONTENT_HEIGHT, visible);
                } else {
                    List<FormattedCharSequence> wrappedLines = wrapLines(List.of("Role: " + data.role(), "Rank: " + data.rank(), "", "Passive Skills and current buffs are available from the buttons above."),
                        bodyRight - bodyLeft - 20);
                    int visible = Math.max(1, (bodyBottom - bodyTop - 68) / 10);
                    skillsScroll = clampScroll(skillsScroll + amount, wrappedLines.size(), visible);
                }
            }
        }
        return true;
    }

    public void updateLocalDemonEyesStyle(int demonEyesIndex, int demonEyesHue) {
        this.localDemonEyesIndex = demonEyesIndex;
        this.localDemonEyesHue = demonEyesHue;
    }

    public void updateLocalSheathCosmetics(SwordDisplayConfig.SwordDisplayPosition position, int textureIndex,
                                           double translateX, double translateY, double translateZ,
                                           double rotateX, double rotateY, double rotateZ) {
        localSheathPosition = position;
        localSheathTextureIndex = textureIndex;
        localSheathTranslateX = translateX;
        localSheathTranslateY = translateY;
        localSheathTranslateZ = translateZ;
        localSheathRotateX = rotateX;
        localSheathRotateY = rotateY;
        localSheathRotateZ = rotateZ;
    }

    private SwordDisplayConfig.SwordDisplayPosition parseSheathPosition(String value) {
        try {
            return SwordDisplayConfig.SwordDisplayPosition.valueOf(value);
        } catch (IllegalArgumentException exception) {
            return SwordDisplayConfig.position;
        }
    }

    private void toggleInfoSection(String id) {
        if (!expandedInfoSections.add(id)) {
            expandedInfoSections.remove(id);
        }
    }

    private int infoStatsTop(int top) {
        return top + BODY_TOP + (data.slayerExperienceVisible()
            ? (data.slayerExperienceQuestRequirement().isBlank() ? 62 : 74)
            : 48);
    }

    private List<InfoRow> flattenInfoRows(List<MeditationMenuData.InfoSection> sections, int depth) {
        List<InfoRow> rows = new ArrayList<>();
        for (MeditationMenuData.InfoSection section : sections) {
            rows.add(new InfoRow(section, depth));
            if (!section.children().isEmpty() && expandedInfoSections.contains(section.id())) {
                rows.addAll(flattenInfoRows(section.children(), depth + 1));
            }
        }
        return rows;
    }

    private List<FormattedCharSequence> wrapLines(List<String> lines, int width) {
        List<FormattedCharSequence> wrapped = new ArrayList<>();
        for (String line : lines) {
            if (line.isBlank()) {
                wrapped.add(FormattedCharSequence.EMPTY);
                continue;
            }
            wrapped.addAll(font.split(Component.literal(line), width));
        }
        return wrapped;
    }

    private List<FormattedCharSequence> prefixWrappedLines(List<String> lines, String prefix, int width) {
        List<FormattedCharSequence> wrapped = new ArrayList<>();
        for (String line : lines) {
            wrapped.addAll(font.split(Component.literal(prefix + line), width));
        }
        return wrapped;
    }

    private int drawWrappedBlock(GuiGraphics guiGraphics, List<FormattedCharSequence> lines, int x, int y, int width, int bottom, int color) {
        int cursorY = y;
        for (FormattedCharSequence line : lines) {
            if (cursorY + 10 > bottom) {
                break;
            }
            guiGraphics.drawString(font, line, x, cursorY, color, false);
            cursorY += 10;
        }
        return cursorY;
    }

    private int countDetailLines(SelectedEntry selected, int width) {
        int count = 0;
        // Title
        count += font.split(Component.literal(selected.title()), width).size() + 1; // +1 for spacer

        if (selected.quest != null) {
            // Progress
            count += font.split(Component.literal(selected.quest.progressText()), width - 26).size() + 1;
            
            // Description
            List<String> desc = new ArrayList<>();
            String currentQuestName = null;
            for (String line : selected.quest.description()) {
                if (line.startsWith("Current Quest: ")) {
                    currentQuestName = line.substring("Current Quest: ".length());
                } else {
                    desc.add(line);
                }
            }
            count += wrapLines(desc, width).size();
            
            if (currentQuestName != null && !currentQuestName.isBlank()) {
                count += 1 + font.split(Component.literal(currentQuestName), width).size(); // header + lines
            }
            
            // Rewards header + lines
            count += 1 + prefixWrappedLines(selected.quest.rewards(), "- ", width).size();
        } else {
            count += font.split(Component.literal(selected.location.description()), width - 24).size();
        }
        return count;
    }

    private int clampScroll(int value, int total, int visible) {
        return Math.max(0, Math.min(value, Math.max(0, total - visible)));
    }

    private void select(String type, String id) {
        ModNetworking.sendToServer(new SelectMeditationTargetPacket(type, id));
        MeditationMenuScreen newScreen = new MeditationMenuScreen(new MeditationMenuData(
            data.role(),
            data.rank(),
            data.slayerRank(),
            data.muzanBlood(),
            data.humansConsumed(),
            data.kizukiRank(),
            data.infoSections(),
            data.quests().stream().map(quest -> new MeditationMenuData.QuestEntry(
                quest.id(),
                quest.name(),
                quest.categoryLabel(),
                quest.categoryColor(),
                quest.description(),
                quest.rewards(),
                quest.progressText(),
                quest.completed(),
                MeditationMenuService.SELECTED_TYPE_QUEST.equals(type) && quest.id().equals(id)
            )).toList(),
            data.locations().stream().map(location -> new MeditationMenuData.LocationEntry(
                location.id(),
                location.name(),
                location.description(),
                MeditationMenuService.SELECTED_TYPE_LOCATION.equals(type) && location.id().equals(id)
            )).toList(),
            data.passiveSkills(),
            data.passiveSkillPoints(),
            data.buffs(),
            type,
            id,
            data.demonPlayer(),
            data.navigationEnabled(),
            data.slayerExperienceVisible(),
            data.slayerExperience(),
            data.slayerExperienceProgress(),
            data.slayerExperienceRequired(),
            data.nextSlayerRank(),
            data.slayerExperienceQuestRequirement(),
            localDemonEyesIndex,
            localDemonEyesHue,
            localSheathPosition.name(), localSheathTextureIndex,
            localSheathTranslateX, localSheathTranslateY, localSheathTranslateZ,
            localSheathRotateX, localSheathRotateY, localSheathRotateZ
        ));
        newScreen.activeTab = Tab.NAVIGATION;
        minecraft.setScreen(newScreen);
    }

    private boolean contains(Rect2i rect, double mouseX, double mouseY) {
        return mouseX >= rect.getX() && mouseX <= rect.getX() + rect.getWidth() &&
            mouseY >= rect.getY() && mouseY <= rect.getY() + rect.getHeight();
    }

    private enum Tab {
        INFO("Info"),
        NAVIGATION("Navigation"),
        SKILLS("Skills"),
        COSMETICS("Cosmetics"),
        HEALTH("Health");

        private final String label;

        Tab(String label) {
            this.label = label;
        }
    }

    private record EntryHitbox(Rect2i rect, String type, String id) {
    }

    private record InfoHitbox(Rect2i rect, String id) {
    }

    private record PassiveSkillHitbox(Rect2i rect, String skillId, int delta, boolean enabled) {
    }

    private record InfoRow(MeditationMenuData.InfoSection section, int depth) {
    }

    private record SelectedEntry(MeditationMenuData.QuestEntry quest, MeditationMenuData.LocationEntry location) {
        String title() {
            return quest != null ? quest.name() : location.name();
        }
    }

    private List<FormattedCharSequence> buildPassiveSkillScrollLines(int width) {
        List<FormattedCharSequence> lines = new ArrayList<>();
        if (data.passiveSkills().isEmpty()) {
            lines.addAll(font.split(Component.literal("No passive skills are available for " + data.role() + "."), width));
            return lines;
        }
        for (MeditationMenuData.PassiveSkillEntry skill : data.passiveSkills()) {
            String level = skill.maxLevel() > 1 ? " Lv " + skill.level() + "/" + skill.maxLevel() : "";
            lines.add(Component.literal(skill.name() + level).getVisualOrderText());
            lines.addAll(font.split(Component.literal(skill.description()), width));
            lines.addAll(font.split(Component.literal(skill.statusText()), width));
            lines.add(FormattedCharSequence.EMPTY);
        }
        return lines;
    }
}
