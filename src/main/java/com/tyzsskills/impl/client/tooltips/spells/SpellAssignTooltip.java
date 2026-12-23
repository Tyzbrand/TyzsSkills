package com.tyzsskills.impl.client.tooltips.spells;

import com.tyzsskills.api.interfaces.ISpell;
import com.tyzsskills.impl.client.cache.ClientCache;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIText;
import com.tyzsskills.integration.tyzs_lib.ui.models.UITooltip;
import net.minecraft.network.chat.Component;

public class SpellAssignTooltip extends UITooltip {
    public SpellAssignTooltip(ISpell spell) {
        var cache = ClientCache.get();

        var unassign = Component.translatable("gui.tyzs_skills.unassign");
        var assign = Component.translatable("gui.tyzs_skills.assign");

        this.addChild(new UIText(0, 0,
                () -> cache.SPELLS.isSpellAssigned(spell.getId()) ? unassign : assign));
    }
}
