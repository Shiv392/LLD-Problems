package Rate_Limiter.token_bucket.services;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import Rate_Limiter.token_bucket.classes.TokenBucket;
import Rate_Limiter.utils.interfaces.RatelimiterInterface;

public class TokenBucketService implements  RatelimiterInterface {

    private final Map<String, TokenBucket>buckets;
    private final double capacity;
    private final double refillRate;

    public TokenBucketService(double capacity, double refillRate){
        if (!Double.isFinite(capacity) || capacity <= 0) {
            throw new IllegalArgumentException("Invalid bucket capacity");
        }
        if (!Double.isFinite(refillRate) || refillRate <= 0) {
            throw new IllegalArgumentException("Invalid refill rate");
        }

        this.buckets = new ConcurrentHashMap<>();
        this.capacity = capacity;
        this.refillRate = refillRate;
    }
    
    public boolean allowRequest(String clientId) throws  IllegalArgumentException{
        if(clientId == null || clientId.isBlank() || clientId.isEmpty()){
            throw new IllegalArgumentException("Client id should not be null or empty");
        }

        TokenBucket tokenBucket = this.buckets.computeIfAbsent(clientId, f-> new TokenBucket(capacity));

        synchronized (tokenBucket) {
            long lastrefillTime = tokenBucket.getLastRefileTime();
            long currTime = System.currentTimeMillis();
            long elapsedTime = currTime - lastrefillTime;

            double tokensToAdd = (elapsedTime/1000.0)*refillRate;

            if(tokensToAdd>0){
                double oldTokens = tokenBucket.getAvailableTokens();
                double newTokens = Math.min(this.capacity, oldTokens+tokensToAdd);

                //update tokens
                tokenBucket.updateTokens(newTokens);
                tokenBucket.updateLastRefillTimestamp(System.currentTimeMillis());
            }

            double availableTokens = tokenBucket.getAvailableTokens();

            //if no token availabel then reject the request 
            if(availableTokens< 1.0) return false;
            
            tokenBucket.decrementToken();
            return true;
        }
    }
}
