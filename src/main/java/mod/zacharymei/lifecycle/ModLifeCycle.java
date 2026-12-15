package mod.zacharymei.lifecycle;

import mod.zacharymei.ModListener;

import java.util.ServiceLoader;

public class ModLifeCycle {

    public static void initModListeners(){
        ServiceLoader<ModListener> modListeners = ServiceLoader.load(ModListener.class);
        modListeners.forEach(ModListener::register);
    }



}
