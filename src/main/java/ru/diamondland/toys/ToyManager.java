package ru.diamondland.toys;

public final class ToyManager {
    private final DiamondToysPlugin plugin;
    public ToyManager(DiamondToysPlugin plugin){this.plugin=plugin;}
    public void start(){
        plugin.getStorage().load();
        plugin.getPlacement().restore();
        plugin.getServer().getScheduler().runTaskTimer(plugin,new Runnable(){
            long tick=0;
            @Override public void run(){
                tick+=10;
                for(ToyStorage.PlacedToy t:plugin.getStorage().all()){
                    var display=plugin.getPlacement().display(t.id());
                    if(display!=null)plugin.getAnimations().idle(display,tick);
                }
            }
        },20L,10L);
        long save=Math.max(20,plugin.getConfig().getLong("settings.autosave-seconds",60)*20);
        plugin.getServer().getScheduler().runTaskTimer(plugin,()->plugin.getStorage().save(),save,save);
    }
}
