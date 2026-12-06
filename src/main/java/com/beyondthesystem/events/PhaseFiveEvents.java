package com.beyondthesystem.events;

import com.beyondthesystem.data.WorldMemory;
import com.beyondthesystem.entity.ModEntities;
import com.beyondthesystem.entity.ObserverEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Phase 5 encounters. Structure copies are bounded and non-destructive. */
public final class PhaseFiveEvents {
    private PhaseFiveEvents() {}
    public static boolean trigger(String id,ServerPlayer player) {
        return switch(id) {
            case "familiar_structure" -> duplicateFamiliarStructure(player);
            case "follower" -> spawnFollower(player);
            default -> false;
        };
    }
    public static boolean duplicateFamiliarStructure(ServerPlayer player) {
        ServerLevel level=player.serverLevel();
        StructureDetector.Build build=StructureDetector.detect(player,12);
        if(build==null||build.width()>16||build.depth()>16||build.height()>10) return false;
        List<PlacedBlock> copy=new ArrayList<>();
        for(BlockPos source:build.positions()) {
            if(!level.hasChunkAt(source)) continue;
            BlockState state=level.getBlockState(source);
            if(!state.isAir()&&state.isSolidRender(level,source)&&!state.hasBlockEntity()&&state.getFluidState().isEmpty())
                copy.add(new PlacedBlock(source,state));
        }
        if(copy.size()<12||copy.size()>180) return false;
        Random random=new Random();
        for(int attempt=0;attempt<36;attempt++) {
            double angle=random.nextDouble()*Math.PI*2.0;
            int distance=48+random.nextInt(49);
            int x=(int)Math.floor(player.getX()+Math.cos(angle)*distance);
            int z=(int)Math.floor(player.getZ()+Math.sin(angle)*distance);
            BlockPos surface=level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    new BlockPos(x,player.blockPosition().getY(),z));
            if(!level.hasChunkAt(surface)) continue;
            int dx=x-build.min().getX(),dy=surface.getY()-build.min().getY(),dz=z-build.min().getZ();
            List<PlacedBlock> destinations=new ArrayList<>();
            boolean valid=true;
            for(PlacedBlock source:copy) {
                BlockPos target=source.pos().offset(dx,dy,dz);
                if(!level.hasChunkAt(target)||!level.getBlockState(target).isAir()||level.getBlockEntity(target)!=null) {
                    valid=false; break;
                }
                if(source.pos().getY()==build.min().getY()&&!level.getBlockState(target.below()).isSolid()) {
                    valid=false; break;
                }
                destinations.add(new PlacedBlock(target,source.state()));
            }
            if(!valid) continue;
            for(PlacedBlock block:destinations) level.setBlock(block.pos(),block.state(),3);
            level.sendParticles(ParticleTypes.POOF,x+0.5,surface.getY()+1,z+0.5,18,1.2,0.5,1.2,0.02);
            level.playSound(null,x,surface.getY(),z,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.AMBIENT,0.7F,0.65F);
            return true;
        }
        return false;
    }
    public static boolean spawnFollower(ServerPlayer player) {
        return spawnFollower(player, false);
    }

    public static boolean spawnFollowerForTest(ServerPlayer player) {
        return spawnFollower(player, true);
    }

    private static boolean spawnFollower(ServerPlayer player, boolean allowNearbyLoadedChunks) {
        ServerLevel level=player.serverLevel();
        List<String> visited=WorldMemory.get(level).getVisitedChunkKeys(
                player.getUUID(),level.dimension().location().toString());
        Random random=new Random();
        List<int[]> candidates=new ArrayList<>();
        for(String key:visited) {
            String[] parts=key.split("\\\\|");
            if(parts.length!=4) continue;
            try {
                int cx=Integer.parseInt(parts[2]),cz=Integer.parseInt(parts[3]);
                BlockPos center=new BlockPos((cx<<4)+8,player.blockPosition().getY(),(cz<<4)+8);
                if(level.hasChunkAt(center)) candidates.add(new int[]{cx,cz});
            } catch(NumberFormatException ignored) {}
        }

        if(allowNearbyLoadedChunks) {
            int playerChunkX=player.chunkPosition().x, playerChunkZ=player.chunkPosition().z;
            for(int cx=playerChunkX-4;cx<=playerChunkX+4;cx++) {
                for(int cz=playerChunkZ-4;cz<=playerChunkZ+4;cz++) {
                    BlockPos center=new BlockPos((cx<<4)+8,player.blockPosition().getY(),(cz<<4)+8);
                    if(level.hasChunkAt(center)) candidates.add(new int[]{cx,cz});
                }
            }
        }
        if(candidates.isEmpty()) return false;

        for(int attempt=0;attempt<160;attempt++) {
            int[] chunk=candidates.get(random.nextInt(candidates.size()));
            int x=(chunk[0]<<4)+random.nextInt(16),z=(chunk[1]<<4)+random.nextInt(16);
            BlockPos ground=level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    new BlockPos(x,player.blockPosition().getY(),z));
            double distance=ground.distSqr(player.blockPosition());
            double minDistance=allowNearbyLoadedChunks?20.0:28.0;
            if(!level.hasChunkAt(ground)||distance<minDistance*minDistance||distance>76.0*76.0
                    ||!level.getBlockState(ground).isAir()||!level.getBlockState(ground.below()).isSolid()) continue;
            ObserverEntity follower=ModEntities.OBSERVER.get().create(level);
            if(follower==null) return false;
            follower.moveTo(ground.getX()+0.5,ground.getY(),ground.getZ()+0.5,(float)(random.nextDouble()*360.0),0.0F);
            follower.setNoGravity(true); follower.setInvulnerable(true); follower.setSilent(true);
            var direction=follower.position().add(0,1,0).subtract(player.getEyePosition()).normalize();
            if(player.hasLineOfSight(follower)&&player.getLookAngle().dot(direction)>0.35) {
                follower.discard(); continue;
            }
            return level.addFreshEntity(follower);
        }
        return false;
    }
    private record PlacedBlock(BlockPos pos,BlockState state) {}
}