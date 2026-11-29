package fr.siroz.cariboustonks.config.categories;

import dev.isxander.yacl3.api.ButtonOption;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.LabelOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.controller.ColorControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import fr.siroz.cariboustonks.config.Config;
import fr.siroz.cariboustonks.platform.context.PlayerContext;
import java.awt.Color;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

@SuppressWarnings("checkstyle:linelength")
public class MiscCategory extends AbstractCategory {

    public MiscCategory(Config defaults, Config current) {
        super(defaults, current);
    }

    @Override
    public ConfigCategory create() {
        return ConfigCategory.createBuilder()
                .name(Component.literal("Misc"))
                .tooltip(Component.literal("Miscellaneous Settings"))
				.option(ButtonOption.createBuilder()
						.name(Component.literal("Highlighter"))
						.text(Component.literal("/highlighter <addEntity|addName>"))
						.action((screen, _) -> {
							PlayerContext.sendMessageWithPrefix(Component.literal("Use /highlighter <addEntity|addName> <?>").withStyle(ChatFormatting.GREEN));
							screen.onClose();
						})
						.build())
				.option(Option.<Color>createBuilder()
						.name(Component.literal("Highlighter - Mob color"))
						.description(OptionDescription.of(
								Component.literal("Change the color of the highlighter mob command (/highlighter <addEntity|addName>).")))
						.binding(defaults.misc.highlighterColor,
								() -> current.misc.highlighterColor,
								newValue -> current.misc.highlighterColor = newValue)
						.controller(ColorControllerBuilder::create)
						.build())
				.option(Option.<Boolean>createBuilder()
						.name(Component.literal("Highlighter - Middle Click"))
						.description(OptionDescription.of(
								Component.literal("Highlights entities with the same name by middle-clicking on an entity.")))
						.binding(defaults.misc.highlighterMiddleClick,
								() -> current.misc.highlighterMiddleClick,
								newValue -> current.misc.highlighterMiddleClick = newValue)
						.controller(this::createBooleanController)
						.build())
				.option(LabelOption.create(Component.literal("Bestiary Tracker").withStyle(ChatFormatting.BOLD)))
				.option(Option.<Boolean>createBuilder()
						.name(Component.literal("Enable Bestiary Tracker"))
						.description(OptionDescription.of(
								Component.literal("Displays a HUD that tracks your Bestiary kill progress, showing:"),
								Component.literal("- Kills/h").withStyle(ChatFormatting.RED),
								Component.literal("- ETA to the next tier").withStyle(ChatFormatting.YELLOW),
								Component.literal(SPACE + "A minimum number of kills is required before the HUD is displayed. Maxed Bestiary is ignored.").withStyle(ChatFormatting.GOLD),
								Component.literal(SPACE + "Important: It is essential that the Hypixel “Bestiary” Widget in your TabList be enabled. (/widgets > Bestiary)").withStyle(ChatFormatting.RED)))
						.binding(defaults.misc.bestiaryTracker.trackerHud.enabled,
								() -> current.misc.bestiaryTracker.trackerHud.enabled,
								newValue -> current.misc.bestiaryTracker.trackerHud.enabled = newValue)
						.controller(this::createBooleanController)
						.build())
				.option(Option.<Integer>createBuilder()
						.name(Component.literal("Bestiary Tracker - Max Displayed Entries"))
						.description(OptionDescription.of(
								Component.literal("If Bestiary Tracker is enabled, allows you to control the number of bestiary entries displayed in the HUD")))
						.binding(defaults.misc.bestiaryTracker.maxDisplayedEntries,
								() -> current.misc.bestiaryTracker.maxDisplayedEntries,
								newValue -> current.misc.bestiaryTracker.maxDisplayedEntries = newValue)
						.controller(opt -> IntegerSliderControllerBuilder.create(opt)
								.range(1, 20)
								.step(1))
						.build())
				.option(LabelOption.create(Component.empty()))
				.option(Option.<Boolean>createBuilder()
						.name(Component.literal("Skill Levels & Overflow"))
						.description(OptionDescription.of(
								Component.literal("Add more information to the Skills Menu, such as the skill's Real Level (above the max level) and a progress bar for the Next Level.")))
						.binding(defaults.misc.moreSkillLevelInfo,
								() -> current.misc.moreSkillLevelInfo,
								newValue -> current.misc.moreSkillLevelInfo = newValue)
						.controller(this::createBooleanController)
						.build())
				.option(Option.<Boolean>createBuilder()
						.name(Component.literal("Sign Calculator - Math & Shorthand"))
						.description(OptionDescription.of(
								Component.literal("Enables live Math Evaluation and number shorthand (e.g. 5k or 55M) inside the Sign edit Screen."),
								Component.literal("Expressions and shorthand values are automatically replaced with their calculated result when you close the Sign Menu.")))
						.binding(defaults.misc.signCalculator,
								() -> current.misc.signCalculator,
								newValue -> current.misc.signCalculator = newValue)
						.controller(this::createBooleanController)
						.build())
				.option(Option.<Boolean>createBuilder()
						.name(Component.literal("Server Visit History"))
						.description(OptionDescription.of(
								Component.literal("Allows you to display a message in the chat indicating when you were last on the server or that you've just arrived.")))
						.binding(defaults.misc.serverTracker,
								() -> current.misc.serverTracker,
								newValue -> current.misc.serverTracker = newValue)
						.controller(this::createBooleanController)
						.build())
				.option(LabelOption.create(Component.literal("Tooltips").withStyle(ChatFormatting.BOLD)))
				.option(Option.<Boolean>createBuilder()
						.name(Component.literal("Tooltip - Show Hex Color on Items"))
						.description(OptionDescription.of(
								Component.literal("Add the #HEX on TOP of all Dyed Item tooltip everywhere.")))
						.binding(defaults.misc.showHexOnDyedItemEverywhere,
								() -> current.misc.showHexOnDyedItemEverywhere,
								newValue -> current.misc.showHexOnDyedItemEverywhere = newValue)
						.controller(this::createBooleanController)
						.build())
				.option(Option.<Boolean>createBuilder()
						.name(Component.literal("Tooltip - Show Obtained Date"))
						.description(OptionDescription.of(
								Component.literal("Add the Obtained date in the Item Tooltip")))
						.binding(defaults.misc.showObtainedDateTooltip,
								() -> current.misc.showObtainedDateTooltip,
								newValue -> current.misc.showObtainedDateTooltip = newValue)
						.controller(this::createBooleanController)
						.build())
				.option(Option.<Boolean>createBuilder()
						.name(Component.literal("Tooltip - Calendar and Events Date/Time"))
						.description(OptionDescription.of(
								Component.literal("Add the actual Date and Time to the Tooltip in the Calendar and Events menu.")))
						.binding(defaults.misc.calendarAndEventsDateTooltip,
								() -> current.misc.calendarAndEventsDateTooltip,
								newValue -> current.misc.calendarAndEventsDateTooltip = newValue)
						.controller(this::createBooleanController)
						.build())
				.group(OptionGroup.createBuilder()
						.name(Component.literal("Auto Complete Commands").withStyle(ChatFormatting.BOLD))
						.collapsed(false)
						.description(OptionDescription.of(
								Component.literal("Auto Complete Commands settings")))
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Command /warp <destination>"))
								.description(OptionDescription.of(
										Component.literal("Complete the /warp with all destinations"),
										Component.literal(SPACE),
										Component.literal("Note: You need to rejoin SkyBlock to apply!").withStyle(ChatFormatting.GOLD)))
								.binding(defaults.misc.autoCompleteCommands.warp,
										() -> current.misc.autoCompleteCommands.warp,
										newValue -> current.misc.autoCompleteCommands.warp = newValue)
								.controller(this::createYesNoController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Command /gfs <item> <amount>"))
								.description(OptionDescription.of(
										Component.literal("Complete the /gfs with all Bazaar Items"),
										Component.literal(SPACE),
										Component.literal("Note: You need to rejoin SkyBlock to apply!").withStyle(ChatFormatting.GOLD)))
								.binding(defaults.misc.autoCompleteCommands.gfs,
										() -> current.misc.autoCompleteCommands.gfs,
										newValue -> current.misc.autoCompleteCommands.gfs = newValue)
								.controller(this::createYesNoController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Command /bz <item>"))
								.description(OptionDescription.of(
										Component.literal("Complete the /bz with all Bazaar Items"),
										Component.literal(SPACE),
										Component.literal("Note: You need to rejoin SkyBlock to apply!").withStyle(ChatFormatting.GOLD)))
								.binding(defaults.misc.autoCompleteCommands.bz,
										() -> current.misc.autoCompleteCommands.bz,
										newValue -> current.misc.autoCompleteCommands.bz = newValue)
								.controller(this::createYesNoController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Command /call <contact>"))
								.description(OptionDescription.of(
										Component.literal("Complete the /call with all Contacts and alias"),
										Component.literal(SPACE),
										Component.literal("Note: You need to rejoin SkyBlock to apply!").withStyle(ChatFormatting.GOLD)))
								.binding(defaults.misc.autoCompleteCommands.call,
										() -> current.misc.autoCompleteCommands.call,
										newValue -> current.misc.autoCompleteCommands.call = newValue)
								.controller(this::createYesNoController)
								.build())
						.build())
				.group(OptionGroup.createBuilder()
						.name(Component.literal("Events - Hoppity").withStyle(ChatFormatting.BOLD))
						.collapsed(false)
						.description(OptionDescription.of(
								Component.literal("Events-related settings")))
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Hoppity Hunt - Eggs Finder Guess"))
								.description(OptionDescription.of(
										Component.literal("Locate Hoppity Eggs with your Egg Locator, creating a Guess Waypoint.")))
								.binding(defaults.events.hoppityHunt.eggFinderGuess,
										() -> current.events.hoppityHunt.eggFinderGuess,
										newValue -> current.events.hoppityHunt.eggFinderGuess = newValue)
								.controller(this::createBooleanController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Hoppity Hunt - Unclaimed Eggs HUD"))
								.description(OptionDescription.of(
										Component.literal("Display the status of Hoppity's Eggs that were found or not found during the last day of SkyBlock in the form of a HUD, along with their respawn times.")))
								.binding(defaults.events.hoppityHunt.huntHud.showHud,
										() -> current.events.hoppityHunt.huntHud.showHud,
										newValue -> current.events.hoppityHunt.huntHud.showHud = newValue)
								.controller(this::createBooleanController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Hoppity Hunt - Warn When Unclaimed"))
								.description(OptionDescription.of(
										Component.literal("Warn when all 6 Eggs are ready to be found.")))
								.binding(defaults.events.hoppityHunt.huntNotification,
										() -> current.events.hoppityHunt.huntNotification,
										newValue -> current.events.hoppityHunt.huntNotification = newValue)
								.controller(this::createBooleanController)
								.build())
						.build())
				.group(OptionGroup.createBuilder()
						.name(Component.literal("Other Mods").withStyle(ChatFormatting.BOLD))
						.collapsed(false)
						.description(OptionDescription.of(
								Component.literal("Features of mods other than CaribouStonks.")))
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("RoughlyEnoughItems / JustEnoughItems Calculator"))
								.description(OptionDescription.of(
										Component.literal("Allows you to have a calculator in the Search Bar from:"),
										Component.literal(SPACE + "- RoughlyEnoughItems"),
										Component.literal("- JustEnoughItems")))
								.binding(defaults.misc.compatibility.reiSearchBarCalculator,
										() -> current.misc.compatibility.reiSearchBarCalculator,
										newValue -> current.misc.compatibility.reiSearchBarCalculator = newValue)
								.controller(this::createBooleanController)
								.build())
						.build())
				// SIROZ-NOTE :: Deprecated
                .group(OptionGroup.createBuilder()
                        .name(Component.literal("Party Commands").withStyle(ChatFormatting.BOLD))
                        .collapsed(false)
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Enable Party Commands"))
								.binding(defaults.misc.partyCommands.enabled,
										() -> current.misc.partyCommands.enabled,
										newValue -> current.misc.partyCommands.enabled = newValue)
								.controller(this::createBooleanController)
								.build())
                        .option(Option.<Boolean>createBuilder()
                                .name(Component.literal("Coords (!coords)"))
                                .description(OptionDescription.of(
                                        Component.literal("'!coords'").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD),
                                        Component.literal(SPACE + "A message sends your current position.")))
                                .binding(defaults.misc.partyCommands.coords,
                                        () -> current.misc.partyCommands.coords,
                                        newValue -> current.misc.partyCommands.coords = newValue)
                                .controller(this::createBooleanController)
                                .build())
                        .option(Option.<Boolean>createBuilder()
                                .name(Component.literal("Warp (!warp)"))
                                .description(OptionDescription.of(
                                        Component.literal("'!warp'").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD),
                                        Component.literal(SPACE + "The party leader will run /warp, teleporting members to his server.")))
                                .binding(defaults.misc.partyCommands.warp,
                                        () -> current.misc.partyCommands.warp,
                                        newValue -> current.misc.partyCommands.warp = newValue)
                                .controller(this::createBooleanController)
                                .build())
                        .option(Option.<Boolean>createBuilder()
                                .name(Component.literal("Dice Game (!dice)"))
                                .description(OptionDescription.of(
                                        Component.literal("'!dice'").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD),
                                        Component.literal(SPACE + "Send a message to see if you're lucky..")))
                                .binding(defaults.misc.partyCommands.diceGame,
                                        () -> current.misc.partyCommands.diceGame,
                                        newValue -> current.misc.partyCommands.diceGame = newValue)
                                .controller(this::createBooleanController)
                                .build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Coin Flip Game (!cf)"))
								.description(OptionDescription.of(
										Component.literal("'!cf'").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD),
										Component.literal(SPACE + "Heads or Tails?")))
								.binding(defaults.misc.partyCommands.coinFlip,
										() -> current.misc.partyCommands.coinFlip,
										newValue -> current.misc.partyCommands.coinFlip = newValue)
								.controller(this::createBooleanController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Server Tick (!tps)"))
								.description(OptionDescription.of(
										Component.literal("'!tps'").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD),
										Component.literal(SPACE + "Show the current server TPS.")))
								.binding(defaults.misc.partyCommands.tps,
										() -> current.misc.partyCommands.tps,
										newValue -> current.misc.partyCommands.tps = newValue)
								.controller(this::createBooleanController)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(Component.literal("Magic 8 Ball (!8ball)"))
								.description(OptionDescription.of(
										Component.literal("'!8ball'").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD),
										Component.literal(SPACE + "Yes? No? Maybe? (or anything else)")))
								.binding(defaults.misc.partyCommands.magic8Ball,
										() -> current.misc.partyCommands.magic8Ball,
										newValue -> current.misc.partyCommands.magic8Ball = newValue)
								.controller(this::createBooleanController)
								.build())
                        .build())
                .build();
    }
}
