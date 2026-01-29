package mist475.join_control;

import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.network.NetworkCheckHandler;
import cpw.mods.fml.relauncher.Side;
import mist475.join_control.config.JoinControlConfig;
import mist475.join_control.config.JoinControlManager;

@Mod(
    modid = JoinControl.MODID,
    version = Tags.VERSION,
    name = JoinControl.MODNAME,
    acceptedMinecraftVersions = "[1.7.10]")
public class JoinControl {

    @Mod.Instance
    public static JoinControl INSTANCE;
    public static final String MODNAME = "JoinControl";
    public static final String MODID = "join_control";
    public static final Logger LOGGER = LogManager.getLogger(MODNAME);

    // On server start forge calls the checker once. This is done before preInit so our config is not initialized yet.
    private boolean postPreInit = false;

    private JoinControlManager joinControlManager;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        JoinControlConfig.initializeConfig();
        postPreInit = true;
    }

    @EventHandler
    public void serverLoad(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandJoinControl());
    }

    /**
     * This method gets called to query if a user is able to join. This includes during a refresh of the server list
     */
    @SuppressWarnings("unused")
    @NetworkCheckHandler
    public boolean checkModList(Map<String, String> versions, Side side) {
        if (postPreInit && side == Side.CLIENT) {
            return joinControlManager.matches(versions);
        }
        return true;
    }

    public JoinControlManager getConfig() {
        return joinControlManager;
    }

    public void setConfig(JoinControlManager config) {
        joinControlManager = config;
    }
}
