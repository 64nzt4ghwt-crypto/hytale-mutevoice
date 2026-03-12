package com.howlstudio.mutevoice;
import com.hypixel.hytale.component.Ref; import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.nio.file.*; import java.util.*;
public class MuteManager {
    private final Path dataDir;
    private final Map<String,long[]> muted=new LinkedHashMap<>(); // name → [expiry ms, 0=perm]
    private final Map<String,String> reasons=new LinkedHashMap<>();
    public MuteManager(Path d){this.dataDir=d;try{Files.createDirectories(d);}catch(Exception e){}load();}
    public int getMutedCount(){cleanup();return muted.size();}
    public boolean isMuted(String name){cleanup();return muted.containsKey(name.toLowerCase());}
    public void mute(String name,long durationMs,String reason){muted.put(name.toLowerCase(),new long[]{durationMs<=0?0:System.currentTimeMillis()+durationMs});reasons.put(name.toLowerCase(),reason);save();}
    public void unmute(String name){muted.remove(name.toLowerCase());reasons.remove(name.toLowerCase());save();}
    private void cleanup(){muted.entrySet().removeIf(e->e.getValue()[0]>0&&e.getValue()[0]<System.currentTimeMillis());}
    public void save(){try{cleanup();StringBuilder sb=new StringBuilder();for(var e:muted.entrySet())sb.append(e.getKey()+"|"+e.getValue()[0]+"|"+reasons.getOrDefault(e.getKey(),"")+"\n");Files.writeString(dataDir.resolve("mutes.txt"),sb.toString());}catch(Exception e){}}
    private void load(){try{Path f=dataDir.resolve("mutes.txt");if(!Files.exists(f))return;for(String l:Files.readAllLines(f)){String[]p=l.split("\\|",3);if(p.length<3)continue;long exp=Long.parseLong(p[1]);if(exp==0||exp>System.currentTimeMillis()){muted.put(p[0],new long[]{exp});reasons.put(p[0],p[2]);}}}catch(Exception e){}}
    private void broadcast(String msg){try{for(PlayerRef p:Universe.get().getPlayers())p.sendMessage(Message.raw(msg));}catch(Exception e){}}
    public AbstractPlayerCommand getMuteCommand(){
        return new AbstractPlayerCommand("mute","[Staff] Mute a player. /mute <player> [minutes] [reason]"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                String[]args=ctx.getInputString().trim().split("\\s+",3);if(args.length<1||args[0].isEmpty()){playerRef.sendMessage(Message.raw("Usage: /mute <player> [minutes] [reason]"));return;}
                long durationMs=0;String reason="No reason given";
                if(args.length>=2){try{durationMs=Long.parseLong(args[1])*60_000;}catch(Exception e){reason=args[1]+(args.length>2?" "+args[2]:"");}}
                if(args.length>=3&&durationMs>0)reason=args[2];
                mute(args[0],durationMs,reason);
                String dur=durationMs<=0?"permanently":((durationMs/60_000)+"m");
                broadcast("§c[Mute] §e"+args[0]+"§r has been muted §c"+dur+"§r. Reason: "+reason);
                playerRef.sendMessage(Message.raw("[Mute] Muted §e"+args[0]+"§r for "+dur));
            }
        };
    }
    public AbstractPlayerCommand getUnmuteCommand(){
        return new AbstractPlayerCommand("unmute","[Staff] Unmute a player. /unmute <player>"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                String name=ctx.getInputString().trim();if(name.isEmpty()){playerRef.sendMessage(Message.raw("Usage: /unmute <player>"));return;}
                if(!isMuted(name)){playerRef.sendMessage(Message.raw("[Mute] Not muted: "+name));return;}
                unmute(name);broadcast("[Mute] §e"+name+"§r has been unmuted.");
            }
        };
    }
    public AbstractPlayerCommand getMuteListCommand(){
        return new AbstractPlayerCommand("mutelist","[Staff] List all muted players. /mutelist"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                cleanup();if(muted.isEmpty()){playerRef.sendMessage(Message.raw("[Mute] No muted players."));return;}
                playerRef.sendMessage(Message.raw("[Mute] Muted ("+muted.size()+"):"));
                for(var e:muted.entrySet()){long exp=e.getValue()[0];String time=exp==0?"PERMANENT":((exp-System.currentTimeMillis())/60_000)+"m left";playerRef.sendMessage(Message.raw("  §e"+e.getKey()+"§r — "+time+" — "+reasons.getOrDefault(e.getKey(),"?")));}
            }
        };
    }
}
