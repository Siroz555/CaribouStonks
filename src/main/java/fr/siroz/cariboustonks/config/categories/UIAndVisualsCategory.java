package fr.siroz.cariboustonks.config.categories;

import dev.isxander.yacl3.api.ButtonOption;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.controller.ColorControllerBuilder;
import dev.isxander.yacl3.api.controller.FloatSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import fr.siroz.cariboustonks.config.Config;
import fr.siroz.cariboustonks.core.module.waypoint.Waypoint;
import fr.siroz.cariboustonks.core.skyblock.data.hypixel.bazaar.BazaarPriceType;
import fr.siroz.cariboustonks.platform.context.PlayerContext;
import fr.siroz.cariboustonks.platform.context.WorldContext;
import fr.siroz.cariboustonks.screens.HudConfigScreen;
import fr.siroz.cariboustonks.screens.mobtracking.MobTrackingScreen;
import fr.siroz.cariboustonks.screens.quicknavigation.QuickNavigationScreen;
import fr.siroz.cariboustonks.util.render.AnimationUtil;
import java.awt.Color;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

@SuppressWarnings("checkstyle:linelength")
public class UIAndVisualsCategory extends AbstractCategory {

	public UIAndVisualsCategory(Config defaults, Config current) {
		super(defaults, current);
	}

	@Override
	public ConfigCategory create() {
		return ConfigCategory.createBuilder()
				.name(Component.literal("UI & Visuals"))
				.tooltip(Component.literal("User Interface and Visual Settings"))
				.option(Option.<Boolean>createBuilder()
						.name(Component.literal("NPC dialogue/Prompt - Click anywhere to accept NPCs dialogue/prompt"))
						.description(OptionDescription.of(
								Component.literal("If enabled, you have a window of 10 seconds to Click anywhere on Screen to accept NPCs dialogue/prompt"),
								Component.literal(SPACE + "Does not work when there are multiple possible choices").withStyle(ChatFormatting.YELLOW)))
						.binding(defaults.uiAndVisuals.chatPrompt.clickAnywhereOnScreenToAcceptPrompt,
								() -> current.uiAndVisuals.chatPrompt.clickAnywhereOnScreenToAcceptPrompt,
								newValue -> current.uiAndVisuals.chatPrompt.clickAnywhereOnScreenToAcceptPrompt = newValue)
						.controller(this::createBooleanController)
						.build())
				.option(Option.<Boolean>createBuilder()
						.name(Component.literal("Highlight Selected Pet in the Pet Menu"))
						.description(OptionDescription.of(
								Component.literal("Highlight the current equipped pet in the Pet's Menu.")))
						.binding(defaults.uiAndVisuals.highlightSelectedPet,
								() -> current.uiAndVisuals.highlightSelectedPet,
								newValue -> current.uiAndVisuals.highlightSelectedPet = newValue)
						.controller(this::createBooleanController)
						.build())
				.option(Option.<Boolean>createBuilder()
						.name(Component.literal("Abiphone Favorite Contacts"))
						.description(OptionDescription.of(
								Component.literal("Create and highlight contacts in your Abiphone Menu.")))
						.binding(defaults.uiAndVisuals.abiphoneFavoriteContacts,
								() -> current.uiAndVisuals.abiphoneFavoriteContacts,
								newValue -> current.uiAndVisuals.abiphoneFavoriteContacts = newValue)
						.controller(this::createBooleanController)
						.build())
				.option(Option.<Boolean>createBuilder()
						.name(Component.literal("Rare Drops Visual Effect"))
						.description(OptionDescription.of(
								Component.literal("Play a visual effect triggered upon obtaining Rare Drops."),
								Component.literal(SPACE + "Available for:"),
								Component.literal(" - Slayers RNG loots").withStyle(ChatFormatting.DARK_PURPLE),
								Component.literal(" - Mythological Ritual (Rare loots)").withStyle(ChatFormatting.DARK_GREEN),
								Component.literal(" - Fishing (Rare loots)").withStyle(ChatFormatting.AQUA),
								Component.literal(" - Mining (Mineshaft)").withStyle(ChatFormatting.DARK_AQUA)))
						.binding(defaults.uiAndVisuals.rareDropVisualEffect,
								() -> current.uiAndVisuals.rareDropVisualEffect,
								newValue -> current.uiAndVisuals.rareDropVisualEffect = newValue)
						.controller(this::createBooleanController)
						.build())
				.option(Option.<Boolean>createBuilder()
						.name(Component.literal("Storage Preview - Ender Chests & Backpacks"))
						.description(OptionDescription.of(
								Component.literal("When you hover your mouse over Ender Chests or Backpacks in the Storage, you'll see a preview of their contents.")))
						.binding(defaults.uiAndVisuals.storagePreview,
								() -> current.uiAndVisuals.storagePreview,
								newValue -> current.uiAndVisuals.storagePreview = newValue)
						.controller(this::createBooleanController)
						.build())
				.option(Option.<Boolean>createBuilder()
						.name(Component.literal("Personal Compactor Highlighter"))
						.description(OptionDescription.of(
								Component.literal("Highlight items in all Personal Compactor, those that are enabled in Green and those that are Disabled in Red.")))
						.binding(defaults.uiAndVisuals.personalCompactorHighlighter,
								() -> current.uiAndVisuals.personalCompactorHighlighter,
								newValue -> current.uiAndVisuals.personalCompactorHighlighter = newValue)
						.controller(this::createBooleanController)
						.build())
				.option(Option.<Boolean>createBuilder()
						.name(Component.literal("Selected Bait Highlight in Sack"))
						.description(OptionDescription.of(
								Component.literal("Highlight the Selected Bait in your Bait Sack.")))
						.binding(defaults.uiAndVisuals.baitSackHighlighter,
								() -> current.uiAndVisuals.baitSackHighlighter,
								newValue -> current.uiAndVisuals.baitSackHighlighter = newValue)
						.controller(this::createBooleanController)
						.build())
				.group(OptionGroup.createBuilder()
						.name(Component.literal("Quick Navigation Buttons").withStyle(ChatFormatting.BOLD))
						.description(OptionDescription.of(
								Component.literal("Quick Navigation settings")))
						.collapsed(false)
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Enable Quick Navigation Buttons"))
								.description(OptionDescription.of(
										Component.literal("Displays buttons around in-game inventories that allow you to perform actions."),
										Component.literal("Teleporting to an Island or opening another Menu, for quick navigation or access."),
										Component.literal(SPACE + "You can use “/cariboustonks quickNavigation” for the config.").withStyle(ChatFormatting.ITALIC)))
								.binding(defaults.uiAndVisuals.quickNavigation.enabled,
										() -> current.uiAndVisuals.quickNavigation.enabled,
										newValue -> current.uiAndVisuals.quickNavigation.enabled = newValue)
								.controller(this::createBooleanController)
								.build())
						.option(ButtonOption.createBuilder()
								.name(Component.literal("Quick Navigation Config"))
								.text(Component.literal(WorldContext.isAvailable() ? "Open" : "Must be in a World!"))
								.available(WorldContext.isAvailable())
								.action((screen, _) -> this.openScreen(QuickNavigationScreen.create(screen)))
								.build())
						.build())
				.group(OptionGroup.createBuilder()
						.name(Component.literal("Item Rarity Background").withStyle(ChatFormatting.BOLD))
						.description(OptionDescription.of(
								Component.literal("Item Rarity Background settings")))
						.collapsed(false)
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Enable Item Rarity Background"))
								.description(OptionDescription.of(
										Component.literal("Displays a colored background based on the Rarity of the items.")))
								.binding(defaults.uiAndVisuals.itemRarityBackground.enabled,
										() -> current.uiAndVisuals.itemRarityBackground.enabled,
										newValue -> current.uiAndVisuals.itemRarityBackground.enabled = newValue)
								.controller(this::createBooleanController)
								.build())
						.option(Option.<Float>createBuilder()
								.name(Component.literal("Item Rarity Background Opacity"))
								.description(OptionDescription.of(
										Component.literal("Control the Opacity of the color, to display a more or less pronounced shade of the color.")))
								.binding(defaults.uiAndVisuals.itemRarityBackground.opacity,
										() -> current.uiAndVisuals.itemRarityBackground.opacity,
										newValue -> current.uiAndVisuals.itemRarityBackground.opacity = newValue)
								.controller(opt -> FloatSliderControllerBuilder.create(opt)
										.range(0.1f, 1f)
										.step(0.05f)
										.formatValue(f -> Component.nullToEmpty(String.format("%.2f", f))))
								.build())
						.build())
				.group(OptionGroup.createBuilder()
						.name(Component.literal("Deployable").withStyle(ChatFormatting.BOLD))
						.description(OptionDescription.of(
								Component.literal(""),
								Component.literal(SPACE + ".").withStyle(ChatFormatting.RED)))
						.collapsed(false)
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Enable Deployable"))
								.description(OptionDescription.of(
										Component.literal("Once activated, deployable such as Power Orbs, Flares and Personal will be displayed in a HUD with their respective timer.")))
								.binding(defaults.uiAndVisuals.deployables.enabled,
										() -> current.uiAndVisuals.deployables.enabled,
										newValue -> current.uiAndVisuals.deployables.enabled = newValue)
								.controller(this::createBooleanController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Deployable - HUD"))
								.description(OptionDescription.of(
										Component.literal("If Deployable is enabled, this allows you to view all active deployable close to you along with their respective timer."),
										Component.literal(SPACE + "Only one type of deployable can be displayed at a time. However, multiple types may still appear, such as a Black Hole with a Plasmaflux Power Orb.").withStyle(ChatFormatting.YELLOW)))
								.binding(defaults.uiAndVisuals.deployables.hud.showHud,
										() -> current.uiAndVisuals.deployables.hud.showHud,
										newValue -> current.uiAndVisuals.deployables.hud.showHud = newValue)
								.controller(this::createYesNoController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Deployable - Detect > Power Orbs"))
								.description(OptionDescription.of(
										Component.literal("If Deployable is enabled, this allows you to detect Power Orbs:"),
										Component.literal(SPACE),
										Component.literal("- Mana Flux").withStyle(ChatFormatting.BLUE),
										Component.literal("- Overflux").withStyle(ChatFormatting.DARK_PURPLE),
										Component.literal("- Plasmaflux").withStyle(ChatFormatting.LIGHT_PURPLE),
										Component.literal("- Umberella").withStyle(ChatFormatting.BLUE),
										Component.literal("- Titanium Lantern").withStyle(ChatFormatting.BLUE),
										Component.literal("- Glacite Lantern").withStyle(ChatFormatting.DARK_PURPLE),
										Component.literal("- Will-o'-wisp").withStyle(ChatFormatting.GOLD)))
								.binding(defaults.uiAndVisuals.deployables.detectPowerOrbs,
										() -> current.uiAndVisuals.deployables.detectPowerOrbs,
										newValue -> current.uiAndVisuals.deployables.detectPowerOrbs = newValue)
								.controller(this::createYesNoController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Deployable - Detect > Flares").append(BETA))
								.description(OptionDescription.of(
										Component.literal("If Deployable is enabled, this allows you to detect Flares:"),
										Component.literal(SPACE),
										Component.literal("- Alert Flare").withStyle(ChatFormatting.BLUE),
										Component.literal("- SOS Flare").withStyle(ChatFormatting.DARK_PURPLE),
										Component.literal(SPACE + "[!] Flares detection is experimental.").withStyle(ChatFormatting.GOLD)))
								.binding(defaults.uiAndVisuals.deployables.detectFlares,
										() -> current.uiAndVisuals.deployables.detectFlares,
										newValue -> current.uiAndVisuals.deployables.detectFlares = newValue)
								.controller(this::createYesNoController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Deployable - Detect > Personal"))
								.description(OptionDescription.of(
										Component.literal("If Deployable is enabled, this allows you to detect Personal Deployable:"),
										Component.literal(SPACE),
										Component.literal("- Black Hole").withStyle(ChatFormatting.DARK_PURPLE)))
								.binding(defaults.uiAndVisuals.deployables.detectPersonals,
										() -> current.uiAndVisuals.deployables.detectPersonals,
										newValue -> current.uiAndVisuals.deployables.detectPersonals = newValue)
								.controller(this::createYesNoController)
								.build())
						.build())
				.group(OptionGroup.createBuilder()
						.name(Component.literal("Mob Tracking").withStyle(ChatFormatting.BOLD))
						.description(OptionDescription.of(
								Component.literal("Mob Tracking combines features that allow you to view information about a specific Mob in real time."),
								Component.literal(SPACE + "Allow the display of mob health and other information in a custom Boss Bar or via a HUD. Also allows you to be alerted when a mob spawns.")))
						.collapsed(false)
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Enable Mob Tracking"))
								.description(OptionDescription.of(
										Component.literal("Once activated, mobs such as Slayers, rare fishing mobs, and others will be displayed in the form of a Boss Bar or HUD."),
										Component.literal("The display shows the life and other information of the mob being tracked in real time."),
										Component.literal(SPACE + "You can disable “Show in Boss Bar” or “Show in HUD” and enable only spawn notifications or highlighting."),
										Component.literal(SPACE + "Each mob can be activated or deactivated, display an alert, highlighted, in the dedicated menu.").withStyle(ChatFormatting.GREEN)))
								.binding(defaults.uiAndVisuals.mobTracking.tracking,
										() -> current.uiAndVisuals.mobTracking.tracking,
										newValue -> current.uiAndVisuals.mobTracking.tracking = newValue)
								.controller(this::createBooleanController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Mob Tracking - Boss Bar"))
								.description(OptionDescription.of(
										Component.literal("If Mob Tracking is enabled, this allows you to view the highest Mob Tracking in a custom Boss Bar.")))
								.binding(defaults.uiAndVisuals.mobTracking.showInBossBar,
										() -> current.uiAndVisuals.mobTracking.showInBossBar,
										newValue -> current.uiAndVisuals.mobTracking.showInBossBar = newValue)
								.controller(this::createYesNoController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Mob Tracking - HUD"))
								.description(OptionDescription.of(
										Component.literal("If Mob Tracking is enabled, this allows you to view all Mob Tracking in a HUD.")))
								.binding(defaults.uiAndVisuals.mobTracking.hud.showInHud,
										() -> current.uiAndVisuals.mobTracking.hud.showInHud,
										newValue -> current.uiAndVisuals.mobTracking.hud.showInHud = newValue)
								.controller(this::createYesNoController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Mob Tracking - Slayer Boss"))
								.description(OptionDescription.of(
										Component.literal("If Mob Tracking is enabled, this allows you to view Slayer Boss information.")))
								.binding(defaults.uiAndVisuals.mobTracking.enableSlayer,
										() -> current.uiAndVisuals.mobTracking.enableSlayer,
										newValue -> current.uiAndVisuals.mobTracking.enableSlayer = newValue)
								.controller(this::createYesNoController)
								.build())
						.option(Option.<String>createBuilder()
								.name(Component.literal("Mob Tracking - Spawn Message"))
								.description(OptionDescription.of(
										Component.literal("If Mob Tracking is enabled, this allows you to customize the spawn message. Supports Minecraft color codes (§c, §b, etc)."),
										Component.literal(SPACE + "Note: The message appears just above the mob's name; it does not contain the mob's name.").withStyle(ChatFormatting.YELLOW)))
								.binding(defaults.uiAndVisuals.mobTracking.spawnMessage,
										() -> current.uiAndVisuals.mobTracking.spawnMessage,
										newValue -> current.uiAndVisuals.mobTracking.spawnMessage = newValue)
								.controller(StringControllerBuilder::create)
								.build())
						.option(Option.<Color>createBuilder()
								.name(Component.literal("Mob Tracking - Glowing Color"))
								.description(OptionDescription.of(
										Component.literal("Change the Glowing color"),
										Component.literal(SPACE + "Note: Must be enabled in the Mob Tracking menu for each desired entity").withStyle(ChatFormatting.GOLD)))
								.binding(defaults.uiAndVisuals.mobTracking.highlightColor,
										() -> current.uiAndVisuals.mobTracking.highlightColor,
										newValue -> current.uiAndVisuals.mobTracking.highlightColor = newValue)
								.controller(ColorControllerBuilder::create)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Mob Tracking - Spawn Sound"))
								.description(OptionDescription.of(
										Component.literal("If Mob Tracking is enabled, this allows a sound to be played."),
										Component.literal(SPACE + "The sound is not played for the Slayers. You can enable the “Notify when spawned” option in the dedicated menu.")))
								.binding(defaults.uiAndVisuals.mobTracking.playSoundWhenSpawn,
										() -> current.uiAndVisuals.mobTracking.playSoundWhenSpawn,
										newValue -> current.uiAndVisuals.mobTracking.playSoundWhenSpawn = newValue)
								.controller(this::createYesNoController)
								.build())
						.option(ButtonOption.createBuilder()
								.name(Component.literal("Mob Tracking - Configure each tracked mob"))
								.text(Component.literal("Open"))
								.action((screen, _) -> this.openScreen(MobTrackingScreen.create(screen)))
								.build())
						.build())
				.group(OptionGroup.createBuilder()
						.name(Component.literal("TabList Widgets Extractor").withStyle(ChatFormatting.BOLD))
						.description(OptionDescription.of(
								Component.literal("Widgets Extractor")))
						.collapsed(false)
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Enable Widgets Extractor"))
								.description(OptionDescription.of(
										Component.literal("Allows you to extract widgets from the TabList and display them as a HUD."),
										Component.literal("Check each widget below, and make sure to enable the widgets on the islands whenever you want using /widgets"),
										Component.literal(SPACE + "Currently, the HUD display is a single view; if multiple widgets are enabled, they will all be displayed one after another.").withStyle(ChatFormatting.GOLD)))
								.binding(defaults.uiAndVisuals.tabListWidget.hud.enabled,
										() -> current.uiAndVisuals.tabListWidget.hud.enabled,
										newValue -> {
											current.uiAndVisuals.tabListWidget.hud.enabled = newValue;
											if (newValue) {
												PlayerContext.sendMessageWithPrefix(Component.literal("[Widgets Extractor] Currently, the HUD display is a single view; if multiple widgets are enabled, they will all be displayed one after another.").withStyle(ChatFormatting.RED));
												PlayerContext.sendMessageWithPrefix(Component.literal("[Widgets Extractor] You must enable or disable widgets on each desired Island via /widgets").withStyle(ChatFormatting.GOLD));
											}
										})
								.controller(this::createBooleanController)
								.build())
						.option(Option.<String>createBuilder()
								.name(Component.literal("Add custom Widgets"))
								.description(OptionDescription.of(
										Component.literal("Allows you to add custom widgets."),
										Component.literal("Enter the widget name, followed by a §f§lcomma (,) §r§fto add additional names if you want multiple widgets. Leave this field blank if you don't want custom widgets."),
										Component.literal(SPACE + "§f§lFor example: §dJacob's Contest, Event Tracker"),
										Component.literal(SPACE + "§eNames are displayed in bold before the “:”, such as “§d§nJacob's Contest§r§e: 1m 16s”")))
								.binding(defaults.uiAndVisuals.tabListWidget.customWidgets,
										() -> current.uiAndVisuals.tabListWidget.customWidgets,
										newValue -> current.uiAndVisuals.tabListWidget.customWidgets = newValue)
								.controller(StringControllerBuilder::create)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Widget > Bestiary"))
								.description(OptionDescription.of(
										Component.literal("")))
								.binding(defaults.uiAndVisuals.tabListWidget.bestiary,
										() -> current.uiAndVisuals.tabListWidget.bestiary,
										newValue -> current.uiAndVisuals.tabListWidget.bestiary = newValue)
								.controller(this::createYesNoController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Widget > Slayer"))
								.description(OptionDescription.of(
										Component.literal("")))
								.binding(defaults.uiAndVisuals.tabListWidget.slayer,
										() -> current.uiAndVisuals.tabListWidget.slayer,
										newValue -> current.uiAndVisuals.tabListWidget.slayer = newValue)
								.controller(this::createYesNoController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Widget > Pet"))
								.description(OptionDescription.of(
										Component.literal("")))
								.binding(defaults.uiAndVisuals.tabListWidget.pet,
										() -> current.uiAndVisuals.tabListWidget.pet,
										newValue -> current.uiAndVisuals.tabListWidget.pet = newValue)
								.controller(this::createYesNoController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Widget > Pickaxe Ability"))
								.description(OptionDescription.of(
										Component.literal("")))
								.binding(defaults.uiAndVisuals.tabListWidget.pickaxeAbility,
										() -> current.uiAndVisuals.tabListWidget.pickaxeAbility,
										newValue -> current.uiAndVisuals.tabListWidget.pickaxeAbility = newValue)
								.controller(this::createYesNoController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Widget > Pity"))
								.description(OptionDescription.of(
										Component.literal("")))
								.binding(defaults.uiAndVisuals.tabListWidget.pity,
										() -> current.uiAndVisuals.tabListWidget.pity,
										newValue -> current.uiAndVisuals.tabListWidget.pity = newValue)
								.controller(this::createYesNoController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Widget > Commissions"))
								.description(OptionDescription.of(
										Component.literal("")))
								.binding(defaults.uiAndVisuals.tabListWidget.commissions,
										() -> current.uiAndVisuals.tabListWidget.commissions,
										newValue -> current.uiAndVisuals.tabListWidget.commissions = newValue)
								.controller(this::createYesNoController)
								.build())
						.build())
				.group(OptionGroup.createBuilder()
						.name(Component.literal("Sacks Overlay").append(BETA).withStyle(ChatFormatting.BOLD))
						.description(OptionDescription.of(
								Component.literal("Sacks overlays settings")))
						.collapsed(false)
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Enable Sacks Overlay"))
								.description(OptionDescription.of(
										Component.literal("Displays an Overlay in the Sack menus listing the items inside."),
										Component.literal(SPACE + "- Displays the total value of an item and its quantity"),
										Component.literal("- Displays the item stored and the max capacity"),
										Component.literal("- Displays the total value of the sack"),
										Component.literal("- Sort by highest price"),
										Component.literal(SPACE + "Note: NPC prices are not supported, and the Gemstone Sack and Rune Sack are not fully supported.").withStyle(ChatFormatting.GOLD)))
								.binding(defaults.uiAndVisuals.sacksOverlay.enabled,
										() -> current.uiAndVisuals.sacksOverlay.enabled,
										newValue -> current.uiAndVisuals.sacksOverlay.enabled = newValue)
								.controller(this::createBooleanController)
								.build())
						.option(Option.<Integer>createBuilder()
								.name(Component.literal("Sacks Overlay - Max Lines"))
								.description(OptionDescription.of(
										Component.literal("Allows to control the number of items to display in the Sacks Overlay.")))
								.binding(defaults.uiAndVisuals.sacksOverlay.listSize,
										() -> current.uiAndVisuals.sacksOverlay.listSize,
										newValue -> current.uiAndVisuals.sacksOverlay.listSize = newValue)
								.controller(opt -> IntegerSliderControllerBuilder.create(opt)
										.range(5, 32)
										.step(1))
								.build())
						.option(Option.<Float>createBuilder()
								.name(Component.literal("Sacks Overlay - Scale"))
								.description(OptionDescription.of(
										Component.literal("Scale the Display of the Sacks Overlay.")))
								.binding(defaults.uiAndVisuals.sacksOverlay.scale,
										() -> current.uiAndVisuals.sacksOverlay.scale,
										newValue -> current.uiAndVisuals.sacksOverlay.scale = newValue)
								.controller(opt -> FloatSliderControllerBuilder.create(opt)
										.range(0.5f, 2.5f)
										.step(0.1f)
										.formatValue(d -> Component.nullToEmpty("x " + String.format("%.1f", d))))
								.build())
						.option(Option.<BazaarPriceType>createBuilder()
								.name(Component.literal("Sacks Overlay - Bazaar Price Type"))
								.description(OptionDescription.of(
										Component.literal("Select the type of price from the Bazaar for the Sacks Overlay"),
										Component.literal(SPACE + "BUY :").withStyle(ChatFormatting.UNDERLINE),
										Component.literal(SPACE + "Show the Insta-Buy / Best Sell Order"),
										Component.literal(SPACE + "SELL :").withStyle(ChatFormatting.UNDERLINE),
										Component.literal(SPACE + "Show the Insta-Sell / Best Buy Order")))
								.binding(defaults.uiAndVisuals.sacksOverlay.priceType,
										() -> current.uiAndVisuals.sacksOverlay.priceType,
										newValue -> current.uiAndVisuals.sacksOverlay.priceType = newValue)
								.controller(this::createEnumCyclingController)
								.build())
						.build())
				.group(OptionGroup.createBuilder()
						.name(Component.literal("Colored Enchantments").withStyle(ChatFormatting.BOLD))
						.description(OptionDescription.of(
								Component.literal("Colored enchantments in the item tooltips.")))
						.collapsed(false)
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Colored Enchantments - Show max"))
								.description(OptionDescription.of(
										Component.literal("Show max Enchantments with a color.")))
								.binding(defaults.uiAndVisuals.coloredEnchantment.showMaxEnchants,
										() -> current.uiAndVisuals.coloredEnchantment.showMaxEnchants,
										newValue -> current.uiAndVisuals.coloredEnchantment.showMaxEnchants = newValue)
								.controller(this::createBooleanController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Colored Enchantments - Show max in Rainbow"))
								.description(OptionDescription.of(
										Component.literal("Change the color of maxed enchantments to an" + SPACE),
										AnimationUtil.applyRainbow("animated Rainbow gradient o/"),
										Component.literal("(As an example)").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)))
								.binding(defaults.uiAndVisuals.coloredEnchantment.maxEnchantsRainbow,
										() -> current.uiAndVisuals.coloredEnchantment.maxEnchantsRainbow,
										newValue -> current.uiAndVisuals.coloredEnchantment.maxEnchantsRainbow = newValue)
								.controller(this::createBooleanController)
								.build())
						.option(Option.<Color>createBuilder()
								.name(Component.literal("Colored Enchantments - Max Color"))
								.description(OptionDescription.of(
										Component.literal("Change the color for the max Enchantments."),
										Component.literal(SPACE + "Warning: If the Rainbow is activated, the color will not be applied.").withStyle(ChatFormatting.YELLOW)))
								.binding(defaults.uiAndVisuals.coloredEnchantment.maxEnchantsColor,
										() -> current.uiAndVisuals.coloredEnchantment.maxEnchantsColor,
										newValue -> current.uiAndVisuals.coloredEnchantment.maxEnchantsColor = newValue)
								.controller(ColorControllerBuilder::create)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Colored Enchantments - Show good"))
								.description(OptionDescription.of(
										Component.literal("Show good Enchantments with a color.")))
								.binding(defaults.uiAndVisuals.coloredEnchantment.showGoodEnchants,
										() -> current.uiAndVisuals.coloredEnchantment.showGoodEnchants,
										newValue -> current.uiAndVisuals.coloredEnchantment.showGoodEnchants = newValue)
								.controller(this::createBooleanController)
								.build())
						.option(Option.<Color>createBuilder()
								.name(Component.literal("Colored Enchantments - Good Color"))
								.description(OptionDescription.of(
										Component.literal("Change the color for the good Enchantments.")))
								.binding(defaults.uiAndVisuals.coloredEnchantment.goodEnchantsColor,
										() -> current.uiAndVisuals.coloredEnchantment.goodEnchantsColor,
										newValue -> current.uiAndVisuals.coloredEnchantment.goodEnchantsColor = newValue)
								.controller(ColorControllerBuilder::create)
								.build())
						.build())
				.group(OptionGroup.createBuilder()
						.name(Component.literal("Waypoints shared between players").withStyle(ChatFormatting.BOLD))
						.description(OptionDescription.of(
								Component.literal("Control Waypoint display when players share their position in Chat"),
								Component.literal("Use /sendCoords to share your Position in the Chat!").withStyle(ChatFormatting.GREEN)))
						.collapsed(false)
						.option(ButtonOption.createBuilder()
								.name(Component.literal("Share your Position"))
								.text(Component.literal("/sendCoords"))
								.description(OptionDescription.of(
										Component.literal("Use /sendCoords to share your Position in the Chat!").withStyle(ChatFormatting.GREEN)))
								.action((_, _) -> {})
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Share your Position with Area"))
								.description(OptionDescription.of(
										Component.literal("When you share your position, this displays your coordinates and the area where you are.")))
								.binding(defaults.uiAndVisuals.sharedPositionWaypoint.shareWithArea,
										() -> current.uiAndVisuals.sharedPositionWaypoint.shareWithArea,
										newValue -> current.uiAndVisuals.sharedPositionWaypoint.shareWithArea = newValue)
								.controller(this::createBooleanController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Enable Waypoint Share display"))
								.description(OptionDescription.of(
										Component.literal("When a player shares his position in the chat, a Waypoint is created."),
										Component.literal(SPACE + "This is automatic, no interaction is required.").withStyle(ChatFormatting.ITALIC)))
								.binding(defaults.uiAndVisuals.sharedPositionWaypoint.enabled,
										() -> current.uiAndVisuals.sharedPositionWaypoint.enabled,
										newValue -> current.uiAndVisuals.sharedPositionWaypoint.enabled = newValue)
								.controller(this::createBooleanController)
								.build())
						.option(Option.<Integer>createBuilder()
								.name(Component.literal("Waypoint display time"))
								.description(OptionDescription.of(
										Component.literal("Controls the waypoint display time in seconds.")))
								.binding(defaults.uiAndVisuals.sharedPositionWaypoint.showTime,
										() -> current.uiAndVisuals.sharedPositionWaypoint.showTime,
										newValue -> current.uiAndVisuals.sharedPositionWaypoint.showTime = newValue)
								.controller(opt -> createIntegerSecondesController(opt, 256))
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Waypoint in Rainbow mode"))
								.description(OptionDescription.of(
										Component.literal("If enabled, the Waypoint displayed will be in Rainbow mode. Deactivating this option allows you to choose the color in the next option.")))
								.binding(defaults.uiAndVisuals.sharedPositionWaypoint.rainbow,
										() -> current.uiAndVisuals.sharedPositionWaypoint.rainbow,
										newValue -> current.uiAndVisuals.sharedPositionWaypoint.rainbow = newValue)
								.controller(this::createBooleanController)
								.build())
						.option(Option.<Waypoint.Type>createBuilder()
								.name(Component.literal("Waypoint Type"))
								.description(OptionDescription.of(
										Component.literal("Change the display type of the Waypoint."),
										Component.literal(SPACE + "Types:"),
										Component.literal(SPACE + " BEAM:").withStyle(ChatFormatting.UNDERLINE),
										Component.literal(SPACE + " Colored beacon beam"),
										Component.literal(SPACE + " WAYPOINT:").withStyle(ChatFormatting.UNDERLINE),
										Component.literal(SPACE + " Combines a beacon beam with a box at its base"),
										Component.literal(SPACE + " OUTLINED_WAYPOINT:").withStyle(ChatFormatting.UNDERLINE),
										Component.literal(SPACE + " Similar to WAYPOINT but with an outlined box"),
										Component.literal(SPACE + " HIGHLIGHT:").withStyle(ChatFormatting.UNDERLINE),
										Component.literal(SPACE + " Highlight with an outlined box"),
										Component.literal(SPACE + " OUTLINE:").withStyle(ChatFormatting.UNDERLINE),
										Component.literal(SPACE + " Creates only an outline around the target")))
								.binding(defaults.uiAndVisuals.sharedPositionWaypoint.type,
										() -> current.uiAndVisuals.sharedPositionWaypoint.type,
										newValue -> current.uiAndVisuals.sharedPositionWaypoint.type = newValue)
								.controller(this::createEnumCyclingController)
								.build())
						.option(Option.<Color>createBuilder()
								.name(Component.literal("Waypoint color"))
								.description(OptionDescription.of(
										Component.literal("If the Waypoint is not in Rainbow mode, selects the Waypoint color.")))
								.binding(defaults.uiAndVisuals.sharedPositionWaypoint.color,
										() -> current.uiAndVisuals.sharedPositionWaypoint.color,
										newValue -> current.uiAndVisuals.sharedPositionWaypoint.color = newValue)
								.controller(ColorControllerBuilder::create)
								.build())
						.build())
				.group(OptionGroup.createBuilder()
						.name(Component.literal("Overlay").withStyle(ChatFormatting.BOLD))
						.collapsed(false)
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Etherwarp Teleport Target"))
								.description(OptionDescription.of(
										Component.literal("Shows the block you will teleport to with the Etherwarp Transmission ability."),
										Component.literal("A color will appear depending on whether teleportation is possible, whether it is not possible to teleport, or whether you are blocked by something you can interact with."),
										Component.literal(SPACE + "⬜️ : Success").withStyle(ChatFormatting.GREEN),
										Component.literal("⬜️ : Interaction blocked").withStyle(ChatFormatting.GOLD),
										Component.literal("⬜️ : Too far away").withStyle(ChatFormatting.DARK_PURPLE),
										Component.literal("⬜️ : Occupied").withStyle(ChatFormatting.RED)))
								.binding(defaults.uiAndVisuals.overlay.etherWarp,
										() -> current.uiAndVisuals.overlay.etherWarp,
										newValue -> current.uiAndVisuals.overlay.etherWarp = newValue)
								.controller(this::createBooleanController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Etherwarp Teleport Target - Zoom"))
								.description(OptionDescription.of(
										Component.literal("Creates a slight zoom effect toward the teleport target."),
										Component.literal(SPACE + "The Etherwarp Teleport Target option must be enabled").withStyle(ChatFormatting.YELLOW)))
								.binding(defaults.uiAndVisuals.overlay.etherWarpZoom,
										() -> current.uiAndVisuals.overlay.etherWarpZoom,
										newValue -> current.uiAndVisuals.overlay.etherWarpZoom = newValue)
								.controller(this::createYesNoController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Etherwarp Teleport Target - Title Message"))
								.description(OptionDescription.of(
										Component.literal("Displays a “!!!” in the center of the screen that clearly and colorfully explains what is preventing teleportation."),
										Component.empty().append(Component.literal(SPACE + "“!” ").withStyle(ChatFormatting.GOLD)).append(Component.literal(": Interaction blocked")),
										Component.empty().append(Component.literal(SPACE + "“!!” ").withStyle(ChatFormatting.DARK_PURPLE)).append(Component.literal(": Too far away")),
										Component.empty().append(Component.literal(SPACE + "“!!!” ").withStyle(ChatFormatting.RED)).append(Component.literal(": Occupied")),
										Component.literal(SPACE + "The Etherwarp Teleport Target option must be enabled").withStyle(ChatFormatting.YELLOW)))
								.binding(defaults.uiAndVisuals.overlay.etherWarpSubtitle,
										() -> current.uiAndVisuals.overlay.etherWarpSubtitle,
										newValue -> current.uiAndVisuals.overlay.etherWarpSubtitle = newValue)
								.controller(this::createYesNoController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Show Gyrokinetic Wand Radius"))
								.description(OptionDescription.of(
										Component.literal("Display an Overlay for the Gyrokinetic Wand radius.")))
								.binding(defaults.uiAndVisuals.overlay.gyrokineticWand,
										() -> current.uiAndVisuals.overlay.gyrokineticWand,
										newValue -> current.uiAndVisuals.overlay.gyrokineticWand = newValue)
								.controller(this::createBooleanController)
								.build())
						.build())
				.group(OptionGroup.createBuilder()
						.name(Component.literal("Party Chat").withStyle(ChatFormatting.BOLD))
						.description(OptionDescription.of(
								Component.literal("Party chat options.")))
						.collapsed(false)
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Enable Party Chat coloring"))
								.description(OptionDescription.of(
										Component.literal("Change the color of messages in Party chat.")))
								.binding(defaults.chat.chatParty.chatPartyColored,
										() -> current.chat.chatParty.chatPartyColored,
										newValue -> current.chat.chatParty.chatPartyColored = newValue)
								.controller(this::createBooleanController)
								.build())
						.option(Option.<Color>createBuilder()
								.name(Component.literal("Color of party messages"))
								.description(OptionDescription.of(
										Component.literal("Color to be applied to Party messages.")))
								.binding(defaults.chat.chatParty.chatPartyColor,
										() -> current.chat.chatParty.chatPartyColor,
										newValue -> current.chat.chatParty.chatPartyColor = newValue)
								.controller(ColorControllerBuilder::create)
								.build())
						.build())
				.group(OptionGroup.createBuilder()
						.name(Component.literal("Guild Chat").withStyle(ChatFormatting.BOLD))
						.description(OptionDescription.of(
								Component.literal("Guild chat options.")))
						.collapsed(false)
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Enable Guild Chat coloring"))
								.description(OptionDescription.of(
										Component.literal("Change the color of messages in Guild chat.")))
								.binding(defaults.chat.chatGuild.chatGuildColored,
										() -> current.chat.chatGuild.chatGuildColored,
										newValue -> current.chat.chatGuild.chatGuildColored = newValue)
								.controller(this::createBooleanController)
								.build())
						.option(Option.<Color>createBuilder()
								.name(Component.literal("Color of guild messages"))
								.description(OptionDescription.of(
										Component.literal("Color to be applied to Guild messages.")))
								.binding(defaults.chat.chatGuild.chatGuildColor,
										() -> current.chat.chatGuild.chatGuildColor,
										newValue -> current.chat.chatGuild.chatGuildColor = newValue)
								.controller(ColorControllerBuilder::create)
								.build())
						.build())
				.group(OptionGroup.createBuilder()
						.name(Component.literal("HUD").withStyle(ChatFormatting.BOLD))
						.description(OptionDescription.of(
								Component.literal("HUD on the screen")))
						.collapsed(false)
						.option(ButtonOption.createBuilder()
								.name(Component.literal("Changing HUD positions"))
								.text(Component.literal("Open"))
								.action((screen, _) -> this.openScreen(HudConfigScreen.create(screen)))
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Ping"))
								.description(OptionDescription.of(
										Component.literal("Display Ping in a Hud.")))
								.binding(defaults.uiAndVisuals.pingHud.enabled,
										() -> current.uiAndVisuals.pingHud.enabled,
										newValue -> current.uiAndVisuals.pingHud.enabled = newValue)
								.controller(this::createBooleanController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Fps"))
								.description(OptionDescription.of(
										Component.literal("Display FPS in a Hud.")))
								.binding(defaults.uiAndVisuals.fpsHud.enabled,
										() -> current.uiAndVisuals.fpsHud.enabled,
										newValue -> current.uiAndVisuals.fpsHud.enabled = newValue)
								.controller(this::createBooleanController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Tps"))
								.description(OptionDescription.of(
										Component.literal("Display TPS in a Hud.")))
								.binding(defaults.uiAndVisuals.tpsHud.enabled,
										() -> current.uiAndVisuals.tpsHud.enabled,
										newValue -> current.uiAndVisuals.tpsHud.enabled = newValue)
								.controller(this::createBooleanController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Day"))
								.description(OptionDescription.of(
										Component.literal("Display the current Day of the World in a Hud.")))
								.binding(defaults.uiAndVisuals.dayHud.enabled,
										() -> current.uiAndVisuals.dayHud.enabled,
										newValue -> current.uiAndVisuals.dayHud.enabled = newValue)
								.controller(this::createBooleanController)
								.build())
						.build())
				.build();
	}
}
