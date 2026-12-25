package Rate_Limiter.fixed_window.services;

import Rate_Limiter.utils.classes.WindowCounter;
import Rate_Limiter.utils.interfaces.RatelimiterInterface;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class FixedWindowRateLimiter implements  RatelimiterInterface{

    private final Map<String, WindowCounter>counters;
    private final int maxRequest;
    private final long windowDuration;

    public FixedWindowRateLimiter(int maxRequest, long windowDuration){
        this.counters = new ConcurrentHashMap<>();
        this.maxRequest = maxRequest;
        this.windowDuration = windowDuration;

    }

    public boolean allowRequest(String clientId){
        WindowCounter counter = counters.computeIfAbsent(clientId, id-> new WindowCounter(0));

        synchronized (counter) {
        long currentTime = System.currentTimeMillis(); //get the current time first
        
        //if current window has expired
        if(currentTime - counter.getWindowStartTime() >= this.windowDuration){
            counter.reset();
        }

        //check rquest limit
        if(counter.getRequestCnt() >= this.maxRequest){
            return false;
        }

        counter.incrementCnt();

        return true;
        }
    }
}
