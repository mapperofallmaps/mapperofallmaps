package com.mapperofallmaps.agentinteractions.osrs;

/** Raised when the OSRS Hiscores service cannot be reached or returns an unexpected response. */
public class HiscoresUnavailableException extends RuntimeException {

    public HiscoresUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }

    public HiscoresUnavailableException(String message) {
        super(message);
    }
}
