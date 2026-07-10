package com.babaluga.dtiplus.validation;

public record Finding(Severity severity, String path, String message) {
}
