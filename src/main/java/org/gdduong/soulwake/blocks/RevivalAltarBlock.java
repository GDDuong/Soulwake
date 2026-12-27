package org.gdduong.soulwake.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class RevivalAltarBlock extends BaseEntityBlock {
    public static final BooleanProperty SPENT = BooleanProperty.create("spent");

    public RevivalAltarBlock(Properties settings) {
        super(settings);
        registerDefaultState(defaultBlockState().setValue(SPENT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SPENT);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RevivalAltarBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.PLAYER_HEAD)) return InteractionResult.PASS;
        if (player instanceof ServerPlayer user && level.getBlockEntity(pos) instanceof RevivalAltarBlockEntity altar) {
            altar.begin(user, hand);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.getOffhandItem().is(Items.PLAYER_HEAD)) return InteractionResult.PASS;
        if (level.getBlockEntity(pos) instanceof RevivalAltarBlockEntity altar && player instanceof ServerPlayer user) {
            altar.returnOldOfferings(user.level());
            user.sendOverlayMessage(net.minecraft.network.chat.Component.translatable(
                    state.getValue(SPENT) ? "soulwake.message.spent" : "soulwake.message.no_head"));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        if (world.getBlockEntity(pos) instanceof RevivalAltarBlockEntity altar) altar.advance(world);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel world, BlockPos pos, boolean moved) {
        if (world.getBlockEntity(pos) instanceof RevivalAltarBlockEntity altar) altar.returnOldOfferings(world);
        super.affectNeighborsAfterRemoval(state, world, pos, moved);
    }
}
