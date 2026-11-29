package net.ashpapi.gluon.network;

import io.netty.handler.codec.DecoderException;

public final class GluonQuietDecoderException extends DecoderException {

    public GluonQuietDecoderException(String message) {
        super(message);
    }

    @Override
    public Throwable fillInStackTrace() {
        return this;
    }
}
