
package lk.rasheeda.model.security;

public record SecurityResult(
        String meterId,
        byte[] payload,
        String description,
        boolean authenticated,
        boolean compressed,
        boolean encrypted
) {

    public SecurityResult {
        payload = payload.clone();
    }

    @Override
    public byte[] payload() {
        return payload.clone();
    }
}
