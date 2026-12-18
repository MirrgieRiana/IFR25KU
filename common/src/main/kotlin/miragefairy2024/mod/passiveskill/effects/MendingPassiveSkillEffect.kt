package miragefairy2024.mod.passiveskill.effects

import miragefairy2024.MirageFairy2024
import miragefairy2024.ModContext
import miragefairy2024.clientProxy
import miragefairy2024.mod.passiveskill.PER_SECOND_TRANSLATION
import miragefairy2024.mod.passiveskill.PassiveSkillContext
import miragefairy2024.mod.passiveskill.PassiveSkillEffectFilter
import miragefairy2024.util.PLAYER_ARMOR_SLOTS
import miragefairy2024.util.Translation
import miragefairy2024.util.darkGray
import miragefairy2024.util.enJa
import miragefairy2024.util.invoke
import miragefairy2024.util.isIn
import miragefairy2024.util.join
import miragefairy2024.util.plus
import miragefairy2024.util.randomInt
import miragefairy2024.util.repair
import miragefairy2024.util.displayName
import miragefairy2024.util.text
import mirrg.kotlin.hydrogen.formatAs
import net.minecraft.network.chat.Component
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack

object MendingPassiveSkillEffect : AbstractPassiveSkillEffect<MendingPassiveSkillEffect.Value>("mending") {
    class Value(val map: Map<TagKey<Item>, Double>)

    private val translation = Translation({ "${MirageFairy2024.MOD_ID}.passive_skill_type.${identifier.toLanguageKey()}" }, "Durability Regeneration", "耐久値自然回復")
    override fun getText(value: Value) = getTexts(value).join(text { ","() })
    override fun getTexts(value: Value): List<Component> {
        val player = clientProxy?.getClientPlayer()
        return value.map.entries.sortedBy { it.key.location() }.map { (tag, value) ->
            val ok = if (player != null) {
                var ok = false
                fun f(itemStack: ItemStack) {
                    if (itemStack isIn tag) {
                        ok = true
                    }
                }
                f(player.mainHandItem)
                f(player.offhandItem)
                PLAYER_ARMOR_SLOTS.forEach { slot ->
                    f(player.getItemBySlot(slot))
                }
                ok
            } else {
                true
            }
            text { (translation() + ": "() + PER_SECOND_TRANSLATION(value formatAs "%+.3f") + " ("() + tag.displayName() + ")"()).let { if (ok) it else it.darkGray } }
        }
    }

    override val unit = Value(mapOf())
    override fun castOrNull(value: Any?) = value as? Value
    override fun castOrThrow(value: Any?) = value as Value
    override fun combine(a: Value, b: Value): Value {
        val map = a.map.toMutableMap()
        b.map.forEach { (tag, value) ->
            map[tag] = map.getOrElse(tag) { 0.0 } + value
        }
        return Value(map)
    }

    override fun update(context: PassiveSkillContext, oldValue: Value, newValue: Value) {
        newValue.map.forEach { (tag, value) ->
            if (value <= 0.0) return@forEach
            fun f(itemStack: ItemStack) {
                if (itemStack isIn tag) {
                    itemStack.repair(context.level.random.randomInt(value))
                }
            }
            f(context.player.mainHandItem)
            f(context.player.offhandItem)
            PLAYER_ARMOR_SLOTS.forEach { slot ->
                f(context.player.getItemBySlot(slot))
            }
        }
    }

    override fun getFilters(samples: List<Value>): List<PassiveSkillEffectFilter<Value>> = listOf(PassiveSkillEffectFilter(this, identifier, text { translation() }) { true })

    context(_: ModContext)
    override fun init() {
        super.init()
        translation.enJa()
    }
}
