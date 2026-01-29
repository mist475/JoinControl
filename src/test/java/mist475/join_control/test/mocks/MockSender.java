package mist475.join_control.test.mocks;

import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

/**
 * Minimal implementation of ICommandSender for Unit tests
 */
public class MockSender implements ICommandSender {

    /**
     * We save the result of the last chatMessage for comparison in the tests
     */
    public String latestResponse;

    @Override
    public String getCommandSenderName() {
        return "";
    }

    @Override
    public IChatComponent func_145748_c_() {
        return null;
    }

    @Override
    public void addChatMessage(IChatComponent message) {
        latestResponse = message.getUnformattedText();
    }

    @Override
    public boolean canCommandSenderUseCommand(int permissionLevel, String command) {
        return false;
    }

    @Override
    public ChunkCoordinates getPlayerCoordinates() {
        return null;
    }

    @Override
    public World getEntityWorld() {
        return new MockWorld();
    }
}
