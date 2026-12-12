package miragefairy2024.neoforge

import miragefairy2024.neoforge.mixins.mixin.LootPoolAccessor
import miragefairy2024.neoforge.mixins.mixin.LootTableAccessor
import miragefairy2024.util.LootTableModification
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.resources.FileToIdConverter
import net.minecraft.resources.ResourceKey
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.LootTableLoadEvent
import java.util.Optional
import java.util.function.Supplier

object NeoForgeLootTables {
    private val resourceManagers = ThreadLocal<ResourceManager>()

    @JvmStatic
    fun <T> withResourceManager(resources: ResourceManager, task: Supplier<T>): T {
        val previous = resourceManagers.get()
        resourceManagers.set(resources)
        try {
            return task.get()
        } finally {
            if (previous == null) resourceManagers.remove() else resourceManagers.set(previous)
        }
    }

    fun register(key: ResourceKey<LootTable>, modifier: (LootTableModification, HolderLookup.Provider) -> Unit) {
        // MIGRATION2612_0 ----- DELETE START ----- //
        val paths: FileToIdConverter = FileToIdConverter.json(Registries.elementsDirPath(Registries.LOOT_TABLE))
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        val paths: FileToIdConverter = FileToIdConverter.registry(Registries.LOOT_TABLE)
        // MIGRATION2612_0 +++++ ADD END +++++ */
        NeoForge.EVENT_BUS.addListener(LootTableLoadEvent::class.java) { event ->
            if (event.key != key) return@addListener
            val resources = resourceManagers.get() ?: return@addListener
            val resource = resources.getResource(paths.idToFile(event.name)).orElse(null) ?: return@addListener
            if (resource.knownPackInfo().isEmpty && resource.sourcePackId() != "vanilla" && !resource.sourcePackId().startsWith("mod/")) return@addListener

            val table: LootTable = event.table
            modifier(object : LootTableModification {
                override fun withPool(pool: LootPool.Builder) {
                    table.addPool(pool.build())
                }

                override fun addToPools(entry: LootPoolEntryContainer.Builder<*>) {
                    val pools = (table as LootTableAccessor).mirageFairy2024Pools()
                    pools.replaceAll { pool ->
                        val access = pool as LootPoolAccessor
                        LootPoolAccessor.mirageFairy2024Create(
                            access.mirageFairy2024Entries() + entry.build(),
                            access.mirageFairy2024Conditions(),
                            access.mirageFairy2024Functions(),
                            pool.rolls,
                            pool.bonusRolls,
                            Optional.ofNullable(pool.name),
                        )
                    }
                }
            }, event.registries)
        }
    }
}
