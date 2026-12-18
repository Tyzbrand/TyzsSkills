package com.tyzsskills.impl.server.effects.skillEffects;

import com.tyzsskills.api.interfaces.ISkill;
import com.tyzsskills.api.model.SkillBehavior;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.level.BlockEvent;

public class ScytheSweepEffect extends SkillBehavior {

    //private final TagKey<Block> MODDED_CROPS = TagKey.create(Registries.BLOCK, ResourceLocation.parse("c:crops"));
    public static final ThreadLocal<Boolean> IS_HARVESTING = ThreadLocal.withInitial(() -> false);

    @Override
    public void registerEvent(IEventBus eventBus, ISkill skill) {
        registerAction(
                eventBus,
                EventPriority.LOW,
                skill,
                BlockEvent.BreakEvent.class,
                BlockEvent.BreakEvent::getPlayer,
                this::onPlayerBreakBlock
        );
    }

    private void onPlayerBreakBlock(BlockEvent.BreakEvent event, ServerPlayer player, ISkill skill, int lvl){
        if(IS_HARVESTING.get()) return;

        if(player.isCrouching()) return;
        if(!(event.getLevel() instanceof ServerLevel serverLevel)) return;

        if(!isValidCrop(event.getState())) return;

        var values = skill.getValueSet("block_radius");
        if(values == null) {
            registerMissingKey(player, skill, "block_radius");
            return;
        }

        var radius = (int)Math.max(values.getValue(lvl), 2);
        var min = -(radius / 2);
        var max = min + radius - 1;

        var firstPos = event.getPos();
        var extraBreak = 0;

        IS_HARVESTING.set(true);

        try{
            for(int x = firstPos.getX() + min; x <= firstPos.getX() + max; x++) {
                for(int z = firstPos.getZ() + min; z <= firstPos.getZ() + max; z++){

                    var currentPos = new BlockPos(x, firstPos.getY(), z);
                    if(currentPos.equals(firstPos)) continue;

                    var state = serverLevel.getBlockState(currentPos);
                    if(!isValidCrop(state)) continue;

                    if(player.gameMode.destroyBlock(currentPos)) {
                        serverLevel.sendParticles(
                                player,
                                new BlockParticleOption(ParticleTypes.BLOCK, state),
                                false,
                                currentPos.getX() + 0.5, currentPos.getY() + 0.3, currentPos.getZ() + 0.5,
                                6, 0.25, 0.15, 0.25, 0.05
                        );
                        extraBreak++;
                    }
                }
            }
        }
        finally {IS_HARVESTING.set(false);}

        if(extraBreak > 0) notifyClient(player, skill);
    }

    private boolean isValidCrop(BlockState state){
        var block = state.getBlock();

        //if(state.is(MODDED_CROPS) || state.is(BlockTags.CROPS)) return true;
        if(block instanceof CropBlock crop && crop.isMaxAge(state)) return true;
        return block instanceof NetherWartBlock && state.getValue(NetherWartBlock.AGE) >= 3;
    }
}
