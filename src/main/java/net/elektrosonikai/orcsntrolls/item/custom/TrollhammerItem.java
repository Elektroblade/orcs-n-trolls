package net.elektrosonikai.orcsntrolls.item.custom;

import net.elektrosonikai.orcsntrolls.util.ModTags;
import net.minecraft.block.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.item.MiningToolItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.util.ActionResult;

/**
 * A pickaxe, axe, shovel and hoe in one, made for a cave troll's item slot. What it does there is in
 * {@link net.elektrosonikai.orcsntrolls.entity.dig.TrollDigging}. A player can use it too, but it is slow and heavy.
 */
public class TrollhammerItem extends MiningToolItem {
    /** Length of CAVE_TROLL_1_MELEE_1. */
    private static final int TROLL_MELEE_TICKS = 40;
    /** A player needs 50% longer than a troll to recover from a blow. */
    private static final float PLAYER_COOLDOWN_TICKS = TROLL_MELEE_TICKS * 1.5F;
    /** What an item adds to a player's base of 4 attacks per second to reach that cooldown. */
    private static final float ATTACK_SPEED = 20.0F / PLAYER_COOLDOWN_TICKS - 4.0F;
    /** Compared with the right tool of the same tier. */
    private static final float PLAYER_MINING_SPEED = 0.5F;

    private final float trollDamage;

    /**
     * @param trollDamage what every hit deals when a troll attacks with it
     * @param attackDamage in a player's hand, on top of the material's damage and the player's own 1
     */
    public TrollhammerItem(ToolMaterial material, float trollDamage, float attackDamage, Settings settings) {
        super(attackDamage, ATTACK_SPEED, material, ModTags.Blocks.TROLLHAMMER_MINEABLE, settings);
        this.trollDamage = trollDamage;
    }

    public float getTrollDamage() {
        return this.trollDamage;
    }

    /** Full speed, like the right tool of this tier. */
    public float getTrollMiningSpeed(ItemStack stack, BlockState state) {
        return super.getMiningSpeedMultiplier(stack, state);
    }

    /** Vanilla adds Efficiency, Haste and the rest to this afterwards, so they are not halved. */
    @Override
    public float getMiningSpeedMultiplier(ItemStack stack, BlockState state) {
        float speed = super.getMiningSpeedMultiplier(stack, state);
        if (speed <= 1.0F) return speed; // not made for this block: hand speed, like any tool

        // Vanilla ignores Efficiency at a speed of exactly 1, which is half of a wooden tool's speed
        return Math.max(speed * PLAYER_MINING_SPEED, Math.nextUp(1.0F));
    }

    /**
     * Right click does what the vanilla tools do. A hoe and a shovel both work on grass and dirt:
     * the hoe goes first, or the shovel while sneaking.
     */
    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        boolean sneaking = context.getPlayer() != null && context.getPlayer().isSneaking();
        Item[] tools = sneaking
                ? new Item[]{Items.NETHERITE_AXE, Items.NETHERITE_SHOVEL, Items.NETHERITE_HOE}
                : new Item[]{Items.NETHERITE_AXE, Items.NETHERITE_HOE, Items.NETHERITE_SHOVEL};

        for (Item tool : tools) {
            ActionResult result = tool.useOnBlock(context); // wears out the stack in the context, so the hammer
            if (result != ActionResult.PASS) return result;
        }
        return ActionResult.PASS;
    }
}
