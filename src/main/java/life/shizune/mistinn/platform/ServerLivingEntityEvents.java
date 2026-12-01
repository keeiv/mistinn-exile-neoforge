package life.shizune.mistinn.platform;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/** A living thing hurt and dying on the server: whether it may be, and after it was. */
public final class ServerLivingEntityEvents {
	/** Whether a living thing may be hurt; false spares it. */
	public static final Event<AllowDamage> ALLOW_DAMAGE = new Event<>();
	/** After a living thing was hurt: what came at it, what it took, and whether it blocked. */
	public static final Event<AfterDamage> AFTER_DAMAGE = new Event<>();
	/** Whether a living thing may die of this; false keeps it alive. */
	public static final Event<AllowDeath> ALLOW_DEATH = new Event<>();
	/** After a living thing died. */
	public static final Event<AfterDeath> AFTER_DEATH = new Event<>();

	private ServerLivingEntityEvents() {
	}

	/** A listener: allow damage. */
	@FunctionalInterface
	public interface AllowDamage {
		boolean allowDamage(LivingEntity entity, DamageSource source, float amount);
	}

	/** A listener: after damage. */
	@FunctionalInterface
	public interface AfterDamage {
		void afterDamage(LivingEntity entity, DamageSource source, float baseDamageTaken, float damageTaken, boolean blocked);
	}

	/** A listener: allow death. */
	@FunctionalInterface
	public interface AllowDeath {
		boolean allowDeath(LivingEntity entity, DamageSource source, float damageAmount);
	}

	/** A listener: after death. */
	@FunctionalInterface
	public interface AfterDeath {
		void afterDeath(LivingEntity entity, DamageSource source);
	}
}
