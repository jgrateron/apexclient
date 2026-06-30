package com.apexclient.protocol;

import com.apexclient.protocol.model.ProtocolResponse;

public interface ProtocolHandler {

    ProtocolResponse execute(ProtocolRequest request) throws ProtocolException;
}
