package com.bacon.onestopstorage.block;

import java.util.EnumMap;
import java.util.Map;

import com.bacon.onestopstorage.network.NetworkPart;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A thin pipe that visually connects to neighbouring network blocks. */
public class CableBlock extends Block implements NetworkPart {
    public static final MapCodec<CableBlock> CODEC = simpleCodec(CableBlock::new);

    public static final Map<Direction, BooleanProperty> CONNECTION = createConnections();
    private static final VoxelShape CORE = Block.box(6, 6, 6, 10, 10, 10);
    private static final VoxelShape[] SHAPES = createShapes();

    public CableBlock(Properties properties) {
        super(properties);
        BlockState state = this.stateDefinition.any();
        for (BooleanProperty property : CONNECTION.values()) {
            state = state.setValue(property, false);
        }
        this.registerDefaultState(state);
    }

    private static Map<Direction, BooleanProperty> createConnections() {
        Map<Direction, BooleanProperty> map = new EnumMap<>(Direction.class);
        map.put(Direction.NORTH, BlockStateProperties.NORTH);
        map.put(Direction.SOUTH, BlockStateProperties.SOUTH);
        map.put(Direction.EAST, BlockStateProperties.EAST);
        map.put(Direction.WEST, BlockStateProperties.WEST);
        map.put(Direction.UP, BlockStateProperties.UP);
        map.put(Direction.DOWN, BlockStateProperties.DOWN);
        return map;
    }

    private static VoxelShape[] createShapes() {
        VoxelShape[] arms = new VoxelShape[6];
        arms[Direction.DOWN.ordinal()] = Block.box(6, 0, 6, 10, 6, 10);
        arms[Direction.UP.ordinal()] = Block.box(6, 10, 6, 10, 16, 10);
        arms[Direction.NORTH.ordinal()] = Block.box(6, 6, 0, 10, 10, 6);
        arms[Direction.SOUTH.ordinal()] = Block.box(6, 6, 10, 10, 10, 16);
        arms[Direction.WEST.ordinal()] = Block.box(0, 6, 6, 6, 10, 10);
        arms[Direction.EAST.ordinal()] = Block.box(10, 6, 6, 16, 10, 10);

        VoxelShape[] shapes = new VoxelShape[64];
        for (int mask = 0; mask < 64; mask++) {
            VoxelShape shape = CORE;
            for (int i = 0; i < 6; i++) {
                if ((mask & (1 << i)) != 0) {
                    shape = Shapes.or(shape, arms[i]);
                }
            }
            shapes[mask] = shape;
        }
        return shapes;
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CONNECTION.values().toArray(BooleanProperty[]::new));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = this.defaultBlockState();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        for (Direction direction : Direction.values()) {
            state = state.setValue(CONNECTION.get(direction),
                    connectsTo(level.getBlockState(pos.relative(direction))));
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return state.setValue(CONNECTION.get(direction), connectsTo(neighborState));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int mask = 0;
        for (Direction direction : Direction.values()) {
            if (state.getValue(CONNECTION.get(direction))) {
                mask |= 1 << direction.ordinal();
            }
        }
        return SHAPES[mask];
    }

    private static boolean connectsTo(BlockState state) {
        return state.getBlock() instanceof NetworkPart;
    }
}
