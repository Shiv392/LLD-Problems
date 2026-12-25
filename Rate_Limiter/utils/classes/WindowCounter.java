package Rate_Limiter.utils.classes;

public class WindowCounter{
    private int requestCnt;
    private long windowStartTime;

    public WindowCounter(int requestCnt){
        this.requestCnt = requestCnt;
        this.windowStartTime = System.currentTimeMillis();
    }

    public void incrementCnt(){
        this.requestCnt++;
    }

    public void reset(){
        this.requestCnt  = 0;
        this.windowStartTime = System.currentTimeMillis();
    }

    public int getRequestCnt(){
        return requestCnt;
    }

    public long getWindowStartTime(){
        return windowStartTime;
    }
}
