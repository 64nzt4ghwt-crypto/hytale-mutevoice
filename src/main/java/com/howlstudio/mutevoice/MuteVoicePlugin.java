package com.howlstudio.mutevoice;
import com.hypixel.hytale.server.core.command.system.CommandManager;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
/** MuteVoice — Global mute system with duration support. /mute <player> [minutes] [reason]. */
public final class MuteVoicePlugin extends JavaPlugin {
    private MuteManager mgr;
    public MuteVoicePlugin(JavaPluginInit init){super(init);}
    @Override protected void setup(){
        System.out.println("[MuteVoice] Loading...");
        mgr=new MuteManager(getDataDirectory());
        CommandManager.get().register(mgr.getMuteCommand());
        CommandManager.get().register(mgr.getUnmuteCommand());
        CommandManager.get().register(mgr.getMuteListCommand());
        System.out.println("[MuteVoice] Ready. "+mgr.getMutedCount()+" active mutes.");
    }
    @Override protected void shutdown(){if(mgr!=null)mgr.save();System.out.println("[MuteVoice] Stopped.");}
}
