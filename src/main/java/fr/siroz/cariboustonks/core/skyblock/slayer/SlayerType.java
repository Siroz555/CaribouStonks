package fr.siroz.cariboustonks.core.skyblock.slayer;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.NonNull;

public enum SlayerType {

	ZOMBIE(
			EntityTypes.ZOMBIE,
			"Revenant Horror",
			List.of("Revenant Sycophant", "Revenant Champion", "Deformed Revenant", "Atoned Champion", "Atoned Revenant"),
			List.of(), // Tous des ZOMBIE en T5
			new int[]{5, 25, 100, 500, 1500},
			new ItemStack(Items.ROTTEN_FLESH)
	),
	SPIDER(
			EntityTypes.SPIDER,
			"Tarantula Broodfather",
			List.of("Tarantula Vermin", "Tarantula Beast", "Mutant Tarantula", "Primordial Jockey", "Primordial Viscount"),
			List.of(EntityTypes.SKELETON, EntityTypes.CAVE_SPIDER), // Le T5 pour respectivement ses miniboss
			new int[]{5, 25, 100, 500, 1500},
			new ItemStack(Items.STRING)
	),
	WOLF(
			EntityTypes.WOLF,
			"Sven Packmaster",
			List.of("Pack Enforcer", "Sven Follower", "Sven Alpha", "Follower Soul", "Primal Soul"),
			List.of(), // Tous des Wolf (variants) en T5
			new int[]{5, 25, 100, 500, 1500},
			new ItemStack(Items.MUTTON)
	),
	ENDERMAN(
			EntityTypes.ENDERMAN,
			"Voidgloom Seraph",
			List.of("Voidling Devotee", "Voidling Radical", "Voidcrazed Maniac"),
			List.of(), // Pas de T5
			new int[]{5, 25, 100, 500, 1500},
			new ItemStack(Items.ENDER_PEARL)
	),
	BLAZE(
			EntityTypes.BLAZE,
			"Inferno Demonlord",
			List.of("Flare Demon", "Kindleheart Demon", "Burningsoul Demon"),
			List.of(), // Pas de T5
			new int[]{5, 25, 100, 500, 1500},
			new ItemStack(Items.BLAZE_POWDER)
	),
	VAMPIRE(
			EntityTypes.PLAYER,
			"Riftstalker Bloodfiend",
			List.of(),
			List.of(), // Aucun Miniboss
			new int[]{5, 25, 100, 500, 1500},
			new ItemStack(Items.REDSTONE)
	),
	UNKNOWN(null, "Unknown", List.of(), List.of(), new int[]{}, new ItemStack(Items.BARRIER));

	private final EntityType<? extends Entity> entityType;
	private final String bossName;
	private final List<String> minibossNames;
	private final List<EntityType<? extends Entity>> minibossEntityTypes;
	private final int[] expPerTier;
	private final ItemStack icon;

	private static final Map<String, SlayerType> BOSS_NAME_TO_TYPE = new HashMap<>();

	SlayerType(
            EntityType<? extends Entity> entityType,
            String bossName,
            List<String> minibossNames,
            List<EntityType<? extends Entity>> minibossEntityTypes,
            int[] expPerTier,
			ItemStack icon
	) {
		this.entityType = entityType;
		this.bossName = bossName;
		this.minibossNames = minibossNames;
		this.minibossEntityTypes = minibossEntityTypes;
		this.expPerTier = expPerTier;
		this.icon = icon;
	}

	public static SlayerType fromBossName(@NonNull String bossName) {
		return BOSS_NAME_TO_TYPE.getOrDefault(bossName.toLowerCase(Locale.ENGLISH), UNKNOWN);
	}

	public EntityType<? extends Entity> getEntityType() {
		return entityType;
	}

	public String getBossName() {
		return bossName;
	}

	public List<String> getMinibossNames() {
		return minibossNames;
	}

	public List<EntityType<? extends Entity>> getMinibossEntityTypes() {
		return minibossEntityTypes;
	}

	public int[] getExpPerTier() {
		return expPerTier;
	}

	public ItemStack getIcon() {
		return icon;
	}

	static {
		for (SlayerType type : values()) {
			BOSS_NAME_TO_TYPE.put(type.getBossName().toLowerCase(Locale.ENGLISH), type);
		}
	}
}
