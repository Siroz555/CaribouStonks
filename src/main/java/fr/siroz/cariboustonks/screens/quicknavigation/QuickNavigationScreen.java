package fr.siroz.cariboustonks.screens.quicknavigation;

import com.mojang.blaze3d.platform.InputConstants;
import fr.siroz.cariboustonks.CaribouStonks;
import fr.siroz.cariboustonks.core.model.NavigationSlotModel;
import fr.siroz.cariboustonks.core.module.color.Color;
import fr.siroz.cariboustonks.core.module.color.Colors;
import fr.siroz.cariboustonks.features.ui.navigation.NavigationDefaults;
import fr.siroz.cariboustonks.features.ui.navigation.NavigationIconResolver;
import fr.siroz.cariboustonks.features.ui.navigation.NavigationIconType;
import fr.siroz.cariboustonks.features.ui.navigation.NavigationTabs;
import fr.siroz.cariboustonks.features.ui.navigation.QuickNavigationFeature;
import fr.siroz.cariboustonks.platform.context.PlayerContext;
import fr.siroz.cariboustonks.screens.CaribousStonksScreen;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Configuration des 14 boutons de {@link QuickNavigationFeature}.
 * <p>
 * À gauche : la disposition réelle ("7" onglets en haut, "7" en bas) pour choisir le slot.
 * À droite : l'éditeur du slot sélectionné (nom, commande, source + valeur de l'icône, + aperçu)
 */
public class QuickNavigationScreen extends CaribousStonksScreen {
	private static final int MAP_WIDTH = NavigationTabs.TABS_PER_ROW * NavigationTabs.TAB_SPACING + 1;
	private static final int GAP = 16;
	private static final int MARGIN = 8;
	private static final int EDITOR_MIN_WIDTH = 150;
	private static final int EDITOR_MAX_WIDTH = 224;
	private static final int CONTENT_TOP = 36;
	private static final int PANEL_Y = CONTENT_TOP + NavigationTabs.TAB_SPACING;
	private static final int FIELD_HEIGHT = 20;
	private static final int PREVIEW_SPACING = 6;

	private static final int TEXT_COLOR_DEFAULT = Color.fromHexString("#E0E0E0").asInt();
	private static final int TEXT_COLOR_INVALID = Colors.RED_RGB;

	private final @Nullable Screen parent;
	private final QuickNavigationFeature feature;
	private final List<NavigationSlotModel> original;
	private final List<NavigationSlotModel> draft;
	// Résultat brut du resolver par slot, null = valeur vide ou invalide
	private final @Nullable ItemStack[] resolvedIcons = new ItemStack[NavigationTabs.SLOT_COUNT];
	private final ItemStack missingIcon = NavigationIconResolver.fallback();

	private int selected = 0;
	private boolean loadingEditor = false; // anti-boucle, EditBox#setValue déclenche son responder
	private int mapX;
	private int panelHeight;

	private final NavigationSlotWidget[] slotWidgets = new NavigationSlotWidget[NavigationTabs.SLOT_COUNT];
	private StringWidget slotHeader;
	private EditBox nameBox;
	private EditBox commandBox;
	private CycleButton<NavigationIconType> typeButton;
	private EditBox valueBox;
	private ItemPreviewWidget preview;
	private ItemSuggestionsWidget suggestions;
	private @Nullable SuggestionSource skyBlockSource;

	private QuickNavigationScreen(@Nullable Screen parent) {
		super(Component.literal("Quick Navigation").withStyle(ChatFormatting.BOLD));
		this.parent = parent;
		this.feature = CaribouStonks.features().getFeature(QuickNavigationFeature.class);
		this.original = this.feature.getSlotsSnapshot();
		this.draft = new ArrayList<>(original);
		for (int i = 0; i < draft.size(); i++) {
			resolvedIcons[i] = NavigationIconResolver.resolve(draft.get(i));
		}
	}

	public static @NonNull QuickNavigationScreen create(@Nullable Screen parent) {
		return new QuickNavigationScreen(parent);
	}

	@Override
	protected void onInit() {
		int editorWidth = Math.clamp(this.width - 2 * MARGIN - MAP_WIDTH - GAP, EDITOR_MIN_WIDTH, EDITOR_MAX_WIDTH);
		this.mapX = Math.max(0, (this.width - (MAP_WIDTH + GAP + editorWidth)) / 2);
		int editorX = mapX + MAP_WIDTH + GAP;

		LinearLayout editor = createEditor(editorWidth);
		editor.setPosition(editorX, CONTENT_TOP);
		editor.visitWidgets(this::addRenderableWidget);

		suggestions = this.addRenderableOnly(new ItemSuggestionsWidget(this.font, this::applySuggestion));
		suggestions.setPosition(valueBox.getX(), valueBox.getY() + valueBox.getHeight() + 1);
		suggestions.setWidth(editorWidth);

		createSlotTabs(editor.getHeight());
		createFooter();

		for (int i = 0; i < NavigationTabs.SLOT_COUNT; i++) {
			refreshSlotWidget(i);
		}
		loadEditor();
	}

	private LinearLayout createEditor(int editorWidth) {
		slotHeader = new StringWidget(Component.empty(), this.font);

		nameBox = new EditBox(this.font, editorWidth, FIELD_HEIGHT, Component.literal("Name").withStyle(ChatFormatting.WHITE));
		nameBox.setMaxLength(32);
		nameBox.setHint(Component.literal("Tooltip shown on hover").withStyle(ChatFormatting.DARK_GRAY));
		nameBox.setResponder(this::onNameChanged);

		commandBox = new EditBox(this.font, editorWidth, FIELD_HEIGHT, Component.literal("Command").withStyle(ChatFormatting.WHITE));
		commandBox.setMaxLength(96);
		commandBox.setHint(Component.literal("Example: 'pets' or '/pets'").withStyle(ChatFormatting.DARK_GRAY));
		commandBox.setResponder(this::onCommandChanged);

		int iconFieldWidth = editorWidth - ItemPreviewWidget.SIZE - PREVIEW_SPACING;

		typeButton = CycleButton.<NavigationIconType>builder(
						type -> Component.literal(type.label()),
						() -> draft.get(selected).iconType())
				.withValues(NavigationIconType.values())
				.displayOnlyValue()
				.create(0, 0, iconFieldWidth, FIELD_HEIGHT, Component.empty(), (_, type) -> onTypeChanged(type));

		valueBox = new EditBox(this.font, iconFieldWidth, FIELD_HEIGHT, Component.literal("Icon value").withStyle(ChatFormatting.WHITE));
		valueBox.setMaxLength(2048);
		valueBox.setResponder(this::onValueChanged);

		preview = new ItemPreviewWidget();

		// Source + valeur empilées (20 + 4 + 20 = 44), à côté de l'aperçu (44)
		LinearLayout iconFields = LinearLayout.vertical().spacing(4);
		iconFields.addChild(typeButton);
		iconFields.addChild(valueBox);

		LinearLayout iconRow = LinearLayout.horizontal().spacing(PREVIEW_SPACING);
		iconRow.addChild(iconFields);
		iconRow.addChild(preview);

		LinearLayout editor = LinearLayout.vertical().spacing(1);
		editor.addChild(slotHeader, s -> s.alignHorizontallyLeft().paddingBottom(4));
		editor.addChild(label("Name"), LayoutSettings::alignHorizontallyLeft);
		editor.addChild(nameBox);
		editor.addChild(label("Command"), s -> s.alignHorizontallyLeft().paddingTop(6));
		editor.addChild(commandBox);
		editor.addChild(label("Icon"), s -> s.alignHorizontallyLeft().paddingTop(6));
		editor.addChild(iconRow);
		editor.arrangeElements();
		return editor;
	}

	private StringWidget label(String text) {
		return new StringWidget(Component.literal(text).withStyle(ChatFormatting.GRAY), this.font);
	}

	private void createSlotTabs(int contentHeight) {
		// Disposition réelle des onglets, ceux en bas chevauchent de 1px
		// Le panneau prend la hauteur de l'éditeur et aussi les tabs

		this.panelHeight = contentHeight - 2 * NavigationTabs.TAB_SPACING;
		int bottomTabY = PANEL_Y + panelHeight - 1;

		for (int i = 0; i < NavigationTabs.SLOT_COUNT; i++) {
			NavigationSlotWidget widget = new NavigationSlotWidget(i, this::selectSlot);
			int x = mapX + i % NavigationTabs.TABS_PER_ROW * NavigationTabs.TAB_SPACING;
			widget.setPosition(x, NavigationTabs.isTop(i) ? CONTENT_TOP : bottomTabY);
			slotWidgets[i] = this.addRenderableWidget(widget);
		}
	}

	private void createFooter() {
		GridLayout grid = new GridLayout();
		grid.defaultCellSetting().paddingHorizontal(5).paddingVertical(2);

		GridLayout.RowHelper adder = grid.createRowHelper(2);
		int buttonWidth = Math.clamp((this.width - 30) / 2, 80, 150);

		adder.addChild(Button.builder(Component.literal("Clear slot"), _ -> clearSlot())
				.width(buttonWidth)
				.tooltip(Tooltip.create(Component.literal("Empty slots are not shown in game")))
				.build());
		adder.addChild(Button.builder(Component.literal("Reset slot"), _ -> resetSlot())
				.width(buttonWidth)
				.tooltip(Tooltip.create(Component.literal("Restore the default of this slot")))
				.build());
		adder.addChild(Button.builder(CommonComponents.GUI_CANCEL, _ -> close()).width(buttonWidth).build());
		adder.addChild(Button.builder(CommonComponents.GUI_DONE, _ -> saveAndClose()).width(buttonWidth).build());

		grid.arrangeElements();
		FrameLayout.centerInRectangle(grid, 0, this.height - 64, this.width, 64);
		grid.visitWidgets(this::addRenderableWidget);
	}

	@Override
	public void onRender(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
		suggestions.visible = valueBox.isFocused() && suggestions.hasSuggestions();
		super.onRender(guiGraphics, mouseX, mouseY, delta);
		guiGraphics.centeredText(this.font, this.title, this.width / 2, 16, Colors.WHITE.asInt());
	}

	@Override
	public void extractBackground(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractBackground(graphics, mouseX, mouseY, delta);
		int x = mapX;
		int y = PANEL_Y;
		int w = MAP_WIDTH;
		int h = panelHeight;

		// Fake inventaire MC avec les couleurs, a quelque chose prêt...
		graphics.fill(x, y, x + w, y + h, 0xFF000000);
		graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF555555);
		graphics.fill(x + 1, y + 1, x + w - 2, y + h - 2, 0xFFFFFFFF);
		graphics.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0xFFC6C6C6);

		graphics.text(this.font, Component.literal("Inventory").withStyle(ChatFormatting.GREEN), x + 8, y + 8, Colors.WHITE_RGB);
		graphics.text(this.font, Component.literal("Select a slot to edit it").withStyle(ChatFormatting.GREEN), x + 8, y + 22, Colors.WHITE_RGB);
	}

	@Override
	public boolean keyPressed(@NonNull KeyEvent input) {
		if (valueBox.isFocused() && suggestions.hasSuggestions()) {
			int key = input.input();
			if (key == InputConstants.KEY_DOWN) {
				suggestions.moveHighlight(1);
				return true;
			}
			if (key == InputConstants.KEY_UP) {
				suggestions.moveHighlight(-1);
				return true;
			}
			if (key == InputConstants.KEY_TAB || key == InputConstants.KEY_RETURN || key == InputConstants.KEY_NUMPADENTER) {
				return suggestions.pickHighlighted();
			}
		}
		return super.keyPressed(input);
	}

	@Override
	public boolean onMouseClicked(MouseButtonEvent click, boolean doubled) {
		// Pas un enfant du screen (addRenderableOnly), donc en premier
		if (suggestions.mouseClicked(click, doubled)) return true;
		return super.onMouseClicked(click, doubled);
	}

	@Override
	public void close() {
		if (!isDirty()) {
			this.openScreen(parent);
			return;
		}
		this.openScreen(new ConfirmScreen(
				discard -> this.openScreen(discard ? parent : this),
				CONFIRM_SCREEN_UNSAVED_CHANGE,
				CONFIRM_SCREEN_PROMPT,
				CONFIRM_SCREEN_QUIT_MESSAGE,
				CommonComponents.GUI_CANCEL
		));
	}

	private boolean isDirty() {
		return !draft.equals(original);
	}

	private void saveAndClose() {
		feature.updateSlots(draft);
		if (!feature.saveSlots()) {
			PlayerContext.sendErrorMessage("Unable to save Quick Navigation, check the logs", false);
		}
		this.openScreen(parent);
	}

	private void selectSlot(int index) {
		if (index == selected) return;

		int previous = selected;
		selected = index;
		refreshSlotWidget(previous);
		refreshSlotWidget(selected);
		this.setFocused(null);
		loadEditor();
	}

	private void clearSlot() {
		updateDraft(NavigationSlotModel.EMPTY, true);
		loadEditor();
	}

	private void resetSlot() {
		updateDraft(NavigationDefaults.forSlot(selected), true);
		loadEditor();
	}

	private void loadEditor() {
		NavigationSlotModel slot = draft.get(selected);
		loadingEditor = true;
		// Pour recopier le slot select dans les widgets de l'éditeur
		try {
			nameBox.setValue(slot.name());
			commandBox.setValue(slot.command());
			typeButton.setValue(slot.iconType());
			valueBox.setValue(slot.iconValue());
		} finally {
			loadingEditor = false;
		}

		String row = NavigationTabs.isTop(selected) ? "Top row" : "Bottom row";
		Component header = Component.literal("Slot " + (selected + 1) + " - " + row).withStyle(ChatFormatting.WHITE);
		slotHeader.setMessage(header);
		// le layout pose x, donc il ne bouge pas (aligné à gauche), donc largeur = text : x
		slotHeader.setWidth(this.font.width(header));
		valueBox.setHint(Component.literal(slot.iconType().hint()).withStyle(ChatFormatting.DARK_GRAY));
		refreshIconFeedback();
		refreshSuggestions();
	}

	private void onNameChanged(String name) {
		if (loadingEditor) return;
		updateDraft(draft.get(selected).withName(name), false);
	}

	private void onCommandChanged(String command) {
		if (loadingEditor) return;
		updateDraft(draft.get(selected).withCommand(command), false);
	}

	private void onTypeChanged(NavigationIconType type) {
		NavigationSlotModel slot = draft.get(selected);
		updateDraft(slot.withIcon(type, slot.iconValue()), true);
		valueBox.setHint(Component.literal(type.hint()).withStyle(ChatFormatting.DARK_GRAY));
		refreshSuggestions();
	}

	private void onValueChanged(String value) {
		if (loadingEditor) return;
		NavigationSlotModel slot = draft.get(selected);
		updateDraft(slot.withIcon(slot.iconType(), value), true);
		refreshSuggestions();
	}

	private void applySuggestion(String itemId) {
		valueBox.setValue(itemId);
	}

	private void updateDraft(NavigationSlotModel updated, boolean iconChanged) {
		draft.set(selected, updated);
		// Si c'est vrai, l'icône doit être re-résolue, juste pour éviter de recréer à chaque lettre
		if (iconChanged) {
			resolvedIcons[selected] = NavigationIconResolver.resolve(updated);
			refreshIconFeedback();
		}
		refreshSlotWidget(selected);
	}

	private void refreshSlotWidget(int index) {
		NavigationSlotModel slot = draft.get(index);
		ItemStack icon = slot.isEmpty() ? null : (resolvedIcons[index] != null ? resolvedIcons[index] : missingIcon);
		slotWidgets[index].update(slot, icon, index == selected);
	}

	private void refreshIconFeedback() {
		boolean blank = draft.get(selected).iconValue().isBlank();
		ItemStack resolved = resolvedIcons[selected];

		preview.update(resolved, blank);
		valueBox.setTextColor(!blank && resolved == null ? TEXT_COLOR_INVALID : TEXT_COLOR_DEFAULT);
	}

	private void refreshSuggestions() {
		SuggestionSource source = switch (draft.get(selected).iconType()) {
			case VANILLA -> SuggestionSource.vanilla();
			case SKYBLOCK -> resolveSkyBlockSource();
			case SKULL -> null;
		};
		if (source == null) {
			suggestions.clear();
			return;
		}

		// Évite la liste déborde en bas de l'écran sur les petits écrans, ça marche, mais pas vraiment
		int rows = Math.clamp((this.height - 4 - suggestions.getY()) / ItemSuggestionsWidget.ROW_HEIGHT, 1, ItemSuggestionsWidget.MAX_ROWS);
		suggestions.setQuery(valueBox.getValue(), rows, source);
	}

	private @Nullable SuggestionSource resolveSkyBlockSource() {
		// Tant que les données ne sont pas chargées l'ensemble est vide, pas de mémo
		if (skyBlockSource == null) {
			Set<String> ids = NavigationIconResolver.skyBlockItemIds();
			if (ids.isEmpty()) return null;
			skyBlockSource = SuggestionSource.skyBlock(ids);
		}
		return skyBlockSource;
	}
}
