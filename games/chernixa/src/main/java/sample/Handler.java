package sample;

public abstract class Handler {
    public static boolean pusto = false;
    private Handler processor;

    public Handler(Handler processor) {
        this.processor = processor;
    }

    public boolean process(Integer request) {
        if (processor != null) {
            return processor.process(request);
        } else {
            pusto = true;
            return true;
        }
    }
}
