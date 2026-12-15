package mod.zacharymei.lifecycle.biomeevent;

import mod.zacharymei.lifecycle.StageStateException;
import mod.zacharymei.impl.events.biomeevent.ServerBiomeEventManager;
import mod.zacharymei.impl.events.biomeevent.ServerBiomeEventRule;
import mod.zacharymei.lifecycle.ModStage;

public class StageBiomeEvent implements ModStage<StageBiomeEvent.Data> {

    private ServerBiomeEventManager manager;
    private ServerBiomeEventRule rule;

    private void setManager(ServerBiomeEventManager manager) {
        this.manager = manager;
    }

    private void setRule(ServerBiomeEventRule rule) {
        this.rule = rule;
    }

    public static ServerBiomeEventManager getManager() throws StageStateException {
        Instance.INSTANCE.checkState("Biome Event");
        return Instance.INSTANCE.manager;
    }

    public static ServerBiomeEventRule getRule() throws StageStateException {
        Instance.INSTANCE.checkState("Biome Event");
        return Instance.INSTANCE.rule;
    }

    @Override
    public void initStage(Data data) {
        setManager(data.manager);
        setRule(data.rule);
    }

    @Override
    public boolean isReady() {
        return manager != null && rule != null;
    }

    public record Data(ServerBiomeEventManager manager, ServerBiomeEventRule rule){}

    public static StageBiomeEvent get(){
        return Instance.INSTANCE;
    }

    private static class Instance {
        private static final StageBiomeEvent INSTANCE = new StageBiomeEvent();
    }
}
