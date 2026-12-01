package fr.siroz.cariboustonks.features.slayers.sven;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

final class AlphaChief {
	private static final double EVIDENCE_DECAY = 0.9D; // Min fait, c'est 15s de boss, normalement c'est calibré
	private static final float STUNNED_HEALTH = 1.0F; // Un chief étourdi (nametag "0/8M") a 1 PV côté client

	private final Entity entity;
	private final ChiefType type;
	private double evidence;

	AlphaChief(Entity entity, ChiefType type) {
		this.entity = entity;
		this.type = type;
	}

	void tick(boolean possessing) {
		// Les preuves s'estompent vite, la cible suit le boss d'un chief à l'autre en moins d'une seconde.
		evidence = possessing ? evidence * EVIDENCE_DECAY : 0D;
	}

	void addEvidence(double amount) {
		evidence += amount;
	}

	double evidence() {
		return evidence;
	}

	Entity entity() {
		return entity;
	}

	ChiefType type() {
		return type;
	}

	boolean isStunned() {
		// Un chief étourdi est tué, il ne peut pas être possédé tant qu'il n'est pas revenu
		return entity instanceof LivingEntity living && living.getHealth() <= STUNNED_HEALTH;
	}

	boolean isGone() {
		return entity.isRemoved() || !entity.isAlive();
	}
}
