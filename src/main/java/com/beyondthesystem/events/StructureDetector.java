package com.beyondthesystem.events;

import com.beyondthesystem.data.WorldMemory;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Heuristic recognition based only on blocks the player actually placed. */
public final class StructureDetector {
    private StructureDetector() {}
    public record Build(List<BlockPos> positions, BlockPos min, BlockPos max, boolean houseLike) {
        public int size() { return positions.size(); }
        public int width() { return max.getX()-min.getX()+1; }
        public int height() { return max.getY()-min.getY()+1; }
        public int depth() { return max.getZ()-min.getZ()+1; }
    }
    public static Build detect(ServerPlayer player, int minimumBlocks) {
        ServerLevel level=player.serverLevel();
        String owner=player.getUUID().toString();
        String dimension=level.dimension().location().toString();
        Set<BlockPos> unique=new HashSet<>();
        for (CompoundTag sample:WorldMemory.get(level).getPlacedBlockSamples()) {
            if (owner.equals(sample.getString("player")) && dimension.equals(sample.getString("dimension"))) {
                BlockPos pos=new BlockPos(sample.getInt("x"),sample.getInt("y"),sample.getInt("z"));
                if (!level.isOutsideBuildHeight(pos)) unique.add(pos);
            }
        }
        if (unique.size()<minimumBlocks) return null;
        List<BlockPos> remaining=new ArrayList<>(unique);
        remaining.sort(Comparator.<BlockPos>comparingInt(pos -> pos.getX()).thenComparingInt(pos -> pos.getZ()).thenComparingInt(pos -> pos.getY()));
        Build best=null;
        while (!remaining.isEmpty()) {
            BlockPos seed=remaining.remove(remaining.size()-1);
            List<BlockPos> cluster=new ArrayList<>();
            cluster.add(seed);
            int minX=seed.getX(),maxX=minX,minY=seed.getY(),maxY=minY,minZ=seed.getZ(),maxZ=minZ;
            boolean changed=true;
            while(changed && cluster.size()<700) {
                changed=false;
                for (int i=remaining.size()-1;i>=0;i--) {
                    BlockPos p=remaining.get(i);
                    if(p.getX()<minX-6||p.getX()>maxX+6||p.getY()<minY-4||p.getY()>maxY+4
                            ||p.getZ()<minZ-6||p.getZ()>maxZ+6) continue;
                    cluster.add(p); remaining.remove(i);
                    minX=Math.min(minX,p.getX()); maxX=Math.max(maxX,p.getX());
                    minY=Math.min(minY,p.getY()); maxY=Math.max(maxY,p.getY());
                    minZ=Math.min(minZ,p.getZ()); maxZ=Math.max(maxZ,p.getZ());
                    changed=true;
                }
            }
            if(cluster.size()<minimumBlocks) continue;
            BlockPos min=new BlockPos(minX,minY,minZ),max=new BlockPos(maxX,maxY,maxZ);
            boolean house=cluster.size()>=28 && maxX-minX>=4 && maxZ-minZ>=4 && maxY-minY>=3;
            Build candidate=new Build(List.copyOf(cluster),min,max,house);
            if(best==null||candidate.size()>best.size()) best=candidate;
        }
        return best;
    }
    public static int countUsableBlocks(ServerLevel level, Build build) {
        if(build==null) return 0;
        int count=0;
        for(BlockPos pos:build.positions()) {
            if(!level.hasChunkAt(pos)) continue;
            BlockState state=level.getBlockState(pos);
            if(!state.isAir()&&state.isSolidRender(level,pos)&&!state.hasBlockEntity()&&state.getFluidState().isEmpty()) count++;
        }
        return count;
    }
}