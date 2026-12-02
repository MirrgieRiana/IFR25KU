package miragefairy2024.migration

import net.minecraft.core.HolderSet
import net.minecraft.core.Registry
import net.minecraft.tags.TagKey
import java.util.Optional
import java.util.stream.Stream

fun <T : Any> Registry<T>.getTag__MIGRATION2612_901_ReplaceMethod(tag: TagKey<T>): Optional<HolderSet.Named<T>> = /* MIGRATION2612_901_ReplaceMethod this.get(tag) */ this.getTag(tag)

val <T : Any> Registry<T>.tagNames__MIGRATION2612_901_ReplaceMethod: Stream<TagKey<T>> get() = /* MIGRATION2612_901_ReplaceMethod this.listTagIds() */ this.tagNames
