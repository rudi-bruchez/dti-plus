package com.babaluga.dtiplus.model;

public record Envelope(String envelopeId, DateTimeInfo dateTimeInfo, Party party, Declaration declaration) {
}
