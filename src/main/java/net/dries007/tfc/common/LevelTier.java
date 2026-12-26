/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common;

import net.minecraft.world.item.ToolMaterial;

public interface LevelTier
{
    ToolMaterial material();

    int level();

    default int getUses()
    {
        return material().durability();
    }

    default float getSpeed()
    {
        return material().speed();
    }

    default float getAttackDamageBonus()
    {
        return material().attackDamageBonus();
    }

    default float productAttackDamageBaseline(float attackDamageFactor)
    {
        return (attackDamageFactor - 1f) * getAttackDamageBonus();
    }

    default int getEnchantmentValue()
    {
        return material().enchantmentValue();
    }
}
