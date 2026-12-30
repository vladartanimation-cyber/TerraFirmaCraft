/*
 * Licensed under the EUPL, Version 1.2.
 * You may not use this file except in compliance with the Licence.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.neoforged.testframework.DynamicTest;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;
import net.neoforged.testframework.gametest.ExtendedGameTestHelper;
import net.neoforged.testframework.gametest.GameTest;

import net.dries007.tfc.common.entities.TFCEntities;
import net.dries007.tfc.common.entities.ai.TFCBrain;
import net.dries007.tfc.common.entities.ai.predator.PackLeaderSensor;
import net.dries007.tfc.common.entities.ai.predator.PackPredator;
import net.dries007.tfc.common.entities.ai.predator.PackPredatorAi;

public final class PackAiGameTests
{
    private PackAiGameTests() {}

    @GameTest(timeoutTicks = 40)
    @EmptyTemplate(value = "14x8x14", floor = true)
    @TestHolder(value = "alpha_election_and_recovery", groups = "packs", description = "Checks adult priority, follower election and leader recovery after death.")
    static void alphaElectionAndRecovery(DynamicTest test)
    {
        test.onGameTest(helper -> {
            final PackPredator firstAdult = spawnWolf(helper, 3, 2, 3, 20, false);
            final PackPredator replacementAdult = spawnWolf(helper, 9, 2, 3, 10, false);
            final PackPredator follower = spawnWolf(helper, 6, 2, 8, 1, false);
            final PackPredator baby = spawnWolf(helper, 10, 2, 9, 99, true);
            final PackPredator hyena = spawnHyena(helper, 4, 2, 10, 40);

            helper.startSequence()
                .thenExecute(() -> {
                    helper.assertTrue(PackLeaderSensor.findAlpha(baby) == firstAdult,
                        "A baby with higher respect must not outrank a nearby adult.");
                    helper.assertTrue(PackLeaderSensor.findAlpha(follower) != hyena,
                        "A different PackPredator species must not become this pack's alpha.");
                    helper.assertTrue(PackPredatorAi.getAlpha(follower) == firstAdult,
                        "The adult with the highest respect must lead the group.");
                })
                .thenExecute(() -> {
                    firstAdult.setHealth(0.0F);
                    helper.assertTrue(PackPredatorAi.getAlpha(follower) == replacementAdult,
                        "A follower must re-elect a living adult after its alpha dies.");
                    helper.assertTrue(PackPredatorAi.getAlpha(baby) == replacementAdult,
                        "A baby must follow a replacement adult after its alpha dies.");
                })
                .thenSucceed();
        });
    }

    @GameTest(timeoutTicks = 40)
    @EmptyTemplate(value = "14x8x14", floor = true)
    @TestHolder(value = "pack_alert_respects_age_and_attackability", groups = "packs", description = "Checks that an attack alert wakes adults, while babies stay pacified.")
    static void packAlertRespectsAgeAndAttackability(DynamicTest test)
    {
        test.onGameTest(helper -> {
            final PackPredator leader = spawnWolf(helper, 3, 2, 3, 20, false);
            final PackPredator adultFollower = spawnWolf(helper, 8, 2, 3, 5, false);
            final PackPredator baby = spawnWolf(helper, 8, 2, 8, 99, true);
            final PackPredator hyena = spawnHyena(helper, 10, 2, 10, 40);
            final Player attacker = helper.makeTickingMockServerPlayerInLevel(GameType.SURVIVAL).moveToCentre();

            baby.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, attacker);
            adultFollower.setSleeping(true);
            baby.setSleeping(true);
            hyena.setSleeping(true);

            helper.startSequence()
                .thenExecute(() -> {
                    PackPredatorAi.alertOthers(leader, attacker);
                    helper.assertTrue(adultFollower.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null) == attacker,
                        "An adult member should receive a valid pack target.");
                    helper.assertTrue(!baby.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET),
                        "A baby must not receive or retain a pack attack target.");
                    helper.assertTrue(!adultFollower.isSleeping() && !baby.isSleeping(),
                        "A pack alert should wake both adults and young members.");
                    helper.assertTrue(hyena.isSleeping() && !hyena.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET),
                        "An alert must not wake or give a target to another PackPredator species.");
                })
                .thenSucceed();
        });
    }

    @GameTest(timeoutTicks = 40)
    @EmptyTemplate(value = "14x8x14", floor = true)
    @TestHolder(value = "inherited_attack_target_validation", groups = "packs", description = "Checks that followers inherit only living, attackable targets and babies never inherit attacks.")
    static void inheritedAttackTargetValidation(DynamicTest test)
    {
        test.onGameTest(helper -> {
            final PackPredator alpha = spawnWolf(helper, 3, 2, 3, 20, false);
            final PackPredator follower = spawnWolf(helper, 8, 2, 3, 5, false);
            final PackPredator baby = spawnWolf(helper, 8, 2, 8, 99, true);
            final PackPredator sameSpeciesTarget = spawnWolf(helper, 10, 2, 10, 0, false);
            final Player prey = helper.makeTickingMockServerPlayerInLevel(GameType.SURVIVAL).moveToCentre();

            alpha.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, prey);

            helper.startSequence()
                .thenExecute(() -> {
                    helper.assertTrue(PackPredatorAi.getAttackTarget(follower).orElse(null) == prey,
                        "An active adult follower should inherit its alpha's valid target.");
                    helper.assertTrue(PackPredatorAi.getAttackTarget(baby).isEmpty(),
                        "A baby must never inherit an alpha attack target.");

                    alpha.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, sameSpeciesTarget);
                    helper.assertTrue(PackPredatorAi.getAttackTarget(follower).isEmpty(),
                        "A same-species entity must never be accepted as an inherited attack target.");
                })
                .thenSucceed();
        });
    }

    private static PackPredator spawnHyena(ExtendedGameTestHelper helper, int x, int y, int z, int respect)
    {
        final PackPredator hyena = TFCEntities.HYENA.get().create(helper.getLevel(), EntitySpawnReason.COMMAND);
        if (hyena == null)
        {
            throw new IllegalStateException("Could not create TFC hyena for pack GameTest.");
        }
        hyena.setBaby(false);
        hyena.setRespect(respect);
        hyena.moveTo(helper.absolutePos(new BlockPos(x, y, z)), 0.0F, 0.0F);
        helper.getLevel().addFreshEntity(hyena);
        return hyena;
    }

    private static PackPredator spawnWolf(ExtendedGameTestHelper helper, int x, int y, int z, int respect, boolean baby)
    {
        final PackPredator wolf = TFCEntities.WOLF.get().create(helper.getLevel(), EntitySpawnReason.COMMAND);
        if (wolf == null)
        {
            throw new IllegalStateException("Could not create TFC wolf for pack GameTest.");
        }
        wolf.setBaby(baby);
        wolf.setRespect(respect);
        wolf.moveTo(helper.absolutePos(new BlockPos(x, y, z)), 0.0F, 0.0F);
        helper.getLevel().addFreshEntity(wolf);
        return wolf;
    }
}
