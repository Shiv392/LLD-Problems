package Rate_Limiter.utils.interfaces;

public interface RatelimiterInterface {
    boolean allowRequest(String clientId);
}
