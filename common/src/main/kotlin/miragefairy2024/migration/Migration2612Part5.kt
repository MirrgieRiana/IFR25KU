package miragefairy2024.migration

import net.minecraft.core.HolderSet
import net.minecraft.core.Registry
import net.minecraft.tags.TagKey
import java.util.Optional
import java.util.stream.Stream

fun <T : Any> Registry<T>.getTag__MIGRATION2612_ReplaceMethod5(tag: TagKey<T>): Optional<HolderSet.Named<T>> = this.get(tag)

val <T : Any> Registry<T>.tagNames__MIGRATION2612_ReplaceMethod5: Stream<TagKey<T>> get() = this.listTagIds()
