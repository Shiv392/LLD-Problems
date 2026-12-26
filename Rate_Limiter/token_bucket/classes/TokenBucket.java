package Rate_Limiter.token_bucket.classes;

public class TokenBucket {
    private double availableTokens;
    private long lastRefillTimestamp;

    public TokenBucket(double availableTokens){
        this.availableTokens = availableTokens;
        this.lastRefillTimestamp = System.currentTimeMillis();
    }

    public double getAvailableTokens(){
        return availableTokens;
    }
    public Long getLastRefileTime(){
        return lastRefillTimestamp;
    }

    //setter methods
    public void decrementToken(){
        this.availableTokens -- ;
    }

    public void updateTokens(double tokens){
        this.availableTokens = tokens;
    }
    
    public void updateLastRefillTimestamp(long lastRefillTimestamp){
        this.lastRefillTimestamp = lastRefillTimestamp;
    }
}
