package com.skillhighlighter;

import java.util.EnumMap;
import net.runelite.api.Skill;
import net.runelite.api.gameval.InterfaceID;

final class SkillTiles
{
    private static final EnumMap<Skill, Integer> IDS = new EnumMap<>(Skill.class);

    static
    {
        IDS.put(Skill.ATTACK, InterfaceID.Stats.ATTACK);
        IDS.put(Skill.STRENGTH, InterfaceID.Stats.STRENGTH);
        IDS.put(Skill.DEFENCE, InterfaceID.Stats.DEFENCE);
        IDS.put(Skill.RANGED, InterfaceID.Stats.RANGED);
        IDS.put(Skill.PRAYER, InterfaceID.Stats.PRAYER);
        IDS.put(Skill.MAGIC, InterfaceID.Stats.MAGIC);
        IDS.put(Skill.RUNECRAFT, InterfaceID.Stats.RUNECRAFT);
        IDS.put(Skill.CONSTRUCTION, InterfaceID.Stats.CONSTRUCTION);
        IDS.put(Skill.HITPOINTS, InterfaceID.Stats.HITPOINTS);
        IDS.put(Skill.AGILITY, InterfaceID.Stats.AGILITY);
        IDS.put(Skill.HERBLORE, InterfaceID.Stats.HERBLORE);
        IDS.put(Skill.THIEVING, InterfaceID.Stats.THIEVING);
        IDS.put(Skill.CRAFTING, InterfaceID.Stats.CRAFTING);
        IDS.put(Skill.FLETCHING, InterfaceID.Stats.FLETCHING);
        IDS.put(Skill.SLAYER, InterfaceID.Stats.SLAYER);
        IDS.put(Skill.HUNTER, InterfaceID.Stats.HUNTER);
        IDS.put(Skill.MINING, InterfaceID.Stats.MINING);
        IDS.put(Skill.SMITHING, InterfaceID.Stats.SMITHING);
        IDS.put(Skill.FISHING, InterfaceID.Stats.FISHING);
        IDS.put(Skill.COOKING, InterfaceID.Stats.COOKING);
        IDS.put(Skill.FIREMAKING, InterfaceID.Stats.FIREMAKING);
        IDS.put(Skill.WOODCUTTING, InterfaceID.Stats.WOODCUTTING);
        IDS.put(Skill.FARMING, InterfaceID.Stats.FARMING);
        IDS.put(Skill.SAILING, InterfaceID.Stats.SAILING);
    }

    static Integer id(Skill skill)
    {
        return IDS.get(skill);
    }
}
