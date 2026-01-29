package mist475.join_control.test.mocks;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraft.world.chunk.IChunkProvider;

/**
 * Minimal extension of World for testing, the only used field is isRemote
 * The WorldSettings are provided to prevent a NullPointerException in the constructor
 */
public class MockWorld extends World {

    public MockWorld() {
        super(
            null,
            null,
            null,
            new WorldSettings(0, WorldSettings.GameType.CREATIVE, true, true, WorldType.DEFAULT),
            null);
        this.isRemote = false;
    }

    @Override
    protected IChunkProvider createChunkProvider() {
        return null;
    }

    @Override
    protected int func_152379_p() {
        return 0;
    }

    @Override
    public Entity getEntityByID(int p_73045_1_) {
        return null;
    }

}
