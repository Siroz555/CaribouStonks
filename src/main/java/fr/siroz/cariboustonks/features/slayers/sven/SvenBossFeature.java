package fr.siroz.cariboustonks.features.slayers.sven;

import fr.siroz.cariboustonks.CaribouStonks;
import fr.siroz.cariboustonks.core.component.EntityGlowComponent;
import fr.siroz.cariboustonks.core.feature.Feature;
import fr.siroz.cariboustonks.core.module.color.Color;
import fr.siroz.cariboustonks.core.skyblock.slayer.SlayerManager;
import fr.siroz.cariboustonks.core.skyblock.slayer.SlayerTier;
import fr.siroz.cariboustonks.core.skyblock.slayer.SlayerType;
import fr.siroz.cariboustonks.events.EventHandler;
import fr.siroz.cariboustonks.events.NetworkEvents;
import fr.siroz.cariboustonks.events.RenderEvents;
import fr.siroz.cariboustonks.events.SkyBlockEvents;
import fr.siroz.cariboustonks.platform.context.ClientContext;
import fr.siroz.cariboustonks.platform.context.WorldContext;
import fr.siroz.cariboustonks.platform.rendering.world.WorldRenderer;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Wolf Tier V Solver
 * <p>
 * Cible : Boss visible = le boss, Boss invisible (possession) = l'Alpha Chief possédé
 * <p>
 * Le nametag du boss reste visible et flotte au-dessus du chief possédé. À chaque tick de possession,
 * le chief le plus proche du nametag (dist horizontale, avec {@link #PROXIMITY_RADIUS_SQR}) reçoit
 * une preuve. Les particules {@code SOUL} qui apparait sur un chief sont un indice en plus.
 * <p>
 * Chaque chief a un score qui s'estompe vite ({@link AlphaChief#tick(boolean)})
 * Le chief ciblé est celui qui dépasse {@link #MIN_EVIDENCE}, et la cible ne change
 * que si autre le dépasse d'au moins {@link #SWITCH_MARGIN} (hystérésis, pour éviter les écarts).
 * Un chief étourdi (tué, PV à "1" côté client) ne peut pas être possédé, donc ignoré.
 * <p>
 * L'analyse des comportements de chiefs, comme la vitesse du Warrior, les sauts du Ranger,
 * les TP de l'Explosive et les Fangs du Howling ne sont pas fiable.
 * Le Warrior court aussi quand il n'est pas possédé, les chiefs se repositionnent
 * au début de chaque possession (false TP), les Fangs apparaissent que plus tard.
 */
public class SvenBossFeature extends Feature {
	private static final double PROXIMITY_RADIUS_SQR = 1.5D * 1.5D;
	private static final double PROXIMITY_EVIDENCE = 1.5D; // Par tick
	private static final double SOUL_PARTICLE_RADIUS_SQR = 2.0D * 2.0D;
	private static final double SOUL_PARTICLE_EVIDENCE = 4D;
	private static final double MIN_EVIDENCE = 3D;
	private static final double SWITCH_MARGIN = 2D; // Hystérésis, ça évite de changer de cible sur un léger écart

	private final SlayerManager slayerManager;
	private final Int2ObjectMap<AlphaChief> chiefs = new Int2ObjectOpenHashMap<>();

	private @Nullable Entity target;
	private @Nullable AlphaChief possessed;
	private boolean possessing;

	public SvenBossFeature() {
		this.slayerManager = CaribouStonks.skyBlock().getSlayerManager();

		SkyBlockEvents.SLAYER_BOSS_END_EVENT.register((_, _, _) -> this.reset());
		NetworkEvents.PARTICLE_RECEIVED_PACKET.register(this::onParticlePacket);
		RenderEvents.WORLD_RENDER_EVENT.register(this::onWorldRender);
		NetworkEvents.ARMORSTAND_UPDATE_PACKET.register(this::onArmorStandUpdate);
		ClientEntityEvents.ENTITY_UNLOAD.register((entity, _) -> this.chiefs.remove(entity.getId()));

		this.addComponent(EntityGlowComponent.class, EntityGlowComponent.of(entity -> {
			if (this.target != null && entity.getId() == this.target.getId()) {
				return this.config().slayer.svenBoss.alphaChiefSolverColor.getRGB();
			}
			return EntityGlowComponent.EntityGlowStrategy.DEFAULT;
		}));
	}

	@Override
	public boolean isEnabled() {
		return this.skyBlock().location().onSkyBlock()
				&& this.config().slayer.svenBoss.alphaChiefSolver
				&& slayerManager.isInQuestWithBoss(SlayerType.WOLF)
				&& slayerManager.isSlayerTier(SlayerTier.V);
	}

	@Override
	protected void onClientJoinServer() {
		reset();
	}

	@Override
	protected void onClientTick() {
		if (!isEnabled()) {
			reset();
			return;
		}

		Entity boss = slayerManager.getBossEntity();
		if (boss == null) {
			target = null;
			return;
		}

		boolean hidden = boss.isInvisible();
		if (hidden != possessing) {
			possessing = hidden;
			possessed = null;
		}

		chiefs.values().removeIf(AlphaChief::isGone);
		for (AlphaChief chief : chiefs.values()) {
			chief.tick(possessing);
		}

		// Pas de target si c'est le cas.
		// Ça ne sait jamais fait, donc au cas où
		if (boss.isInvisible()) return;

		if (!possessing) {
			target = boss;
			return;
		}

		creditChiefNearBoss(boss);
		possessed = selectPossessed();
		target = possessed != null ? possessed.entity() : null;
	}

	@EventHandler(event = "NetworkEvents.PARTICLE_RECEIVED_PACKET")
	private void onParticlePacket(ClientboundLevelParticlesPacket packet) {
		if (!possessing) return;
		if (!packet.getParticle().getType().equals(ParticleTypes.SOUL)) return;
		if (packet.getCount() != 2 && packet.getCount() != 3) return;

		AlphaChief closest = null;
		double best = SOUL_PARTICLE_RADIUS_SQR;
		for (AlphaChief chief : chiefs.values()) {
			if (chief.isStunned()) continue;

			Vec3 position = chief.entity().position();
			double dx = position.x - packet.getX();
			double dy = position.y + 0.5D - packet.getY();
			double dz = position.z - packet.getZ();
			double distance = dx * dx + dy * dy + dz * dz;
			if (distance <= best) {
				best = distance;
				closest = chief;
			}
		}

		if (closest != null) {
			closest.addEvidence(SOUL_PARTICLE_EVIDENCE);
		}
	}

	@EventHandler(event = "RenderEvents.WORLD_RENDER_EVENT")
	private void onWorldRender(WorldRenderer renderer) {
		if (target == null || !isEnabled()) return;

		Vec3 center = target.position().add(0, target.getBbHeight() / 2D, 0);
		renderer.submitLineFromCursor(center, Color.fromAwtColor(this.config().slayer.svenBoss.alphaChiefSolverColor), 4f);
	}

	@EventHandler(event = "NetworkEvents.ARMORSTAND_UPDATE_PACKET")
	private void onArmorStandUpdate(@NonNull ArmorStand armorStand, boolean equipment) {
		// Pas d'ArmorStand type equipment, sans custom name ou invisible
		if (equipment || !armorStand.hasCustomName() || armorStand.isInvisible() || !isEnabled()) return;

		ChiefType type = ChiefType.fromName(armorStand.getName().getString());
		if (type == null || hasChief(type)) return; // Un seul chief par type et par combat

		// Nom de chief + ArmorStand "<user>'s SLAYER BOSS".
		// Comme pour la détection du boss dans le SlayerManager.

		List<Entity> neighbours = WorldContext.getEntities(
				armorStand,
				armorStand.getBoundingBox().inflate(0.1D, 1.5D, 0.1D),
				e -> e instanceof ArmorStand && e.hasCustomName()
		);
		if (!isOwnedByPlayer(neighbours)) return;

		Entity body = findBody(armorStand);
		if (body != null) {
			chiefs.put(body.getId(), new AlphaChief(body, type));
		}
	}

	/**
	 * Pendant une possession, le nametag du boss (visible) flotte au-dessus du chief possédé.
	 * Le chief non étourdi le plus proche à l'horizontale reçoit une preuve à chaque tick.
	 */
	private void creditChiefNearBoss(@NonNull Entity boss) {
		// Si le Boss est invisible cette méthode n'est jamais call (onClientTick).
		ArmorStand nameTag = slayerManager.getBossArmorStand();
		Vec3 anchor = (nameTag != null ? nameTag : boss).position();

		AlphaChief closest = null;
		double best = PROXIMITY_RADIUS_SQR;
		for (AlphaChief chief : chiefs.values()) {
			if (chief.isStunned()) continue;

			Vec3 position = chief.entity().position();
			// Simple horizontal distance check.
			// Au lieu Math.hypot car ce sont toujours des positifs, puis aussi "plus simple".
			double dx = position.x - anchor.x;
			double dz = position.z - anchor.z;
			double distanceSqr = dx * dx + dz * dz;
			if (distanceSqr <= best) {
				best = distanceSqr;
				closest = chief;
			}
		}

		if (closest != null) {
			closest.addEvidence(PROXIMITY_EVIDENCE);
		}
	}

	@Nullable
	private AlphaChief selectPossessed() {
		if (possessed != null && (possessed.isGone() || possessed.isStunned())) {
			possessed = null;
		}

		AlphaChief best = null;
		double bestScore = MIN_EVIDENCE;
		for (AlphaChief chief : chiefs.values()) {
			if (!chief.isStunned() && chief.evidence() > bestScore) {
				best = chief;
				bestScore = chief.evidence();
			}
		}

		if (best == null) return possessed;
		if (possessed != null && possessed != best && bestScore < possessed.evidence() + SWITCH_MARGIN) {
			return possessed;
		}
		return best;
	}

	private boolean hasChief(@NonNull ChiefType type) {
		for (AlphaChief chief : chiefs.values()) {
			if (chief.type() == type) return true;
		}
		return false;
	}

	@Nullable
	private Entity findBody(@NonNull ArmorStand nameTag) {
		Entity boss = slayerManager.getBossEntity();

		// Empêche au cas où si le boss est invisible de continuer,
		// mais onArmorStandUpdate l'empêche déjà, donc...
		if (boss != null && boss.isInvisible()) return null;

		// Le Predicate s'assure absolument que X est en vie, visible, différent du boss, et non déjà traité
		return WorldContext.getEntities(
						nameTag,
						nameTag.getBoundingBox().inflate(0D, 1.5D, 0D),
						e -> e instanceof Mob && e.isAlive() && !e.isInvisible() && e != boss && !chiefs.containsKey(e.getId())
				).stream()
				.min(Comparator.comparingDouble(nameTag::distanceToSqr))
				.orElse(null);
	}

	private static boolean isOwnedByPlayer(@NonNull List<Entity> armorStands) {
		String playerName = ClientContext.getPlayerName();
		for (Entity armorStand : armorStands) {
			if (armorStand.getName().getString().contains(playerName)) {
				return true;
			}
		}
		return false;
	}

	private void reset() {
		chiefs.clear();
		target = null;
		possessed = null;
		possessing = false;
	}
}
