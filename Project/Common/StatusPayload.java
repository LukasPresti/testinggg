package Common;

public class StatusPayload extends Payload {
    private long clientId;
    private boolean isAway;
    private boolean isSpectator;

    public StatusPayload() {
        setPayloadType(PayloadType.SYNC_PAYLOAD);
    }

    public long getClientId() {
        return clientId;
    }

    public void setClientId(long clientId) {
        this.clientId = clientId;
    }

    public boolean isAway() {
        return isAway;
    }

    public void setAway(boolean isAway) {
        this.isAway = isAway;
    }

    public boolean isSpectator() {
        return isSpectator;
    }

    public void setSpectator(boolean isSpectator) {
        this.isSpectator = isSpectator;
    }

    @Override
    public String toString() {
        return String.format("StatusPayload[clientId=%d, isAway=%b, isSpectator=%b]", clientId, isAway, isSpectator);
    }
}
