package net.memeland.thoroughbredmod.mixin;

import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(AbstractHorse.class)
public class AbstractHorseMixin {

    /**
     * @author zzzaitegui
     * @reason Improving horse breeding mechanics to allow for unlimited speed potential through selective breeding
     */
    @Overwrite
    protected void setOffspringAttributes(AgeableMob pParent, AbstractHorse pChild) {
        AbstractHorse thisHorse = (AbstractHorse)(Object)this;

        // Cast to LivingEntity to access attribute methods
        LivingEntity thisLiving = thisHorse;

        // Health
        var healthAttribute = pChild.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttribute == null) {
            return;
        }
        double parentHealth1 = thisLiving.getAttributeBaseValue(Attributes.MAX_HEALTH);
        double parentHealth2 = pParent.getAttributeBaseValue(Attributes.MAX_HEALTH);
        double avgHealth = (parentHealth1 + parentHealth2) / 2.0D;
        double healthModifier = (thisHorse.getRandom().nextDouble() * 0.10) - 0.05; // ±5%
        double finalHealth = avgHealth * (1.0D + healthModifier);
        finalHealth = Math.max(15.0D, Math.min(35.0D, finalHealth));
        healthAttribute.setBaseValue(finalHealth);

        // Jump
        var jumpAttribute = pChild.getAttribute(Attributes.JUMP_STRENGTH);
        if (jumpAttribute == null) {
            return;
        }
        double parentJump1 = thisLiving.getAttributeBaseValue(Attributes.JUMP_STRENGTH);
        double parentJump2 = pParent.getAttributeBaseValue(Attributes.JUMP_STRENGTH);
        double avgJump = (parentJump1 + parentJump2) / 2.0D;
        double jumpModifier = (thisHorse.getRandom().nextDouble() * 0.06) - 0.03; // ±3%
        double finalJump = avgJump * (1.0D + jumpModifier);
        // Ensure jump is within reasonable bounds. ~2 blocks to ~10+ blocks
        finalJump = Math.max(0.4D, Math.min(2.0D, finalJump));
        jumpAttribute.setBaseValue(finalJump);

        // Speed
        var speedAttribute = pChild.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttribute == null) {
            return;
        }
        double parentSpeed1 = thisLiving.getAttributeBaseValue(Attributes.MOVEMENT_SPEED);
        double parentSpeed2 = pParent.getAttributeBaseValue(Attributes.MOVEMENT_SPEED);

        // Use weighted average favoring the better parent 60% better, 40% worse
        double betterSpeed = Math.max(parentSpeed1, parentSpeed2);
        double worseSpeed = Math.min(parentSpeed1, parentSpeed2);
        double baseSpeed = (betterSpeed * 0.6D) + (worseSpeed * 0.4D);

        // Add potential for improvement: -4% to +8% variation
        double speedModifier = (thisHorse.getRandom().nextDouble() * 0.12) - 0.04;
        double finalSpeed = baseSpeed * (1.0D + speedModifier);

        speedAttribute.setBaseValue(finalSpeed);
    }
}