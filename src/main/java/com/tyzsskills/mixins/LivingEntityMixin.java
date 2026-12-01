package com.tyzsskills.mixins;

import com.tyzsskills.impl.server.registries.AttributeRegistry;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Shadow
    @Nullable
    public abstract AttributeInstance getAttribute(Holder<Attribute> attribute);

    @Shadow
    protected boolean jumping;

    @Unique
    private double tyzsSkills$getClimbSpeed(){
        var attributeInstance = this.getAttribute(AttributeRegistry.CLIMB_SPEED);
        return attributeInstance == null ? 1D : attributeInstance.getValue();
    }

    @Inject(method = "handleRelativeFrictionAndCalculateMovement", at = @At("RETURN"), cancellable = true)
    private void tyzsSkills$changeClimbUpSpeed(Vec3 deltaMovement, float friction, CallbackInfoReturnable<Vec3> cir){
        var self = (LivingEntity)(Object)this;
        if(!self.onClimbable()) return;

        if(self.horizontalCollision || this.jumping){
            var multiplier = this.tyzsSkills$getClimbSpeed();
            if(multiplier == 1D) return;

            var result = cir.getReturnValue();
            var gravity = self.getGravity();
            var baseEffective = Math.max(0D, .2D - gravity);
            var boostedY = gravity + baseEffective * multiplier;
            cir.setReturnValue(new Vec3(result.x, boostedY, result.z));
        }
    }

    @Inject(method = "handleOnClimbable", at = @At("RETURN"), cancellable = true)
    private void tyzsSkills$modifyClimbDownSpeed(Vec3 originalMovement, CallbackInfoReturnable<Vec3> cir) {
        var self = (LivingEntity)(Object)this;
        if(!self.onClimbable()) return;

        var result = cir.getReturnValue();
        if(result.y < 0D) {
            var multiplier = this.tyzsSkills$getClimbSpeed();
            if(multiplier == 1D) return;

            var maxDownSpeed = -0.15D * multiplier;
            var newY = Math.max(self.getDeltaMovement().y, maxDownSpeed);

            cir.setReturnValue(new Vec3(result.x, newY, result.z));
        }
    }
}
