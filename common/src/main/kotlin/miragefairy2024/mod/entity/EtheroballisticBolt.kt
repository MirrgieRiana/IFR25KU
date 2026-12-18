package miragefairy2024.mod.entity

import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
import miragefairy2024.mod.SoundEventCard
import miragefairy2024.mod.materials.MaterialCard
import miragefairy2024.mod.tool.PhysicalMagicDamageTypeCard
import miragefairy2024.util.Registration
import miragefairy2024.util.generator
import miragefairy2024.util.getValue
import miragefairy2024.util.isServer
import miragefairy2024.util.register
import miragefairy2024.util.registerChild
import miragefairy2024.util.setValue
/* MIGRATION2612_0 +++++ ADD START +++++ //
import miragefairy2024.util.with
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.core.registries.BuiltInRegistries
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.core.registries.Registries
// MIGRATION2612_0 +++++ ADD END +++++ */
// MIGRATION2612_0 ----- DELETE START ----- //
import net.minecraft.nbt.CompoundTag
// MIGRATION2612_0 ----- DELETE END ----- //
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.server.level.ServerLevel
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.sounds.SoundSource
import net.minecraft.tags.EntityTypeTags
import net.minecraft.util.Mth
import net.minecraft.world.entity.EntityEvent
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.entity.projectile.ProjectileUtil
import net.minecraft.world.level.Level
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3

object EtheroballisticBoltCard {
    val spawnGroup = MobCategory.MISC
    val width = 0.5F
    val height = 0.5F
    fun createEntity(entityType: EntityType<EtheroballisticBoltEntity>, level: Level) = EtheroballisticBoltEntity(entityType, level)
    val identifier = MirageFairy2024.identifier("etheroballistic_bolt")
    val entityType = Registration(BuiltInRegistries.ENTITY_TYPE, identifier) {
        EntityType.Builder.of({ entityType, level -> createEntity(entityType, level) }, spawnGroup)
            .sized(width, height)
            // MIGRATION2612_0 ----- DELETE START ----- //
            .build(identifier.toString())
            // MIGRATION2612_0 ----- DELETE END ----- //
            /* MIGRATION2612_0 +++++ ADD START +++++ //
            .build(Registries.ENTITY_TYPE with identifier)
            // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    context(_: ModContext)
    fun init() {
        entityType.register()
        EntityTypeTags.IMPACT_PROJECTILES.generator.registerChild(entityType)
    }
}

class EtheroballisticBoltEntity(entityType: EntityType<out EtheroballisticBoltEntity>, level: Level) : Projectile(entityType, level) {
    companion object {
        val DAMAGE: EntityDataAccessor<Float> = SynchedEntityData.defineId(EtheroballisticBoltEntity::class.java, EntityDataSerializers.FLOAT)
        val MAX_DISTANCE: EntityDataAccessor<Float> = SynchedEntityData.defineId(EtheroballisticBoltEntity::class.java, EntityDataSerializers.FLOAT)
    }


    var damage by DAMAGE
    var maxDistance by MAX_DISTANCE

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        builder.define(DAMAGE, 0F)
        builder.define(MAX_DISTANCE, 0F)
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun addAdditionalSaveData(nbt: CompoundTag) {
        nbt.putFloat("Damage", damage)
        nbt.putFloat("MaxDistance", maxDistance)
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun addAdditionalSaveData(output: ValueOutput) {
        output.putFloat("Damage", damage)
        output.putFloat("MaxDistance", maxDistance)
    // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    // MIGRATION2612_0 ----- DELETE START ----- //
    override fun readAdditionalSaveData(nbt: CompoundTag) {
        damage = nbt.getFloat("Damage")
        maxDistance = nbt.getFloat("MaxDistance")
    // MIGRATION2612_0 ----- DELETE END ----- //
    /* MIGRATION2612_0 +++++ ADD START +++++ //
    override fun readAdditionalSaveData(input: ValueInput) {
        damage = input.getFloatOr("Damage", 0F)
        maxDistance = input.getFloatOr("MaxDistance", 0F)
    // MIGRATION2612_0 +++++ ADD END +++++ */
    }


    private var prevPos: Vec3? = null
    override fun tick() {
        // MIGRATION2612_0 ----- DELETE START ----- //
        super.tick()

        // MIGRATION2612_0 ----- DELETE END ----- //
        // 距離判定
        val movingDistance = deltaMovement.length().toFloat()
        val stopped = if (movingDistance >= maxDistance) { // 10 >= 1 → deltaMovement *= 0.1( = 1 / 10)
            if (movingDistance >= 0.001F) deltaMovement = deltaMovement.scale((maxDistance / movingDistance).toDouble())
            true
        } else {
            false
        }
        // MIGRATION2612_0 ----- DELETE START ----- //
        maxDistance -= movingDistance
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        maxDistance = (maxDistance - movingDistance).coerceAtLeast(0F)
        // MIGRATION2612_0 +++++ ADD END +++++ */

        // 衝突判定
        val hitResult = ProjectileUtil.getHitResultOnMoveVector(this) {
            val owner = getOwner()
            (owner == null || it.type != owner.type) && it.isPickable
        }
        // MIGRATION2612_0 ----- DELETE START ----- //
        if (hitResult.type != HitResult.Type.MISS) onHit(hitResult)
        if (isRemoved) return

        checkInsideBlocks()
        if (isRemoved) return

        // MIGRATION2612_0 ----- DELETE END ----- //
        val vec3d = deltaMovement
        val nextX = x + vec3d.x
        val nextY = y + vec3d.y
        val nextZ = z + vec3d.z

        /* MIGRATION2612_0 +++++ ADD START +++++ //
        prevPos = position()
        if (hitResult.type == HitResult.Type.MISS) setPos(nextX, nextY, nextZ) else setPos(hitResult.location)
        applyEffectsFromBlocks()
        super.tick()
        if (!isAlive) return
        if (hitResult.type != HitResult.Type.MISS) onHit(hitResult)
        if (isRemoved) return

        // MIGRATION2612_0 +++++ ADD END +++++ */
        updateRotation()

        // 距離判定
        if (stopped) {
            discard()
            return
        }
        // MIGRATION2612_0 ----- DELETE START ----- //

        // 位置更新
        prevPos = position()
        setPos(nextX, nextY, nextZ)
        // MIGRATION2612_0 ----- DELETE END ----- //

        // 向き更新
        if (xRotO == 0F && yRotO == 0F) {
            yRot = (Mth.atan2(vec3d.x, vec3d.z) * 180F / Mth.PI).toFloat()
            xRot = (Mth.atan2(vec3d.y, vec3d.horizontalDistance()) * 180F / Mth.PI).toFloat()
            yRotO = yRot
            xRotO = xRot
        }

        // TODO 飛翔体パーティクル

    }

    override fun onHit(hitResult: HitResult) {
        super.onHit(hitResult)
        if (level().isServer) {
            level().broadcastEntityEvent(this, EntityEvent.DEATH)
            discard()
        }
    }

    override fun onHitEntity(entityHitResult: EntityHitResult) {
        super.onHitEntity(entityHitResult)
        entityHitResult.entity.hurt(level().damageSources().source(PhysicalMagicDamageTypeCard.registryKey, this, getOwner() as? LivingEntity), damage)
        // MIGRATION2612_0 ----- DELETE START ----- //
        if (level().random.nextInt(5) == 0) spawnAtLocation(MaterialCard.ETHEROBALLISTIC_BOLT_FRAGMENT.item())
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val level = level() as? ServerLevel ?: return
        if (level.random.nextInt(5) == 0) spawnAtLocation(level, MaterialCard.ETHEROBALLISTIC_BOLT_FRAGMENT.item())
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    override fun handleEntityEvent(status: Byte) {
        super.handleEntityEvent(status)
        if (status == EntityEvent.DEATH) {
            level().playLocalSound(x, y, z, SoundEventCard.ENTITY_ETHEROBALLISTIC_BOLT_HIT.soundEvent, SoundSource.NEUTRAL, 0.5F, 0.90F + (level().random.nextFloat() - 0.5F) * 0.3F, true)
            // TODO パーティクル
        }
    }

}
