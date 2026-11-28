package fr.siroz.cariboustonks.core.skyblock;

/**
 * Calcule le niveau "réel" d'un Skill à partir de son XP total.
 * <p>
 * Valable pour les skills qui utilisent la table standard.
 */
public final class SkillLevelCalculator {
	private static final int[] XP_PER_LEVEL = {
			50, 125, 200, 300, 500, 750, 1_000, 1_500, 2_000, 3_500,
			5_000, 7_500, 10_000, 15_000, 20_000, 30_000, 50_000, 75_000, 100_000, 200_000,
			300_000, 400_000, 500_000, 600_000, 700_000, 800_000, 900_000, 1_000_000, 1_100_000, 1_200_000,
			1_300_000, 1_400_000, 1_500_000, 1_600_000, 1_700_000, 1_800_000, 1_900_000, 2_000_000, 2_100_000, 2_200_000,
			2_300_000, 2_400_000, 2_500_000, 2_600_000, 2_750_000, 2_900_000, 3_100_000, 3_400_000, 3_700_000, 4_000_000,
			4_300_000, 4_600_000, 4_900_000, 5_200_000, 5_500_000, 5_800_000, 6_100_000, 6_400_000, 6_700_000, 7_000_000
	};
	/**
	 * Coût du level 60-61. Chaque niveau suivant coûte {@code slope} de plus que le précédent
	 */
	private static final long FIRST_OVERFLOW_COST = 7_600_000L;
	private static final long FIRST_OVERFLOW_SLOPE = 600_000L;
	/**
	 * Tous les 10 niveaux au-delà de 60, la pente double
	 */
	private static final int SLOPE_DOUBLING_INTERVAL = 10;

	private SkillLevelCalculator() {
	}

	/**
	 * @param totalXp XP total du skill (négative ramenée à 0)
	 * @return SkillLevel
	 */
	public static SkillLevel fromTotalXp(long totalXp) {
		long remaining = Math.max(0L, totalXp);
		int level = 0;

		for (int cost : XP_PER_LEVEL) {
			if (remaining < cost) {
				return new SkillLevel(level, remaining, cost);
			}
			remaining -= cost;
			level++;
		}

		long cost = FIRST_OVERFLOW_COST;
		long slope = FIRST_OVERFLOW_SLOPE;
		while (remaining >= cost) {
			remaining -= cost;
			level++;
			cost += slope;
			if (level % SLOPE_DOUBLING_INTERVAL == 0) {
				slope *= 2;
			}
		}

		return new SkillLevel(level, remaining, cost);
	}

	/**
	 * Represents a Skill Level
	 *
	 * @param level          actual level, no limit
	 * @param xpIntoLevel    XP accumulé dans le niveau actuel
	 * @param xpForNextLevel XP total que coûte le niveau actuel vers suivant (toujours > 0)
	 */
	public record SkillLevel(int level, long xpIntoLevel, long xpForNextLevel) {

		public double progress() {
			return (double) xpIntoLevel / xpForNextLevel;
		}
	}
}
