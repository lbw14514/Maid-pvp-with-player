package com.wuyulbw.maidpvpwithplayer.mixin;

import com.wuyulbw.maidpvpwithplayer.rule.MaidAttackRules;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 车万女仆的 {@code EntityMaid#canAttack(LivingEntity)} 转给当前攻击任务判断 而
 * {@code IAttackTask#canAttack} 对玩家一律返回 {@code false}
 * <p>
 * 在 canAttack 头部注入 是所有索敌路径（{@code IAttackTask#findFirstValidAttackTarget}）的唯一入口
 * 在这里改结果就够
 * <p>
 * 目标类按名字引用 所以不需要把女仆 mod 当编译依赖
 */
@Mixin(targets = "com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid")
public abstract class EntityMaidCanAttackMixin {
    @Inject(
            method = "canAttack(Lnet/minecraft/world/entity/LivingEntity;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void maidPvpWithPlayer$canAttackPlayer(LivingEntity target, CallbackInfoReturnable<Boolean> cir) {
        Boolean result = MaidAttackRules.canAttackPlayer(this, target);
        if (result != null) {
            cir.setReturnValue(result);
        }
    }
}
