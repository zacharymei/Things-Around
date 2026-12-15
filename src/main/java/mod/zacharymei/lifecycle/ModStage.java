package mod.zacharymei.lifecycle;

public interface ModStage<T> {

    void initStage(T data);
    boolean isReady();
    default void checkState(String info) throws StageStateException {
        if(!isReady()) throw new StageStateException(info + " stage not ready");
    }


}
