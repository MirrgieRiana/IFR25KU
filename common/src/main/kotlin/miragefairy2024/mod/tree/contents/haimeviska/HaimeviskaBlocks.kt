package miragefairy2024.mod.tree.contents.haimeviska

import com.mojang.serialization.MapCodec
import miragefairy2024.mod.materials.MaterialCard
import miragefairy2024.mod.particle.ParticleTypeCard
import miragefairy2024.mod.tree.TreeBlockCard
import miragefairy2024.mod.tree.contents.ChargeableLeavesBlock
import miragefairy2024.mod.tree.contents.DrippingLogBlock
import miragefairy2024.mod.tree.contents.HollowLogBlock
import miragefairy2024.mod.tree.contents.IncisableLogBlock
import miragefairy2024.mod.tree.contents.IncisedLogBlock
import miragefairy2024.mod.tree.contents.spawnDrippingSapParticle
import net.minecraft.core.BlockPos
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.core.Direction
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.util.ParticleUtils
import net.minecraft.util.RandomSource
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState

// MIGRATION2612_0 ----- DELETE START ----- //
class HaimeviskaLeavesBlock(settings: Properties) : ChargeableLeavesBlock(settings) {
// MIGRATION2612_0 ----- DELETE END ----- //
/* MIGRATION2612_0 +++++ ADD START +++++ //
class HaimeviskaLeavesBlock(settings: Properties) : ChargeableLeavesBlock(0.05F, settings) {
// MIGRATION2612_0 +++++ ADD END +++++ */
    companion object {
        val CODEC: MapCodec<HaimeviskaLeavesBlock> = simpleCodec(::HaimeviskaLeavesBlock)
    }

    override fun codec() = CODEC

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun animateTick(state: BlockState, level: Level, pos: BlockPos, random: RandomSource) {
        super.animateTick(state, level, pos, random)
        if (random.nextInt(20) == 0) {
            val blockPos = pos.below()
            if (!isFaceFull(level.getBlockState(blockPos).getCollisionShape(level, blockPos), Direction.UP)) {
                ParticleUtils.spawnParticleBelow(level, pos, random, ParticleTypeCard.HAIMEVISKA_BLOSSOM.particleType)
            }
        }
    }
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun spawnFallingLeavesParticle(level: Level, pos: BlockPos, random: RandomSource) {
        ParticleUtils.spawnParticleBelow(level, pos, random, ParticleTypeCard.HAIMEVISKA_BLOSSOM.particleType)
    }
    // MIGRATION2612_0 +++++ ADD END +++++ */
}

class HaimeviskaLogBlock(settings: Properties) : IncisableLogBlock(settings) {
    companion object {
        val CODEC: MapCodec<HaimeviskaLogBlock> = simpleCodec(::HaimeviskaLogBlock)
    }

    override fun codec() = CODEC

    override fun getIncisedLogBlock() = TreeBlockCard.INCISED_LOG.block()
}

class IncisedHaimeviskaLogBlock(settings: Properties) : IncisedLogBlock(settings) {
    companion object {
        val CODEC: MapCodec<IncisedHaimeviskaLogBlock> = simpleCodec(::IncisedHaimeviskaLogBlock)
    }

    override fun codec() = CODEC

    override fun getDrippingLogBlock() = TreeBlockCard.DRIPPING_LOG.block()
}

class DrippingHaimeviskaLogBlock(settings: Properties) : DrippingLogBlock(settings) {
    companion object {
        val CODEC: MapCodec<DrippingHaimeviskaLogBlock> = simpleCodec(::DrippingHaimeviskaLogBlock)
    }

    override fun codec() = CODEC

    override fun getIncisedLogBlock() = TreeBlockCard.INCISED_LOG.block()
    override fun getSapItem() = MaterialCard.HAIMEVISKA_SAP.item()
    override fun getRosinItem() = MaterialCard.HAIMEVISKA_ROSIN.item()

    override fun animateTick(state: BlockState, level: Level, pos: BlockPos, random: RandomSource) {
        spawnDrippingSapParticle(state, level, pos, random, ParticleTypeCard.DRIPPING_HAIMEVISKA_SAP.particleType)
    }
}

class HollowHaimeviskaLogBlock(settings: Properties) : HollowLogBlock(settings) {
    companion object {
        val CODEC: MapCodec<HollowHaimeviskaLogBlock> = simpleCodec(::HollowHaimeviskaLogBlock)
    }

    override fun codec() = CODEC
}
