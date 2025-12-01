package org.acme.domain.port.message;

import io.smallrye.mutiny.Uni;

public interface MessageBrokerPort {
    Uni<Void> sendMessage(String topic, Object payload);
}
